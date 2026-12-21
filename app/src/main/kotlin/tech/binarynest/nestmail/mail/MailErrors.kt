package tech.binarynest.nestmail.mail

import jakarta.mail.AuthenticationFailedException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * Turns a mail exception into a sentence a person can act on.
 * Never includes the password: exceptions from the mail library don't carry it, and this adds none.
 */
fun friendlyMailError(error: Throwable): String {
    val chain = generateSequence(error) { it.cause }.take(8).toList()
    return when {
        chain.any { it is AuthenticationFailedException } ->
            "Zoho turned down the sign-in. Check the address, use an app password (not your normal " +
                "password), and make sure IMAP Access is on in Zoho Mail settings."
        chain.any { it is UnknownHostException } ->
            "Couldn't find the mail server. Check your internet connection, and that the region " +
                "matches where you sign in to Zoho (mail.zoho.eu, mail.zoho.com …)."
        chain.any { it is SocketTimeoutException } ->
            "The mail server didn't answer in time. Check your connection and try again."
        chain.any { it is SSLException } ->
            "Couldn't set up a secure connection to the mail server. Check the server names in Advanced."
        else -> error.message?.takeIf { it.isNotBlank() } ?: "Something went wrong talking to the mail server."
    }
}
