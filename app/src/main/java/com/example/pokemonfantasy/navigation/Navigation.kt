package com.example.pokemonfantasy.navigation

import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.pokemonfantasy.model.Keys
import com.example.pokemonfantasy.shared.PokemonViewModel
import com.example.pokemonfantasy.shared.AuthViewModel
import com.example.pokemonfantasy.ui.pantallas.Lista_Pokemon
import com.example.pokemonfantasy.ui.pantallas.CrearPokemonScreen
import com.example.pokemonfantasy.ui.pantallas.DetallePokemonScreen
import com.example.pokemonfantasy.ui.pantallas.LoginScreen

@Composable
fun GrafoNavegacion(
    pokemonViewModel: PokemonViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current

    val estadoPokemon by pokemonViewModel.estadoUI.collectAsStateWithLifecycle()
    val estadoAuth by authViewModel.estadoUI.collectAsStateWithLifecycle()

    val rutaInicial = if (estadoAuth.estaLogueado) Keys.Lista else Keys.Login
    val backStack = rememberNavBackStack(rutaInicial)

    val emailUsuarioLogueado = estadoAuth.emailUsuario

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {

            // 1. PANTALLA DE INICIO DE SESIÓN
            entry<Keys.Login> {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginExito = {
                        backStack.clear()
                        backStack.add(Keys.Lista)
                    }
                )
            }

            // 2. PANTALLA DE LISTADO GENERAL
            entry<Keys.Lista> {
                Lista_Pokemon(
                    pokemons = estadoPokemon.listaPokemons,
                    onNavigateToCrear = {
                        pokemonViewModel.limpiarEdicion()
                        backStack.add(Keys.Crear)
                    },
                    onNavigateToDetalle = { id -> backStack.add(Keys.Detalle(id)) },
                    onDeletePokemons = { eliminados ->
                        eliminados.forEach { pokemon ->
                            pokemonViewModel.borrarPokemon(pokemon.id.toString())
                        }
                    },
                    onEnviarSmsClick = {
                        pokemonViewModel.enviarSmsMejorJugador(context, "600123456")
                    },
                    onCerrarSesionClick = {
                        authViewModel.cerrarSesion()
                        backStack.clear()
                        backStack.add(Keys.Login)
                    }
                )
            }

            // 3. PANTALLA DE CREACIÓN Y EDICIÓN COMPARTIDA
            entry<Keys.Crear> {
                CrearPokemonScreen(
                    pokemonViewModel = pokemonViewModel,
                    onPokemonCreated = { pokemonResultante ->

                        if (pokemonViewModel.pokemonAEditar != null) {
                            pokemonViewModel.modificarPokemon(
                                pokemonModificado = pokemonResultante.copy(creadoPor = pokemonViewModel.pokemonAEditar?.creadoPor ?: ""),
                                emailUsuarioActual = emailUsuarioLogueado,
                                onError = { error ->
                                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                },
                                onSuccess = {
                                    Toast.makeText(context, "¡Pokémon modificado con éxito!", Toast.LENGTH_SHORT).show()
                                    pokemonViewModel.limpiarEdicion()
                                    backStack.clear()
                                    backStack.add(Keys.Lista)
                                }
                            )
                        } else {
                            pokemonResultante.creadoPor = emailUsuarioLogueado
                            pokemonViewModel.addPokemon(pokemonResultante)
                            backStack.removeLastOrNull()
                        }
                    },
                    onBack = {
                        pokemonViewModel.limpiarEdicion()
                        backStack.removeLastOrNull()
                    }
                )
            }

            // 4. PANTALLA DE DETALLES CON ID EN LA RUTA
            entry<Keys.Detalle> { entryItem ->
                val pokemonId = entryItem.pokemonId
                val pokemonSeleccionado = estadoPokemon.listaPokemons.find { it.id == pokemonId }
                if (pokemonSeleccionado != null) {
                    DetallePokemonScreen(
                        pokemon = pokemonSeleccionado,
                        listaPokemons = estadoPokemon.listaPokemons,
                        onBack = { backStack.removeLastOrNull() },
                        onModificarClick = {
                            // ELEVACIÓN
                            pokemonViewModel.prepararEdicion(pokemonSeleccionado)
                            backStack.add(Keys.Crear)
                        }
                    )
                }
            }
        }
    )
}
