package com.dinilmusick.ultrstarmada.frnl

import com.dinilmusick.ultrstarmada.gut.GutResult
import com.dinilmusick.ultrstarmada.krnl.ServiceState
import com.dinilmusick.ultrstarmada.krnl.TelemetryController
import com.dinilmusick.ultrstarmada.krnl.TelemetryLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FrnlTest {
    @Test
    fun `EnvelopeSpec validates non-negative durations`() {
        val valid = EnvelopeSpec(100L, 200L, 150L)
        assertTrue(valid.validate() is GutResult.Ok)
        assertEquals(450L, valid.totalDurationMs())

        val invalid = EnvelopeSpec(-1L, 200L, 150L)
        assertTrue(invalid.validate() is GutResult.Err)
    }

    @Test
    fun `FrnlRuntime opens and closes scopes with boundary checks and telemetry`() {
        val telemetry = TelemetryController(TelemetryLevel.DETAILED)
        val runtime = FrnlRuntime(telemetry)

        val startRes = runtime.start()
        assertTrue(startRes is GutResult.Ok)
        assertEquals(ServiceState.RUNNING, runtime.lifecycle.state)

        assertTrue(runtime.openScope(FrnlScope(" ")) is GutResult.Err)

        val scope = FrnlScope("main", FrnlThemeTokens.DefaultLight, EnvelopeSpec(50, 100, 50))
        assertTrue(runtime.openScope(scope) is GutResult.Ok)
        assertEquals(scope, runtime.getScope("main"))
        assertEquals(1, runtime.listScopes().size)
        assertTrue(runtime.closeScope("main"))
        assertTrue(telemetry.records().any { it.event == "frnl.scope.opened" })
        assertTrue(telemetry.records().any { it.event == "frnl.scope.closed" })

        val stopRes = runtime.stop()
        assertTrue(stopRes is GutResult.Ok)
        assertEquals(ServiceState.STOPPED, runtime.lifecycle.state)
    }
}
