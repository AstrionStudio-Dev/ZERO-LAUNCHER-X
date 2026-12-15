package pro.cslauncher.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pro.cslauncher.app.ui.*
import pro.cslauncher.app.ui.theme.*
import pro.cslauncher.core.account.Account
import pro.cslauncher.core.account.AccountType
import pro.cslauncher.core.profile.Profile

private val RefText = Color(0xFFF6F2FB)
private val RefMuted = Color(0xFFCAC5D2)
private val RefPurple = Color(0xFFB66CFF)
private val RefGlass = Color(0xA51A1722)
private val RefBorder = Color(0x55FFFFFF)

/** A clean reference-built dashboard. Landscape uses the screenshot's three anchored regions;
 * narrow or short windows flow into a scrollable phone layout without scaling the desktop canvas. */
@Composable
fun ReferenceHomeScreen(vm: LauncherViewModel, onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit, onDownloads: () -> Unit = {}) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val jobs by vm.jobs.collectAsStateWithLifecycle()
    val profile = ui.selected
    val account = ui.activeAccount
    val playState = vm.playState(ui, jobs)
    val skin = rememberAccountSkin(vm, account)
    val skinVersion by vm.skinVersion.collectAsStateWithLifecycle()
    val slim = remember(account?.id, skinVersion) { account?.type == AccountType.OFFLINE && vm.skins.effectiveSlim(account.id) }
    val cape = if (account?.type == AccountType.OFFLINE) rememberOfflineCape(vm, account.id) else null
    var emotesOpen by remember { mutableStateOf(false) }
    var setupOpen by remember { mutableStateOf(false) }
    var activeEmote by remember { mutableStateOf(PlayerEmote.IDLE) }
    var repeatEmote by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val p = profile
        if (uri != null && p != null) scope.launch {
            vm.importProfileImage(p.id, pro.cslauncher.app.ui.media.ProfileMedia.Kind.BACKGROUND, uri)
                .onSuccess { path -> vm.saveProfileLook(p.id, p.iconKey, p.iconImage, path); vm.toast("Background applied") }
                .onFailure { vm.toast(it.message ?: "Could not apply background") }
        }
    }
    LaunchedEffect(activeEmote, repeatEmote) {
        if (activeEmote != PlayerEmote.IDLE && !repeatEmote) {
            delay(4_800)
            activeEmote = PlayerEmote.IDLE
        }
    }
    val create = { onOpen(Overlay.CreateProfile) }
    val edit = { profile?.let { onOpen(Overlay.EditProfile(it.id)) } ?: onTab(Tab.PROFILES) }
    val launch = { if (profile == null) onTab(Tab.PROFILES) else vm.primaryAction() }
    val chooseSetup = { if (ui.profiles.profiles.isEmpty()) onTab(Tab.PROFILES) else setupOpen = true }
    val chooseWallpaper = { if (profile == null) chooseSetup() else picker.launch(arrayOf("image/*", "video/mp4")) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscapeCanvas = maxWidth >= 900.dp && maxHeight >= 390.dp && LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        if (landscapeCanvas) {
            ReferenceLandscape(
                vm = vm, width = maxWidth, height = maxHeight, profile = profile, state = playState,
                skin = skin, slim = slim, cape = cape, emote = activeEmote, account = account,
                onCreate = create, onDownload = onDownloads, onEdit = edit, onPlay = launch,
                onSetup = chooseSetup, onWallpaper = chooseWallpaper, onEmotes = { emotesOpen = true },
                onCharacter = { emotesOpen = true }, onOpen = onOpen, onTab = onTab,
            )
        } else {
            ReferenceCompact(
                vm = vm, profile = profile, state = playState, skin = skin, slim = slim, cape = cape,
                emote = activeEmote, account = account, onCreate = create, onDownload = onDownloads,
                onEdit = edit, onPlay = launch, onSetup = chooseSetup, onWallpaper = chooseWallpaper,
                onEmotes = { emotesOpen = true }, onCharacter = { emotesOpen = true }, onOpen = onOpen,
                onTab = onTab,
            )
        }
    }
    if (setupOpen) ProfilePickerDialog(
        vm = vm, profiles = ui.profiles.profiles, selectedId = profile?.id, title = "Select Setup",
        onManage = { setupOpen = false; onTab(Tab.PROFILES) }, onDismiss = { setupOpen = false },
    )
    if (emotesOpen) EmoteWheel(
        repeat = repeatEmote, onRepeat = { repeatEmote = it },
        onAuto = { activeEmote = PlayerEmote.IDLE; emotesOpen = false },
        onEmote = { activeEmote = it; emotesOpen = false }, onDismiss = { emotesOpen = false },
        skin = skin, slim = slim, cape = cape, activeEmote = activeEmote, isAuto = false,
    )
}

@Composable
private fun ReferenceLandscape(
    vm: LauncherViewModel, width: Dp, height: Dp, profile: Profile?, state: PlayState, skin: ImageBitmap?, slim: Boolean,
    cape: ImageBitmap?, emote: PlayerEmote, account: Account?, onCreate: () -> Unit,
    onDownload: () -> Unit, onEdit: () -> Unit, onPlay: () -> Unit, onSetup: () -> Unit,
    onWallpaper: () -> Unit, onEmotes: () -> Unit, onCharacter: () -> Unit,
    onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        HeaderBrand(Modifier.offset(x = width * .018f, y = height * .032f), compact = false)
        ActionButton("plus", "New", onCreate, Modifier.offset(x = width * .742f, y = height * .026f).width(width * .081f).height(height * .087f))
        CircleAction("download", "Downloads", onDownload, Modifier.offset(x = width * .946f, y = height * .026f).size(height * .086f))

        InstancePanel(profile, state, onEdit, onPlay, Modifier.offset(x = width * .014f, y = height * .134f).width(width * .242f).height(height * .68f))

        Box(Modifier.offset(x = width * .315f, y = height * .17f).width(width * .37f).height(height * .455f), contentAlignment = Alignment.Center) {
            SkinModel3D(skin, slim, Modifier.fillMaxSize().clickable(onClick = onCharacter), emote = emote, cape = cape, pitch = .12f, interactive = true, animate = true)
        }
        CreateProfileBar(onCreate, Modifier.offset(x = width * .315f, y = height * .62f).width(width * .37f).height(height * .116f))
        CharacterOptions(onSetup, onWallpaper, onEmotes, Modifier.offset(x = width * .315f, y = height * .745f).width(width * .37f).height(height * .068f))

        FeaturePanel(onOpen, onTab, Modifier.offset(x = width * .741f, y = height * .145f).width(width * .245f).height(height * .665f), fixedGrid = true)
        AccountPanel(vm, account, onOpen, Modifier.offset(x = width * .04f, y = height * .858f).width(width * .155f).height(height * .12f))
        BottomNavigation(onTab, Modifier.align(Alignment.BottomCenter).padding(bottom = height * .022f).width(width * .38f).height(height * .14f))
    }
}

@Composable
private fun ReferenceCompact(
    vm: LauncherViewModel, profile: Profile?, state: PlayState, skin: ImageBitmap?, slim: Boolean, cape: ImageBitmap?,
    emote: PlayerEmote, account: Account?, onCreate: () -> Unit, onDownload: () -> Unit,
    onEdit: () -> Unit, onPlay: () -> Unit, onSetup: () -> Unit, onWallpaper: () -> Unit,
    onEmotes: () -> Unit, onCharacter: () -> Unit, onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 460.dp
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                HeaderBrand(Modifier.weight(1f), compact = true)
                ActionButton("plus", "New", onCreate, Modifier.height(40.dp).widthIn(min = 54.dp).padding(horizontal = 2.dp))
                CircleAction("download", "Downloads", onDownload, Modifier.padding(start = 5.dp).size(40.dp))
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = if (compact) 14.dp else 24.dp).padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                InstancePanel(profile, state, onEdit, onPlay, Modifier.fillMaxWidth().heightIn(min = 300.dp, max = 390.dp))
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 380.dp), contentAlignment = Alignment.Center) {
                        SkinModel3D(skin, slim, Modifier.fillMaxSize().clickable(onClick = onCharacter).padding(4.dp), emote = emote, cape = cape, pitch = .12f, interactive = true, animate = true)
                    }
                    CreateProfileBar(onCreate, Modifier.fillMaxWidth().height(70.dp))
                    CharacterOptions(onSetup, onWallpaper, onEmotes, Modifier.fillMaxWidth().height(50.dp))
                }
                FeaturePanel(onOpen, onTab, Modifier.fillMaxWidth())
                AccountPanel(vm, account, onOpen, Modifier.fillMaxWidth().height(66.dp))
                Spacer(Modifier.height(82.dp))
            }
        }
        BottomNavigation(onTab, Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).fillMaxWidth(.94f).widthIn(max = 560.dp).height(66.dp))
    }
}

@Composable
private fun HeaderBrand(modifier: Modifier, compact: Boolean) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(androidx.compose.ui.res.painterResource(com.zerolauncher.x.R.drawable.zero_logo), "ZERO Launcher X", Modifier.size(if (compact) 38.dp else 48.dp).clip(RoundedCornerShape(12.dp)))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("ZERO LAUNCHER X", color = RefText, fontSize = if (compact) 15.sp else 19.sp, fontWeight = FontWeight.Black, maxLines = 1)
            Text("V5 · Java Edition · Premium", color = RefMuted, fontSize = if (compact) 9.sp else 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun ActionButton(icon: String, label: String, onClick: () -> Unit, modifier: Modifier) {
    Row(modifier.glass(RoundedCornerShape(28.dp), strong = true).clickable(onClick = onClick).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        AppIcon(icon, size = 19.dp, tint = RefText); Spacer(Modifier.width(8.dp)); Text(label, color = RefText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CircleAction(icon: String, description: String, onClick: () -> Unit, modifier: Modifier) {
    Box(modifier.glass(CircleShape, strong = true).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        AppIcon(icon, size = 22.dp, tint = RefText, contentDescription = description)
    }
}

@Composable
private fun InstancePanel(profile: Profile?, state: PlayState, onEdit: () -> Unit, onPlay: () -> Unit, modifier: Modifier) {
    Column(modifier.glass(RoundedCornerShape(28.dp), strong = true).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            if (profile == null) ArtSlot(54.dp) { ProfileGlyph("grass", 33.dp) } else ProfileArt(profile, 54.dp, 34.dp)
            Spacer(Modifier.weight(1f))
            CircleAction("edit", "Edit instance", onEdit, Modifier.size(42.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(profile?.name ?: "No instance selected", color = RefText, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(profile?.let(::profileSubtitle) ?: "Create an instance to play", color = RefMuted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(if (profile == null) "NO INSTANCE" else if (state == PlayState.READY) "READY" else state.label.uppercase(), if (state == PlayState.READY) Color(0xFF69D5A7) else Color(0xFFB5A9C2))
            val crashed = profile?.lastRun?.outcome == pro.cslauncher.core.profile.RunOutcome.CRASHED
            StatusPill(if (crashed) "CRASHED" else "STABLE", if (crashed) Color(0xFFFF7187) else Color(0xFF69D5A7))
        }
        Text(profile?.lastPlayedAtMs?.let { "Played ${relativeTime(it)}" } ?: "Never played", color = RefMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        Spacer(Modifier.weight(1f, fill = true))
        PlayAction(if (profile == null) "Create instance" else if (state == PlayState.READY) "Play" else state.label, onPlay, Modifier.fillMaxWidth().height(58.dp), if (profile == null) "plus" else if (state == PlayState.INSTALL || state == PlayState.DOWNLOADING) "download" else "play")
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(CircleShape).background(color.copy(alpha = .15f)).border(1.dp, color.copy(alpha = .42f), CircleShape).padding(horizontal = 11.dp, vertical = 5.dp), maxLines = 1)
}

@Composable
private fun PlayAction(label: String, onClick: () -> Unit, modifier: Modifier, icon: String) {
    Row(modifier.clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFF7627E8), Color(0xFFAD55FF), Color(0xFF7627E8)))).border(1.dp, Color(0xA9E7C9FF), CircleShape).clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        AppIcon(icon, size = 21.dp, tint = Color.White); Spacer(Modifier.width(10.dp)); Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CreateProfileBar(onClick: () -> Unit, modifier: Modifier) {
    Row(modifier.clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(Color(0xEAF4F2FB), Color(0xCBD7D9E6), Color(0xE9E7E7F3)))).border(1.dp, Color(0xD8FFFFFF), RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("CREATE PROFILE", Modifier.weight(1f), color = Color(0xFF201B2C), fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = .5.sp, maxLines = 1)
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF252033)).border(1.dp, Color(0x75FFFFFF), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { AppIcon("plus", size = 23.dp, tint = Color.White) }
    }
}

@Composable
private fun CharacterOptions(onSetup: () -> Unit, onWallpaper: () -> Unit, onEmotes: () -> Unit, modifier: Modifier) {
    Row(modifier.glass(RoundedCornerShape(24.dp), strong = true).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        OptionItem("", "Select Setup", onSetup, Modifier.weight(1.22f))
        Box(Modifier.width(1.dp).height(22.dp).background(RefBorder))
        OptionItem("image", "Wallpaper", onWallpaper, Modifier.weight(1f))
        Box(Modifier.width(1.dp).height(22.dp).background(RefBorder))
        OptionItem("star", "Emotes", onEmotes, Modifier.weight(.8f))
    }
}

@Composable
private fun OptionItem(icon: String, label: String, onClick: () -> Unit, modifier: Modifier) {
    Row(modifier.fillMaxHeight().clickable(onClick = onClick).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (icon.isEmpty()) Box(Modifier.size(8.dp).background(Color(0xFFA9D4FF), CircleShape)) else AppIcon(icon, size = 15.dp, tint = Color(0xFFC9DFFF))
        Spacer(Modifier.width(5.dp)); Text(label, color = RefText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private data class HomeFeature(val icon: String, val title: String, val action: () -> Unit)

@Composable
private fun FeaturePanel(onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit, modifier: Modifier, fixedGrid: Boolean = false) {
    val features = listOf(
        HomeFeature("pickaxe", "Mods") { onOpen(Overlay.Content(ContentSection.MODS)) },
        HomeFeature("painting", "Packs") { onOpen(Overlay.Content(ContentSection.RESOURCE_PACKS)) },
        HomeFeature("world", "Worlds") { onOpen(Overlay.Worlds) },
        HomeFeature("gamepad", "Controls") { onOpen(Overlay.Controls) },
        HomeFeature("download", "Control packs") { onOpen(Overlay.ControlsBrowser) },
        HomeFeature("bolt", "OptiFine") { onOpen(Overlay.OptiFine(null)) },
        HomeFeature("record", "Videos") { onOpen(Overlay.Content(ContentSection.RECORDINGS)) },
        HomeFeature("image", "Shots") { onOpen(Overlay.Content(ContentSection.SCREENSHOTS)) },
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 27.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("FEATURE CARDS", color = RefText.copy(.82f), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clickable { onTab(Tab.MANAGER) }.padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("See all", color = RefMuted, fontSize = 11.sp); Spacer(Modifier.width(4.dp)); AppIcon("arrow_right", size = 14.dp, tint = RefMuted)
            }
        }
        features.chunked(2).forEach { row ->
            Row((if (fixedGrid) Modifier.weight(1f) else Modifier.height(62.dp)).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { feature -> FeatureCard(feature.icon, feature.title, feature.action, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        FeatureCard("book", "Logs", { onOpen(Overlay.Logs) }, if (fixedGrid) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth().height(62.dp))
    }
}

@Composable
private fun FeatureCard(icon: String, label: String, action: () -> Unit, modifier: Modifier) {
    Row(modifier.glass(RoundedCornerShape(18.dp), strong = true).clickable(onClick = action).padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        AppIcon(icon, size = 25.dp, tint = RefText); Spacer(Modifier.width(11.dp))
        Text(label, color = RefText, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp)
    }
}

@Composable
private fun AccountPanel(vm: LauncherViewModel, account: Account?, onOpen: (Overlay) -> Unit, modifier: Modifier) {
    Row(modifier.glass(RoundedCornerShape(32.dp), strong = true).clickable { onOpen(Overlay.Accounts) }.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color(0x334B455B)).border(1.dp, RefBorder, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { AccountFace(vm, account, 38.dp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(account?.username ?: "Login", color = RefText, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(if (account == null || account.type != AccountType.OFFLINE) "Microsoft" else "Offline", color = RefMuted, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun BottomNavigation(onTab: (Tab) -> Unit, modifier: Modifier) {
    Row(modifier.glass(RoundedCornerShape(42.dp), strong = true, elevation = 8.dp).padding(5.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        listOf(Tab.HOME, Tab.PROFILES, Tab.BROWSE, Tab.FRIENDS, Tab.SETTINGS).forEach { tab ->
            val selected = tab == Tab.HOME
            Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(32.dp)).background(if (selected) Color(0x667E39C5) else Color.Transparent).border(if (selected) 1.dp else 0.dp, if (selected) Color(0x887F59A7) else Color.Transparent, RoundedCornerShape(32.dp)).clickable { onTab(tab) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                AppIcon(tab.icon, size = 22.dp, tint = if (selected) RefPurple else RefMuted)
                Text(if (tab == Tab.PROFILES) "Instances" else tab.label, color = if (selected) RefText else RefMuted, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}
