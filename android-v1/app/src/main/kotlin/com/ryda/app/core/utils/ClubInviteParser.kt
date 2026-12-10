package com.ryda.app.core.utils

import java.net.URLDecoder

object ClubInviteParser {
    /**
     * Safely extracts and decodes a club invitation token from raw strings,
     * full URLs, trailing-slash URLs, or query parameter links.
     */
    fun parseToken(input: String?): String {
        if (input.isNullOrBlank()) return ""

        var str = input.trim()
        if (str.isEmpty()) return ""

        // 1. Remove fragment (#...) if present
        str = str.substringBefore('#')

        // 2. Parse token query parameter if present (e.g. ?token=XYZ or &token=XYZ)
        if (str.contains("token=")) {
            val afterToken = str.substringAfter("token=")
            val rawValue = afterToken.substringBefore("&").substringBefore("/").trim()
            return decodeSafely(rawValue)
        }

        // 3. If input is a URL (starts with scheme or contains ://), verify it is an invite link
        val isUrl = str.startsWith("http://", ignoreCase = true) ||
                    str.startsWith("https://", ignoreCase = true) ||
                    str.contains("://")

        if (isUrl) {
            // Unrelated URLs must not be interpreted as invitation links
            if (!str.contains("/invite", ignoreCase = true)) {
                return ""
            }
        }

        // 4. Remove query parameters if any other query parameter exists (e.g. ?referrer=123)
        str = str.substringBefore('?')

        // 5. Strip trailing slashes
        str = str.trimEnd('/')

        // 6. Extract token segment
        val lower = str.lowercase()
        val tokenCandidate = if (lower.contains("/invite/")) {
            val idx = lower.lastIndexOf("/invite/")
            str.substring(idx + "/invite/".length).substringBefore('/')
        } else if (str.contains('/')) {
            str.substringAfterLast('/')
        } else {
            str
        }

        val decoded = decodeSafely(tokenCandidate)

        // 7. Reject empty or static path names like "invite", "clubs", "v1", "api"
        if (decoded.isEmpty() ||
            decoded.equals("invite", ignoreCase = true) ||
            decoded.equals("clubs", ignoreCase = true) ||
            decoded.equals("v1", ignoreCase = true) ||
            decoded.equals("api", ignoreCase = true)
        ) {
            return ""
        }

        return decoded
    }

    private fun decodeSafely(value: String): String {
        return try {
            URLDecoder.decode(value, "UTF-8").trim()
        } catch (_: Exception) {
            value.trim()
        }
    }
}
