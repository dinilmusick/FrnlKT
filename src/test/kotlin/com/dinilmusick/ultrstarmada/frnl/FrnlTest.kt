package com.dinilmusick.ultrstarmada.frnl

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FrnlTest {
    @Test
    fun `EnvelopeSpec validates non-negative durations`() {
        val valid = EnvelopeSpec(100L, 200L, 150L)
        assertTrue(valid.validate() is FrnlResult.Ok)
        assertEquals(450L, valid.totalDurationMs())

        val invalid = EnvelopeSpec(-1L, 200L, 150L)
        assertTrue(invalid.validate() is FrnlResult.Err)
    }

    @Test
    fun `FrnlRuntime opens and closes scopes with boundary checks`() {
        val runtime = FrnlRuntime()
        assertTrue(runtime.openScope(FrnlScope(" ")) is FrnlResult.Err)

        val scope = FrnlScope("main", FrnlThemeTokens.DefaultLight, EnvelopeSpec(50, 100, 50))
        assertTrue(runtime.openScope(scope) is FrnlResult.Ok)
        assertEquals(scope, runtime.getScope("main"))
        assertEquals(1, runtime.listScopes().size)
        assertTrue(runtime.closeScope("main"))
    }
}
