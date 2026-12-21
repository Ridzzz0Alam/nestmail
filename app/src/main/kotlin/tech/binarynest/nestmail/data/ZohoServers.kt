package tech.binarynest.nestmail.data

/**
 * Zoho runs separate data centres. An account lives in exactly one, and its servers carry that
 * data centre's domain. If you sign in to Zoho Mail at mail.zoho.eu, your region is EU; at
 * mail.zoho.com it is COM, and so on.
 */
enum class ZohoRegion(val label: String, val domain: String) {
    EU("Europe (mail.zoho.eu)", "zoho.eu"),
    COM("United States (mail.zoho.com)", "zoho.com"),
    IN("India (mail.zoho.in)", "zoho.in"),
    AU("Australia (mail.zoho.com.au)", "zoho.com.au"),
    JP("Japan (mail.zoho.jp)", "zoho.jp"),
}

object ZohoServers {

    /** Addresses that Zoho itself hands out (name@zoho.com and friends), as opposed to a company's own domain. */
    private val zohoOwnedDomains = setOf(
        "zoho.com", "zoho.eu", "zoho.in", "zoho.com.au", "zoho.jp",
        "zohomail.com", "zohomail.eu", "zohomail.in", "zohomail.com.au",
    )

    fun isPersonalZohoAddress(email: String): Boolean =
        email.substringAfterLast('@', missingDelimiterValue = "").trim().lowercase() in zohoOwnedDomains

    /**
     * Zoho uses different hosts for the two kinds of account:
     * - an organisation's own domain (like ridwan@binarynest.tech): imappro.* / smtppro.*
     * - a personal @zoho address: imap.* / smtp.*
     */
    fun serversFor(email: String, region: ZohoRegion): ServerSettings {
        val suffix = if (isPersonalZohoAddress(email)) "" else "pro"
        return ServerSettings(
            imapHost = "imap$suffix.${region.domain}",
            imapPort = 993,
            smtpHost = "smtp$suffix.${region.domain}",
            smtpPort = 465,
        )
    }
}
