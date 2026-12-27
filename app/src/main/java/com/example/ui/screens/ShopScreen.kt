package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PurchaseHistoryEntity
import com.example.data.ShopItemEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.BackdropStyle
import com.example.ui.components.DiamondGem3D
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.ResourceStatusBar
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.TitleRibbonBanner
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmGold

@Composable
fun ShopScreen(
    profile: UserProfileEntity?,
    items: List<ShopItemEntity>,
    purchaseHistory: List<PurchaseHistoryEntity>,
    onBack: () -> Unit,
    onBuyOrEquip: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val user = profile ?: return

    var selectedCategory by remember { mutableStateOf("diamonds") }
    val categories = remember {
        listOf(
            "diamonds" to "الماس",
            "gift" to "هدایا",
            "crown" to "تاج و مدال",
            "outfit" to "لباس آواتار",
            "background" to "پس‌زمینه",
            "bubble" to "حباب چت",
            "history" to "تاریخچه خریدها"
        )
    }
    val filtered = remember(items, selectedCategory) {
        if (selectedCategory == "history") emptyList()
        else items.filter { it.category == selectedCategory }
    }

    val previewBgStyle = when (user.equippedBgId) {
        "sakura" -> listOf(Color(0xEEE86EA3), Color(0xEE8E24AA))
        "nebula" -> listOf(Color(0xEE3E1372), Color(0xEE180438))
        else -> listOf(Color(0xEE7F9CE6), Color(0xEEC776B5))
    }

    FantasyBackdrop(
        style = BackdropStyle.GAMES_NEBULA,
        scrimColor = Color(0x35250942)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(0.16f))
                        .testTag("shop_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TitleRibbonBanner(
                    title = "فروشگاه عسل‌آباد",
                    subtitle = "الماس، تاج، لباس آواتار، پس‌زمینه و هدیه!",
                    isDarkNeon = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            ResourceStatusBar(
                coins = user.coins,
                diamonds = user.diamonds,
                hearts = user.hearts,
                stars = user.stars
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Live Profile Preview Card (reflects custom photo, frame, crown, bubble & background!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = RoyalGold)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(previewBgStyle))
                    .border(1.5.dp, RoyalGold, RoundedCornerShape(24.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarCircle(
                    avatarId = user.avatarId,
                    size = 64.dp,
                    frameKey = user.equippedFrameId,
                    crownKey = user.equippedCrownId,
                    isVerified = true,
                    customPhotoUri = user.customAvatarUri
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "پیش‌نمایش زنده پروفایل تو",
                        color = GoldHighlight,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    val (bColors, bBorder) = bubbleGradient(user.equippedBubbleId)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(bColors))
                            .border(1.dp, bBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "سلام! این استایل جدید منه ✨",
                            color = if (user.equippedBubbleId == "gold") NebulaDeep else Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = Color(0xFF80FFB8), modifier = Modifier.size(13.dp))
                        Text(
                            text = "اعتبارسنجی قیمت و موجودی روی دستگاه فعال است",
                            color = Color.White.copy(0.88f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category chips (all 7 tabs!)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { (key, label) ->
                    val active = selectedCategory == key
                    FilterChip(
                        selected = active,
                        onClick = { selectedCategory = key },
                        label = {
                            Text(
                                text = if (key == "history" && purchaseHistory.isNotEmpty()) "$label (${purchaseHistory.size.toPersianDigits()})" else label,
                                color = if (active) NebulaDeep else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            containerColor = Color(0xBB3B1466)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("shop_tab_$key")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedCategory == "history") {
                if (purchaseHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xDD35125E))
                                .border(1.dp, Color.White.copy(0.35f), RoundedCornerShape(24.dp))
                                .padding(24.dp)
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(44.dp))
                            Text("هنوز خریدی ثبت نشده!", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("هر آیتم، بسته الماس یا هدیه‌ای که بخری اینجا نمایش داده می‌شود.", color = SakuraPink, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(purchaseHistory, key = { it.id }) { record ->
                            PurchaseHistoryCard(record)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val isConsumable = item.category == "diamonds" || item.category == "gift"
                        val isEquipped = !isConsumable && (
                            (item.category == "outfit" && user.equippedFrameId == item.styleKey) ||
                                (item.category == "crown" && user.equippedCrownId == item.styleKey) ||
                                (item.category == "background" && user.equippedBgId == item.styleKey) ||
                                (item.category == "bubble" && user.equippedBubbleId == item.styleKey)
                            )

                        val canAfford = user.coins >= item.priceCoins && user.diamonds >= item.priceDiamonds

                        ShopItemCard(
                            item = item,
                            avatarId = user.avatarId,
                            customPhotoUri = user.customAvatarUri,
                            isConsumable = isConsumable,
                            isEquipped = isEquipped,
                            canAfford = canAfford,
                            onAction = { onBuyOrEquip(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItemEntity,
    avatarId: Int,
    customPhotoUri: String?,
    isConsumable: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xEE35125E), Color(0xEE511B6D))
                )
            )
            .border(
                width = if (isEquipped) 2.dp else 1.2.dp,
                color = if (isEquipped) RoyalGold else Color.White.copy(0.45f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live item visual preview
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(0.10f)),
            contentAlignment = Alignment.Center
        ) {
            when (item.category) {
                "outfit", "frame" -> AvatarCircle(
                    avatarId = avatarId,
                    size = 48.dp,
                    frameKey = item.styleKey,
                    customPhotoUri = customPhotoUri
                )
                "crown" -> RoyalCrown3D(crownStyle = item.styleKey, modifier = Modifier.size(44.dp))
                "background" -> {
                    val bgCols = when (item.styleKey) {
                        "sakura" -> listOf(Color(0xFFE86EA3), Color(0xFF8E24AA))
                        "nebula" -> listOf(Color(0xFF6A1B9A), Color(0xFF1A0536))
                        else -> listOf(SkyBlue, SakuraPink)
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.verticalGradient(bgCols))
                            .border(1.2.dp, Color.White.copy(0.8f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
                "bubble" -> {
                    val (cols, brd) = bubbleGradient(item.styleKey)
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 28.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(cols))
                            .border(1.2.dp, brd, RoundedCornerShape(10.dp))
                    )
                }
                "diamonds" -> DiamondGem3D(modifier = Modifier.size(42.dp))
                else -> {
                    if (item.styleKey.startsWith("xp")) DiamondGem3D(modifier = Modifier.size(40.dp))
                    else Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = HotPinkGlow, modifier = Modifier.size(34.dp))
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(item.description, color = Color.White.copy(0.82f), style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (isConsumable || !item.isOwned) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (item.priceCoins > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(14.dp))
                            Text(item.priceCoins.toPersianDigits(), color = GoldHighlight, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (item.priceDiamonds > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(14.dp))
                            Text(item.priceDiamonds.toPersianDigits(), color = DiamondCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        val btnText = when {
            isEquipped -> "فعال ✓"
            !isConsumable && item.isOwned -> "استفاده"
            !canAfford -> "ناکافی"
            else -> "خرید"
        }
        val btnColors = when {
            isEquipped -> listOf(Color(0xFF42A885), MintSageDark)
            !isConsumable && item.isOwned -> listOf(HotPinkGlow, BerryPink)
            !canAfford -> listOf(Color(0xFF6B5B7B), Color(0xFF463854))
            else -> listOf(GoldHighlight, RoyalGold, WarmGold)
        }
        GlossyButton(
            text = btnText,
            enabled = !isEquipped && (isConsumable || !item.isOwned) && canAfford || (!isConsumable && item.isOwned && !isEquipped),
            onClick = onAction,
            colors = btnColors,
            textColor = if ((isConsumable || !item.isOwned) && !isEquipped && canAfford) NebulaDeep else Color.White,
            testTag = "shop_btn_${item.id}"
        )
    }
}

@Composable
private fun PurchaseHistoryCard(record: PurchaseHistoryEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xDD35125E))
            .border(1.dp, GoldHighlight.copy(0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(RoyalGold.copy(0.22f))
                .border(1.dp, RoyalGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.History, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(record.itemTitle, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("${record.categoryLabel} • ${record.timestampText}", color = SakuraPink, style = MaterialTheme.typography.labelSmall)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(0.35f))
                .border(1.dp, RoyalGold.copy(0.6f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(record.priceSummary, color = GoldHighlight, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}
