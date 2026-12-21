package tech.binarynest.nestmail.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZohoServersTest {

    @Test
    fun companyDomainUsesProServers() {
        val servers = ZohoServers.serversFor("ridwan@binarynest.tech", ZohoRegion.EU)
        assertEquals("imappro.zoho.eu", servers.imapHost)
        assertEquals("smtppro.zoho.eu", servers.smtpHost)
        assertEquals(993, servers.imapPort)
        assertEquals(465, servers.smtpPort)
    }

    @Test
    fun personalZohoAddressUsesPlainServers() {
        val servers = ZohoServers.serversFor("someone@zohomail.eu", ZohoRegion.EU)
        assertEquals("imap.zoho.eu", servers.imapHost)
        assertEquals("smtp.zoho.eu", servers.smtpHost)
    }

    @Test
    fun regionChangesTheDomain() {
        val servers = ZohoServers.serversFor("ridwan@binarynest.tech", ZohoRegion.COM)
        assertEquals("imappro.zoho.com", servers.imapHost)
    }

    @Test
    fun personalCheckIgnoresCaseAndSpaces() {
        assertTrue(ZohoServers.isPersonalZohoAddress("Someone@ZOHO.com "))
        assertFalse(ZohoServers.isPersonalZohoAddress("ridwan@binarynest.tech"))
        assertFalse(ZohoServers.isPersonalZohoAddress("not-an-address"))
    }
}
