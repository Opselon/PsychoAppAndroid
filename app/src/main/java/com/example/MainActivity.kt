package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Reservation
import com.example.ui.NargesViewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MainScreen()
                }
            }
        }
    }
}

enum class AppTab(val title: String, val icon: ImageVector, val tag: String) {
    HOME("خانه", Icons.Default.Home, "tab_home"),
    SERVICES("خدمات", Icons.Default.Favorite, "tab_services"),
    TOOLS("بازی و ابزار", Icons.Default.Face, "tab_tools"),
    WORKSHOPS("کارگاه‌ها", Icons.Default.Star, "tab_workshops"),
    REVIEWS("نظرات", Icons.Default.ThumbUp, "tab_reviews"),
    BOOKING("رزرو نوبت", Icons.Default.DateRange, "tab_booking")
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: NargesViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = "https://i.ibb.co/zVTGzcR1/photo-2025-08-15-21-24-09.jpg",
                            contentDescription = "Narges Profile Mini",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            placeholder = painterResource(id = R.drawable.img_profile_avatar_1781993216888),
                            error = painterResource(id = R.drawable.img_profile_avatar_1781993216888)
                        )
                        Column {
                            Text(
                                text = "نرگس یزدان پناه",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "روانشناس متخصص کودک و نوجوان",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:09926551552")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.testTag("top_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Contact Narges",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                        label = { Text(text = tab.title, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) + slideInVertically(initialOffsetY = { 80 }) with
                        fadeOut(animationSpec = tween(300)) + slideOutVertically(targetOffsetY = { 80 })
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) { targetTab ->
            when (targetTab) {
                AppTab.HOME -> HomeScreen(viewModel) { selectedTab = AppTab.BOOKING }
                AppTab.SERVICES -> ServicesScreen(viewModel) { selectedTab = AppTab.BOOKING }
                AppTab.TOOLS -> ParentToolsScreen(viewModel) { notes ->
                    viewModel.updateBookingNotes(notes)
                    viewModel.acceptTerms(true)
                    selectedTab = AppTab.BOOKING
                    viewModel.openBookingSheet()
                }
                AppTab.WORKSHOPS -> WorkshopsScreen(viewModel)
                AppTab.REVIEWS -> ReviewsScreen(viewModel)
                AppTab.BOOKING -> BookingScreen(viewModel)
            }
        }
    }
}

// ==========================================
// 1. HOME TAB SCREEN
// ==========================================
@Composable
fun HomeScreen(viewModel: NargesViewModel, onNavigateToBook: () -> Unit) {
    val context = LocalContext.current
    var nameText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val fullName = "نرگس یزدان‌پناه"
        for (i in 1..fullName.length) {
            nameText = fullName.substring(0, i)
            delay(150)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AsyncImage(
                        model = "https://i.ibb.co/zVTGzcR1/photo-2025-08-15-21-24-09.jpg",
                        contentDescription = "Narges Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        placeholder = painterResource(id = R.drawable.img_profile_avatar_1781993216888),
                        error = painterResource(id = R.drawable.img_profile_avatar_1781993216888)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = nameText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = " |",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "روانشناس و درمانگر کودک و نوجوان",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "مبتنی بر بازیدرمانی و هنردرمانی مدرن",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))

                Text(
                    text = "ماموریت من، توانمندسازی والدین و کودکان برای ساختن آینده‌ای درخشان است. با تلفیق دانش روانشناسی مدرن و رویکردهای درمانی خلاق، فضایی امن برای رشد، حل چالش‌ها و شکوفایی استعدادهای منحصر به فرد هر کودک فراهم می‌کنم.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Justify,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onNavigateToBook,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_book_btn")
                    ) {
                        Icon(imageVector = Icons.Default.DateRange, contentDescription = "Book")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "رزرو نوبت", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:09926551552")
                            }
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_call_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = "Call")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "تماس تلفنی", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .widthIn(max = 600.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_psych_hero_1781993204098),
                    contentDescription = "Therapy environment",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                            )
                        )
                )
                Text(
                    text = "بازی‌درمانی و هنر‌درمانی؛ زبان گفتگوی صمیمی ما با کودک شما",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                )
            }
        }

        Text(
            text = "رویکردهای محوری کلینیک ما",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillarCard(
                title = "بازی‌درمانی",
                subtitle = "دنیای بازی کودکان",
                bgColor = Color(0xFFE8DEF8),
                textColor = Color(0xFF21005D),
                icon = Icons.Default.Favorite,
                modifier = Modifier.weight(1f)
            )

            PillarCard(
                title = "فرزندپروری",
                subtitle = "آموزش والدین آگاه",
                bgColor = Color(0xFFD0E4FF),
                textColor = Color(0xFF001D36),
                icon = Icons.Default.Face,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillarCard(
                title = "کارگاه‌ها",
                subtitle = "مدیریت خشم و اضطراب",
                bgColor = Color(0xFFFFDADA),
                textColor = Color(0xFF410002),
                icon = Icons.Default.Info,
                modifier = Modifier.weight(1f)
            )

            PillarCard(
                title = "چرا من؟",
                subtitle = "رویکرد علمی و متعهد",
                bgColor = Color(0xFFFFDCC0),
                textColor = Color(0xFF2F1500),
                icon = Icons.Default.Star,
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "طرح پیشنهادی و اقتصادی مراجعان",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "بسته ۴ جلسه‌ای استاندارد",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "۱,۶۰۰,۰۰۰ تومان (هر جلسه ۴۰۰ هزار)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onNavigateToBook) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Book standard pack",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // ADVANCED AI CHATBOT CARD - "Parenting Assistant Twin"
        val chatMessages by viewModel.chatMessages.collectAsState()
        val isChatLoading by viewModel.isChatLoading.collectAsState()
        var chatInputText by remember { mutableStateOf("") }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Chat Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "AI Assist",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مشاوره آنلاین هوشمند (دستیار خانم یزدان‌پناه)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "پاسخ سریع، آگاهانه و دلسوزانه به پرسش‌های والدگری شما",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                // Scrollable Chat Window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(8.dp)
                ) {
                    val messagesScrollState = rememberScrollState()
                    
                    // Automatically scroll to bottom when new messages arrive
                    LaunchedEffect(chatMessages.size) {
                        messagesScrollState.animateScrollTo(messagesScrollState.maxValue)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(messagesScrollState),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chatMessages.forEach { msg ->
                            val isUser = msg.isUser
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Card(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isUser) 16.dp else 2.dp,
                                        bottomEnd = if (isUser) 2.dp else 16.dp
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isUser) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        }
                                    ),
                                    modifier = Modifier.widthIn(max = 240.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isUser) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (isChatLoading) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.primary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "کمی تامل...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Chat Input box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInputText,
                        onValueChange = { chatInputText = it },
                        placeholder = { Text("مثال: لجبازی ناگهانی کودک...", style = MaterialTheme.typography.bodyMedium) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    FloatingActionButton(
                        onClick = {
                            if (chatInputText.isNotBlank()) {
                                viewModel.sendChatMessage(chatInputText)
                                chatInputText = ""
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Message",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. SERVICES TAB SCREEN
// ==========================================
@Composable
fun ServicesScreen(viewModel: NargesViewModel, onNavigateToBook: () -> Unit) {
    var selectedTabIdx by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TabRow(
            selectedTabIndex = selectedTabIdx,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTabIdx == 0,
                onClick = { selectedTabIdx = 0 },
                text = { Text("خدمات تخصصی ما", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIdx == 1,
                onClick = { selectedTabIdx = 1 },
                text = { Text("دیدگاه‌ها و رویکردها", fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedTabIdx == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(viewModel.services) { service ->
                    ServiceExpandableCard(service, onNavigateToBook)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PhilosophyCard(
                    title = "نگاه ما به ابعاد روانی کودک",
                    description = "باور ما این است که هر کودک یک جهان ناشناخته و کهکشان شگفت‌آور از عواطف و تخیلات است. ناهنجاری‌های رفتاری معمولاً صداهای یاری‌خواهی دنیای کودک غرق در استرس هستند. تلاش ما فهم عمیق این نداهاست."
                )

                PhilosophyCard(
                    title = "تنظیم اصولی سیستم عصبی مستقل",
                    description = "رویکرد اول کلینیک ما بر اساس تئوری احساس امنیت پایدار بنا شده است. سیستم عصبی که در حالت آرامش کامل باشد، قادر به پیوند فکری سالم، یادگیری سازنده و تغییر عادات خواهد بود."
                )

                PhilosophyCard(
                    title = "پذیرش احساسات فرزندپروری",
                    description = "تلاش منطقی ما بهبود خود‌سرزنشی والدین است. احساسات به هیچ عنوان مخل نیستند، آن‌ها هشدارهایی عالی برای گام‌های بعدی در تربیت خلاق فرزندان به حساب می‌آیند."
                )
            }
        }
    }
}

@Composable
fun ServiceExpandableCard(service: ProfessionalService, onNavigateToBook: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp)),
        onClick = { isExpanded = !isExpanded }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                    contentDescription = "Expand details",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = service.shortDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = service.detailedDesc,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Justify,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Text(
                        text = "دستاوردهای کلیدی:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    service.outcomes.forEach { outcome ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Check",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = outcome,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onNavigateToBook,
                        modifier = Modifier.fillMaxWidth().testTag("service_book_btn_${service.id}"),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text("رزرو این خدمت", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PhilosophyCard(title: String, description: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Justify,
                lineHeight = 22.sp
            )
        }
    }
}

// ==========================================
// 3. WORKSHOPS VIEW
// ==========================================
@Composable
fun WorkshopsScreen(viewModel: NargesViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "کارگاه‌های تعاملی و مهارتی",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        viewModel.workshops.forEach { workshop ->
            WorkshopCard(workshop)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "مزیت‌های کلیدی رویکرد ما",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        viewModel.whyMeReasons.forEach { reason ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = reason.title,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = reason.desc,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Justify,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun WorkshopCard(workshop: WorkshopItem) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = workshop.title,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )

                val badgeColor = when (workshop.isOpen) {
                    true -> Color(0xFF2ECC71)
                    false -> Color(0xFFE74C3C)
                    else -> Color(0xFF5DADE2)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(badgeColor.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = workshop.status,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "مخاطبین: ${workshop.audience}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "سطح: ${workshop.level}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

            Text(
                text = "سرفصل‌ها و پیام‌های محوری:",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )

            workshop.outcomes.forEach { outcome ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Check",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(text = outcome, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    if (workshop.isOpen == true || workshop.isOpen == null) {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:09926551552")
                        }
                        context.startActivity(intent)
                    } else {
                        Toast.makeText(context, "ظرفیت کارگاه به اتمام رسیده است.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50.dp),
                enabled = workshop.isOpen != false
            ) {
                Text(
                    text = when (workshop.isOpen) {
                        true -> "ارتباط تلفنی جهت ثبت‌نام"
                        false -> "ظرفیت به اتمام رسید"
                        else -> "پیش‌ثبت نام تلفنی"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PillarCard(
    title: String,
    subtitle: String,
    bgColor: Color,
    textColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = modifier.height(110.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(textColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = textColor, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, color = textColor, fontSize = 12.sp)
                Text(text = subtitle, color = textColor.copy(alpha = 0.7f), fontSize = 10.sp)
            }
        }
    }
}

// ==========================================
// 4. REVIEWS & FAQS TAB SCREEN
// ==========================================
@Composable
fun ReviewsScreen(viewModel: NargesViewModel) {
    var expandedFaqIdx by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "نظرات والدین و حامیان گرامی",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            viewModel.testimonials.forEach { review ->
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .height(180.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "« ${review.text} »",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Justify,
                            lineHeight = 18.sp,
                            maxLines = 5
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = review.author,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "متداول‌ترین سوالات شما",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        viewModel.faqs.forEachIndexed { idx, faq ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clickable { expandedFaqIdx = if (expandedFaqIdx == idx) -1 else idx }
                    .border(
                        BorderStroke(
                            1.dp,
                            if (expandedFaqIdx == idx) MaterialTheme.colorScheme.primary else Color.Transparent
                        ),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = faq.question,
                            fontWeight = FontWeight.Bold,
                            color = if (expandedFaqIdx == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(0.9f)
                        )
                        Icon(
                            imageVector = if (expandedFaqIdx == idx) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                            contentDescription = "Expand FAQ",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(0.1f)
                        )
                    }

                    AnimatedVisibility(visible = expandedFaqIdx == idx) {
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Justify,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. BOOKING & SECURE RESERVATIONS TAB (Reactive)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(viewModel: NargesViewModel) {
    val reservations by viewModel.reservations.collectAsState()
    val context = LocalContext.current

    // Observe data from NargesViewModel to match standard MVVM state streams
    val clientName by viewModel.clientName.collectAsState()
    val clientPhone by viewModel.clientPhone.collectAsState()
    val bookingNotes by viewModel.bookingNotes.collectAsState()
    val selectedPackage by viewModel.selectedPackage.collectAsState()
    val termsAccepted by viewModel.termsAccepted.collectAsState()

    var expandedSelectDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "درخواست مشاوره و ثبت نوبت",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "اطلاعات هویتی و نوع مشاوره",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = clientName,
                    onValueChange = { viewModel.updateClientName(it) },
                    label = { Text("نام و نام‌خانوادگی فرزند/والد") },
                    modifier = Modifier.fillMaxWidth().testTag("input_client_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { viewModel.updateClientPhone(it) },
                    label = { Text("شماره همراه معتبر تماس") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("input_phone"),
                    singleLine = true
                )

                ExposedDropdownMenuBox(
                    expanded = expandedSelectDropdown,
                    onExpandedChange = { expandedSelectDropdown = !expandedSelectDropdown },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedPackage,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("طرح مشاوره‌ای مورد نظر") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSelectDropdown) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSelectDropdown,
                        onDismissRequest = { expandedSelectDropdown = false }
                    ) {
                        viewModel.packages.forEach { pack ->
                            DropdownMenuItem(
                                text = { Text("${pack.title} - ${pack.price}") },
                                onClick = {
                                    viewModel.updateSelectedPackage("${pack.title} (${pack.price})")
                                    expandedSelectDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = bookingNotes,
                    onValueChange = { viewModel.updateBookingNotes(it) },
                    label = { Text("سن مراجع و یادداشت کوتاه از چالش") },
                    modifier = Modifier.fillMaxWidth().testTag("input_notes"),
                    maxLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = termsAccepted,
                        onCheckedChange = { viewModel.acceptTerms(it) },
                        modifier = Modifier.testTag("checkbox_accept_terms")
                    )
                    Text(
                        text = "منشور حقوق مراجع و بندهای مالی را خوانده و می‌پذیرم.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.clickable { viewModel.acceptTerms(!termsAccepted) }
                    )
                }

                Button(
                    onClick = {
                        if (clientName.isBlank() || clientPhone.isBlank()) {
                            Toast.makeText(context, "نام و تلفن همراه الزامی هستند.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (clientPhone.length < 8) {
                            Toast.makeText(context, "شماره همراه معتبر نیست.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        
                        viewModel.submitBooking()
                        // Since submitBooking in NargesViewModel resets values upon success:
                        Toast.makeText(context, "درخواست با موفقیت ثبت گردید. با شما تماس می‌گیریم.", Toast.LENGTH_LONG).show()
                    },
                    enabled = clientName.isNotBlank() && clientPhone.isNotBlank() && termsAccepted,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_booking_btn")
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Submit booking")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "ثبت نهایی درخواست نوبت", fontWeight = FontWeight.Bold)
                }
            }
        }

        AnimatedVisibility(visible = reservations.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "⏳ نوبت‌های ثبت‌شده محلی شما",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    reservations.forEach { res ->
                        BookingListItemRow(reservation = res) {
                            viewModel.cancelReservation(res.id)
                            Toast.makeText(context, "درخواست نوبت با موفقیت لغو شد.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        Text(
            text = "منشور حقوق مراجع و توافق‌نامه سطح خدمات",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 10.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ثبت هرگونه نوبت در برنامه به معنی مطالعه دقیق منشور و توافق کامل با تمامی بندها می‌باشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                viewModel.charterRules.forEachIndexed { i, rule ->
                    Text(
                        text = "● ${i + 1}. $rule",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BookingListItemRow(reservation: Reservation, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "نام مراجع: " + reservation.clientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(text = "تلفن: " + reservation.phoneNumber, style = MaterialTheme.typography.bodyMedium)
                Text(text = "طرح انتخابی: " + reservation.packageType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (reservation.notes.isNotBlank()) {
                    Text(text = "توضیح: " + reservation.notes, style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "لغو رزرو",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
