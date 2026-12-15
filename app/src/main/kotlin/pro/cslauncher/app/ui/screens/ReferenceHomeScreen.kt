package pro.cslauncher.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.zerolauncher.x.R
import pro.cslauncher.app.ui.*
import pro.cslauncher.app.ui.theme.AppIcon
import pro.cslauncher.core.account.AccountType

private val ZeroInk = Color(0xFFF6F1FA)
private val ZeroBlue = Color(0xFFB777FF)
private val ZeroSoft = Color(0xFF211C2D)
private val ZeroLine = Color(0x70FFFFFF)

/** Functional recreation of the supplied Flex-style reference dashboard for ZERO Launcher X. */
@Composable
fun ReferenceHomeScreen(vm: LauncherViewModel, onOpen: (Overlay) -> Unit, onTab: (Tab) -> Unit) {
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
