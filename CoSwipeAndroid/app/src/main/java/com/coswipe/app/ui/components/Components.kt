package com.coswipe.app.ui.components

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.coswipe.app.R
import com.coswipe.app.domain.Content
import com.coswipe.app.domain.Language
import com.coswipe.app.domain.Room
import com.coswipe.app.ui.LocalLanguage
import com.coswipe.app.ui.LocalSetLanguage
import com.coswipe.app.ui.optionLabel
import com.coswipe.app.ui.tr
import java.util.Locale
import kotlin.text.get

/** Menú desplegable de la barra superior para cambiar entre español e inglés. */
@Composable private fun LanguageMenu() {
    var expanded by remember { mutableStateOf(false) }
    val language = LocalLanguage.current
    val setLanguage = LocalSetLanguage.current
    Box {
        TextButton(onClick = { expanded = true }) { Text("${language.name} ▾") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("ES · Español") }, onClick = { expanded = false; setLanguage(Language.ES) })
            DropdownMenuItem(text = { Text("EN · English") }, onClick = { expanded = false; setLanguage(Language.EN) })
        }
    }
}

/**
 * Estructura común de todas las pantallas: barra superior con el logo de CoSwipe,
 * el botón "Salir" (opcional) y el selector de idioma.
 *
 * @param title Título de la pantalla. Se usa en la descripción de accesibilidad del logo.
 * @param onExit Acción del botón "Salir", o `null` para no mostrarlo.
 * @param content Contenido de la pantalla. Recibe el margen que deja la barra superior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun Page(title: String, onExit: (() -> Unit)? = null, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = {
        TopAppBar(title = { Image(painterResource(R.drawable.coswipe_logo), contentDescription = "CoSwipe · $title", modifier = Modifier.width(151.dp).height(43.dp), contentScale = ContentScale.Fit) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = {
                if (onExit != null) TextButton(onClick = onExit) { Text(tr("Salir", "Exit")) }
                LanguageMenu()
            })
    }, content = content)
}

/**
 * Cuerpo de pantalla con scroll vertical, centrado y con un ancho máximo de 600 dp
 * para que se vea bien en tablets.
 *
 * @param padding Margen recibido de [Page].
 * @param content Elementos de la pantalla, colocados en columna con separación de 16 dp.
 */
@Composable fun ScrollBody(padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
    }
}

/**
 * Etiqueta destacada con fondo redondeado, por ejemplo "SALA ABIERTA".
 *
 * @param text Texto de la etiqueta.
 */
@Composable fun Badge(text: String) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(20.dp)) {
        Text(text, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

/**
 * Tarjeta con el código de la sala para invitar a otros participantes.
 *
 * Muestra el código en dos grupos de 3 caracteres (por ejemplo, "AB2 3CD") y el número
 * de participantes. Permite copiar el código y, en salas online, compartir una invitación
 * con otras apps (WhatsApp, correo…).
 *
 * @param code Código PIN de la sala.
 * @param online `true` si la sala es online; solo entonces se muestra "Compartir".
 * @param members Número de participantes.
 */
@Composable fun RoomCode(code: String, online: Boolean, members: Int) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val invite =
        tr("Únete a mi sala CoSwipe con el PIN $code", "Join my CoSwipe room with PIN $code")
    val chooser = tr("Invitar al grupo", "Invite your group")
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("CÓDIGO DE SALA", "ROOM CODE"), style = MaterialTheme.typography.labelMedium)
            Text(code.chunked(3).joinToString(" "), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(tr("$members participante(s)", "$members participant(s)"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(code)) }) { Text(
                    tr(
                        "Copiar código",
                        "Copy code"
                    )
                ) }
                if (online) OutlinedButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, invite) }
                    context.startActivity(Intent.createChooser(send, chooser))
                }) { Text(tr("Compartir", "Share")) }
            }
        }
    }
}

/**
 * Tarjeta de una película, serie o videojuego obtenida de TMDB o IGDB.
 *
 * Muestra la portada (o un degradado con el título si no hay imagen), el título,
 * la valoración sobre 10, la sinopsis, los géneros y las plataformas.
 * En inglés usa el título y la sinopsis en inglés si están disponibles.
 *
 * @param item Contenido a mostrar.
 * @param modifier Modificador opcional; en la votación se usa para detectar el deslizamiento.
 */
@Composable fun ContentCard(item: Content, modifier: Modifier = Modifier) {
    val english = LocalLanguage.current == Language.EN
    val title = if (english) item.englishTitle.ifBlank { item.title } else item.title
    val description = if (english) item.englishDescription.ifBlank { item.description } else item.description
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        if (item.imageUrl.isNotBlank()) {
            AsyncImage(model = item.imageUrl, contentDescription = tr(
                "Portada de $title",
                "Cover of $title"
            ), contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(260.dp).background(MaterialTheme.colorScheme.surfaceVariant))
        } else {
            Box(Modifier.fillMaxWidth().height(160.dp).background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.primaryContainer))), contentAlignment = Alignment.Center) {
                Text(title, Modifier.padding(20.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            item.rating?.let { Text("★ %.1f / 10".format(if (english) Locale.US else Locale("es", "ES"), it), color = MaterialTheme.colorScheme.primary) }
            Text(if (description.isBlank()) tr(
                "Sin descripción disponible.",
                "No description available."
            ) else description)
            if (item.genres.isNotEmpty()) {
                val translated = mutableListOf<String>()
                for (genre in item.genres) translated.add(optionLabel(genre))
                Text(translated.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            }
            Text(if (item.platforms.isEmpty()) tr(
                "Plataformas no verificadas",
                "Platforms not verified"
            ) else item.platforms.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * Grupo de chips seleccionables que pasan a la línea siguiente si no caben.
 * Se usa para elegir plataformas y géneros.
 *
 * @param values Opciones disponibles.
 * @param selected Opciones marcadas.
 * @param onToggle Se llama al pulsar un chip, con su valor.
 * @param enabled `false` para desactivar los chips mientras hay una operación en curso.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable fun FilterChips(values: List<String>, selected: Set<String>, onToggle: (String) -> Unit, enabled: Boolean) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.forEach { value -> FilterChip(selected = value in selected, onClick = { onToggle(value) }, label = { Text(
            optionLabel(value)
        ) }, enabled = enabled) }
    }
}

/**
 * Lista de participantes de la sala con su alias, marcando quién es el anfitrión.
 *
 * @param room Sala cuyos participantes se muestran.
 */
@Composable fun Participants(room: Room) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("Participantes", "Participants"), style = MaterialTheme.typography.titleMedium)
            room.members.forEach { uid ->
                val alias = room.aliases[uid]
                Text((if (alias == null || alias == "Invitado") tr(
                    "Invitado",
                    "Guest"
                ) else alias) + if (uid == room.hostId) tr(" · Anfitrión", " · Host") else "")
            }
        }
    }
}

/**
 * Texto de créditos de las fuentes de datos (TMDB, JustWatch e IGDB),
 * que exigen las condiciones de uso de la API de TMDB.
 */
@Composable fun CatalogCredits() {
    Text(
        tr(
            "Películas y series: TMDB. Disponibilidad: JustWatch a través de TMDB. Videojuegos: IGDB. CoSwipe no está avalada por TMDB.",
            "Movies and TV: TMDB. Availability: JustWatch via TMDB. Games: IGDB. CoSwipe is not endorsed by TMDB."
        ), style = MaterialTheme.typography.bodySmall)
}