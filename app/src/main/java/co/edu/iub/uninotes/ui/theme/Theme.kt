package co.edu.iub.uninotes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = AzulIub,
    onPrimary = Color.White,
    primaryContainer = AzulSuave,
    onPrimaryContainer = AzulIub,
    secondary = AmarilloIub,
    onSecondary = AzulIub,
    secondaryContainer = AmarilloSuave,
    onSecondaryContainer = AzulIub,
    tertiary = AzulIubClaro,
    background = Fondo,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Superficie,
    surfaceContainerLow = Superficie,
    surfaceContainer = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = SuperficieVariante,
    outline = Borde,
    outlineVariant = Borde,
    error = Peligro,
    errorContainer = PeligroSuave,
)

private val DarkColorScheme = darkColorScheme(
    primary = AzulClaroPrimario,
    onPrimary = AzulIub,
    primaryContainer = AzulIubClaro,
    onPrimaryContainer = Color.White,
    secondary = AmarilloIub,
    onSecondary = AzulIub,
    background = AzulOscuroFondo,
    surface = AzulOscuroSuperficie,
    surfaceContainer = AzulOscuroSuperficie,
    surfaceContainerHigh = AzulOscuroSuperficie,
)

private val UniShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun UniNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = UniShapes,
        content = content
    )
}
