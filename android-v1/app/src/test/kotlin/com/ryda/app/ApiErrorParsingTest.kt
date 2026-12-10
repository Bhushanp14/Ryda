package com.ryda.app

import com.ryda.app.data.repository.parseApiErrorString
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiErrorParsingTest {

    @Test
    fun testJsonDetailErrorParsing() {
        val raw = "{\"detail\": \"Only active club leaders can create invitation links.\"}"
        val contentType = "application/json"
        val code = 403

        val result = parseApiErrorString(raw, contentType, code)
        assertEquals("Only active club leaders can create invitation links.", result)
    }

    @Test
    fun testHtml404ResponseParsing() {
        val raw = "<!DOCTYPE html><html><head><title>404 Not Found</title></head><body><h1>Not Found</h1></body></html>"
        val contentType = "text/html"
        val code = 404

        val result = parseApiErrorString(raw, contentType, code)
        assertEquals("Request failed (HTTP 404)", result)
    }

    @Test
    fun testHtml500ResponseParsing() {
        val raw = "<html>Server Error 500</html>"
        val contentType = "text/html"
        val code = 500

        val result = parseApiErrorString(raw, contentType, code)
        assertEquals("Request failed (HTTP 500)", result)
    }

    @Test
    fun testEmptyBodyParsing() {
        val raw = ""
        val contentType = "application/json"
        val code = 400

        val result = parseApiErrorString(raw, contentType, code)
        assertEquals("Request failed (HTTP 400)", result)
    }

    @Test
    fun testPlainTextResponseParsing() {
        val raw = "Plain text error message"
        val contentType = "text/plain"
        val code = 400

        val result = parseApiErrorString(raw, contentType, code)
        assertEquals("Request failed (HTTP 400)", result)
    }
}
