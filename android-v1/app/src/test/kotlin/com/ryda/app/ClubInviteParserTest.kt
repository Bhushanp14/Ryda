package com.ryda.app

import com.ryda.app.core.utils.ClubInviteParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ClubInviteParserTest {

    @Test
    fun testRawInvitationToken() {
        val rawToken = "V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH"
        val parsed = ClubInviteParser.parseToken(rawToken)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testRawTokenWithSurroundingWhitespace() {
        val rawToken = "   V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH   "
        val parsed = ClubInviteParser.parseToken(rawToken)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testFullInvitationUrl() {
        val url = "https://api.ryda.bhushanparab.com/api/v1/clubs/invite/V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testFullInvitationUrlWithTrailingSlash() {
        val url = "https://api.ryda.bhushanparab.com/api/v1/clubs/invite/V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH/"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testUrlWithTokenQueryParameter() {
        val url = "https://ryda.app/join?token=V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testUrlWithTokenQueryParameterAndAdditionalParams() {
        val url = "https://ryda.app/join?source=whatsapp&token=V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH&campaign=beta"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testUrlWithPathTokenAndUnrelatedQueryParameters() {
        val url = "https://api.ryda.bhushanparab.com/api/v1/clubs/invite/V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH?referrer=rider123"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("V6kX7p9L2mQ0rT5wY8uI1oP3aS4dF6gH", parsed)
    }

    @Test
    fun testUrlEncodedToken() {
        val url = "https://api.ryda.bhushanparab.com/api/v1/clubs/invite/V6kX7p9L%202mQ0rT"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("V6kX7p9L 2mQ0rT", parsed)
    }

    @Test
    fun testMissingTokenInUrl() {
        val url = "https://api.ryda.bhushanparab.com/api/v1/clubs/invite/"
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("", parsed)
    }

    @Test
    fun testEmptyInput() {
        assertEquals("", ClubInviteParser.parseToken(""))
        assertEquals("", ClubInviteParser.parseToken("   "))
        assertEquals("", ClubInviteParser.parseToken(null))
    }

    @Test
    fun testEmptyTokenQueryParameter() {
        val url = "https://ryda.app/join?token="
        val parsed = ClubInviteParser.parseToken(url)
        assertEquals("", parsed)
    }

    @Test
    fun testMalformedUrlHandling() {
        val malformed = "ht tp://malformed_url_string/invite/sampleToken"
        val parsed = ClubInviteParser.parseToken(malformed)
        assertEquals("sampleToken", parsed)
    }

    @Test
    fun testUnrelatedWebUrlIsRejected() {
        val unrelated = "https://example.com/about/team"
        val parsed = ClubInviteParser.parseToken(unrelated)
        assertEquals("", parsed)
    }

    @Test
    fun testUnrelatedUrlWithQueryParamsIsRejected() {
        val unrelated = "https://google.com/search?q=ryda"
        val parsed = ClubInviteParser.parseToken(unrelated)
        assertEquals("", parsed)
    }

    @Test
    fun testUnrelatedDomainIsRejected() {
        val unrelated = "https://github.com/android/project"
        val parsed = ClubInviteParser.parseToken(unrelated)
        assertEquals("", parsed)
    }
}
