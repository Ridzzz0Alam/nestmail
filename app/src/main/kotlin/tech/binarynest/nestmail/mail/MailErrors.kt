package tech.binarynest.nestmail.mail

import jakarta.mail.AuthenticationFailedException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** Which part of the sign-in check failed. */
enum class SignInStep(val label: String) {
    IMAP("reading mail (IMAP)"),
    SMTP("sending mail (SMTP)"),
}

/** Wraps a failure from [MailClient.verify] with the step it happened in. */
class SignInStepException(val step: SignInStep, cause: Throwable) :
    Exception("Sign-in failed while ${step.label}", cause)

/**
 * Turns a mail exception into a sentence a person can act on, plus the server's own reply when
 * there is one (e.g. "535 Authentication Failed"), so a refusal can be told apart from a policy block.
 *
 * Never includes the password: servers don't echo it back and the mail library doesn't put it in
 * exception messages, and this function adds nothing but the server's reply.
 */
fun friendlyMailError(error: Throwable): String {
    val chain = generateSequence(error) { it.cause }.take(8).toList()
    val step = chain.filterIsInstance<SignInStepException>().firstOrNull()?.step
    val where = step?.let { " The server for ${it.label} said no." }.orEmpty()
    val advice = when {
        chain.any { it is AuthenticationFailedException } ->
            "Zoho turned down the sign-in.$where Check the address, use an app password (not your normal " +
                "password), and make sure IMAP Access is on in Zoho Mail settings."
        chain.any { it is UnknownHostException } ->
            "Couldn't find the mail server. Check your internet connection, and that the region " +
                "matches where you sign in to Zoho (mail.zoho.eu, mail.zoho.com …)."
        chain.any { it is SocketTimeoutException } ->
            "The mail server didn't answer in time. Check your connection and try again."
        chain.any { it is SSLException } ->
            "Couldn't set up a secure connection to the mail server. Check the server names in Advanced."
        else -> return chain.lastOrNull { !it.message.isNullOrBlank() && it !is SignInStepException }
            ?.message?.take(MAX_REPLY) ?: "Something went wrong talking to the mail server."
    }
    val reply = serverReply(chain)
    return if (reply != null) "$advice\n\nServer reply: $reply" else advice
}

/** The mail server's own words, from the innermost exception that has a message. */
internal fun serverReply(chain: List<Throwable>): String? =
    chain.filter { it !is SignInStepException }
        .mapNotNull { it.message?.trim()?.takeIf(String::isNotEmpty) }
        .lastOrNull()
        ?.replace(Regex("\\s+"), " ")
        ?.take(MAX_REPLY)

/** App passwords never contain spaces; pasting one can add spaces, tabs or a line break. */
fun cleanAppPassword(typed: String): String = typed.filterNot(Char::isWhitespace)

private const val MAX_REPLY = 200
