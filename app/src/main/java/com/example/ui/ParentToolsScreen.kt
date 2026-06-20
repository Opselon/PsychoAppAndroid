package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ParentToolsScreen(
    viewModel: NargesViewModel,
    onNavigateToBookWithNotes: (String) -> Unit
) {
    var activeSubTab by remember { mutableStateOf("quiz") } // "quiz", "games", "scripts"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming Introduction Banner
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Tools Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "جعبه‌ابزار دیجیتال والدگری آگاهانه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "مجموعه‌ای تعاملی از آزمون‌های ارزیابی، تمرین‌های هدفمند بازی‌درمانی خانگی و سناریوهای کلامی طلایی که به قلم خانم نرگس یزدان‌پناه جهت بهبود پیوند عاطفی شما با فرزند گرامی‌تان طراحی گردیده است.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Justify,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }

        // Segmented Sub-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val subTabs = listOf(
                "quiz" to "آزمون ارزیابی رفتاری",
                "games" to "بازی‌درمانی خانگی",
                "scripts" to "کدهای کلامی بحران"
            )

            subTabs.forEach { (key, title) ->
                val isSelected = activeSubTab == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                        .clickable { activeSubTab = key }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Divider(
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
            modifier = Modifier.widthIn(max = 600.dp)
        )

        // Sub-Tab Content Rendering
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            when (activeSubTab) {
                "quiz" -> BehavioralQuizSection(onNavigateToBookWithNotes)
                "games" -> HomeGamesSection()
                "scripts" -> CrisisScriptsSection()
            }
        }
    }
}

// ==========================================
// A. BEHAVIORAL QUIZ SECTION
// ==========================================
@Composable
fun BehavioralQuizSection(onNavigateToBookWithNotes: (String) -> Unit) {
    val questions = listOf(
        QuizQuestion(
            id = 1,
            text = "فرزند شما معمولاً هنگام عصبانیت شدید یا لجبازی چه واکنشی نشان می‌دهد؟",
            options = listOf(
                QuizOption("جیغ‌وداد کشیدن مکرر، پرتاب کردن اشیا و کوبیدن درها", 3),
                QuizOption("قهر کردن طولانی، گریه بی‌صدا و پناه بردن به تنهایی", 2),
                QuizOption("گفتگو با والدین یا آرام شدن تدریجی در آغوش آنها", 1)
            )
        ),
        QuizQuestion(
            id = 2,
            text = "واکنش و انطباق فرزندتان در هنگام جدا شدن از شما در مهد کودک، مدرسه یا کارهای خارج از خانه چیست؟",
            options = listOf(
                QuizOption("اضطراب و چسبیدن شدید به والدین به نحوی که قادر به رهاسازی نیست", 3),
                QuizOption("اندکی گریه و بی‌قراری گذرا ولی سریع با مربی و همسالان انس می‌گیرد", 2),
                QuizOption("بدون چالش حاد خداحافظی شاداب کرده و با انگیزه وارد محیط می‌شود", 1)
            )
        ),
        QuizQuestion(
            id = 3,
            text = "کودکتان به طور میانگین در روز چه مقدار از وسایل رسانه‌ای (موبایل، تبلت، تلویزیون) استفاده می‌کند؟",
            options = listOf(
                QuizOption("بیش از ۳ ساعت در روز بدون نظارت دقیق", 3),
                QuizOption("بین ۱ تا ۲ ساعت با حد و مرز توافقی", 2),
                QuizOption("کمتر از ۱ ساعت یا به صورت بسیار هدفمند و تعاملی تلقی می‌شود", 1)
            )
        ),
        QuizQuestion(
            id = 4,
            text = "واکنش کودک شما به ناکامی‌ها (مانند باختن در بازی‌های فکری یا پذیرفته نشدن خواسته‌اش) چیست؟",
            options = listOf(
                QuizOption("به هم ریختن چیدمان بازی، پرتاب کردن مهره‌ها یا اتهام تقلب مکرر به بقیه", 3),
                QuizOption("ابراز دلخوری شدید، اصرار به تغییر مجدد قوانین بازی به نفع خود", 2),
                QuizOption("پذیرش آرام شکست، خندیدن به روند بازی و درخواست دور مجدد", 1)
            )
        ),
        QuizQuestion(
            id = 5,
            text = "وضعیت روتین، کیفیت و مقاومت خواب فرزندتان چگونه است؟",
            options = listOf(
                QuizOption("سخت‌گیری ممتد در پذیرش ساعت خواب، کابوس‌های مکرر یا بیداری متناوب شبانه", 3),
                QuizOption("کمی لجبازی اولیه پیش از رفتن به رختخواب ولی خواب منظم و باکیفیت", 2),
                QuizOption("همراهی کامل با روتین خواب و خوابی عمیق و آسوده در ساعات مشخص", 1)
            )
        )
    )

    var currentQuestionIndex by remember { mutableStateOf(0) }
    val scores = remember { mutableStateListOf<Int>() }
    var isFinished by remember { mutableStateOf(false) }

    if (!isFinished) {
        val currentQuestion = questions[currentQuestionIndex]

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Progress Gauge Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سوال ${currentQuestionIndex + 1} از ${questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "پیشرفت آزمون",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LinearProgressIndicator(
                    progress = (currentQuestionIndex + 1) / questions.size.toFloat(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50.dp))
                )

                Spacer(modifier = Modifier.height(4.dp))

                // The Question Text
                Text(
                    text = currentQuestion.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 26.sp
                )

                // Selectable Answers Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentQuestion.options.forEachIndexed { index, option ->
                        Button(
                            onClick = {
                                scores.add(option.score)
                                if (currentQuestionIndex < questions.size - 1) {
                                    currentQuestionIndex++
                                } else {
                                    isFinished = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_${currentQuestion.id}_$index"),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = option.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Quiz Finished & Result Dashboard Rendered
        val totalScore = scores.sum()
        val resultDetails = when {
            totalScore >= 12 -> {
                QuizResultDetails(
                    level = "چالش‌های پررنگ هیجانی رفتاری (نیازمند مداخله بازی‌درمانی)",
                    color = MaterialTheme.colorScheme.error,
                    desc = "فرزند نازنین شما در حال گذر از طوفان‌های هیجانی نسبتاً پرتنشی است که ممکن است ناشی از ناپختگی مهارت‌های خودنظم‌دهی باشد. در این شرایط بازی‌های تخلیه خشم هم‌چون «حباب آرامش» و برقراری دلبستگی باکیفیت می‌تواند گام بلندی باشد. حضور درمانگر بازی‌درمانگر متخصص به عنوان تسریع‌کننده و معمار راه بسیار توصیه‌پذیر است.",
                    tips = listOf(
                        "روزانه حداقل ۱۵ دقیقه وقت طلایی بی‌قیدوشرط با او در بازی انفرادی سپری کنید.",
                        "هنگام فروپاشی بجای خاموش‌سازی کلامی، احساسش را نام‌گذاری کنید («عصبانی هستی...»).",
                        "یک جلسه تخصصی ارزیابی بازی‌درمانی ردیف نمایید."
                    ),
                    packageSuggestion = "بسته جامع ویژه"
                )
            }
            totalScore >= 8 -> {
                QuizResultDetails(
                    level = "سطح چالش متوسط الگوئی (نیازمند راهبردهای دلبستگی ایمن)",
                    color = Color(0xFFF2CC8F),
                    desc = "فرزند گرانقدر شما هم‌راستا با فرآیندهای طبیعی رشدی، گاه با چالش‌های لجبازی یا اضطراب مواجه می‌شود که با اصلاحات ملایم فرزندپروری و ثبات قدم والدین در مرزگذاری مهربانانه رفع می‌گردد. استفاده از تمرینات «تلفن جادویی دلبستگی» برای افزایش سطح دلبستگی به شکل خانوادگی مفید خواهد بود.",
                    tips = listOf(
                        "حد و مرزهای واضح غیر هیجانی ایجاد کنید و خودتان نیز پایبند بمانید.",
                        "محرک‌های رسانه‌ای را تا زمان تعادل رفتاری به ۱ ساعت تقلیل دهید.",
                        "از کدهای کلامی آرامش‌بخش استفاده کنید."
                    ),
                    packageSuggestion = "بسته استاندارد"
                )
            }
            else -> {
                QuizResultDetails(
                    level = "دلبستگی پایدار، تعامل ایمن و بلوغ به نسبت عالی رشدی",
                    color = MaterialTheme.colorScheme.primary,
                    desc = "به شما تبریک می‌گوییم! اصول فرزندپروری آگاهانه در تعاملات شما به نیکی نمایانگر است. فرزند شما از ظرفیت عالی در مهار تکانه‌ها و تنظیم عواطف متناسب با سن برخوردار می‌باشد. تداوم ریتم صمیمانه و بازی‌های گروهی هیجان‌انگیز ضامن تقویت روزافزون این بستر تاب‌آوری خواهد شد.",
                    tips = listOf(
                        "بازی‌های کارکرد اجرایی مغزی مثل «مجسمه موزیکال» را بازی کنید تا تمرکز چندبرابر شود.",
                        "خلاقیت و ابزار‌های اکتشافی او را بسترسازی نمایید.",
                        "به کتاب‌خوانی اشتراکی ادامه دهید."
                    ),
                    packageSuggestion = "جلسه تکی"
                )
            }
        }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Score Circular Indicator
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "نتیجه سنجش بالینی خودارزیابی رفتاری",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(resultDetails.color.copy(alpha = 0.15f), CircleShape)
                            .border(3.dp, resultDetails.color, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$totalScore",
                                style = MaterialTheme.typography.headlineLarge,
                                color = resultDetails.color,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "امتیاز کل از ۱۵",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Level Tag
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(resultDetails.color.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = resultDetails.level,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = resultDetails.color,
                        textAlign = TextAlign.Center
                    )
                }

                // Description
                Text(
                    text = resultDetails.desc,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Justify,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                // Structured Gold Recommendations
                Text(
                    text = "🌟 سه توصیه فوری خانم یزدان‌پناه برای شما:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    resultDetails.tips.forEach { tip ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Tip",
                                tint = resultDetails.color,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(top = 2.dp)
                            )
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Action Call - Connect results directly to booking tab
                Button(
                    onClick = {
                        val referralNotes = "سلام خانم یزدان‌پناه، من خودارزیابی سریع دیجیتال را تکمیل کردم. امتیاز فرزندم $totalScore از ۱۵ (در سطح ${resultDetails.level}) برآورد شد. ترجیح می‌دهم قرار ارزیابی بازی‌درمانی و بررسی جامع تشکیل دهم."
                        onNavigateToBookWithNotes(referralNotes)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = resultDetails.color),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_action_book_btn")
                ) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = "Booking")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ارسال نتایج به روانشناس و رزرو جلسه نوبت",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        currentQuestionIndex = 0
                        scores.clear()
                        isFinished = false
                    },
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "شروع مجدد آزمون", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// B. HOME PLAY THERAPY EXERCISES SECTION
// ==========================================
@Composable
fun HomeGamesSection() {
    val games = listOf(
        HomeGame(
            title = "۱. بازی حباب‌آرامش",
            objective = "کنترل خشم ناگهانی، خودتنظیمی هیجانی و تنشن‌زدایی عصبی",
            materials = "یک ظرف آب‌صابون و یک نی حباب‌ساز ساده",
            instructions = "فرآیند خشم را مثل بادِ داغ داخل بدن تشبیه کنید. به کودک یاد بدهید احساس خشم را به صورت یک دم عمیق فرو برده و با فوت بسیار نرم، صبورانه و با طمأنینه به شکل حباب خارج کند. فوت کردن سریع و شدید حباب‌ها را می‌ترکاند و کودک باید یاد بگیرد جریان بازدم را به آرامی کنترل کند. تماشای صعود حباب‌ها باعث آرامش عضلات چشم و ضربان قلب می‌گردد.",
            tipOfNarges = "حضور فعالانه و مسابقه نرم شما در خنده مکرر و همزمان کودک، پیوند ایمنی‌ساز فوق‌العاده‌ای ایجاد می‌دارد."
        ),
        HomeGame(
            title = "۲. بازی تلفن جادویی دلبستگی",
            objective = "درمان اضطراب جدایی، ترس از مهد/مدرسه و پایداری حضور والد در ذهن",
            materials = "دو عدد لیوان کاغذی متصل با یک نخِ ضخیم سه متری",
            instructions = "در دو جای مختلف خانه مستقر شوید به نحوی که یکدیگر را عینی نبینید ولی صدای تلفنی مبادله شود. از نخ صوتی استفاده کنید. نقش پیام‌آور بازی کنید. بگویید: «صدای منو از پشت دیوار احساس می‌کنی؟ دستت رو روی نخ بذار، هر تپی که به کار میره عشق منه که داره حرکت می‌کنه.» این فانتزی ماندگاری ذهنی والد غایب را به اوج ایمنی می‌رساند.",
            tipOfNarges = "طی رفتارهای واقعی جدایی، نخ نامرئی عاطفی را به نیکی یادآوری کنید."
        ),
        HomeGame(
            title = "۳. بازی معمار مجسمه موزیکال",
            objective = "تقویت تمرکز، مهار بیش‌فعالی رفتاری و کنترل تکانه و دستورپذیری",
            materials = "یک آهنگ ریتمیک شاد به انتخاب کودک",
            instructions = "موسیقی شاد را پخش کنید و با کودک رقص و پایکوبی هیجانی راه بیندازید. به صورت ناگهانی دکمه توقف (Pause) را بفشارید. کودک و شما باید عیناً در همان فیگور آخر به صورت مجسمه چند ثانیه ثابت بمانید بدون هیچ لرزشی. این چالش سیستم ترمز مغز پیش‌پیشانی کودک را تقویت می‌نماید.",
            tipOfNarges = "خندیدن در مجسمه امتیاز مثبت دارد ولی لرزیدن خیر. هیجان این بازی پله‌ای به سوی خودکنترلی است."
        )
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("home_games_list")
    ) {
        games.forEach { game ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = "Objective", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "هدف درمانی: ${game.objective}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Build, contentDescription = "Materials", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "وسایل کارخواست: ${game.materials}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f))

                    Text(
                        text = "دستورالعمل اجرایی:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = game.instructions,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Justify,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "💡 نظر خانم یزدان‌پناه: ${game.tipOfNarges}",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// C. CRISIS GOLD WORKBOOKS / SCRIPTS
// ==========================================
@Composable
fun CrisisScriptsSection() {
    val scripts = listOf(
        CrisisScript(
            scenario = "۱. امتناع ناگهانی از مسواک زدن، لجبازی‌های شبانی روتین",
            psychology = "تمایل به خودمختاری و استقلال در انتخاب‌ها. کودک دستورات کلامی خشک را تهدیدی برای آزادی عمل نوپای خود می‌پندارد.",
            scriptFormula = "«بین مسواک زدن با عروسک خرگوش یا مسواک زدن به صورت مسابقه دو، ترجیح تو روی کدومه؟» یا «می‌دونم خوابت میاد و مسواک سردت می‌کنه، دوست داری کی اول روی صندلی بایسته؟ تو یا من؟»",
            method = "رویکرد حق انتخاب کنترل‌شده (Controlled Choice). ارائه دو گزینه که هردو به هدف مطلوب روانه می‌شود."
        ),
        CrisisScript(
            scenario = "۲. جیغ زدن در فروشگاه برای تقاضای خرید فوری یک اسباب‌بازی",
            psychology = "ضعف در غلبه بر ناکامی (Frustration Tolerance) و تمایل به آزمایش بازخورد هیستریک مراجع عمومی والدین.",
            scriptFormula = "«خیلی سخته که اون اسباب‌بازی قرمز قشنگ رو می‌بینی ولی الان در لیست خرید امروزمون جاش نیست. عصبانی هستی و می‌تونی دست هم را محکم فشار بدی. بیا ببریمش توی دفترچه آرزوهامون ثبتش کنیم.»",
            method = "اعتباربخشی به احساس بدون تسلیم زانو زدن در مرزگذاری فیزیکی."
        ),
        CrisisScript(
            scenario = "۳. پرتاب کردن اشیا و کتاب‌ها هنگام عصبانیت و خشم متکثر",
            psychology = "عدم تعادل فیزیکی سیستم حرکتی در هنگام ترشح کورتیزول. مغز غریزی به سرعت سیگنال پرتاب به دست ارسال می‌کند.",
            scriptFormula = "«پرتاب عصبانی صدمه زننده است و کتاب‌ها دردشون می‌گیره. احساس خشمت قوی شد، بیا این بالش نرم تخلیه خشم رو به دیوار پرت کن یا با هم پاهامون را محکم روی این بالش بگذاریم تا بادش بره!»",
            method = "تعدیل کانال تخلیه هیجانی بجای سرکوب عارضه طبیعی تنش خونی."
        ),
        CrisisScript(
            scenario = "۴. تماشای بی‌رویه مانیتور و امتناع از خاموش‌سازی دستگاه",
            psychology = "تاثیر دوپامین حاد دیجیتال بر سنسورهای پاداش مغزی. گذار از تصویر زنده به خلاء فیزیکی سخت جلوه می‌کند.",
            scriptFormula = "«حس غرق شدن توی فیلم عالیه! ۵ دقیقه جادویی تا خاموشی وقت داری. تیک‌تاک ساعت رو کوک می‌کنیم. وقتی زنگ زد مسابقه میدیم برای ساخت قلعه لوگویی!»",
            method = "عبور انتقالی تسهیل شده به بازی فیزیکی رقیب، هماهنگ با پیش‌هشدار."
        )
    )

    var expandedIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("crisis_scripts_list")
    ) {
        scripts.forEachIndexed { index, script ->
            val isExpanded = expandedIndex == index
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isExpanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedIndex = if (isExpanded) null else index }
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
                            text = script.scenario,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Toggle Scenario",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (isExpanded) {
                        Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "🧠 ریشه‌یابی و تحلیل روانشناختی:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = script.psychology,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "💬 دیالوگ طلایی خانم یزدان‌پناه (عیناً بگویید):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = script.scriptFormula,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    lineHeight = 22.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "🛡️ تکنیک درمانی محوری: ${script.method}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// Data structures
data class QuizQuestion(
    val id: Int,
    val text: String,
    val options: List<QuizOption>
)

data class QuizOption(
    val text: String,
    val score: Int
)

data class QuizResultDetails(
    val level: String,
    val color: Color,
    val desc: String,
    val tips: List<String>,
    val packageSuggestion: String
)

data class HomeGame(
    val title: String,
    val objective: String,
    val materials: String,
    val instructions: String,
    val tipOfNarges: String
)

data class CrisisScript(
    val scenario: String,
    val psychology: String,
    val scriptFormula: String,
    val method: String
)
