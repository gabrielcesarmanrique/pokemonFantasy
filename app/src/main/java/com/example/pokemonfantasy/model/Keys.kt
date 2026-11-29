package com.example.pokemonfantasy.model

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Keys : NavKey {
    @Serializable
    object Login : Keys()
    @Serializable
    object Lista : Keys()
    @Serializable
    object Crear : Keys()
    @Serializable
    data class Detalle(val pokemonId: Int) : Keys()
}