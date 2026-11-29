package com.example.pokemonfantasy.shared

import com.example.pokemonfantasy.data.Pokemon

data class PokemonUiState(
    val listaPokemons: List<Pokemon> = emptyList(),
    val cargando: Boolean = false
)
