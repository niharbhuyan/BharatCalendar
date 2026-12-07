package com.example.data.panchang

import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.UnknownException
import java.io.IOException

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val NON_TRANSIENT_ERROR_PHRASES = listOf(
    "app check",
    "appcheck",
    "api key",
    "permission_denied",
    "permission denied",
    "unauthenticated",
    "invalid argument",
    "billing"
)
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "timed out",
    "timeout",
    "connection reset",
    "unexpected end of stream",
    "eof",
    "something unexpected happened"
)

/**
 * Classifies whether a Firebase AI Logic exception represents a transient failure
 * (timeout, 429/503 overload, or Ktor/SSE stream framing UnknownException / IOException)
 * that should safely fail over to gemini-3.5-flash-lite or unary generateContent.
 * Permanent 400/401/403, App Check, or billing errors return false so they surface immediately.
 */
fun classifyTransientAiError(error: Throwable): Boolean {
    val chainMessages = generateSequence(error) { it.cause }
        .mapNotNull { it.message?.lowercase() }
        .joinToString(" | ")

    if (NON_TRANSIENT_ERROR_PHRASES.any { it in chainMessages } ||
        NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(chainMessages)
    ) {
        return false
    }

    if (error is RequestTimeoutException || error is QuotaExceededException) {
        return true
    }

    if (error is IOException || generateSequence(error) { it.cause }.any { it is IOException }) {
        return true
    }

    if (error is UnknownException) {
        return true
    }

    if (error is ServerException) {
        return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(chainMessages) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { it in chainMessages }
    }

    return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(chainMessages) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { it in chainMessages }
}
