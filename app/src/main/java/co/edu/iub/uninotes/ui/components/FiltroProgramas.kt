package co.edu.iub.uninotes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FiltroProgramas(
    programas: List<String>,
    seleccion: String?,
    onSeleccion: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(selected = seleccion == null, onClick = { onSeleccion(null) }, label = { Text("Todas") })
        }
        items(programas) { programa ->
            FilterChip(
                selected = seleccion == programa,
                onClick = { onSeleccion(programa) },
                label = { Text(programa) }
            )
        }
    }
}
