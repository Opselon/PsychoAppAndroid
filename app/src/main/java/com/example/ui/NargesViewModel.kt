package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Reservation
import com.example.data.ReservationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NargesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReservationRepository
    private val _reservations = MutableStateFlow<List<Reservation>>(emptyList())
    val reservations: StateFlow<List<Reservation>> = _reservations.asStateFlow()

    // AI Chat Bot State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                "سلام! من دستیار هوشمند خانم نرگس یزدان‌پناه (روانشناس متخصص کودک و نوجوان) هستم. رویکرد ما بر پایه بازی‌درمانی (Play Therapy)، فرزندپروری آگاهانه و تقویت پیوند والد-فرزند است. چطور می‌توانم در تربیت فرزند یا چالش‌های رفتاری کودکتان به شما کمک کنم؟ 🌱",
                isUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(text, isUser = true)
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                val apiContents = _chatMessages.value.map { msg ->
                    com.example.api.Content(
                        parts = listOf(com.example.api.Part(text = msg.text)),
                        role = if (msg.isUser) "user" else "model"
                    )
                }

                val systemPrompt = """
                    You are Narges Yazdanpanah's professional AI Twin assistant (دستیار هوشمند نرگس یزدان‌پناه - روانشناس متخصص کودک و نوجوان).
                    Narges Yazdanpanah is a child and teenage therapist specializing in play-therapy, art-therapy, and conscious parenting.
                    Speak with an exceptionally warm, kind, caring, professional, reassuring and supportive Persian voice (زبان فارسی بسیار مهربان، دلسوز، آرامش‌بخش و تخصصی).
                    Make all answers highly actionable, science-based, and practical for parents. Focus on Attachment theory, Emotional Regulation, Gentle Discipline, and understanding child psychology.
                    At the end of your response, gently remind them they can easily book a booking session with Narges Yazdanpanah using the 'رزرو نوبت' tab in this app if they want a personalized 1-on-1 consultation or play therapy session.
                    Keep responses concise and empathetic (under 180 words).
                """.trimIndent()

                val request = com.example.api.GenerateContentRequest(
                    contents = apiContents,
                    systemInstruction = com.example.api.Content(
                        parts = listOf(com.example.api.Part(text = systemPrompt)),
                        role = "user"
                    )
                )

                val response = com.example.api.GeminiClient.service.generateContent(apiKey, request)
                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "عذرخواهی می‌کنم، پاسخ مناسبی دریافت نشد. لطفماً دوباره تلاش فرمایید."

                _chatMessages.value = _chatMessages.value + ChatMessage(reply, isUser = false)
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    "همراه گرامی، در ارتباط با هوش مصنوعی خطایی رخ داد. لطفاً فیلترشکن یا اتصال اینترنت خود را مجدداً متصل نموده و پیام گرانقدرتان را تکرار کنید.",
                    isUser = false
                )
            } finally {
                _isChatLoading.value = false
            }
        }
    }


    // UI Tab State: "home", "approach", "services", "workshops", "why_me", "reservations", "faq_reviews"
    private val _currentTab = MutableStateFlow("home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Form states
    private val _clientName = MutableStateFlow("")
    val clientName: StateFlow<String> = _clientName.asStateFlow()

    private val _clientPhone = MutableStateFlow("")
    val clientPhone: StateFlow<String> = _clientPhone.asStateFlow()

    private val _bookingNotes = MutableStateFlow("")
    val bookingNotes: StateFlow<String> = _bookingNotes.asStateFlow()

    private val _selectedPackage = MutableStateFlow("جلسه تکی")
    val selectedPackage: StateFlow<String> = _selectedPackage.asStateFlow()

    // Dialog state controllers
    private val _isBookingSheetOpen = MutableStateFlow(false)
    val isBookingSheetOpen: StateFlow<Boolean> = _isBookingSheetOpen.asStateFlow()

    private val _isTermsDialogOpen = MutableStateFlow(false)
    val isTermsDialogOpen: StateFlow<Boolean> = _isTermsDialogOpen.asStateFlow()

    private val _termsAccepted = MutableStateFlow(false)
    val termsAccepted: StateFlow<Boolean> = _termsAccepted.asStateFlow()

    private val _bookingSuccessMessage = MutableStateFlow<String?>(null)
    val bookingSuccessMessage: StateFlow<String?> = _bookingSuccessMessage.asStateFlow()

    // Popup Detail targets (Int? or String?)
    private val _activeServiceDetail = MutableStateFlow<Int?>(null) // 1, 2, 3
    val activeServiceDetail: StateFlow<Int?> = _activeServiceDetail.asStateFlow()

    private val _activeWorkshopDetail = MutableStateFlow<Int?>(null) // 1, 2, 3
    val activeWorkshopDetail: StateFlow<Int?> = _activeWorkshopDetail.asStateFlow()

    private val _activePhilosophyDetail = MutableStateFlow(false)
    val activePhilosophyDetail: StateFlow<Boolean> = _activePhilosophyDetail.asStateFlow()

    // FAQ Accordion State
    private val _expandedFaqIndices = MutableStateFlow<Set<Int>>(emptySet())
    val expandedFaqIndices: StateFlow<Set<Int>> = _expandedFaqIndices.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.reservationDao()
        repository = ReservationRepository(dao)

        viewModelScope.launch {
            repository.allReservations.collectLatest { list ->
                _reservations.value = list
            }
        }
    }

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    fun updateClientName(name: String) {
        _clientName.value = name
    }

    fun updateClientPhone(phone: String) {
        _clientPhone.value = phone
    }

    fun updateBookingNotes(notes: String) {
        _bookingNotes.value = notes
    }

    fun updateSelectedPackage(pkg: String) {
        _selectedPackage.value = pkg
    }

    fun openBookingSheet(packageName: String? = null) {
        if (packageName != null) {
            _selectedPackage.value = packageName
        }
        _isBookingSheetOpen.value = true
        _bookingSuccessMessage.value = null
    }

    fun closeBookingSheet() {
        _isBookingSheetOpen.value = false
    }

    fun openTermsDialog() {
        _isTermsDialogOpen.value = true
    }

    fun closeTermsDialog() {
        _isTermsDialogOpen.value = false
    }

    fun acceptTerms(accepted: Boolean) {
        _termsAccepted.value = accepted
    }

    fun toggleFaq(index: Int) {
        val currentSet = _expandedFaqIndices.value
        _expandedFaqIndices.value = if (currentSet.contains(index)) {
            currentSet - index
        } else {
            currentSet + index
        }
    }

    fun openServiceDetail(serviceId: Int?) {
        _activeServiceDetail.value = serviceId
    }

    fun openWorkshopDetail(workshopId: Int?) {
        _activeWorkshopDetail.value = workshopId
    }

    fun togglePhilosophyDetail(show: Boolean) {
        _activePhilosophyDetail.value = show
    }

    fun submitBooking() {
        if (_clientName.value.isBlank() || _clientPhone.value.isBlank()) {
            _bookingSuccessMessage.value = "لطفاً نام و شماره تماس خود را وارد کنید."
            return
        }
        if (!_termsAccepted.value) {
            _bookingSuccessMessage.value = "جهت رزرو، مطالعه و پذیرش منشور حقوق مراجع الزامی است."
            return
        }

        viewModelScope.launch {
            repository.insert(
                Reservation(
                    clientName = _clientName.value,
                    phoneNumber = _clientPhone.value,
                    notes = _bookingNotes.value,
                    packageType = _selectedPackage.value
                )
            )
            _bookingSuccessMessage.value = "درخواست شما با موفقیت ثبت شد. به‌زودی با شما تماس خواهیم گرفت."
            // Reset inputs
            _clientName.value = ""
            _clientPhone.value = ""
            _bookingNotes.value = ""
        }
    }

    fun cancelReservation(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    // Static structures matching Persian resume data
    val packages = listOf(
        PricingPackage(
            id = "single",
            title = "جلسه تکی",
            price = "۴۵۰,۰۰۰ تومان",
            period = "برای هر جلسه ۴۵ دقیقه‌ای",
            description = "مشاوره فردی کودک یا نوجوان",
            benefits = listOf("مناسب برای شروع فرآیند و ارزیابی عمیق اولیه", "اتاق درمان تخصصی مجهز به بازیدرمانی")
        ),
        PricingPackage(
            id = "standard",
            title = "بسته استاندارد",
            price = "۱,۶۰۰,۰۰۰ تومان",
            period = "بسته ۴ جلسه‌ای (هر جلسه ۴۰۰ هزار)",
            description = "برنامه‌ریزی درمانی مستمر و تخفیف ویژه",
            benefits = listOf("صرفه‌جویی ۲۰۰ هزار تومانی در کل دوره", "پشتیبانی محدود و هدایت‌شده بین جلسات", "برنامه‌ریزی گام‌به‌گام اصلاح رفتاری")
        ),
        PricingPackage(
            id = "comprehensive",
            title = "بسته جامع ویژه",
            price = "۲,۸۰۰,۰۰۰ تومان",
            period = "۶ جلسه کودک + ۱ جلسه والدین",
            description = "قوی‌ترین پکیج مداخله با پشتیبانی والد",
            benefits = listOf("شامل تمامی ویژگی‌های طرح استاندارد", "۱ جلسه مشاوره اختصاصی کامل با والدین", "اولویت در تعیین زمان جلسات هفتگی")
        )
    )

    val services = listOf(
        ProfessionalService(
            id = "child",
            title = "مشاوره تخصصی کودک و نوجوان",
            shortDesc = "جلسات فردی بر پایه بازیدرمانی و هنردرمانی جهت ورود خلاقانه به دنیای درونی کودک و تقویت عزت نفس.",
            detailedDesc = "در این جلسات با ایجاد محیطی امن و بدون قضاوت، درمان آغاز می‌شود. از آنجا که کودکان دنیای درون خود را با بازی و هنر توصیف می‌کنند، از به‌روزترین متدهای روز دنیا برای درمان بهره می‌بریم.",
            outcomes = listOf(
                "ارزیابی و ریشه‌یابی ترس‌ها و تیک‌ها",
                "افزایش اثربخش مهارت‌های اجتماعی",
                "مدیریت اصولی اضطراب و خشم‌های ناگهانی",
                "تقویت اساسی اعتماد به نفس و خودباوری"
            )
        ),
        ProfessionalService(
            id = "parenting",
            title = "فرزندپروری آگاهانه",
            shortDesc = "ارائه راهکارهای علمی-عملی به والدین برای هدایت رفتاری آگاهانه و ساخت محیط خانگی آرام.",
            detailedDesc = "طراحی‌شده برای تمام والدینی که به اصول تربیتی آگاهانه علاقه دارند. در این فرآیند الگوهای قدیمی تکرار شونده را شکسته و روش‌های نوین را جایگزین می‌کنیم.",
            outcomes = listOf(
                "یادگیری کاربردی تکنیک‌های ارتباط موثر بدون خشونت (NVC)",
                "اصول و شیوه‌های تعیین حد و مرزهای سالم برای فرزند",
                "شناخت مراحل رشد و روانشناسی تحولی کودک",
                "مدیریت هیجانات و پاسخ‌های آگاهانه والدین"
            )
        ),
        ProfessionalService(
            id = "parent_consultation",
            title = "مشاوره اختصاصی والدین",
            shortDesc = "جلسات خصوصی با والدین برای تمرکز بر نیازهای خاص خانواده، ارائه بازخورد در مورد روند پیشرفت کودک و دریافت پشتیبانی مستمر.",
            detailedDesc = "هدف، ایجاد فضایی امن برای والدین است تا دغدغه‌های خود را مطرح کرده، راهکارهای متناسب با ساختار خانواده خود را دریافت کنند و برای اجرای آن‌ها پشتیبانی شوند.",
            outcomes = listOf(
                "دریافت راهکارهای اختصاصی متناسب با خانواده",
                "ایجاد هماهنگی عالی بین تربیتی والدین",
                "کمک به حل ریشه‌ای تعارضات والد و فرزندی",
                "پاسخ‌دهی دقیق به دغدغه‌ها و نگرانی‌های شخصی"
            )
        )
    )

    val whyMeReasons = listOf(
        WhyMeItem(
            title = "رویکرد خلاق‌محور و مبتنی بر بازی",
            desc = "کودکان با کلمات بزرگسازان صحبت نمی‌کنند؛ زبان آن‌ها بازی است. استفاده تخصصی از بازی‌درمانی (Play Therapy) و هنردرمانی، درگاه ورود من به دنیای افکار و احساسات کودک شماست تا چالش‌ها را در یک فضای آرام و دوستانه بررسی و برطرف کنیم."
        ),
        WhyMeItem(
            title = "تمرکز اساسی بر توانمندسازی والدین",
            desc = "باور قلبی من این است که پایداری هیچ درمانی بدون آگاهی و تغییر در محیط خانه تضمین نمی‌شود. در مطب من، والدین به عنوان محوری‌ترین عامل تغییر، مجهز به ابزارها و تکنیک‌های کارآمد تربیتی خواهند شد."
        ),
        WhyMeItem(
            title = "علم‌مدار، شواهدمحور و متعهد به آموزش مستمر",
            desc = "تمام برنامه‌ها و مداخلات درمانی بر پایه به‌روزترین پژوهش‌های دلبستگی، عصب‌روانشناختی کودک و رویکرد شناختی-رفتاری (CBT) پایه ریزی شده تا بالاترین ضریب اثربخشی علمی ایجاد شود."
        )
    )

    val workshops = listOf(
        WorkshopItem(
            title = "کارگاه جامع مدیریت خشم کودک",
            audience = "والدین کودکان ۳ تا ۱۰ سال",
            level = "مقدماتی تا متوسط",
            status = "ثبت‌نام باز است",
            isOpen = true,
            outcomes = listOf("شناخت ریشه‌های فیزیولوژیک خشم", "تکنیک‌های تنظیم سیستم عصبی در لحظه", "بهبود رابطه والد-کودک به وسیله همدلی")
        ),
        WorkshopItem(
            title = "مدرسه اعتماد به نفس نوجوانان",
            audience = "نوجوانان ۱۲ تا ۱۷ سال",
            level = "تمام سطوح مهارت",
            status = "ظرفیت تکمیل شد",
            isOpen = false,
            outcomes = listOf("تقویت هویت فردی و عزت نفس عمیق", "کسب شهامت در مهارت دوست‌داشتنی نه گفتن", "مقابله اصولی با فشارهای همسالان")
        ),
        WorkshopItem(
            title = "کارگاه اضطراب جدایی در کودکان",
            audience = "والدین کودکان ۲ تا ۷ سال",
            level = "ویژه والدین",
            status = "به‌زودی برگزار می‌شود",
            isOpen = null,
            outcomes = listOf("ساخت دلبستگی ایمن پایدار", "راهکارهای علمی کاهش گریه‌ها و استرس‌ها", "تسهیل فرآیند استقلال در ورود به مهد/مدرسه")
        )
    )

    val testimonials = listOf(
        TestimonialItem(
            author = "پدر نوید",
            text = "پسرم در مورد مسائل مربوط به خوانندگی و صداسازی بسیار با استعداد بود. با ایجاد یک فضای امن و صمیمی برای فرزندمان، تونستیم این مشکل رو به خوبی مدیریت کنیم."
        ),
        TestimonialItem(
            author = "مادر حسام",
            text = "چالش‌های دوران بلوغ پسرمون واقعا ما رو نگران کرده بود. با راهنمایی‌های دلسوزانه و تخصصی خانم یزدان‌پناه، تونستیم این مشکل رو به خوبی مدیریت کنیم. واقعا سپاسگزاریم."
        ),
        TestimonialItem(
            author = "پدر آوا",
            text = "اضطراب جدایی دخترم به قدری شدید بود که مهدکودک رفتن براش کابوس بود. به کمک تکنیک‌های بازی‌درمانی و صبوری عالی خانم یزدان‌پناه، فرزندم الان خیلی شاداب‌تر شده."
        ),
        TestimonialItem(
            author = "خانواده صادقی",
            text = "دعواهای مداوم بین بچه‌ها آرامش خونه رو از بین برده بود. از طریق جلسات فرزندپروری بسیار مفیدی که داشتیم، رابطه‌مون با فرزندانمون خیلی عمیق‌تر و بهتر شد."
        ),
        TestimonialItem(
            author = "مادر کیان",
            text = "کمبود اعتماد به نفس پسرم روی تمام جنبه‌های زندگیش اثر گذاشته بود. با روش‌های نوین خانم یزدان‌پناه، تغییر در رفتار و صحبت کردن او از همان جلسات اول چشمگیر بود."
        )
    )

    val faqs = listOf(
        FaqItem(
            question = "چگونه برای فرزندم وقت مشاوره بگیرم؟",
            answer = "شما می‌توانید به راحتی از بخش «پذیرش و رزرو سریع» در همین اپلیکیشن، نام و شماره تماس خود را ثبت کنید. ما در سریع‌ترین زمان ممکن برای هماهنگی نوبت با شما تماس خواهیم گرفت. همچنین شماره تماس مستقیم ما همیشه فعال است."
        ),
        FaqItem(
            question = "اولین جلسه مشاوره به چه صورت است؟",
            answer = "اولین جلسه مشاوره اختصاص به ارزیابی دارد. ترجیح بر این است که والد حضور داشته باشد تا ابعاد چالش، سوابق تحولی و محیط خانوادگی را بررسی کنیم و یک نقشه راه واضح و گام‌به‌گام را بچینیم."
        ),
        FaqItem(
            question = "هر جلسه مشاوره چقدر طول می‌کشد؟",
            answer = "مدت زمان برگزاری هر جلسه درمانی به صورت استاندارد ۴۵ دقیقه مفید است که زمان بهینه برای یادگیری، بازی‌درمانی و حفظ تمرکز کودکان است."
        ),
        FaqItem(
            question = "آیا لازم است من هم در جلسه حضور داشته باشم؟",
            answer = "بله، مشارکت فعال والدین یکی از ارکان اصلی موفقیت درمان است. در جلسات بازخورد، تکنیک‌های کارگاهی متعددی به شما آموزش داده می‌شود تا روند درمان را در خانه با آرامش ادامه دهید."
        ),
        FaqItem(
            question = "آیا جلسات مشاوره‌ای محرمانه است؟",
            answer = "محرمانگی اطلاعات مراجعان یک اصل اساسی و تخطی‌ناپذیر اخلاق حرفه‌ای است. تمامی گفتگوها و اطلاعات جلسات کاملاً محرمانه بوده و تنها در شرایط اضطراری قانونی نقض خواهد شد."
        ),
        FaqItem(
            question = "هزینه جلسات چقدر است؟",
            answer = "تعرفه‌ها به صورت کاملاً شفاف در بخش طرح‌های درمانی آورده شده است. جلسه تک‌جلسه ۴۵۰ هزار تومان است و تخفیف‌های بسیار ارزشمندی برای ثبت‌نام در دسک‌های استاندارد و جامع در نظر گرفته شده است."
        )
    )

    val charterRules = listOf(
        "خدمات ارائه شده منحصراً شامل مشاوره روانشناختی غیربالینی، آموزش مهارتهای فرزندپروری و کیفیت رشد است و جایگزینی برای مداخلات روانپزشکی و تجویز دارویی نیست.",
        "این خدمات برای شرایط اضطراری و اورژانسی طراحی نشده است. در موارد اضطراری قطعاً با ۱۲۳ (اورژانس اجتماعی)، ۱۱۵ یا ۱۱۰ تماس حاصل فرمایید.",
        "حفظ حریم خصوصی مراجعان از حقوق اساسی است؛ مگر در مواردی که تهدید جانی جدی متوجه مراجع یا دیگران باشد یا سوءرفتار حاد مشاهده شود.",
        "پرداخت هزینه‌های جلسات باید حداقل ۲۴ ساعت پیش از شروع جلسه نهایی و فیش ارسال گردد، در غیر این صورت زمان رزرو آزاد خواهد شد.",
        "بر طبق سیاست لغو (Cancellation Policy) هرگونه تغییر نوبت یا کنسلی باید دست‌کم ۲۴ ساعت قبل انجام شود، در غیر این صورت کل هزینه به عنوان جریمه لغو کسر می‌گردد.",
        "مدت جلسات کاملاً ۴۵ دقیقه‌ای و سر وقت است و در صورت تأخیر مراجع، زمان از دست رفته مجدداً تمدید نخواهد شد.",
        "ارتباط با مراجعان خارج از تایم درمانی صرفاً جهت هماهنگی نوبت‌ها بوده و هیچ مشاوره‌ای در شبکه‌های اجتماعی ارائه نخواهد شد.",
        "برای حفظ استانداردهای اخلاقی حریم کار، از برقراری هرگونه رابطه شخصی، تجاری یا اجتماعی در خارج از کادر مشاوره معذوریم.",
        "نسخه توافقنامه حاضر بر اساس منشورهای معتبر حقوق مراجع تدوین شده و ورود به درمان و دریافت نوبت به معنای قبولی تمامی شرایط است."
    )
}

data class PricingPackage(
    val id: String,
    val title: String,
    val price: String,
    val period: String,
    val description: String,
    val benefits: List<String>
)

data class ProfessionalService(
    val id: String,
    val title: String,
    val shortDesc: String,
    val detailedDesc: String,
    val outcomes: List<String>
)

data class WhyMeItem(
    val title: String,
    val desc: String
)

data class WorkshopItem(
    val title: String,
    val audience: String,
    val level: String,
    val status: String,
    val isOpen: Boolean?, // true: open, false: closed, null: soon
    val outcomes: List<String>
)

data class TestimonialItem(
    val author: String,
    val text: String
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

