package com.example.poktrainer.ui.navigation
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class Navigator(private val backStack: NavBackStack<NavKey>) {

    val current: NavKey? get() = backStack.lastOrNull()

    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    fun goBack(): Boolean =
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
            true
        } else {
            false
        }

    fun replaceTop(key: NavKey) {
        backStack.removeLastOrNull()
        backStack.add(key)
    }

    fun replaceAll(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }

    fun switchTab(tab: TopLevelDestination) {
        backStack.clear()
        backStack.add(MyPokemon)
        if (tab.key != MyPokemon) backStack.add(tab.key)
    }
}

