package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfileEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.AvatarPresets
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.formatPersianCompact
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmGold

@Composable
fun ProfileScreen(
    profile: UserProfileEntity?,
    userRank: Int,
    onToggleSound: () -> Unit,
    onUpdateProfile: (String, String, String, Int, String?) -> Unit,
    onOpenShop: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onSignOut: (() -> Unit)? = null
) {
    val user = profile ?: return
    var showEditDialog by remember { mutableStateOf(false) }
    val xpProgress = ((user.xp % 180) / 180f).coerceIn(0.05f, 1f)
    val bgStyle = when (user.equippedBgId) {
        "sakura" -> BackdropStyle.SAKURA_CASTLE
        "nebula" -> BackdropStyle.GAMES_NEBULA
        else -> BackdropStyle.PASTEL_FANTASY
    }

    FantasyBackdrop(
        style = bgStyle,
        scrimColor = Color(0x36341059)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Profile Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(28.dp), ambientColor = HotPinkGlow)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xEE5C1E8B), Color(0xEEB54586), Color(0xEE3C1266))
                            )
                        )
                        .border(2.dp, Brush.horizontalGradient(listOf(RoyalGold, Color.White, SakuraPink)), RoundedCornerShape(28.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AvatarCircle(
                        avatarId = user.avatarId,
                        size = 96.dp,
                        frameKey = user.equippedFrameId,
                        crownKey = user.equippedCrownId,
                        customPhotoUri = user.customAvatarUri,
                        isVerified = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = user.displayName,
                        fontFamily = LalezarFontFamily,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(0.20f))
                            .border(1.dp, GoldHighlight.copy(0.75f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "سطح ${user.level.toPersianDigits()} • رتبه #${userRank.toPersianDigits()} • ${user.statusText}",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = user.bio,
                        color = Color.White.copy(0.92f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("تجربه کل: ${user.xp.formatPersianCompact()} XP", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            Text("تا سطح ${(user.level + 1).toPersianDigits()}", color = GoldHighlight, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
                            color = RoyalGold,
                            trackColor = Color.White.copy(0.25f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    GlossyButton(
                        text = "ویرایش پروفایل و انتخاب عکس",
                        icon = Icons.Filled.Edit,
                        onClick = { showEditDialog = true },
                        colors = listOf(GoldHighlight, RoyalGold, WarmGold),
                        textColor = NebulaDeep,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "edit_profile_button"
                    )
                }
            }

            // Stats Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileStatCard("سکه", user.coins.formatPersianCompact(), Icons.Filled.MonetizationOn, RoyalGold, Modifier.weight(1f))
                        ProfileStatCard("الماس", user.diamonds.formatPersianCompact(), Icons.Filled.Diamond, DiamondCyan, Modifier.weight(1f))
                        ProfileStatCard("قلب", user.hearts.formatPersianCompact(), Icons.Filled.Favorite, HotPinkGlow, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileStatCard("ستاره", user.stars.formatPersianCompact(), Icons.Filled.Star, GoldHighlight, Modifier.weight(1f))
                        ProfileStatCard("پیروزی بازی", user.gamesWon.toPersianDigits(), Icons.Filled.SportsEsports, Color(0xFF8CFF66), Modifier.weight(1f))
                        ProfileStatCard("پیام‌ها", user.messagesSent.toPersianDigits(), Icons.Filled.ChatBubble, SkyBlue, Modifier.weight(1f))
                    }
                }
            }

            // Sound settings card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xDC3C1463))
                        .border(1.2.dp, Color.White.copy(0.55f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (user.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "صدا",
                            tint = GoldHighlight
                        )
                        Column {
                            Text("کتابخانه صدا و افکت بازی‌ها", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("صدای کلیک، برد، گردونه و خرید", color = Color.White.copy(0.78f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Switch(
                        checked = user.soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        modifier = Modifier.testTag("profile_sound_switch")
                    )
                }
            }

            // Medals & Badges Shelf
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xDC3C1463))
                        .border(1.2.dp, Color.White.copy(0.55f), RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(22.dp))
                        Text("مدال‌ها و افتخارات من", color = GoldHighlight, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MedalChip("سخنران", user.messagesSent >= 10, "sakura")
                        MedalChip("بازیکن", user.gamesWon >= 1, "gold")
                        MedalChip("محبوب", user.hearts >= 100, "diamond")
                        MedalChip("کلکسیونر", user.coins >= 500, "emerald")
                    }
                }
            }

            // Quick Actions
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlossyButton(
                        text = "فروشگاه",
                        icon = Icons.Filled.Storefront,
                        onClick = onOpenShop,
                        colors = listOf(Color(0xFFFFCA3A), WarmGold),
                        textColor = NebulaDeep,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_shop_button"
                    )
                    GlossyButton(
                        text = "مأموریت‌ها",
                        icon = Icons.Filled.MilitaryTech,
                        onClick = onOpenMissions,
                        colors = listOf(HotPinkGlow, BerryPink),
                        modifier = Modifier.weight(1f),
                        testTag = "profile_missions_button"
                    )
                    GlossyButton(
                        text = "برترین‌ها",
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onOpenLeaderboard,
                        colors = listOf(SkyBlue, RoyalPurple),
                        modifier = Modifier.weight(1f),
                        testTag = "profile_leaderboard_button"
                    )
                }
            }

            // Creator credit & local persistence note
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xB3280B4B))
                        .border(1.dp, RoyalGold.copy(0.45f), RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "سازنده: پریا چشم رنگی 💖👑",
                        color = GoldHighlight,
                        fontFamily = LalezarFontFamily,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "بدون نیاز به ایمیل یا شماره تلفن! همه امتیازها، رکوردهای بازی، سکه‌ها و جوایز مستقیماً روی گوشی ذخیره می‌شوند.",
                        color = Color.White.copy(0.86f),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center
                    )
                    if (onSignOut != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        GlossyButton(
                            text = "خروج از حساب کاربری",
                            onClick = onSignOut,
                            colors = listOf(Color(0xFFC62828), Color(0xFF7B1FA2)),
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "profile_sign_out_button"
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        val context = LocalContext.current
        var name by remember { mutableStateOf(user.displayName) }
        var bio by remember { mutableStateOf(user.bio) }
        var status by remember { mutableStateOf(user.statusText) }
        var avatarId by remember { mutableIntStateOf(user.avatarId) }
        var customPhotoUri by remember { mutableStateOf(user.customAvatarUri) }

        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
                customPhotoUri = uri.toString()
            }
        }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = DeepPlum,
            titleContentColor = GoldHighlight,
            textContentColor = Color.White,
            title = { Text("ویرایش پروفایل ✨", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlossyButton(
                        text = "انتخاب عکس واقعی از گالری",
                        icon = Icons.Filled.AddPhotoAlternate,
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = listOf(HotPinkGlow, RoyalPurple),
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pick_photo_button"
                    )
                    if (!customPhotoUri.isNullOrBlank()) {
                        TextButton(onClick = { customPhotoUri = null }) {
                            Text("بازگشت به آواتار فانتزی", color = GoldHighlight)
                        }
                    }
                    Text("یا انتخاب آواتار آماده:", style = MaterialTheme.typography.labelLarge, color = SakuraPink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AvatarPresets) { preset ->
                            AvatarCircle(
                                avatarId = preset.id,
                                size = 50.dp,
                                frameKey = if (customPhotoUri == null && avatarId == preset.id) "gold_ring" else "basic",
                                modifier = Modifier.clickable {
                                    avatarId = preset.id
                                    customPhotoUri = null
                                }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام نمایشی", color = SakuraPink) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_name_input")
                    )
                    OutlinedTextField(
                        value = status,
                        onValueChange = { status = it },
                        label = { Text("وضعیت کوتاه", color = SakuraPink) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("درباره من", color = SakuraPink) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                GlossyButton(
                    text = "ذخیره",
                    onClick = {
                        onUpdateProfile(name, bio, status, avatarId, customPhotoUri)
                        showEditDialog = false
                    },
                    colors = listOf(GoldHighlight, RoyalGold),
                    textColor = NebulaDeep,
                    testTag = "save_profile_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("انصراف", color = SakuraPink)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xDD3D1563))
            .border(1.2.dp, accent.copy(0.75f), RoundedCornerShape(20.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(value, color = Color.White, fontFamily = LalezarFontFamily, fontSize = 20.sp)
        Text(label, color = Color.White.copy(0.8f), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun MedalChip(label: String, unlocked: Boolean, crownStyle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (unlocked) Color.White.copy(0.18f) else Color.Black.copy(0.28f))
                .border(1.5.dp, if (unlocked) RoyalGold else Color.White.copy(0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            RoyalCrown3D(
                crownStyle = if (unlocked) crownStyle else "silver",
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (unlocked) GoldHighlight else Color.White.copy(0.5f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
