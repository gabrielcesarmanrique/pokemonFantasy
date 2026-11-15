package com.example.pokemonfantasy.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon

@Composable
fun DetallePokemonScreen(
    pokemon: Pokemon,
    listaPokemons: List<Pokemon>,
    onBack: () -> Unit
) {
    val totalCombates = listaPokemons.count { it.nombre == pokemon.nombre }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "${pokemon.nombre} que juega en tipo ${pokemon.tipo}")

        Image(
            painter = painterResource(id = pokemon.imagenTipoRes),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(250.dp).padding(vertical = 8.dp)
        )

        Text(text = "Estadísticas ($totalCombates partido(s) jugados):")
        Text(text = "PS: ${pokemon.ps}")
        Text(text = "Ataque: ${pokemon.ataque}")
        Text(text = "Defensa: ${pokemon.defensa}")
        Text(text = "Ataq. Esp: ${pokemon.atEsp}")
        Text(text = "Def. Esp: ${pokemon.defEsp}")
        Text(text = "Velocidad: ${pokemon.velocidad}")

        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "${pokemon.nombre} es un Pokémon de categoría ${pokemon.posicion} ")
        Text(text = "${pokemon.nombre} pertenece al tipo ${pokemon.tipo}")

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onBack() }) {
            Text("Volver")
        }
    }
}
