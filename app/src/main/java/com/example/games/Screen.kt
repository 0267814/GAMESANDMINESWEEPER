package com.example.games

sealed class Screen(val route: String) {
    object Home: Screen("home")
    object Minesweeper: Screen("minesweeper")
    object FindMole: Screen("findMole")
}