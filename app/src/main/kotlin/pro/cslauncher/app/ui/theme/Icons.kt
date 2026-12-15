package pro.cslauncher.app.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zerolauncher.x.R

private val vectorCache = HashMap<String, ImageVector>()

/** Transparent glyphs extracted from the supplied ZERO icon sheet. */
private val referenceIconResources = mapOf(
    "home" to R.drawable.zero_icon_home, "grass" to R.drawable.zero_icon_grass,
    "search" to R.drawable.zero_icon_search, "download" to R.drawable.zero_icon_download,
    "settings" to R.drawable.zero_icon_settings, "play" to R.drawable.zero_icon_play,
    "pickaxe" to R.drawable.zero_icon_pickaxe, "painting" to R.drawable.zero_icon_painting,
    "chest" to R.drawable.zero_icon_chest, "world" to R.drawable.zero_icon_world,
    "book" to R.drawable.zero_icon_book, "gamepad" to R.drawable.zero_icon_gamepad,
    "shield" to R.drawable.zero_icon_shield, "record" to R.drawable.zero_icon_record,
    "image" to R.drawable.zero_icon_image, "head" to R.drawable.zero_icon_head,
    "back" to R.drawable.zero_icon_back, "plus" to R.drawable.zero_icon_plus,
    "more" to R.drawable.zero_icon_more, "trash" to R.drawable.zero_icon_trash,
    "edit" to R.drawable.zero_icon_edit, "check" to R.drawable.zero_icon_check,
    "close" to R.drawable.zero_icon_close, "refresh" to R.drawable.zero_icon_refresh,
    "folder" to R.drawable.zero_icon_folder, "info" to R.drawable.zero_icon_info,
    "warning" to R.drawable.zero_icon_warning, "sun" to R.drawable.zero_icon_sun,
    "bolt" to R.drawable.zero_icon_bolt, "star" to R.drawable.zero_icon_star,
    "user_add" to R.drawable.zero_icon_user_add, "list" to R.drawable.zero_icon_list,
    "group" to R.drawable.zero_icon_user_add, "arrow_right" to R.drawable.zero_icon_back,
    "upload" to R.drawable.zero_icon_upload, "stop" to R.drawable.zero_icon_stop,
    "mouse" to R.drawable.zero_icon_mouse, "keyboard" to R.drawable.zero_icon_keyboard,
    "eye" to R.drawable.zero_icon_eye, "eye_off" to R.drawable.zero_icon_eye_off,
    "camera" to R.drawable.zero_icon_camera, "terminal" to R.drawable.zero_icon_terminal,
    "door" to R.drawable.zero_icon_door, "chat" to R.drawable.zero_icon_chat,
    "hand" to R.drawable.zero_icon_hand, "chart" to R.drawable.zero_icon_chart,
    "grid" to R.drawable.zero_icon_grid, "cloud" to R.drawable.zero_icon_cloud,
    "offline" to R.drawable.zero_icon_offline, "key" to R.drawable.zero_icon_key,
    "link" to R.drawable.zero_icon_link, "copy" to R.drawable.zero_icon_copy,
    "login" to R.drawable.zero_icon_login, "memory" to R.drawable.zero_icon_memory,
    "speed" to R.drawable.zero_icon_speed, "tune" to R.drawable.zero_icon_tune,
    "layers" to R.drawable.zero_icon_layers, "cube" to R.drawable.zero_icon_cube,
)

/** Names of every icon the UI can draw. Unknown names fall back to "info". */
val iconNames: Set<String> get() = SimpleIconData.paths.keys

/** Builds (once) the vector for an icon name; the 960-unit Material Symbols viewport is shifted so y runs 0..960. */
fun iconVector(name: String): ImageVector = synchronized(vectorCache) {
    vectorCache.getOrPut(name) {
        val d = SimpleIconData.paths[name] ?: SimpleIconData.paths.getValue("info")
        ImageVector.Builder(name, 24.dp, 24.dp, 960f, 960f)
            .addGroup(translationY = 960f)
            .addPath(addPathNodes(d), fill = SolidColor(Color.White))
            .clearGroup()
            .build()
    }
}

/** Simple single-colour line icon, used on buttons, chips, tiles, the dock and lists. */
@Composable
fun AppIcon(name: String, modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = Color.White, contentDescription: String? = null) =
    referenceIconResources[name]?.let { resource ->
        Image(painterResource(resource), contentDescription,
            (if (name == "arrow_right") modifier.graphicsLayer { rotationZ = 180f } else modifier).size(size),
            colorFilter = ColorFilter.tint(tint))
    } ?: Image(rememberVectorPainter(iconVector(name)), contentDescription, modifier.size(size), colorFilter = ColorFilter.tint(tint))

/**
 * Larger icon for instance, content and empty-state slots (formerly colour pixel art). Same simple icon set, drawn
 * in the primary text colour so it reads as a clean symbol on its glass tile.
 */
@Composable
fun ArtIcon(name: String, modifier: Modifier = Modifier, size: Dp = 24.dp, contentDescription: String? = null) =
    AppIcon(name, modifier, size, LocalPalette.current.text, contentDescription)

/** Consistent chip colour per icon, so the same action always has the same colour everywhere. */
fun tintFor(icon: String): Tint = when (icon) {
    "play", "grass", "check", "shield" -> Tint.GRASS
    "pickaxe", "download", "refresh", "chat", "info" -> Tint.SKY
    "painting", "hand" -> Tint.PINK
    "world", "chart", "eye", "upload" -> Tint.TEAL
    "chest", "bolt", "folder", "sun", "star", "warning" -> Tint.AMBER
    "gamepad", "mouse", "music" -> Tint.VIOLET
    "record", "trash", "stop" -> Tint.RED
    "image", "camera", "door" -> Tint.PEACH
    "settings", "terminal", "keyboard", "more" -> Tint.SLATE
    else -> Tint.INDIGO
}
