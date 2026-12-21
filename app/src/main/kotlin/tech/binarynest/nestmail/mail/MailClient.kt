package tech.binarynest.nestmail.mail

import jakarta.mail.FetchProfile
import jakarta.mail.Flags
import jakarta.mail.Folder
import jakarta.mail.Message
import jakarta.mail.Multipart
import jakarta.mail.Part
import jakarta.mail.Session
import jakarta.mail.Store
import jakarta.mail.UIDFolder
import jakarta.mail.internet.InternetAddress
import tech.binarynest.nestmail.data.MailAccount
import tech.binarynest.nestmail.data.MessageDetail
import tech.binarynest.nestmail.data.MessageSummary
import java.util.Properties

/**
 * Talks to the account's own mail servers directly: IMAP over TLS to read, SMTP over TLS to send.
 * Nothing goes through any other company's cloud.
 *
 * Every function here BLOCKS while it waits for the network: call it from Dispatchers.IO, never
 * from the main thread.
 *
 * Step 1 opens a fresh connection per call, which is simple and fine for a list and a message.
 * Step 4 (background sync) keeps one connection open and uses IMAP IDLE for instant new mail.
 */
class MailClient {

    /** Checks that both servers accept the address and app password. Throws if not. */
    fun verify(account: MailAccount, password: String) {
        val session = session(account)
        // Each step is wrapped so the error can say which server refused: reading (IMAP) or sending (SMTP).
        try {
            openStore(session, account, password).close()
        } catch (e: Exception) {
            throw SignInStepException(SignInStep.IMAP, e)
        }
        try {
            val transport = session.getTransport("smtps")
            transport.connect(account.servers.smtpHost, account.servers.smtpPort, account.email, password)
            transport.close()
        } catch (e: Exception) {
            throw SignInStepException(SignInStep.SMTP, e)
        }
    }

    /** The newest [limit] messages of the Inbox, newest first. Read-only: opening the list marks nothing as read. */
    fun fetchInbox(account: MailAccount, password: String, limit: Int = 50): List<MessageSummary> {
        val store = openStore(session(account), account, password)
        try {
            val folder = store.getFolder("INBOX")
            folder.open(Folder.READ_ONLY)
            try {
                val count = folder.messageCount
                if (count <= 0) return emptyList()
                val messages = folder.getMessages(maxOf(1, count - limit + 1), count)

                // One round trip for the headers, flags and UIDs of all the messages,
                // instead of one per message.
                val profile = FetchProfile().apply {
                    add(FetchProfile.Item.ENVELOPE)
                    add(FetchProfile.Item.FLAGS)
                    add(UIDFolder.FetchProfileItem.UID)
                }
                folder.fetch(messages, profile)

                val uids = folder as UIDFolder
                return messages.reversed().map { message ->
                    MessageSummary(
                        uid = uids.getUID(message),
                        from = describe(message.from?.firstOrNull()),
                        subject = message.subject?.takeIf { it.isNotBlank() } ?: NO_SUBJECT,
                        receivedAt = (message.receivedDate ?: message.sentDate)?.toInstant(),
                        isRead = message.isSet(Flags.Flag.SEEN),
                    )
                }
            } finally {
                // false = do not expunge (permanently remove) anything.
                folder.close(false)
            }
        } finally {
            store.close()
        }
    }

    /** Opens one message. The folder is opened read-write so the server marks the message as read, as any mail app does. */
    fun fetchMessage(account: MailAccount, password: String, uid: Long): MessageDetail {
        val store = openStore(session(account), account, password)
        try {
            val folder = store.getFolder("INBOX")
            folder.open(Folder.READ_WRITE)
            try {
                val message = (folder as UIDFolder).getMessageByUID(uid)
                    ?: throw IllegalStateException("This message is no longer in the Inbox.")
                val bodies = Bodies()
                collectBodies(message, bodies)
                return MessageDetail(
                    uid = uid,
                    from = message.from?.joinToString { describeFull(it) }.orEmpty(),
                    to = message.getRecipients(Message.RecipientType.TO)?.joinToString { describeFull(it) }.orEmpty(),
                    subject = message.subject?.takeIf { it.isNotBlank() } ?: NO_SUBJECT,
                    receivedAt = (message.receivedDate ?: message.sentDate)?.toInstant(),
                    htmlBody = bodies.html,
                    textBody = bodies.text,
                )
            } finally {
                folder.close(false)
            }
        } finally {
            store.close()
        }
    }

    private fun session(account: MailAccount): Session {
        val s = account.servers
        val props = Properties().apply {
            // IMAP over TLS (port 993)
            put("mail.imaps.host", s.imapHost)
            put("mail.imaps.port", s.imapPort.toString())
            put("mail.imaps.ssl.checkserveridentity", "true")
            put("mail.imaps.connectiontimeout", TIMEOUT_CONNECT_MS)
            put("mail.imaps.timeout", TIMEOUT_READ_MS)
            // SMTP over TLS (port 465)
            put("mail.smtps.host", s.smtpHost)
            put("mail.smtps.port", s.smtpPort.toString())
            put("mail.smtps.auth", "true")
            put("mail.smtps.ssl.checkserveridentity", "true")
            put("mail.smtps.connectiontimeout", TIMEOUT_CONNECT_MS)
            put("mail.smtps.timeout", TIMEOUT_READ_MS)
        }
        return Session.getInstance(props)
    }

    private fun openStore(session: Session, account: MailAccount, password: String): Store {
        val store = session.getStore("imaps")
        store.connect(account.servers.imapHost, account.servers.imapPort, account.email, password)
        return store
    }

    private class Bodies {
        var html: String? = null
        var text: String? = null
    }

    /** Walks the message's parts and keeps the first HTML and the first plain-text body that are not attachments. */
    private fun collectBodies(part: Part, bodies: Bodies) {
        val isAttachment = Part.ATTACHMENT.equals(part.disposition, ignoreCase = true)
        when {
            isAttachment -> Unit
            part.isMimeType("text/html") -> if (bodies.html == null) bodies.html = part.content as? String
            part.isMimeType("text/plain") -> if (bodies.text == null) bodies.text = part.content as? String
            part.isMimeType("multipart/*") -> {
                val multipart = part.content as? Multipart ?: return
                for (i in 0 until multipart.count) collectBodies(multipart.getBodyPart(i), bodies)
            }
        }
    }

    private fun describe(address: jakarta.mail.Address?): String = when (address) {
        null -> "(unknown sender)"
        is InternetAddress -> address.personal?.takeIf { it.isNotBlank() } ?: address.address.orEmpty()
        else -> address.toString()
    }

    private fun describeFull(address: jakarta.mail.Address): String = when (address) {
        is InternetAddress -> address.toUnicodeString()
        else -> address.toString()
    }

    private companion object {
        const val NO_SUBJECT = "(no subject)"
        const val TIMEOUT_CONNECT_MS = "15000"
        const val TIMEOUT_READ_MS = "30000"
    }
}
