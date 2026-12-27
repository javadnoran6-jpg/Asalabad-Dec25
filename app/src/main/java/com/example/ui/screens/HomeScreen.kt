package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChatGroupEntity
import com.example.data.MissionEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.ResourceStatusBar
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.formatPersianCompact
import com.example.ui.components.todayDayKey
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CeruleanBubble
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmGold

@Composable
fun HomeScreen(
    profile: UserProfileEntity?,
    topGroup: ChatGroupEntity?,
    readyMissionCount: Int,
    unreadPrivateCount: Int,
    onClaimDaily: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val user = profile ?: return
    val isDailyClaimed = user.lastDailyClaimDay == todayDayKey()
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_home_hero_banner_1798128477060) else null
    val xpProgress = ((user.xp % 180) / 180f).coerceIn(0.05f, 1f)

    FantasyBackdrop(
        style = BackdropStyle.PASTEL_FANTASY,
        scrimColor = Color(0x2835135C)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top branded header + user mini card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xD93D1563))
                            .border(1.5.dp, Color.White.copy(0.65f), RoundedCornerShape(50))
                            .clickable { onNavigate("profile") }
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                    ) {
                        AvatarCircle(
                            avatarId = user.avatarId,
                            size = 44.dp,
                            frameKey = user.equippedFrameId,
                            crownKey = user.equippedCrownId,
                            isVerified = true,
                            customPhotoUri = user.customAvatarUri
                        )
                        Column {
                            Text(
                                text = user.displayName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "سطح ${user.level.toPersianDigits()} • ${user.statusText}",
                                color = GoldHighlight,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(30.dp))
                        Text(
                            text = "عسل‌آباد",
                            fontFamily = LalezarFontFamily,
                            fontSize = 26.sp,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                shadow = Shadow(
                                    color = DeepPlum,
                                    offset = Offset(0f, 3f),
                                    blurRadius = 8f
                                )
                            )
                        )
                    }
                }
            }

            // Live currency bar
            item {
                ResourceStatusBar(
                    coins = user.coins,
                    diamonds = user.diamonds,
                    hearts = user.hearts,
                    stars = user.stars
                )
            }

            // Hero castle banner card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .shadow(12.dp, RoundedCornerShape(26.dp), ambientColor = HotPinkGlow, spotColor = RoyalPurple)
                        .clip(RoundedCornerShape(26.dp))
                        .border(2.dp, Brush.horizontalGradient(listOf(RoyalGold, Color.White, SakuraPink, SkyBlue)), RoundedCornerShape(26.dp))
                        .clickable { onNavigate("public_chat") }
                ) {
                    AsyncImage(
                        model = R.drawable.img_home_hero_banner_1798128477060,
                        contentDescription = "قلعه فانتزی عسل‌آباد",
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0x5522083F),
                                        Color(0xDD2A0B4C)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(HotPinkGlow)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("زنده و شلوغ", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            if (topGroup != null) {
                                Text(
                                    text = "${topGroup.memberCount.formatPersianCompact()} عضو",
                                    color = GoldHighlight,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topGroup?.name ?: "دنیای صورتی Pink world",
                            color = Color.White,
                            fontFamily = LalezarFontFamily,
                            fontSize = 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "پیشرفت سطح ${(user.level + 1).toPersianDigits()}",
                                    color = Color.White.copy(0.9f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                LinearProgressIndicator(
                                    progress = { xpProgress },
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = RoyalGold,
                                    trackColor = Color.White.copy(0.28f)
                                )
                            }
                            GlossyButton(
                                text = "ورود به گپ",
                                onClick = { onNavigate("public_chat") },
                                colors = listOf(HotPinkGlow, BerryPink),
                                testTag = "home_enter_chat_button"
                            )
                        }
                    }
                }
            }

            // Daily reward glossy banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = WarmGold)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xEE5D1D88), Color(0xEEB94584), Color(0xEE8B2E94))
                            )
                        )
                        .border(1.5.dp, RoyalGold.copy(0.85f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(GoldHighlight, RoyalGold, WarmGold))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = "پاداش روزانه",
                                tint = DeepPlum,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "صندوقچه روزانه (رشته ${user.dailyStreak.toPersianDigits()} روزه)",
                                color = GoldHighlight,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isDailyClaimed) "جایزه امروز دریافت شده، فردا برگرد!" else "سکه، الماس و ستاره هدیه بگیر!",
                                color = Color.White.copy(0.92f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    GlossyButton(
                        text = if (isDailyClaimed) "دریافت شد" else "دریافت",
                        enabled = !isDailyClaimed,
                        onClick = onClaimDaily,
                        colors = listOf(GoldHighlight, RoyalGold, WarmGold),
                        textColor = NebulaDeep,
                        testTag = "claim_daily_button"
                    )
                }
            }

            // Section title
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(20.dp))
                    Text(
                        text = "تالارهای عسل‌آباد",
                        fontFamily = LalezarFontFamily,
                        fontSize = 22.sp,
                        color = Color(0xFF341059)
                    )
                }
            }

            // Portal grid (all 8 destinations connected!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PortalTile(
                            title = "چت عمومی",
                            subtitle = "دنیای صورتی و اتاق‌ها",
                            icon = Icons.Filled.Forum,
                            colors = listOf(Color(0xFFEC5FA0), BerryPink, RoyalPurple),
                            modifier = Modifier.weight(1f),
                            testTag = "portal_public_chat",
                            onClick = { onNavigate("public_chat") }
                        )
                        PortalTile(
                            title = "چت خصوصی",
                            subtitle = if (unreadPrivateCount > 0) "${unreadPrivateCount.toPersianDigits()} پیام جدید" else "دوستان صمیمی و هدیه",
                            icon = Icons.Filled.ChatBubble,
                            colors = listOf(SkyBlue, CeruleanBubble, Color(0xFF3949AB)),
                            badgeText = if (unreadPrivateCount > 0) unreadPrivateCount.toPersianDigits() else null,
                            modifier = Modifier.weight(1f),
                            testTag = "portal_private_chat",
                            onClick = { onNavigate("private_chat") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PortalTile(
                            title = "بازی‌ها",
                            subtitle = "۱۵ بازی واقعی و مرحله‌ای",
                            icon = Icons.Filled.SportsEsports,
                            colors = listOf(Color(0xFF8E24AA), CosmicViolet, NebulaDeep),
                            modifier = Modifier.weight(1f),
                            testTag = "portal_games",
                            onClick = { onNavigate("games") }
                        )
                        PortalTile(
                            title = "گروه‌ها",
                            subtitle = "برترین گروه‌های ماه",
                            icon = Icons.Filled.Groups,
                            colors = listOf(Color(0xFF5FC9A8), MintSageDark, Color(0xFF1F6E6E)),
                            modifier = Modifier.weight(1f),
                            testTag = "portal_groups",
                            onClick = { onNavigate("groups") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PortalTile(
                            title = "فروشگاه",
                            subtitle = "تاج، قاب و حباب چت",
                            icon = Icons.Filled.Storefront,
                            colors = listOf(Color(0xFFFFCA3A), WarmGold, Color(0xFFC25C08)),
                            modifier = Modifier.weight(1f),
                            testTag = "portal_shop",
                            onClick = { onNavigate("shop") }
                        )
                        PortalTile(
                            title = "مأموریت‌ها",
                            subtitle = if (readyMissionCount > 0) "${readyMissionCount.toPersianDigits()} جایزه آماده!" else "چالش‌های روزانه و هفتگی",
                            icon = Icons.Filled.MilitaryTech,
                            colors = listOf(Color(0xFFF06292), Color(0xFF8E24AA), DeepPlum),
                            badgeText = if (readyMissionCount > 0) readyMissionCount.toPersianDigits() else null,
                            modifier = Modifier.weight(1f),
                            testTag = "portal_missions",
                            onClick = { onNavigate("missions") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PortalTile(
                            title = "برترین‌ها",
                            subtitle = "سکو و تاج‌های طلایی",
                            icon = Icons.Filled.EmojiEvents,
                            colors = listOf(Color(0xFF5CEBFF), CeruleanBubble, RoyalPurple),
                            modifier = Modifier.weight(1f),
                            testTag = "portal_leaderboard",
                            onClick = { onNavigate("leaderboard") }
                        )
                        PortalTile(
                            title = "پروفایل من",
                            subtitle = "ویرایش، مدال‌ها و آواتار",
                            icon = Icons.Filled.Person,
                            colors = listOf(SakuraPink, BerryPink, Color(0xFF5F1B68)),
                            modifier = Modifier.weight(1f),
                            testTag = "portal_profile",
                            onClick = { onNavigate("profile") }
                        )
                    }
                }
            }

            // Creator credit footer
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "سازنده: پریا چشم رنگی 💖",
                        color = DeepPlum,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .height(104.dp)
            .shadow(8.dp, shape, ambientColor = colors.first(), spotColor = colors.last())
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .border(1.5.dp, Color.White.copy(alpha = 0.72f), shape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
    ) {
        // Glossy top arc highlight
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(34.dp)
                .background(Brush.verticalGradient(listOf(Color.White.copy(0.32f), Color.Transparent)))
        )

        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(HeartCrimson)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(badgeText, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontFamily = LalezarFontFamily,
                    fontSize = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(0.92f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
