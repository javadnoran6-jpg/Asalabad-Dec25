package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CottonPink
import com.example.ui.theme.DarkBannerSlate
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NebulaMid
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmGold

@Composable
fun GlossyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(HotPinkGlow, BerryPink, RoyalPurple),
    borderColor: Color = Color.White.copy(alpha = 0.72f),
    textColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(50)
    val baseModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    val effectiveColors = if (enabled) colors else listOf(Color(0xFF6B5D7A), Color(0xFF493E56))

    Box(
        modifier = baseModifier
            .height(height.coerceAtLeast(48.dp))
            .shadow(
                elevation = if (enabled) 6.dp else 1.dp,
                shape = shape,
                ambientColor = effectiveColors.first(),
                spotColor = effectiveColors.last()
            )
            .clip(shape)
            .background(Brush.verticalGradient(effectiveColors))
            .border(1.5.dp, if (enabled) borderColor else Color.White.copy(alpha = 0.25f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top sheen highlight
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .padding(top = 3.dp)
                .height(height * 0.34f)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.42f else 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ResourcePill(
    icon: ImageVector,
    valueText: String,
    iconTint: Color,
    backgroundColor: Color = Color(0xCC2C1150),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = valueText,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun ResourceStatusBar(
    coins: Int,
    diamonds: Int,
    hearts: Int,
    stars: Int,
    modifier: Modifier = Modifier,
    darkStyle: Boolean = true
) {
    val pillBg = if (darkStyle) Color(0xD8290C4C) else Color(0xCC56216B)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ResourcePill(Icons.Filled.MonetizationOn, coins.formatPersianCompact(), RoyalGold, pillBg)
        ResourcePill(Icons.Filled.Diamond, diamonds.formatPersianCompact(), DiamondCyan, pillBg)
        ResourcePill(Icons.Filled.Favorite, hearts.formatPersianCompact(), HotPinkGlow, pillBg)
        ResourcePill(Icons.Filled.Star, stars.formatPersianCompact(), GoldHighlight, pillBg)
    }
}

@Composable
fun TitleRibbonBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    isDarkNeon: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            RoyalCrown3D(
                crownStyle = if (isDarkNeon) "gold" else "sakura",
                modifier = Modifier
                    .offset(y = (-22).dp)
                    .size(48.dp)
            )
            Box(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(30.dp),
                        ambientColor = if (isDarkNeon) HotPinkGlow else BerryPink,
                        spotColor = RoyalPurple
                    )
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (isDarkNeon) {
                                listOf(Color(0xFF3E0F7A), Color(0xFF5A189A), Color(0xFF3E0F7A))
                            } else {
                                listOf(DarkBannerSlate, Color(0xFF4C5F93), DarkBannerSlate)
                            }
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.horizontalGradient(
                            if (isDarkNeon) listOf(RoyalGold, HotPinkGlow, DiamondCyan, RoyalGold)
                            else listOf(SakuraPink, Color.White, SkyBlue)
                        ),
                        shape = RoundedCornerShape(30.dp)
                    )
                    .padding(horizontal = 28.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontFamily = LalezarFontFamily,
                    fontSize = 30.sp,
                    color = if (isDarkNeon) Color.White else CottonPink,
                    style = MaterialTheme.typography.displayMedium.copy(
                        shadow = Shadow(
                            color = if (isDarkNeon) HotPinkGlow else NebulaDeep,
                            offset = Offset(0f, 3f),
                            blurRadius = 10f
                        )
                    ),
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        if (isDarkNeon) listOf(Color(0xEE4A1173), Color(0xEE7D1D8D), Color(0xEE4A1173))
                        else listOf(Color(0xB8C85B8E), Color(0xB88C6CD0))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = subtitle,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", "خانه", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    PUBLIC_CHAT("public_chat", "عمومی", Icons.Filled.Forum, Icons.Outlined.Forum, "nav_public_chat"),
    PRIVATE_CHAT("private_chat", "خصوصی", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_private_chat"),
    GAMES("games", "بازی‌ها", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    PROFILE("profile", "پروفایل", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun FantasyBottomBar(
    currentRoute: String,
    unreadPrivateCount: Int,
    onSelect: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(30.dp), ambientColor = HotPinkGlow, spotColor = NebulaDeep)
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xEE2C0C52), Color(0xEE4A166C), Color(0xEE2C0C52))
                    )
                )
                .border(
                    1.5.dp,
                    Brush.horizontalGradient(listOf(SakuraPink.copy(0.7f), RoyalGold.copy(0.8f), SkyBlue.copy(0.7f))),
                    RoundedCornerShape(30.dp)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTab.entries.forEach { tab ->
                val isSelected = currentRoute == tab.route ||
                    (tab == BottomNavTab.PRIVATE_CHAT && currentRoute.startsWith("dm/")) ||
                    (tab == BottomNavTab.PUBLIC_CHAT && currentRoute.startsWith("group_chat/")) ||
                    (tab == BottomNavTab.GAMES && currentRoute.startsWith("game/"))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(listOf(HotPinkGlow, BerryPink))
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .then(
                            if (isSelected) Modifier.border(1.dp, Color.White.copy(0.7f), RoundedCornerShape(22.dp))
                            else Modifier
                        )
                        .testTag(tab.testTag)
                        .clickable { onSelect(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopStart) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (isSelected) GoldHighlight else Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.size(22.dp)
                            )
                            if (tab == BottomNavTab.PRIVATE_CHAT && unreadPrivateCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-6).dp, y = (-4).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(HeartCrimson)
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unreadPrivateCount.coerceAtMost(9).toPersianDigits(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardToastBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .shadow(10.dp, RoundedCornerShape(50), ambientColor = RoyalGold)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(DeepPlum, RoyalPurple, BerryPink)))
                    .border(1.5.dp, RoyalGold, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = RoyalGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
