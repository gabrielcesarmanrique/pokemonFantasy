package com.example.pokemonfantasy.shared

import com.example.pokemonfantasy.data.Pokemon
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val RUTA_COLECCION = "pokemons"
    private var listenerRegistration: ListenerRegistration? = null

    fun escucharDatos(onRecibir: (List<Pokemon>) -> Unit) {
        listenerRegistration = db.collection(RUTA_COLECCION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    onRecibir(snapshot.toObjects(Pokemon::class.java))
                }
            }
    }

    fun detenerEscucha() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    // Escritura
    fun anadirPokemon(pokemon: Pokemon) {
        db.collection(RUTA_COLECCION).document(pokemon.id.toString()).set(pokemon)
    }

    // Borrado
    fun borrarPokemon(id: String) {
        db.collection(RUTA_COLECCION).document(id).delete()
    }

    fun modificarPokemon(pokemon: Pokemon) {
        db.collection(RUTA_COLECCION).document(pokemon.id.toString()).set(pokemon)
    }
}
