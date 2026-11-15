package com.example.pokemonfantasy.navigation

import androidx.compose.runtime.*
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.pokemonfantasy.data.Pokemon
import com.example.pokemonfantasy.data.PokemonData
import com.example.pokemonfantasy.model.Keys
import com.example.pokemonfantasy.ui.pantallas.Lista_Pokemon
import com.example.pokemonfantasy.ui.pantallas.CrearPokemonScreen
import com.example.pokemonfantasy.ui.pantallas.DetallePokemonScreen

@Composable
fun GrafoNavegacion() {
    val pokemons = remember {
        mutableStateListOf<Pokemon>().apply {
            addAll(PokemonData.listaPokemon)
        }
    }

    val backStack = rememberNavBackStack(Keys.Lista)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            // 1. Pantalla de Lista
            entry<Keys.Lista> {
                Lista_Pokemon(
                    pokemons = pokemons,
                    onNavigateToCrear = { backStack.add(Keys.Crear) },
                    onNavigateToDetalle = { id -> backStack.add(Keys.Detalle(id)) },
                    onDeletePokemons = { eliminados ->
                        pokemons.removeAll(eliminados)
                    }
                )
            }
            // 2. Pantalla de Crear
            entry<Keys.Crear> {
                CrearPokemonScreen(
                    onPokemonCreated = { nuevoPokemon ->
                        pokemons.add(nuevoPokemon)
                        backStack.removeLastOrNull()
                    },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            // 3. Pantalla de Detalle
            entry<Keys.Detalle> { entryItem ->
                val pokemonId = entryItem.pokemonId
                val pokemonSeleccionado = pokemons.find { it.id == pokemonId } ?: pokemons.first()

                DetallePokemonScreen(
                    pokemon = pokemonSeleccionado,
                    listaPokemons = pokemons,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}