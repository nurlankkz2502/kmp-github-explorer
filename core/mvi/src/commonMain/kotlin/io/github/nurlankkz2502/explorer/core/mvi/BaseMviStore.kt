package io.github.nurlankkz2502.explorer.core.mvi

import com.arkivanov.essenty.instancekeeper.InstanceKeeper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Base store kept in Decompose's InstanceKeeper: it survives configuration changes and is
 * destroyed (cancelling all its coroutines) together with the owning component.
 */
abstract class BaseMviStore<Intent : MviIntent, State : MviState, Effect : MviEffect>(
    initialState: State,
    dispatcher: CoroutineDispatcher,
) : MviStore<Intent, State, Effect>, InstanceKeeper.Instance {

    protected val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)

    private val _state = MutableStateFlow(initialState)
    final override val state: StateFlow<State> = _state.asStateFlow()

    // Channel instead of SharedFlow: an effect emitted while nobody collects (e.g. during
    // a configuration change) is buffered and delivered exactly once.
    private val _effects = Channel<Effect>(Channel.BUFFERED)
    final override val effects: Flow<Effect> = _effects.receiveAsFlow()

    protected val currentState: State get() = _state.value

    final override fun accept(intent: Intent) {
        scope.launch { handle(intent) }
    }

    protected abstract suspend fun handle(intent: Intent)

    protected fun reduce(transform: State.() -> State) = _state.update(transform)

    protected suspend fun emit(effect: Effect) = _effects.send(effect)

    override fun onDestroy() = scope.cancel()
}
