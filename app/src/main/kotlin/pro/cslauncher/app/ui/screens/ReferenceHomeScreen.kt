package pro.cslauncher.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.zerolauncher.x.R
import pro.cslauncher.app.ui.*
import pro.cslauncher.app.ui.theme.*
import pro.cslauncher.core.account.AccountType

private val ZeroInk = Color(0xFFF6F1FA)
private val ZeroBlue = Color(0xFFB777FF)
private val ZeroSoft = Color(0xFF211C2D)
private val ZeroLine = Color(0x70FFFFFF)

private data class HomeLayoutSpec(
    val width: Dp,
    val height: Dp,
    val compact: Boolean,
    val stacked: Boolean,
    val shortLandscape: Boolean,
    val sidePadding: Dp,
    val gap: Dp,
    val dockClearance: Dp,
    val centerHeight: Dp,
    val cardHeight: Dp,
)

private fun homeLayoutSpec(width: Dp, height: Dp, density: Float, orientation: Int): HomeLayoutSpec {
    // BoxWithConstraints already represents the post-inset content area. Keep the density in the
    // calculation so changes to display scaling re-evaluate the same physical window correctly.
    val widthPx = width.value * density
    val heightPx = height.value * density
    val compact = width < 480.dp
    val shortLandscape = orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE && height < 520.dp
    val stacked = width < 720.dp || shortLandscape
    val side = (width * 0.022f).coerceIn(12.dp, 28.dp)
    val gap = (width * 0.014f).coerceIn(8.dp, 20.dp)
    val dock = if (stacked) 92.dp else (height * 0.105f).coerceIn(82.dp, 108.dp)
    val center = (height * if (compact) 0.42f else 0.52f).coerceIn(220.dp, 430.dp)
    val cards = (width * if (compact) 0.18f else 0.062f).coerceIn(60.dp, 74.dp)
    // Referencing both pixel dimensions prevents a configuration change that only updates the
    // physical display size from being treated as the same layout by Compose.
    if (widthPx < 0f || heightPx < 0f) return HomeLayoutSpec(width, height, compact, stacked, shortLandscape, side, gap, dock, center, cards)
    return HomeLayoutSpec(width, height, compact, stacked, shortLandscape, side, gap, dock, center, cards)
}

/** Functional recreation of the supplied Flex-style reference dashboard for ZERO Launcher X. */
@Composable
fun LegacyReferenceHomeScreen(vm: LauncherViewModel, onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val profile = ui.selected
    val state = vm.playState(ui, vm.jobs.collectAsStateWithLifecycle().value)
    val account = ui.activeAccount
    val skin = rememberAccountSkin(vm, account)
    val skinVersion by vm.skinVersion.collectAsStateWithLifecycle()
    val slim = androidx.compose.runtime.remember(account?.id, skinVersion) {
        if (account?.type == AccountType.OFFLINE) vm.skins.effectiveSlim(account.id) else false
    }
    val cape = if (account?.type == AccountType.OFFLINE) rememberOfflineCape(vm, account.id) else null
    val mediaScope = rememberCoroutineScope()
    val pickBackground = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && profile != null) mediaScope.launch {
            vm.importProfileImage(profile.id, pro.cslauncher.app.ui.media.ProfileMedia.Kind.BACKGROUND, uri)
                .onSuccess { path -> vm.saveProfileLook(profile.id, profile.iconKey, profile.iconImage, path); vm.toast("Custom background applied") }
                .onFailure { vm.toast(it.message ?: "Could not apply background") }
        }
    }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF08070D), Color(0xFF241633), Color(0xFF0C1018))))) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0x554E2A73), Color.Transparent), radius = 1100f)))
        BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 760.dp
        Column(Modifier.fillMaxSize().verticalScroll(if (compact) androidx.compose.foundation.rememberScrollState() else androidx.compose.foundation.ScrollState(0))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.zero_logo), "ZERO Launcher X", Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(10.dp)); Column { Text("ZERO LAUNCHER X", color = ZeroInk, fontSize = 18.sp, fontWeight = FontWeight.Black); Text("V5 · Java Edition · Premium", color = ZeroInk.copy(.68f), fontSize = 10.sp) }
            Spacer(Modifier.width(18.dp)); Row(Modifier.weight(1f).height(44.dp).zeroSurface(), verticalAlignment = Alignment.CenterVertically) { AppIcon("search", size = 18.dp, tint = ZeroInk.copy(.75f)); Spacer(Modifier.width(8.dp)); Text("Search mods, packs, servers...", color = ZeroInk.copy(.68f), fontSize = 12.sp, maxLines = 1); Spacer(Modifier.weight(1f)); Text("RAM: launcher", color = ZeroInk.copy(.78f), fontSize = 10.sp, modifier = Modifier.padding(end = 12.dp)) }
            Spacer(Modifier.width(8.dp)); ZeroCircle("plus") { onTab(Tab.PROFILES) }; Spacer(Modifier.width(8.dp)); ZeroCircle("download") { pickBackground.launch(arrayOf("image/*", "video/mp4")) }; Spacer(Modifier.width(8.dp)); Row(Modifier.zeroSurface().clickable { onOpen(Overlay.Accounts) }.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) { AppIcon("user", size = 20.dp, tint = ZeroInk); Spacer(Modifier.width(6.dp)); Text(ui.activeAccount?.username ?: "Add account", color = ZeroInk, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1.45f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassHeading("PRIMARY INSTANCE", "edit") { profile?.let { onOpen(Overlay.EditProfile(it.id)) } ?: onTab(Tab.PROFILES) }
                Column(Modifier.padding(start = 8.dp, top = 15.dp)) {
                    Text("Welcome to", color = ZeroInk.copy(.82f), fontSize = 21.sp)
                    Text("ZERO Launcher X", color = ZeroInk, fontSize = 35.sp, fontWeight = FontWeight.Black)
                    Text("A modern and powerful Minecraft launcher\nfor Android.", color = ZeroInk.copy(.78f), fontSize = 15.sp, lineHeight = 20.sp)
                }
                ZeroAction("folder", "Manager", "Mods, Packs & Shaders") { onTab(Tab.MANAGER) }
                ZeroAction("user_add", "Accounts", "Manage Logins") { onOpen(Overlay.Accounts) }
                ZeroAction("world", "Worlds", "Game Saves") { onOpen(Overlay.Worlds) }
                ZeroAction("head", "Wardrobe", "Skins & Capes") { ui.activeAccount?.let { onOpen(Overlay.Skin(it.id)) } ?: onOpen(Overlay.Accounts) }
                ZeroAction("pickaxe", "Discover", "Mods & Addons") { onTab(Tab.BROWSE) }
                Spacer(Modifier.weight(1f))
            }
            Column(Modifier.weight(1.05f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(220.dp).clip(RoundedCornerShape(30.dp)).background(Color.White.copy(.08f)).border(1.dp, ZeroLine, RoundedCornerShape(30.dp)), contentAlignment = Alignment.Center) {
                        SkinModel3D(skin, slim, Modifier.fillMaxSize().padding(14.dp), emote = PlayerEmote.IDLE, cape = cape, pitch = 0.18f)
                    }
                }
                Row(Modifier.fillMaxWidth().zeroSurface().clickable { onTab(Tab.PROFILES) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.zero_logo), null, Modifier.size(34.dp).clip(CircleShape))
                    Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(profile?.name ?: "ZERO Launcher X", color = ZeroInk, fontWeight = FontWeight.Bold, fontSize = 15.sp); Text(profile?.effectiveVersionId ?: "Select an instance", color = ZeroInk.copy(.7f), fontSize = 11.sp) }
                    AppIcon("chevron_down", size = 18.dp, tint = ZeroInk)
                }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(30.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF56C8FF), ZeroBlue))).clickable { if (profile == null) onTab(Tab.PROFILES) else vm.primaryAction() }, contentAlignment = Alignment.Center) {
                    AppIcon(if (state == PlayState.INSTALL) "download" else "play", size = 25.dp, tint = Color.White); Spacer(Modifier.width(12.dp)); Text(if (profile == null) "Select Instance" else state.label, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(10.dp)); Row(Modifier.fillMaxWidth().zeroSurface().padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly) { ZeroMini("cube", "Instances") { onTab(Tab.PROFILES) }; ZeroMini("image", "Wallpaper") { onTab(Tab.SETTINGS) }; ZeroMini("star", "Emotes") { onOpen(Overlay.About) } }
            }
            Column(Modifier.weight(1.15f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) { Spacer(Modifier.weight(1f)); Row(Modifier.zeroSurface().padding(horizontal = 14.dp, vertical = 9.dp).clickable { onOpen(Overlay.Accounts) }, verticalAlignment = Alignment.CenterVertically) { AppIcon("user_add", size = 25.dp, tint = ZeroInk); Spacer(Modifier.width(10.dp)); Column { Text(ui.activeAccount?.username ?: "Add account", color = ZeroInk, fontWeight = FontWeight.Bold, fontSize = 14.sp); Text("Sign in to play", color = ZeroInk.copy(.75f), fontSize = 11.sp) } } }
                Text("Featured Servers", color = ZeroInk, fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 22.dp, start = 8.dp))
                featuredServers.take(3).forEach { server ->
                    ServerCard(server.name, server.address, server.icon, server.category) { vm.playServer(server.address) }
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth().height(105.dp).zeroSurface().background(Brush.horizontalGradient(listOf(Color(0xFF2B78C8), Color(0xFF67C8FF))), RoundedCornerShape(24.dp)).clickable { onOpen(Overlay.About) }.padding(18.dp)) { Column { Text("Join the ZERO community", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black); Text("Get updates, support, and more!", color = Color.White.copy(.9f), fontSize = 12.sp) } }
            }
        }
        }
        if (!compact) Spacer(Modifier.height(72.dp))
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).zeroSurface().padding(horizontal = 8.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf(Tab.HOME, Tab.PROFILES, Tab.BROWSE, Tab.FRIENDS, Tab.SETTINGS).forEach { t -> Column(Modifier.width(66.dp).clip(RoundedCornerShape(20.dp)).background(if (t == Tab.HOME) ZeroBlue.copy(.42f) else Color.Transparent).clickable { onTab(t) }.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) { AppIcon(t.icon, size = 18.dp, tint = if (t == Tab.HOME) Color.White else ZeroInk.copy(.68f)); Text(if (t == Tab.PROFILES) "Instances" else t.label, color = ZeroInk, fontSize = 8.sp) } } }
    }
}

@Composable private fun ZeroRail(tab: Tab, onTab: (Tab) -> Unit, onOpen: (Overlay) -> Unit) { Column(Modifier.width(106.dp).fillMaxHeight().zeroSurface().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Image(painterResource(R.drawable.zero_logo), "ZERO Launcher X", Modifier.size(62.dp).clip(RoundedCornerShape(18.dp))); Spacer(Modifier.height(12.dp)); listOf(Tab.HOME to "Play", Tab.PROFILES to "Profiles", Tab.BROWSE to "Browse", Tab.SERVERS to "Servers", Tab.FRIENDS to "Friends", Tab.FRIENDS to "Community", Tab.SETTINGS to "Settings").forEachIndexed { i, entry -> val t = entry.first; Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (t == tab && (i != 5 || tab == Tab.FRIENDS)) Color(0xFF63B7FF).copy(.65f) else Color.Transparent).clickable { if (i == 5) onOpen(Overlay.About) else onTab(t) }.padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) { AppIcon(if (i == 5) "group" else t.icon, size = 22.dp, tint = ZeroInk); Text(entry.second, color = ZeroInk, fontSize = 10.sp) } } } }
@Composable private fun ZeroPill(text: String, color: Color) { Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.background(Color.White.copy(.4f), CircleShape).border(1.dp, ZeroLine, CircleShape).padding(horizontal = 15.dp, vertical = 8.dp)) }
@Composable private fun ZeroCircle(icon: String, click: () -> Unit) { Box(Modifier.size(52.dp).zeroSurface().clickable { click() }, contentAlignment = Alignment.Center) { AppIcon(icon, size = 25.dp, tint = ZeroInk) } }
@Composable private fun ZeroAction(icon: String, title: String, subtitle: String, click: () -> Unit) { Row(Modifier.fillMaxWidth().height(62.dp).zeroSurface().clickable { click() }.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(38.dp).background(Color.White.copy(.45f), CircleShape), contentAlignment = Alignment.Center) { AppIcon(icon, size = 22.dp, tint = ZeroBlue) }; Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) { Text(title, color = ZeroInk, fontSize = 15.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = ZeroInk.copy(.72f), fontSize = 11.sp) }; AppIcon("chevron_right", size = 18.dp, tint = ZeroInk) } }
@Composable private fun ZeroMini(icon: String, text: String, click: () -> Unit) { Row(Modifier.clickable { click() }, verticalAlignment = Alignment.CenterVertically) { AppIcon(icon, size = 19.dp, tint = ZeroInk); Spacer(Modifier.width(5.dp)); Text(text, color = ZeroInk, fontSize = 10.sp) } }
@Composable private fun ServerCard(name: String, address: String, icon: Int, tags: String, click: () -> Unit) { Row(Modifier.fillMaxWidth().zeroSurface().clickable { click() }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) { Image(painterResource(icon), null, Modifier.size(49.dp).clip(CircleShape), contentScale = ContentScale.Crop); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(name, color = ZeroInk, fontSize = 15.sp, fontWeight = FontWeight.Bold); Text(address, color = ZeroInk.copy(.72f), fontSize = 11.sp); Text(tags, color = ZeroInk.copy(.75f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }; Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(7.dp).background(Color(0xFF00A878), CircleShape)); Spacer(Modifier.width(4.dp)); Text("Tap to play", color = ZeroInk.copy(.78f), fontSize = 9.sp) } } }
private fun Modifier.zeroSurface() = clip(RoundedCornerShape(20.dp)).background(ZeroSoft.copy(.66f)).border(1.dp, ZeroLine, RoundedCornerShape(20.dp))

@Composable private fun GlassHeading(text: String, icon: String, click: () -> Unit) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(text, color = ZeroInk.copy(.72f), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp); Spacer(Modifier.weight(1f)); ZeroCircle(icon, click = click) } }

/** Reference-matched Home: primary instance, character/create card, and feature-card column. */
@Composable
fun ReferenceHomeScreen(vm: LauncherViewModel, onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit, onDownloads: () -> Unit = {}) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val jobs by vm.jobs.collectAsStateWithLifecycle()
    val profile = ui.selected
    val account = ui.activeAccount
    val state = vm.playState(ui, jobs)
    val skin = rememberAccountSkin(vm, account)
    val skinVersion by vm.skinVersion.collectAsStateWithLifecycle()
    val slim = remember(account?.id, skinVersion) { if (account?.type == AccountType.OFFLINE) vm.skins.effectiveSlim(account.id) else false }
    val cape = if (account?.type == AccountType.OFFLINE) rememberOfflineCape(vm, account.id) else null
    val scope = rememberCoroutineScope()
    var showEmotes by remember { mutableStateOf(false) }
    var showSetupPicker by remember { mutableStateOf(false) }
    var selectedEmote by remember { mutableStateOf(PlayerEmote.IDLE) }
    var repeatEmote by remember { mutableStateOf(false) }
    LaunchedEffect(selectedEmote, repeatEmote) {
        if (selectedEmote != PlayerEmote.IDLE && !repeatEmote) {
            delay(4_800)
            selectedEmote = PlayerEmote.IDLE
        }
    }
    val pickBackground = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && profile != null) scope.launch {
            vm.importProfileImage(profile.id, pro.cslauncher.app.ui.media.ProfileMedia.Kind.BACKGROUND, uri)
                .onSuccess { path -> vm.saveProfileLook(profile.id, profile.iconKey, profile.iconImage, path); vm.toast("Background applied") }
                .onFailure { vm.toast(it.message ?: "Could not apply background") }
        }
    }
    val selectSetup: () -> Unit = {
        if (ui.profiles.profiles.isEmpty()) onTab(Tab.PROFILES) else showSetupPicker = true
    }
    val selectWallpaper: () -> Unit = {
        if (profile == null) selectSetup() else pickBackground.launch(arrayOf("image/*", "video/mp4"))
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val configuration = LocalConfiguration.current
        val density = LocalDensity.current.density
        val layout = remember(maxWidth, maxHeight, density, configuration.orientation) {
            homeLayoutSpec(maxWidth, maxHeight, density, configuration.orientation)
        }
        val compact = layout.compact
        Column(Modifier.fillMaxSize().then(if (layout.stacked) Modifier.verticalScroll(rememberScrollState()) else Modifier)) {
            HomeV5Header(compact, onCreateProfile = { onOpen(Overlay.CreateProfile) }, onDownloads = onDownloads)
            if (layout.stacked) {
                Column(Modifier.padding(horizontal = layout.sidePadding, vertical = layout.gap).padding(bottom = layout.dockClearance), verticalArrangement = Arrangement.spacedBy(layout.gap)) {
                    HomeV5Primary(profile, state, layout, onEdit = { profile?.let { onOpen(Overlay.EditProfile(it.id)) } ?: onTab(Tab.PROFILES) }, onPlay = { if (profile == null) onOpen(Overlay.CreateProfile) else vm.primaryAction() })
                    HomeV5Center(skin, slim, cape, selectedEmote, layout, selectSetup, onOpen, compact = true, onCharacterClick = { showEmotes = true }, onEmotes = { showEmotes = true }, onWallpaper = selectWallpaper)
                    HomeV5Features(onOpen, onTab, layout)
                    HomeV5AccountCard(vm, account, onOpen, Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.weight(1f).fillMaxWidth().padding(start = layout.sidePadding, end = layout.sidePadding, top = layout.gap, bottom = layout.dockClearance), horizontalArrangement = Arrangement.spacedBy(layout.gap), verticalAlignment = Alignment.Top) {
                    HomeV5Primary(profile, state, layout, Modifier.weight(.9f), onEdit = { profile?.let { onOpen(Overlay.EditProfile(it.id)) } ?: onTab(Tab.PROFILES) }, onPlay = { if (profile == null) onOpen(Overlay.CreateProfile) else vm.primaryAction() })
                    HomeV5Center(skin, slim, cape, selectedEmote, layout, selectSetup, onOpen, Modifier.weight(1.15f), compact = false, onCharacterClick = { showEmotes = true }, onEmotes = { showEmotes = true }, onWallpaper = selectWallpaper)
                    HomeV5Features(onOpen, onTab, layout, Modifier.weight(1.05f))
                }
            }
        }
        if (!layout.stacked) HomeV5AccountCard(vm, account, onOpen, Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 12.dp))
        HomeV5Nav(onTab, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
        if (!layout.stacked) Canvas(Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 72.dp).size(20.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val sparkle = Path().apply {
                moveTo(cx, 0f); lineTo(cx + size.width * .18f, cy - size.height * .18f)
                lineTo(size.width, cy); lineTo(cx + size.width * .18f, cy + size.height * .18f)
                lineTo(cx, size.height); lineTo(cx - size.width * .18f, cy + size.height * .18f)
                lineTo(0f, cy); lineTo(cx - size.width * .18f, cy - size.height * .18f); close()
            }
            drawPath(sparkle, ZeroInk.copy(alpha = .42f))
        }
        if (showSetupPicker) ProfilePickerDialog(
            vm = vm,
            profiles = ui.profiles.profiles,
            selectedId = profile?.id,
            title = "Select Setup",
            onManage = { showSetupPicker = false; onTab(Tab.PROFILES) },
            onDismiss = { showSetupPicker = false }
        )
        if (showEmotes) EmoteWheel(
            repeat = repeatEmote,
            onRepeat = { repeatEmote = it },
            onAuto = { selectedEmote = PlayerEmote.IDLE; showEmotes = false },
            onEmote = { selectedEmote = it; showEmotes = false },
            onDismiss = { showEmotes = false },
            skin = skin,
            slim = slim,
            cape = cape,
            activeEmote = selectedEmote,
            isAuto = false
        )
    }
}

@Composable private fun HomeV5Header(compact: Boolean, onCreateProfile: () -> Unit, onDownloads: () -> Unit) {
    if (compact) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.zero_logo), "ZERO Launcher X", Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)))
            Spacer(Modifier.width(8.dp)); Column(Modifier.weight(1f)) { Text("ZERO LAUNCHER X", color = ZeroInk, fontSize = 15.sp, fontWeight = FontWeight.Black); Text("V5 · Java Edition · Premium", color = ZeroInk.copy(.66f), fontSize = 9.sp) }
            Row(verticalAlignment = Alignment.CenterVertically) { GlassIconButton("plus", "New instance", onCreateProfile, size = 40.dp); Spacer(Modifier.width(6.dp)); GlassIconButton("download", "Downloads", onDownloads, size = 40.dp) }
        }
        return
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.zero_logo), "ZERO Launcher X", Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)))
        Spacer(Modifier.width(9.dp)); Column { Text("ZERO LAUNCHER X", color = ZeroInk, fontSize = 18.sp, fontWeight = FontWeight.Black); Text("V5 · Java Edition · Premium", color = ZeroInk.copy(.66f), fontSize = 10.sp) }
        Spacer(Modifier.weight(1f)); Row(Modifier.height(44.dp).zeroSurface().clickable(onClick = onCreateProfile).padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically) { AppIcon("plus", size = 18.dp, tint = ZeroInk); Spacer(Modifier.width(7.dp)); Text("New", color = ZeroInk, fontWeight = FontWeight.Bold, fontSize = 12.sp) }; Spacer(Modifier.width(7.dp)); GlassIconButton("download", "Downloads", onDownloads, size = 44.dp)
    }
}

@Composable private fun HomeV5Primary(profile: pro.cslauncher.core.profile.Profile?, state: PlayState, layout: HomeLayoutSpec, modifier: Modifier = Modifier, onEdit: () -> Unit, onPlay: () -> Unit) {
    val heightModifier = if (layout.stacked) Modifier.heightIn(min = 340.dp, max = 560.dp) else Modifier.fillMaxHeight()
    GlassCard(modifier.then(heightModifier), strong = true, shape = RoundedCornerShape(24.dp), padding = 16.dp) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (profile == null) ArtSlot(70.dp) { ProfileGlyph("grass", 48.dp) } else ProfileArt(profile, 70.dp, 48.dp)
                Spacer(Modifier.weight(1f))
                GlassIconButton("edit", "Edit instance", onEdit, size = 40.dp)
            }
            Spacer(Modifier.height(14.dp)); Text(profile?.name ?: "No instance selected", color = ZeroInk, fontSize = 21.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(profile?.let(::profileSubtitle) ?: "Create an instance to play", color = ZeroInk.copy(.72f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(top = 15.dp)) {
                Badge(if (profile == null) "EMPTY" else if (state == PlayState.READY) "READY" else state.label.uppercase(), if (profile == null) ZeroInk.copy(.6f) else if (state == PlayState.READY) Color(0xFF63D6A5) else ZeroBlue)
                Badge(if (profile?.lastRun?.outcome == pro.cslauncher.core.profile.RunOutcome.CRASHED) "CRASHED" else "STABLE", if (profile?.lastRun?.outcome == pro.cslauncher.core.profile.RunOutcome.CRASHED) Color(0xFFFF7A7A) else Color(0xFF63D6A5))
            }
            Text(profile?.lastPlayedAtMs?.let { "Played ${relativeTime(it)}" } ?: "Never played", color = ZeroInk.copy(.68f), fontSize = 11.sp, modifier = Modifier.padding(top = 13.dp))
            Spacer(Modifier.weight(1f)); HomeV5PlayButton(if (profile == null) "CREATE INSTANCE" else "Play", onPlay, Modifier.fillMaxWidth(), icon = if (profile == null) "plus" else "play")
        }
    }
}

@Composable private fun HomeV5Center(skin: ImageBitmap?, slim: Boolean, cape: ImageBitmap?, emote: PlayerEmote, layout: HomeLayoutSpec, onSetup: () -> Unit, onOpen: (Overlay) -> Unit, modifier: Modifier = Modifier, compact: Boolean, onCharacterClick: () -> Unit, onEmotes: () -> Unit, onWallpaper: () -> Unit) {
    Column((if (compact) modifier.height(layout.centerHeight + 144.dp) else modifier.fillMaxHeight()), verticalArrangement = Arrangement.spacedBy(layout.gap), horizontalAlignment = Alignment.CenterHorizontally) {
        Box((if (compact) Modifier.height(layout.centerHeight) else Modifier.weight(1f)).fillMaxWidth().clip(RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            SkinModel3D(skin, slim, Modifier.fillMaxSize().padding(4.dp).clickable { onCharacterClick() }, emote = emote, cape = cape, pitch = .12f, interactive = !compact, animate = true)
        }
        GlassCard(Modifier.fillMaxWidth().height(72.dp).clickable { onOpen(Overlay.CreateProfile) }, strong = false, shape = RoundedCornerShape(18.dp), padding = 0.dp) {
            Row(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xD9F4F3FA), Color(0xB9D9DCEA)))), verticalAlignment = Alignment.CenterVertically) {
                Text("CREATE PROFILE", color = Color(0xFF211D35), fontSize = 17.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 18.dp).weight(1f))
                Box(Modifier.padding(end = 12.dp).size(42.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF28233D)), contentAlignment = Alignment.Center) { AppIcon("plus", size = 21.dp, tint = Color.White) }
            }
        }
        Row(Modifier.fillMaxWidth().height(52.dp).glass(RoundedCornerShape(18.dp), strong = true).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
            HomeV5Option("selected_dot", "Select Setup", onSetup)
            Box(Modifier.width(1.dp).height(22.dp).background(ZeroLine))
            HomeV5Option("image", "Wallpaper", onWallpaper)
            Box(Modifier.width(1.dp).height(22.dp).background(ZeroLine))
            HomeV5Option("star", "Emotes", onEmotes)
        }
    }
}

@Composable private fun HomeV5Features(onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit, layout: HomeLayoutSpec, modifier: Modifier = Modifier) {
    val features = listOf(
        Triple("pickaxe", "Mods", { onOpen(Overlay.Content(ContentSection.MODS)) }), Triple("painting", "Packs", { onOpen(Overlay.Content(ContentSection.RESOURCE_PACKS)) }),
        Triple("world", "Worlds", { onOpen(Overlay.Worlds) }), Triple("gamepad", "Controls", { onOpen(Overlay.Controls) }),
        Triple("download", "Control packs", { onOpen(Overlay.ControlsBrowser) }), Triple("bolt", "OptiFine", { onOpen(Overlay.OptiFine(null)) }),
        Triple("record", "Videos", { onOpen(Overlay.Content(ContentSection.RECORDINGS)) }), Triple("image", "Shots", { onOpen(Overlay.Content(ContentSection.SCREENSHOTS)) })
    )
    val scrollable = layout.height < 600.dp
    Column(modifier.then(if (scrollable && !layout.stacked) Modifier.verticalScroll(rememberScrollState()) else Modifier), verticalArrangement = Arrangement.spacedBy(layout.gap)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("FEATURE CARDS", color = ZeroInk.copy(.72f), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clickable { onTab(Tab.MANAGER) }, verticalAlignment = Alignment.CenterVertically) {
                Text("See all", color = ZeroBlue, fontSize = 11.sp)
                AppIcon("arrow_right", size = 15.dp, tint = ZeroBlue)
            }
        }
        features.chunked(2).forEach { pair -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(layout.gap)) { pair.forEach { (icon, label, action) -> HomeV5FeatureButton(icon, label, action, Modifier.weight(1f), layout.cardHeight) } } }
        HomeV5FeatureButton("book", "Logs", { onOpen(Overlay.Logs) }, Modifier.fillMaxWidth(), layout.cardHeight)
    }
}

@Composable private fun HomeV5FeatureButton(icon: String, label: String, click: () -> Unit, modifier: Modifier, height: Dp) {
    GlassCard(modifier.height(height).clickable { click() }, strong = true, shape = RoundedCornerShape(18.dp), padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) { AppIcon(icon, size = 25.dp, tint = ZeroInk); Spacer(Modifier.width(12.dp)); Text(label, color = ZeroInk, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
    }
}

@Composable private fun HomeV5Option(icon: String, label: String, click: () -> Unit) {
        Row(Modifier.clickable { click() }.padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon == "selected_dot") Box(Modifier.size(7.dp).background(Color(0xFFA9D2FF), CircleShape)) else AppIcon(icon, size = 15.dp, tint = ZeroInk.copy(.82f))
            Spacer(Modifier.width(5.dp)); Text(label, color = ZeroInk.copy(.88f), fontSize = 10.sp, maxLines = 1)
        }
}

@Composable private fun HomeV5PlayButton(text: String, click: () -> Unit, modifier: Modifier, icon: String) {
    Row(modifier.height(56.dp).clip(RoundedCornerShape(30.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF7135DC), Color(0xFFB36BFF)))).border(1.dp, Color(0xB8D7B2FF), RoundedCornerShape(30.dp)).clickable { click() }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        AppIcon(icon, size = 22.dp, tint = Color.White); Spacer(Modifier.width(10.dp)); Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}

@Composable private fun HomeV5AccountCard(vm: LauncherViewModel, account: pro.cslauncher.core.account.Account?, onOpen: (Overlay) -> Unit, modifier: Modifier) {
    Row(modifier.widthIn(min = 160.dp, max = 230.dp).zeroSurface().clickable { onOpen(Overlay.Accounts) }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(.12f)), contentAlignment = Alignment.Center) { AccountFace(vm, account, 30.dp) }; Spacer(Modifier.width(8.dp)); Column { Text(account?.username ?: "Login", color = ZeroInk, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(if (account == null) "Microsoft" else if (account.type == AccountType.OFFLINE) "Offline" else "Microsoft", color = ZeroInk.copy(.68f), fontSize = 9.sp) }
    }
}

@Composable private fun HomeV5Nav(onTab: (Tab) -> Unit, modifier: Modifier) {
    Row(modifier.fillMaxWidth(0.94f).widthIn(max = 560.dp).height(68.dp).glass(RoundedCornerShape(34.dp), strong = true, elevation = 10.dp).padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        listOf(Tab.HOME, Tab.PROFILES, Tab.BROWSE, Tab.FRIENDS, Tab.SETTINGS).forEach { t -> Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(26.dp)).background(if (t == Tab.HOME) ZeroBlue.copy(.32f) else Color.Transparent).clickable { onTab(t) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { AppIcon(t.icon, size = 20.dp, tint = if (t == Tab.HOME) ZeroBlue else ZeroInk.copy(.68f)); Text(if (t == Tab.PROFILES) "Instances" else t.label, color = if (t == Tab.HOME) ZeroInk else ZeroInk.copy(.68f), fontSize = 9.sp, fontWeight = if (t == Tab.HOME) FontWeight.Bold else FontWeight.Normal) } }
    }
}
