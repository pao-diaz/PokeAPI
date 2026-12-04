package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey

enum class TopTab { TEAM, TRAINERS, PROFILE }

class Navigator(private val backStack: MutableList<NavKey>) {
    val current: NavKey get() = backStack.last()
    fun navigate(key: NavKey) { backStack.add(key) }
    fun goBack(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeLastOrNull()
        return true
    }
    fun replaceTop(key: NavKey) {
        if (backStack.isNotEmpty()) backStack.removeLastOrNull()
        backStack.add(key)
    }
    fun replaceAll(key: NavKey) { backStack.clear(); backStack.add(key) }
    fun switchTab(tab: TopTab) {
        val key = when (tab) { TopTab.TEAM -> MyPokemon; TopTab.TRAINERS -> Trainers; TopTab.PROFILE -> Profile }
        backStack.clear()
        backStack.add(MyPokemon)
        if (key != MyPokemon) backStack.add(key)
    }
}
