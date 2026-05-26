package com.breakdex.domain.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class Machine<S, E>(initialState: S) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    fun snapshot(): S = _state.value

    fun send(event: E) {
        val current = _state.value
        val next = transition(current, event)
        if (next != current) {
            onBeforeTransition(current, event, next)
            _state.value = next
            onAfterTransition(current, event, next)
        }
    }

    fun forceState(newState: S) {
        val current = _state.value
        if (newState != current) {
            _state.value = newState
        }
    }

    protected abstract fun transition(state: S, event: E): S

    protected open fun onBeforeTransition(from: S, event: E, to: S) {}
    protected open fun onAfterTransition(from: S, event: E, to: S) {}
}
