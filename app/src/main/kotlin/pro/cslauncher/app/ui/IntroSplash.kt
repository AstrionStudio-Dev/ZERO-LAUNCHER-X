package pro.cslauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pro.cslauncher.app.ui.theme.pressable
import com.zerolauncher.x.R

/** User-supplied opening film, replacing the old rings/chime loading animation. */
@Composable
fun IntroSplash(reduceMotion: Boolean, onReveal: (Float) -> Unit, onFinished: () -> Unit) {
    var ended by remember { mutableStateOf(false) }
    val reveal by rememberUpdatedState(onReveal)
    val finish by rememberUpdatedState(onFinished)
    fun complete() { ended = true }
    LaunchedEffect(ended) { if (ended) { reveal(1f); finish() } }
    LaunchedEffect(Unit) { delay(if (reduceMotion) 150L else 3000L); complete() }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(androidx.compose.ui.res.painterResource(R.drawable.zero_splash), "ZERO Launcher X",
            Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.12f)))
        Text("Skip intro", color = Color.White, modifier = Modifier.align(Alignment.BottomEnd)
            .padding(20.dp).pressable { complete() }.padding(12.dp))
    }
}
