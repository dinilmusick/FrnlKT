package com.dinilmusick.ultrstarmada.frnl

data class FrnlError(
    val code: String,
    val message: String
)

sealed class FrnlResult<out T> {
    data class Ok<T>(val value: T) : FrnlResult<T>()
    data class Err(val error: FrnlError) : FrnlResult<Nothing>()
}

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
    fun validate(): FrnlResult<EnvelopeSpec> {
        if (attackMs < 0L || sustainMs < 0L || releaseMs < 0L) {
            return FrnlResult.Err(
                FrnlError("INVALID_ENVELOPE", "Envelope durations must be non-negative")
            )
        }
        return FrnlResult.Ok(this)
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

class FrnlRuntime {
    private val scopes = linkedMapOf<String, FrnlScope>()

    fun openScope(scope: FrnlScope): FrnlResult<FrnlScope> {
        if (scope.id.isBlank()) {
            return FrnlResult.Err(FrnlError("INVALID_SCOPE_ID", "Scope ID must not be blank"))
        }
        val envValidation = scope.envelope.validate()
        if (envValidation is FrnlResult.Err) {
            return envValidation
        }
        scopes[scope.id] = scope
        return FrnlResult.Ok(scope)
    }

    fun getScope(id: String): FrnlScope? = scopes[id]

    fun closeScope(id: String): Boolean = scopes.remove(id) != null

    fun listScopes(): List<FrnlScope> = scopes.values.toList()
}
