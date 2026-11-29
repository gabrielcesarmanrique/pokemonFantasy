package com.example.pokemonfantasy.data
import com.example.pokemonfantasy.R
data class Pokemon(
    var id: Int = 0,
    var nombre: String = "",
    var tipo: String = "",
    var ps: Int = 0,
    var ataque: Int = 0,
    var defensa: Int = 0,
    var atEsp: Int = 0,
    var defEsp: Int = 0,
    var velocidad: Int = 0,
    var posicion: String = "",
    var rival: String = "",
    var fecha: String = "",
    var urlImagen: String = "",
    var creadoPor: String = ""
)


