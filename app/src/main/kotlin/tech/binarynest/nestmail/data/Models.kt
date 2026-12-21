package tech.binarynest.nestmail.data

import java.time.Instant

/** Where an account's mail servers are. Ports are the TLS ones: IMAP 993, SMTP 465. */
data class ServerSettings(
    val imapHost: String,
    val imapPort: Int = 993,
    val smtpHost: String,
    val smtpPort: Int = 465,
)

/**
 * One mail account. The password is NOT here: it lives encrypted in [tech.binarynest.nestmail.security.SecretStore],
 * so this object can be saved, logged or shown without leaking it.
 */
data class MailAccount(
    val email: String,
    val displayName: String,
    val servers: ServerSettings,
)

/** A row in the message list: only what the list shows. */
data class MessageSummary(
    /** IMAP UID: stable id of the message inside its folder. */
    val uid: Long,
    val from: String,
    val subject: String,
    val receivedAt: Instant?,
    val isRead: Boolean,
)

/** A message opened for reading. Either body may be missing; HTML is preferred when both exist. */
data class MessageDetail(
    val uid: Long,
    val from: String,
    val to: String,
    val subject: String,
    val receivedAt: Instant?,
    val htmlBody: String?,
    val textBody: String?,
)
