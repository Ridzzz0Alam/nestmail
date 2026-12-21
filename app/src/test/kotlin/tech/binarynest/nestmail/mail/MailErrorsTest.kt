package tech.binarynest.nestmail.mail

import jakarta.mail.AuthenticationFailedException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MailErrorsTest {

    @Test
    fun authFailureNamesTheStepAndQuotesTheServer() {
        val e = SignInStepException(SignInStep.SMTP, AuthenticationFailedException("535 Authentication Failed"))
        val text = friendlyMailError(e)
        assertTrue(text, text.contains("sending mail (SMTP)"))
        assertTrue(text, text.endsWith("Server reply: 535 Authentication Failed"))
    }

    @Test
    fun authFailureWithoutReplyHasNoReplyLine() {
        val text = friendlyMailError(AuthenticationFailedException())
        assertTrue(text, text.startsWith("Zoho turned down the sign-in."))
        assertTrue(text, !text.contains("Server reply"))
    }

    @Test
    fun pastedAppPasswordLosesSpacesAndLineBreaks() {
        assertEquals("abcd1234efgh", cleanAppPassword(" abcd 1234\tefgh\n"))
    }
}
