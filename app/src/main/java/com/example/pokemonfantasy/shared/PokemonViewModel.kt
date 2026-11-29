package com.example.pokemonfantasy.shared

import android.content.Context
import android.telephony.SmsManager
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pokemonfantasy.data.Pokemon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PokemonViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private val _estadoUI = MutableStateFlow(PokemonUiState())
    val estadoUI = _estadoUI.asStateFlow()

    var pokemonAEditar by mutableStateOf<Pokemon?>(null)
        private set

    init {
        repository.escucharDatos { nuevaLista ->
            _estadoUI.value = PokemonUiState(listaPokemons = nuevaLista)
        }
    }

    fun prepararEdicion(pokemon: Pokemon) {
        pokemonAEditar = pokemon
    }

    fun limpiarEdicion() {
        pokemonAEditar = null
    }

    fun addPokemon(pokemon: Pokemon) {
        repository.anadirPokemon(pokemon)
    }

    fun borrarPokemon(id: String) {
        repository.borrarPokemon(id)
    }

    fun modificarPokemon(pokemonModificado: Pokemon, emailUsuarioActual: String, onError: (String) -> Unit, onSuccess: () -> Unit) {
        if (pokemonModificado.creadoPor == emailUsuarioActual) {
            repository.modificarPokemon(pokemonModificado)
            onSuccess()
        } else {
            onError("¡No tienes permisos! Este Pokémon pertenece a otro entrenador.")
        }
    }

    fun enviarSmsMejorJugador(context: Context, numeroTelefono: String) {
        val mejorPokemon = _estadoUI.value.listaPokemons.maxByOrNull {
            it.ps + it.ataque + it.defensa + it.atEsp + it.defEsp + it.velocidad
        }

        if (mejorPokemon != null) {
            try {
                val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
                val mensaje = "Pokemon Fantasy: ¡El mejor de la liga es ${mejorPokemon.nombre} del tipo ${mejorPokemon.tipo}!"

                smsManager.sendTextMessage(numeroTelefono, null, mensaje, null, null)
                Toast.makeText(context, "SMS enviado a $numeroTelefono", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Error al enviar SMS: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(context, "No hay Pokémon en la lista para evaluar", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.detenerEscucha()
    }
}
