package com.example.data

object SeedData {
    val defaultProfile = UserProfileEntity(
        id = 1,
        displayName = "ملکه عسل",
        bio = "عاشق بازی‌های فانتزی، ستاره جمع‌کردن و گپ‌های دوستانه 🌸✨",
        statusText = "آماده بازی و گفتگو!",
        avatarId = 0,
        coins = 1250,
        diamonds = 65,
        hearts = 340,
        stars = 48,
        xp = 720,
        level = 5,
        messagesSent = 14,
        gamesPlayed = 6,
        gamesWon = 4,
        dailyStreak = 3,
        lastDailyClaimDay = 0L,
        equippedFrameId = "sakura_glow",
        equippedCrownId = "gold",
        equippedBubbleId = "pink",
        selectedRoomId = "pink_world"
    )

    val initialGroups = listOf(
        ChatGroupEntity(
            id = "pink_world",
            name = "دنیای صورتی Pink world",
            subtitle = "گپ اصلی عسل‌آباد پر از انرژی و لبخند 💖",
            rulesText = "۱. احترام به همه دوستان الزامی است.\n۲. ارسال پیام‌های مثبت و دوستانه امتیاز ستاره دارد.\n۳. در بازی‌های دورهمی و چالش‌های شبانه شرکت کنید!",
            memberCount = 1709,
            starsScore = 9840,
            category = "دوستانه",
            themeKey = "pink",
            isJoined = true,
            avatarId = 0,
            isPublicRoom = true
        ),
        ChatGroupEntity(
            id = "royal_palace",
            name = "قصر ستاره‌ها و تاج",
            subtitle = "ویژه علاقه‌مندان به رقابت، بازی و جدول برترین‌ها 👑",
            rulesText = "۱. هر شب مسابقه حدس کلمه و مارپله برگزار می‌شود.\n۲. رکوردهای خودتان را با بقیه به اشتراک بگذارید.",
            memberCount = 865,
            starsScore = 7620,
            category = "بازی",
            themeKey = "purple",
            isJoined = true,
            avatarId = 9,
            isPublicRoom = true
        ),
        ChatGroupEntity(
            id = "honey_cafe",
            name = "کافه عسل‌آباد",
            subtitle = "آرامش، شعر، موسیقی و گفتگوهای صمیمانه ☕🌙",
            rulesText = "۱. فضایی آرام برای صحبت‌های روزمره و معرفی آهنگ.\n۲. با ایموجی قلب به دوستانتان انرژی بدهید.",
            memberCount = 612,
            starsScore = 6480,
            category = "دوستانه",
            themeKey = "sky",
            isJoined = true,
            avatarId = 5,
            isPublicRoom = true
        ),
        ChatGroupEntity(
            id = "grp_arcade",
            name = "باشگاه حرفه‌ای مارپله",
            subtitle = "چالش‌های تاس و نقطه خط با جوایز طلایی 🎲",
            rulesText = "رقابت سالم و تشویق برندگان مهم‌ترین قانون ماست!",
            memberCount = 524,
            starsScore = 5910,
            category = "بازی",
            themeKey = "purple",
            isJoined = false,
            avatarId = 6,
            isPublicRoom = false
        ),
        ChatGroupEntity(
            id = "grp_art",
            name = "گالری رنگ‌های پاستلی",
            subtitle = "طراحی، عکاسی و حال‌وهوای هنری 🎨✨",
            rulesText = "ایده‌های خلاقانه و رنگارنگ خودتان را با جمع در میان بگذارید.",
            memberCount = 418,
            starsScore = 5120,
            category = "هنری",
            themeKey = "pink",
            isJoined = false,
            avatarId = 4,
            isPublicRoom = false
        ),
        ChatGroupEntity(
            id = "grp_vip",
            name = "خانواده سلطنتی VIP",
            subtitle = "دورهمی برترین‌های هفته و کلکسیونرهای الماس 💎",
            rulesText = "مخصوص ستاره‌های درخشان عسل‌آباد برای هماهنگی رویدادها.",
            memberCount = 290,
            starsScore = 8950,
            category = "ویژه",
            themeKey = "gold",
            isJoined = false,
            avatarId = 3,
            isPublicRoom = false
        ),
        ChatGroupEntity(
            id = "grp_riddle",
            name = "شب‌نشینی معما و کلمه",
            subtitle = "هر روز یک معمای تازه و جایزه سکه! 🧩",
            rulesText = "پاسخ معماها را بدون تقلب و با احترام بنویسید.",
            memberCount = 374,
            starsScore = 4780,
            category = "بازی",
            themeKey = "sky",
            isJoined = true,
            avatarId = 8,
            isPublicRoom = false
        )
    )

    val initialConversations: List<ConversationEntity> = run {
        val now = System.currentTimeMillis()
        listOf(
            ConversationEntity(
                id = "dm_1",
                peerName = "قلب من",
                peerAvatarId = 0,
                peerRole = "ویژه",
                isVerified = true,
                isOnline = true,
                cardStyle = "rose",
                lastMessage = "نفس منی شبت بخیر عزیزم ❤️",
                lastTime = "۲۱:۳۷",
                lastMillis = now - 60_000L * 8,
                unreadCount = 2,
                isFavorited = true,
                crownLevel = 3,
                affinityHearts = 128
            ),
            ConversationEntity(
                id = "dm_2",
                peerName = "نگار",
                peerAvatarId = 5,
                peerRole = "Lady",
                isVerified = false,
                isOnline = true,
                cardStyle = "mint",
                lastMessage = "چطوری خواهر؟ بریم یه دست سنگ کاغذ قیچی؟",
                lastTime = "۱۵:۴۶",
                lastMillis = now - 60_000L * 35,
                unreadCount = 1,
                isFavorited = true,
                crownLevel = 2,
                affinityHearts = 76
            ),
            ConversationEntity(
                id = "dm_3",
                peerName = "بات آباد",
                peerAvatarId = 2,
                peerRole = "راهنما",
                isVerified = true,
                isOnline = false,
                cardStyle = "mauve",
                lastMessage = "سلام! مأموریت روزانه‌ت آماده‌ست، یادت نره جایزه بگیری!",
                lastTime = "۰۹:۴۸",
                lastMillis = now - 60_000L * 120,
                unreadCount = 0,
                isFavorited = false,
                crownLevel = 1,
                affinityHearts = 45
            ),
            ConversationEntity(
                id = "dm_4",
                peerName = "آرمان",
                peerAvatarId = 1,
                peerRole = "قهرمان",
                isVerified = true,
                isOnline = true,
                cardStyle = "sky",
                lastMessage = "خوبی؟ دلم برای بازی مارپله تنگ شده!",
                lastTime = "۲۰:۱۲",
                lastMillis = now - 60_000L * 180,
                unreadCount = 0,
                isFavorited = false,
                crownLevel = 2,
                affinityHearts = 52
            ),
            ConversationEntity(
                id = "dm_5",
                peerName = "سینا",
                peerAvatarId = 6,
                peerRole = "دوست",
                isVerified = false,
                isOnline = false,
                cardStyle = "rose",
                lastMessage = "دمت گرم! عجب بردی توی نقطه خط آوردی!",
                lastTime = "۱۷:۵۵",
                lastMillis = now - 60_000L * 240,
                unreadCount = 0,
                isFavorited = false,
                crownLevel = 1,
                affinityHearts = 34
            )
        )
    }

    fun initialMessages(): List<RoomMessageEntity> {
        val base = System.currentTimeMillis() - 60_000L * 45
        return listOf(
            // Pink World public room (matches Screenshot 2 vibe!)
            RoomMessageEntity(roomId = "pink_world", senderName = "علی", senderAvatarId = 1, senderRole = "ستاره", isVerified = false, isMine = false, text = "چطوری؟ امشب دورهمی حسابی گرمه!", replyToSender = "پریا", replyToText = "چشم، الان میام 😂", bubbleStyle = "sky", timestampText = "۰۲:۴۲", timestampMillis = base + 1000, heartCount = 3, reactionEmoji = "❤️"),
            RoomMessageEntity(roomId = "pink_world", senderName = "پریا", senderAvatarId = 0, senderRole = "Lady", isVerified = true, isMine = false, text = "سلام به همه! چه پس‌زمینه صورتی قشنگی 🌸", bubbleStyle = "pink", timestampText = "۰۲:۴۳", timestampMillis = base + 2000, heartCount = 5, reactionEmoji = "⭐"),
            RoomMessageEntity(roomId = "pink_world", senderName = "پرستو ۲۶", senderAvatarId = 4, senderRole = "ویژه", isVerified = true, isMine = false, text = "دلم براتون تنگ شده بود، بریم بازی کنیم؟ 💜", bubbleStyle = "purple", timestampText = "۰۲:۴۴", timestampMillis = base + 3000, heartCount = 8, reactionEmoji = "👑"),
            RoomMessageEntity(roomId = "pink_world", senderName = "عسل", senderAvatarId = 3, senderRole = "دوست", isVerified = false, isMine = false, text = "ریکت بدید، تازه خواستم بیام یه کم صحبت کنیم 💕", bubbleStyle = "sky", timestampText = "۰۲:۴۶", timestampMillis = base + 4000, heartCount = 6, reactionEmoji = "❤️"),
            RoomMessageEntity(roomId = "pink_world", senderName = "دختر ناز", senderAvatarId = 5, senderRole = "ملکه", isVerified = false, isMine = false, text = "سلام دوستای مهربون عسل‌آباد! 🎀", bubbleStyle = "pink", timestampText = "۰۲:۴۸", timestampMillis = base + 5000, heartCount = 4, reactionEmoji = "👏"),
            RoomMessageEntity(roomId = "pink_world", senderName = "پینکی", senderAvatarId = 2, senderRole = "ستاره", isVerified = false, isMine = false, text = "هیچ شبی بی‌ستاره و بازی قشنگ نیست ✨", bubbleStyle = "purple", timestampText = "۰۲:۵۱", timestampMillis = base + 6000, heartCount = 7, reactionEmoji = "⭐"),

            // Royal Palace room
            RoomMessageEntity(roomId = "royal_palace", senderName = "شهریار", senderAvatarId = 9, senderRole = "سلطان", isVerified = true, isMine = false, text = "کی رکورد حدس عدد من رو می‌شکنه؟ توی ۴ حرکت حدس زدم! 👑", bubbleStyle = "gold", timestampText = "۱۹:۱۰", timestampMillis = base + 1000, heartCount = 9, reactionEmoji = "👑"),
            RoomMessageEntity(roomId = "royal_palace", senderName = "نیلوفر", senderAvatarId = 4, senderRole = "Lady", isVerified = false, isMine = false, text = "من تازه قاب الماس آبی رو از فروشگاه گرفتم، فوق‌العاده‌ست! 💎", bubbleStyle = "sky", timestampText = "۱۹:۱۲", timestampMillis = base + 2000, heartCount = 5),

            // Honey Cafe room
            RoomMessageEntity(roomId = "honey_cafe", senderName = "ماهان", senderAvatarId = 5, senderRole = "دوست", isVerified = false, isMine = false, text = "عصر بخیر دوستان! جای همه‌تون توی کافه خالیه ☕", bubbleStyle = "mint", timestampText = "۱۸:۰۵", timestampMillis = base + 1000, heartCount = 3),
            RoomMessageEntity(roomId = "honey_cafe", senderName = "سارا", senderAvatarId = 0, senderRole = "هنرمند", isVerified = true, isMine = false, text = "رنگ‌های غروب امروز دقیقاً شبیه دنیای صورتی عسل‌آباده 🌅", bubbleStyle = "pink", timestampText = "۱۸:۰۸", timestampMillis = base + 2000, heartCount = 6),

            // Private threads
            RoomMessageEntity(roomId = "dm_1", senderName = "قلب من", senderAvatarId = 0, senderRole = "ویژه", isVerified = true, isMine = false, text = "امروز کلی ستاره جمع کردی آفرین! 🌟", bubbleStyle = "pink", timestampText = "۲۱:۳۲", timestampMillis = base + 1000, heartCount = 2),
            RoomMessageEntity(roomId = "dm_1", senderName = "قلب من", senderAvatarId = 0, senderRole = "ویژه", isVerified = true, isMine = false, text = "نفس منی شبت بخیر عزیزم ❤️", bubbleStyle = "pink", timestampText = "۲۱:۳۷", timestampMillis = base + 2000, heartCount = 4),

            RoomMessageEntity(roomId = "dm_2", senderName = "نگار", senderAvatarId = 5, senderRole = "Lady", isVerified = false, isMine = false, text = "چطوری خواهر؟ بریم یه دست سنگ کاغذ قیچی؟", bubbleStyle = "mint", timestampText = "۱۵:۴۶", timestampMillis = base + 1000, heartCount = 1),
            RoomMessageEntity(roomId = "dm_3", senderName = "بات آباد", senderAvatarId = 2, senderRole = "راهنما", isVerified = true, isMine = false, text = "سلام! مأموریت روزانه‌ت آماده‌ست، یادت نره جایزه بگیری!", bubbleStyle = "purple", timestampText = "۰۹:۴۸", timestampMillis = base + 1000, heartCount = 1),
            RoomMessageEntity(roomId = "dm_4", senderName = "آرمان", senderAvatarId = 1, senderRole = "قهرمان", isVerified = true, isMine = false, text = "خوبی؟ دلم برای بازی مارپله تنگ شده!", bubbleStyle = "sky", timestampText = "۲۰:۱۲", timestampMillis = base + 1000, heartCount = 2),
            RoomMessageEntity(roomId = "dm_5", senderName = "سینا", senderAvatarId = 6, senderRole = "دوست", isVerified = false, isMine = false, text = "دمت گرم! عجب بردی توی نقطه خط آوردی!", bubbleStyle = "pink", timestampText = "۱۷:۵۵", timestampMillis = base + 1000, heartCount = 3),

            // Extra groups
            RoomMessageEntity(roomId = "grp_riddle", senderName = "کیان", senderAvatarId = 8, senderRole = "نابغه", isVerified = true, isMine = false, text = "معمای امروز: آن چیست که هم تاج دارد هم درخشش، اما شاه نیست؟ ✨", bubbleStyle = "sky", timestampText = "۱۴:۲۰", timestampMillis = base + 1000, heartCount = 5)
        )
    }

    val initialShopItems = listOf(
        // Diamond Store (virtual coin-to-diamond packs - compliant, no real money)
        ShopItemEntity("dia_pack_1", "بسته ۱۰ الماس درخشان", "تبدیل ۲۰۰ سکه به ۱۰ الماس آبی", "diamonds", 200, 0, "dia_10", false, "diamond"),
        ShopItemEntity("dia_pack_2", "بسته ۳۰ الماس سلطنتی", "تبدیل ۵۰۰ سکه به ۳۰ الماس آبی", "diamonds", 500, 0, "dia_30", false, "diamond"),
        ShopItemEntity("dia_pack_3", "صندوق ۶۵ الماس ویژه", "تبدیل ۱۰۰۰ سکه به ۶۵ الماس + هدیه XP", "diamonds", 1000, 0, "dia_65", false, "diamond"),

        // Virtual Gifts
        ShopItemEntity("gift_rose", "سبد گل رز صورتی", "افزایش +۲۵ قلب محبوبیت و +۴۰ امتیاز", "gift", 120, 0, "heart_25", false, "heart"),
        ShopItemEntity("gift_bear", "خرس عسلی تاجدار", "افزایش +۵۰ قلب محبوبیت و +۸۰ امتیاز", "gift", 240, 0, "heart_50", false, "gift"),
        ShopItemEntity("gift_diamond_box", "جعبه الماس جادویی", "دریافت +۱۵۰ امتیاز و +۳۵ قلب", "gift", 0, 12, "xp_150", false, "diamond"),

        // Crowns & Medals
        ShopItemEntity("crown_gold", "تاج طلایی کلاسیک", "تاج سه‌بعدی نگین‌دار سلطنتی", "crown", 0, 0, "gold", true, "crown"),
        ShopItemEntity("crown_sakura", "تاج پرنسس صورتی", "نگین طلا و درخشش ساکورا", "crown", 350, 0, "sakura", false, "crown"),
        ShopItemEntity("crown_diamond", "تاج الماس یخی", "تاج ویژه قهرمانان جدول", "crown", 0, 28, "diamond", false, "crown"),
        ShopItemEntity("crown_royal", "تاج بنفش کهکشانی", "تاجی با یاقوت بنفش سلطنتی", "crown", 650, 10, "royal", false, "crown"),
        ShopItemEntity("crown_emerald", "مدال و تاج زمردی", "درخشش سبز و طلایی ناب", "crown", 420, 0, "emerald", false, "crown"),

        // Avatar Outfits / Frames
        ShopItemEntity("frame_basic", "لباس مرواریدی ساده", "قاب تمیز و روشن برای شروع", "outfit", 0, 0, "basic", true, "circle"),
        ShopItemEntity("frame_sakura", "لباس نئون ساکورا", "هاله درخشان شکوفه‌های صورتی", "outfit", 300, 0, "sakura_glow", true, "flower"),
        ShopItemEntity("frame_gold", "شنل طلایی سلطنتی", "درخشش طلای خالص دور آواتار", "outfit", 480, 0, "gold_ring", false, "star"),
        ShopItemEntity("frame_diamond", "زره هاله الماس", "نور آبی یخی برای خاص‌ترین‌ها", "outfit", 0, 22, "diamond_halo", false, "diamond"),
        ShopItemEntity("frame_rainbow", "لباس رنگین‌کمان VIP", "ترکیب طلایی، صورتی و فیروزه‌ای", "outfit", 820, 15, "royal_rainbow", false, "sparkle"),
        ShopItemEntity("frame_mint", "لباس کریستال نعنایی", "آرامش آبی و سبز پاستلی", "outfit", 340, 0, "mint_crystal", false, "gem"),

        // Profile Backgrounds
        ShopItemEntity("bg_pastel", "پس‌زمینه پاستلی رویایی", "ابرهای صورتی، آبی و بنفش ملایم", "background", 0, 0, "pastel", true, "bg"),
        ShopItemEntity("bg_sakura", "پس‌زمینه قلعه ساکورا", "قصر فانتزی میان شکوفه‌های صورتی", "background", 320, 0, "sakura", false, "bg"),
        ShopItemEntity("bg_nebula", "پس‌زمینه کهکشان بنفش", "آسمان جادویی پرستاره شب", "background", 0, 15, "nebula", false, "bg"),

        // Chat Bubble Styles
        ShopItemEntity("bubble_pink", "حباب صورتی عسل", "حباب شیشه‌ای رز با خط سفید", "bubble", 0, 0, "pink", true, "chat"),
        ShopItemEntity("bubble_sky", "حباب آبی آسمانی", "ترکیب لطیف آبی و درخشش نوری", "bubble", 220, 0, "sky", false, "chat"),
        ShopItemEntity("bubble_purple", "حباب بنفش رویال", "حس لوکس و جادویی شبانه", "bubble", 280, 0, "purple", false, "chat"),
        ShopItemEntity("bubble_gold", "حباب طلایی ویژه", "حباب براق با حاشیه طلای گرم", "bubble", 0, 18, "gold", false, "chat"),
        ShopItemEntity("bubble_mint", "حباب نعنایی آرام", "رنگ پاستلی ملایم و دلنشین", "bubble", 260, 0, "mint", false, "chat")
    )

    val initialMissions = listOf(
        MissionEntity("m_chat_3", "گفتگوی شیرین", "۳ پیام جدید در چت عمومی یا خصوصی بفرست", "daily", 3, 1, 150, 5, 80, false, "chat"),
        MissionEntity("m_react_2", "انرژی قلبی", "به ۲ پیام دوستانت قلب یا واکنش بده", "daily", 2, 0, 100, 3, 50, false, "heart"),
        MissionEntity("m_game_1", "زمان بازی", "یک دست از بازی‌های عسل‌آباد را تمام کن", "daily", 1, 0, 200, 6, 100, false, "game"),
        MissionEntity("m_win_1", "قهرمان امروز", "در یکی از بازی‌های آرکید برنده شو", "daily", 1, 0, 250, 10, 140, false, "trophy"),
        MissionEntity("m_shop_1", "استایل سلطنتی", "یک آیتم جدید از فروشگاه بخر", "weekly", 1, 0, 300, 12, 160, false, "shop"),
        MissionEntity("m_group_1", "همراه جدید", "عضو یک گروه تازه‌ نفس شو یا گروه بساز", "weekly", 1, 0, 220, 8, 120, false, "group"),
        MissionEntity("m_gift_1", "هدیه مهربانی", "یک هدیه ویژه در چت خصوصی بفرست", "weekly", 1, 0, 260, 10, 130, false, "gift")
    )

    val initialLeaderboard = listOf(
        LeaderboardEntryEntity("lb_1", "پرنسس ساکورا", 0, "ملکه ماه", true, 2450, 4820, 195, "royal_rainbow", "sakura", false),
        LeaderboardEntryEntity("lb_2", "شهریار شب", 1, "سلطان بازی", true, 2180, 3910, 160, "diamond_halo", "diamond", false),
        LeaderboardEntryEntity("lb_3", "الماس آبی", 3, "افسانه", true, 1890, 3420, 142, "gold_ring", "royal", false),
        LeaderboardEntryEntity("lb_4", "آرمان قهرمان", 6, "حرفه‌ای", true, 1540, 2680, 98, "gold_ring", "gold", false),
        LeaderboardEntryEntity("lb_5", "پریا خانوم", 5, "Lady", true, 1290, 2310, 84, "sakura_glow", "sakura", false),
        LeaderboardEntryEntity("lb_6", "نگار مهربون", 4, "ستاره", false, 980, 1790, 72, "mint_crystal", "emerald", false),
        LeaderboardEntryEntity("lb_me", "ملکه عسل", 0, "شما", true, 720, 1250, 65, "sakura_glow", "gold", true),
        LeaderboardEntryEntity("lb_7", "سینا راکت", 7, "بازیکن", false, 640, 1120, 50, "basic", "gold", false),
        LeaderboardEntryEntity("lb_8", "کیان نابغه", 8, "معماگر", false, 560, 980, 42, "diamond_halo", "none", false),
        LeaderboardEntryEntity("lb_9", "پینکی عسل", 2, "دوست", false, 490, 850, 36, "sakura_glow", "none", false)
    )

    val botPublicReplies = listOf(
        "چه پیام قشنگی! موافقم 🌸",
        "ایول به این انرژی مثبت ✨",
        "راستی کسی پایه یک دست مارپله هست؟ 🎲",
        "خوش اومدی عزیز، دلمون برای پیامت تنگ شده بود 💖",
        "من الان از فروشگاه تاج جدید گرفتم خیلی جذاب شده! 👑",
        "عالی گفتی! یه قلب خوشگل تقدیم به تو ❤️"
    )

    val botPrivateReplies = listOf(
        "خیلی خوشحال شدم پیام دادی 💖 الان آنلاینم!",
        "چقدر باحالی تو 😄 بریم امتیاز جمع کنیم!",
        "ممنون عزیز، هر وقت پایه بودی یک دست بازی بزنیم 🎮",
        "بهترین دوستی که توی عسل‌آباد پیدا کردم تویی 🌟"
    )
}
