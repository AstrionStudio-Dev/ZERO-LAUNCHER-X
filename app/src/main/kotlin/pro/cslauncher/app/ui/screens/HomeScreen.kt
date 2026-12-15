package pro.cslauncher.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pro.cslauncher.app.ui.LauncherViewModel
import pro.cslauncher.app.ui.theme.AppIcon
import pro.cslauncher.app.ui.theme.GlassButton
import pro.cslauncher.app.ui.theme.GlassCard
import pro.cslauncher.app.ui.theme.GlassDialog
import pro.cslauncher.app.ui.theme.LocalPalette
import pro.cslauncher.app.ui.theme.staggerIn
import pro.cslauncher.core.profile.Profile

/** Shared profile selector used by Home and Browse. */
@Composable
fun ProfilePickerDialog(vm: LauncherViewModel, profiles: List<Profile>, selectedId: String?, title: String, onManage: (() -> Unit)? = null, onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    GlassDialog(onDismiss, title, widthFraction = 0.62f, icon = "list", buttons = {
        if (onManage != null) GlassButton("Manage", onManage, icon = "list")
        GlassButton("Close", onDismiss)
    }) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            profiles.forEachIndexed { index, profile ->
                GlassCard(
                    Modifier.fillMaxWidth().staggerIn(index),
                    selected = profile.id == selectedId,
                    padding = 8.dp,
                    shape = RoundedCornerShape(16.dp),
                    onClick = { vm.select(profile.id); onDismiss() },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileArt(profile, 32.dp, 20.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, color = palette.text, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(profileSubtitle(profile), color = palette.textSecondary, fontSize = 9.sp, lineHeight = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (profile.id == selectedId) AppIcon("check", size = 14.dp, tint = palette.accent)
                    }
                }
            }
        }
    }
}
