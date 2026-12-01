package io.github.nurlankkz2502.explorer.core.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MviIntent
interface MviState
interface MviEffect

/**
 * Unidirectional data flow contract:
 * UI sends [Intent]s, renders [State], and handles one-off [Effect]s (navigation, toasts)
 * which must not live in state, otherwise they would replay on configuration change.
 */
interface MviStore<in Intent : MviIntent, out State : MviState, out Effect : MviEffect> {
    val state: StateFlow<State>
    val effects: Flow<Effect>
    fun accept(intent: Intent)
}
