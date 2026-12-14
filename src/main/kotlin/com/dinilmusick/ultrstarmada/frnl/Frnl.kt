package com.dinilmusick.ultrstarmada.frnl

import com.dinilmusick.ultrstarmada.gut.GutError
import com.dinilmusick.ultrstarmada.gut.GutResult
import com.dinilmusick.ultrstarmada.gut.GutStrings
import com.dinilmusick.ultrstarmada.krnl.ServiceLifecycle
import com.dinilmusick.ultrstarmada.krnl.ServiceState
import com.dinilmusick.ultrstarmada.krnl.TelemetryController
import com.dinilmusick.ultrstarmada.krnl.TelemetryLevel

typealias FrnlError = GutError
typealias FrnlResult<T> = GutResult<T>

enum class EnvelopePhase {
    ATTACK,
    SUSTAIN,
    RELEASE
}

data class EnvelopeSpec(
    val attackMs: Long = 120L,
    val sustainMs: Long = 240L,
    val releaseMs: Long = 160L
) {
    fun validate(): GutResult<EnvelopeSpec> {
        if (attackMs < 0L || sustainMs < 0L || releaseMs < 0L) {
            return GutResult.Err(
                GutError("INVALID_ENVELOPE", "Envelope durations must be non-negative")
            )
        }
        return GutResult.Ok(this)
    }

    fun totalDurationMs(): Long = attackMs + sustainMs + releaseMs
}

data class FrnlThemeTokens(
    val primaryHex: String,
    val surfaceHex: String,
    val textHex: String,
    val accentHex: String,
    val cornerRadiusDp: Int,
    val spacingDp: Int
) {
    companion object {
        val DefaultDark = FrnlThemeTokens(
            primaryHex = "#6366F1",
            surfaceHex = "#0F172A",
            textHex = "#F8FAFC",
            accentHex = "#22D3EE",
            cornerRadiusDp = 12,
            spacingDp = 16
        )

        val DefaultLight = FrnlThemeTokens(
            primaryHex = "#4F46E5",
            surfaceHex = "#FFFFFF",
            textHex = "#0F172A",
            accentHex = "#0891B2",
            cornerRadiusDp = 12,
            spacingDp = 16
        )
    }
}

sealed class ComponentState<out T> {
    data object Idle : ComponentState<Nothing>()
    data object Loading : ComponentState<Nothing>()
    data class Ready<T>(val data: T) : ComponentState<T>()
    data class Failed(val code: String, val message: String) : ComponentState<Nothing>()
}

data class FrnlScope(
    val id: String,
    val tokens: FrnlThemeTokens = FrnlThemeTokens.DefaultDark,
    val envelope: EnvelopeSpec = EnvelopeSpec()
)

class FrnlRuntime(
    private val telemetry: TelemetryController? = null
) {
    private val scopes = linkedMapOf<String, FrnlScope>()
    val lifecycle: ServiceLifecycle = ServiceLifecycle(telemetry)

    fun start(): GutResult<ServiceState> {
        if (lifecycle.state == ServiceState.UNINITIALIZED) {
            val initRes = lifecycle.initialize()
            if (initRes is GutResult.Err) return initRes
            val readyRes = lifecycle.markReady()
            if (readyRes is GutResult.Err) return readyRes
        }
        return lifecycle.start()
    }

    fun stop(): GutResult<ServiceState> = lifecycle.stop()

    fun openScope(scope: FrnlScope): GutResult<FrnlScope> {
        if (GutStrings.isBlankOrEmpty(scope.id)) {
            return GutResult.Err(GutError("INVALID_SCOPE_ID", "Scope ID must not be blank"))
        }
        val envValidation = scope.envelope.validate()
        if (envValidation is GutResult.Err) {
            return envValidation
        }
        scopes[scope.id] = scope
        telemetry?.record(
            event = "frnl.scope.opened",
            requiredLevel = TelemetryLevel.STANDARD,
            attributes = mapOf("scopeId" to scope.id)
        )
        return GutResult.Ok(scope)
    }

    fun getScope(id: String): FrnlScope? = scopes[id]

    fun closeScope(id: String): Boolean {
        val removed = scopes.remove(id) != null
        if (removed) {
            telemetry?.record(
                event = "frnl.scope.closed",
                requiredLevel = TelemetryLevel.STANDARD,
                attributes = mapOf("scopeId" to id)
            )
        }
        return removed
    }

    fun listScopes(): List<FrnlScope> = scopes.values.toList()
}
