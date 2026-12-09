package com.ryda.app

import com.ryda.app.core.network.RetrofitBuilder
import org.junit.Assert.*
import org.junit.Test

class NetworkValidationTests {

    @Test
    fun testValidProductionUrl() {
        val validUrl = "https://api.ryda.bhushanparab.com/api/v1/"
        val result = RetrofitBuilder.validateProductionUrl(validUrl)
        assertEquals(validUrl, result)
    }

    @Test(expected = IllegalStateException::class)
    fun testBlankProductionUrl() {
        RetrofitBuilder.validateProductionUrl("   ")
    }

    @Test(expected = IllegalStateException::class)
    fun testHttpInsteadOfHttps() {
        RetrofitBuilder.validateProductionUrl("http://api.ryda.bhushanparab.com/api/v1/")
    }

    @Test(expected = IllegalStateException::class)
    fun testAttackerSuffixDomain() {
        RetrofitBuilder.validateProductionUrl("https://api.ryda.bhushanparab.com.attacker.example/api/v1/")
    }

    @Test(expected = IllegalStateException::class)
    fun testUnexpectedHostname() {
        RetrofitBuilder.validateProductionUrl("https://evil.com/api/v1/")
    }

    @Test(expected = IllegalStateException::class)
    fun testMalformedUrl() {
        RetrofitBuilder.validateProductionUrl("ht tp://malformed_url_string")
    }

    @Test(expected = IllegalStateException::class)
    fun testUnexpectedPort() {
        RetrofitBuilder.validateProductionUrl("https://api.ryda.bhushanparab.com:8443/api/v1/")
    }

    @Test
    fun testValidWebSocketOriginValidation() {
        val validOrigin = "https://api.ryda.bhushanparab.com"
        val wsOrigin = RetrofitBuilder.validateProductionWebSocketOrigin(validOrigin)
        assertEquals("wss://api.ryda.bhushanparab.com", wsOrigin)
    }
}
