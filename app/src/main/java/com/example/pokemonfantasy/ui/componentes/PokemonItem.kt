package com.example.pokemonfantasy.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon

fun getColorType(tipo: String): Color {
    return when (tipo.lowercase()) {
        "fuego" -> Color(0xFFFFCDD2)
        "agua" -> Color(0xFFBBDEFB)
        "electrico" -> Color(0xFFFFF59D)
        "planta" -> Color(0xFFC8E6C9)
        "acero" -> Color(0xFFCFD8DC)
        "bicho" -> Color(0xFFDCEDC8)
        "dragon" -> Color(0xFFC5CAE9)
        "fantasma" -> Color(0xFFD1C4E9)
        "hada" -> Color(0xFFF8BBD0)
        "hielo" -> Color(0xFFB2EBF2)
        "lucha" -> Color(0xFFFFCCBC)
        "normal" -> Color(0xFFE0E0E0)
        "oscuro" -> Color(0xFFB0BEC5)
        "psiquico" -> Color(0xFFE1BEE7)
        "roca" -> Color(0xFFD7CCC8)
        "tierra" -> Color(0xFFF0F4C3)
        "veneno" -> Color(0xFFE1BEE7)
        "volador" -> Color(0xFFB3E5FC)
        else -> Color(0xFFEDE7F6)
    }
}

@Composable
fun PokemonItem(
    pokemon: Pokemon,
    isDeletionMode: Boolean,
    isSelected: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(getColorType(pokemon.tipo), shape = MaterialTheme.shapes.medium)
            .border(1.dp, Color.DarkGray.copy(alpha = 0.4f), shape = MaterialTheme.shapes.medium)
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = pokemon.imagenTipoRes),
            contentDescription = "Tipo ${pokemon.tipo}",
            modifier = Modifier.size(60.dp).padding(8.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp)
        ) {
            Text(text = "${pokemon.nombre} (${pokemon.posicion})")
            Text(text = "VS ${pokemon.rival}, ${pokemon.fecha}")
            Text(text = "PS:${pokemon.ps} | ATQ:${pokemon.ataque} | DEF:${pokemon.defensa}")
        }
        if (isDeletionMode) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onCheckedChange(it) }
            )
        }
    }
}
