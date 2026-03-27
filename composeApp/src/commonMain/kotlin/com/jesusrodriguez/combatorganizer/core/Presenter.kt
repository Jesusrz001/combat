package com.jesusrodriguez.combatorganizer.core

import kotlinx.coroutines.flow.StateFlow

abstract class Presenter<T> {
    abstract val state: StateFlow<T>
    open fun refresh() {}
}
