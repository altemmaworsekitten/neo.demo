package ru.practice.coinquest

sealed interface GameState {
    data object Playing : GameState
    data object Won : GameState
    data object Lost : GameState
}
