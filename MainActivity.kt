package com.example.antiporn

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private val pickAudio = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            getSharedPreferences("app", MODE_PRIVATE).edit { putString("soundUri", it.toString()) }
        }
    }
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            getSharedPreferences("app", MODE_PRIVATE).edit { putString("photoUri", it.toString()) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize(), color = Color.Black) {
                    App(
                        onPickAudio = { pickAudio.launch("audio/*") },
                        onPickImage = { pickImage.launch("image/*") },
                        onOpenAccessibility = {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        },
                        onOpenLink = { url ->
                            try {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        }
                    )
                }
            }
        }
    }
}

fun isAccessibilityServiceEnabled(context: Context, serviceClass: Class<*>): Boolean {
    val expectedComponentName = ComponentName(context, serviceClass)
    val enabledServicesSetting = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false

    val colonSplitter = TextUtils.SimpleStringSplitter(':')
    colonSplitter.setString(enabledServicesSetting)

    while (colonSplitter.hasNext()) {
        val componentNameString = colonSplitter.next()
        val enabledComponent = ComponentName.unflattenFromString(componentNameString)
        if (enabledComponent != null && enabledComponent == expectedComponentName) {
            return true
        }
    }
    return false
}

@Composable
fun App(
    onPickAudio: () -> Unit,
    onPickImage: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app", Context.MODE_PRIVATE) }

    var lang by remember { mutableStateOf(prefs.getString("lang", "") ?: "") }
    var is18Plus by remember { mutableStateOf(prefs.getBoolean("is18Plus", false)) }
    var versionSelected by remember { mutableStateOf(prefs.getBoolean("versionSelected", false)) }
    var consented by remember { mutableStateOf(prefs.getBoolean("consented", false)) }
    var quizDone by remember { mutableStateOf(prefs.getBoolean("quizDone", false)) }

    var screen by remember {
        mutableStateOf(
            when {
                lang.isEmpty() -> "lang"
                !versionSelected -> "version"
                !consented -> "consent"
                !quizDone -> "quiz"
                else -> "home"
            }
        )
    }

    var streak by remember { mutableIntStateOf(prefs.getInt("streak", 1)) }
    var lastDate by remember { mutableStateOf(prefs.getString("lastDate", "") ?: "") }

    LaunchedEffect(Unit) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (lastDate != today) {
            val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(yesterdayCal.time)

            val newStreak = when {
                lastDate.isEmpty() -> 1
                lastDate == yesterday -> if (streak <= 0) 1 else streak + 1
                else -> 1
            }
            streak = newStreak
            lastDate = today
            prefs.edit {
                putInt("streak", newStreak)
                putString("lastDate", today)
            }
        }
    }

    AnimatedContent(targetState = screen, label = "screenTransition") { current ->
        when (current) {
            "lang" -> LangScreen { selectedLang ->
                lang = selectedLang
                prefs.edit { putString("lang", selectedLang) }
                screen = "version"
            }
            "version" -> VersionScreen(lang = lang) { selected18Plus ->
                is18Plus = selected18Plus
                versionSelected = true
                prefs.edit {
                    putBoolean("is18Plus", selected18Plus)
                    putBoolean("versionSelected", true)
                }
                screen = "consent"
            }
            "consent" -> ConsentScreen(lang = lang, is18Plus = is18Plus) {
                consented = true
                prefs.edit { putBoolean("consented", true) }
                screen = "quiz"
            }
            "quiz" -> QuizScreen(lang = lang, is18Plus = is18Plus) {
                quizDone = true
                prefs.edit { putBoolean("quizDone", true) }
                screen = "home"
            }
            else -> HomeScreen(
                lang = lang,
                is18Plus = is18Plus,
                streak = streak,
                onPickAudio = onPickAudio,
                onPickImage = onPickImage,
                onOpenAccessibility = onOpenAccessibility,
                onResetStreak = {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    streak = 1
                    lastDate = today
                    prefs.edit {
                        putInt("streak", 1)
                        putString("lastDate", today)
                    }
                },
                onChangeSettings = {
                    screen = "lang"
                },
                onOpenLink = onOpenLink
            )
        }
    }
}

@Composable
fun LangScreen(onSelect: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Выберите язык / Оберіть мову / Choose language",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(36.dp))
        listOf(
            "ru" to "🇷🇺 Русский",
            "uk" to "🇺🇦 Українська",
            "en" to "🇬🇧 English"
        ).forEach { (code, name) ->
            Button(
                onClick = { onSelect(code) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .height(60.dp)
            ) {
                Text(name, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
fun VersionScreen(lang: String, onSelectVersion: (Boolean) -> Unit) {
    val title = when (lang) {
        "uk" -> "Оберіть версію додатка"
        "en" -> "Choose App Version"
        else -> "Выберите версию приложения"
    }

    val cleanTitle = when (lang) {
        "uk" -> "😇 Чиста версія (без мату)"
        "en" -> "😇 Clean Version (no swearing)"
        else -> "😇 Чистая версия (без мата)"
    }

    val cleanDesc = when (lang) {
        "uk" -> "М'який та підтримувальний тон мотивації"
        "en" -> "Supportive and gentle tone of motivation"
        else -> "Мягкий и поддерживающий тон мотивации"
    }

    val adultTitle = when (lang) {
        "uk" -> "🤬 Версія 18+ (з матом)"
        "en" -> "🤬 18+ Version (with swearing)"
        else -> "🤬 Версия 18+ (с матом)"
    }

    val adultDesc = when (lang) {
        "uk" -> "Жорсткий та суворий тон з матом для максимального струсу"
        "en" -> "Brutal and direct tone with swearing for a reality check"
        else -> "Суровый и жёсткий тон с матом для максимальной встряски"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(32.dp))

        Card(
            onClick = { onSelectVersion(false) },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(cleanTitle, color = Color(0xFF00FF88), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(cleanDesc, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Card(
            onClick = { onSelectVersion(true) },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1515)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(adultTitle, color = Color(0xFFFF5555), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(adultDesc, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun ConsentScreen(lang: String, is18Plus: Boolean, onAgree: () -> Unit) {
    val title = AppStrings.getConsentTitle(lang, is18Plus)
    val text = AppStrings.getConsentText(lang, is18Plus)
    val agreeText = AppStrings.getAgreeButton(lang, is18Plus)

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = if (is18Plus) Color(0xFFFF5555) else Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161618)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = text,
                color = Color.LightGray,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(20.dp),
                lineHeight = 22.sp
            )
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onAgree,
            colors = ButtonDefaults.buttonColors(containerColor = if (is18Plus) Color(0xFFCC0000) else Color(0xFF00AA66)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(agreeText, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun QuizScreen(lang: String, is18Plus: Boolean, onFinish: () -> Unit) {
    val questions = remember(lang, is18Plus) { AppStrings.getQuizQuestions(lang, is18Plus) }
    var current by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    val questionHeader = when (lang) {
        "uk" -> "Питання ${current + 1} з ${questions.size}"
        "en" -> "Question ${current + 1} of ${questions.size}"
        else -> "Вопрос ${current + 1} из ${questions.size}"
    }

    val verdictTitle = when (lang) {
        "uk" -> if (is18Plus) "🔥 Вердикт" else "📋 Результат аналізу"
        "en" -> if (is18Plus) "🔥 Verdict" else "📋 Analysis Result"
        else -> if (is18Plus) "🔥 Вердикт" else "📋 Результат анализа"
    }

    val finishText = when (lang) {
        "uk" -> "Перейти до головного екрана"
        "en" -> "Continue to Main Screen"
        else -> "Перейти на главный экран"
    }

    if (done) {
        val resultMessage = AppStrings.getQuizResult(score, lang, is18Plus)
        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = verdictTitle,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = resultMessage,
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(20.dp),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            Spacer(Modifier.height(36.dp))
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00AA66)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(finishText, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    } else {
        val question = questions[current]
        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = questionHeader,
                color = Color.Gray,
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = question.text,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(32.dp))

            question.options.forEachIndexed { index, option ->
                Button(
                    onClick = {
                        if (index <= 1) score++
                        if (current < questions.lastIndex) {
                            current++
                        } else {
                            done = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E22)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .height(56.dp)
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    lang: String,
    is18Plus: Boolean,
    streak: Int,
    onPickAudio: () -> Unit,
    onPickImage: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onResetStreak: () -> Unit,
    onChangeSettings: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app", Context.MODE_PRIVATE) }
    var photoUri by remember { mutableStateOf(prefs.getString("photoUri", "default_1")) }
    var soundUri by remember { mutableStateOf(prefs.getString("soundUri", null)) }
    var isAccessibilityActive by remember { mutableStateOf(isAccessibilityServiceEnabled(context, PornBlockerService::class.java)) }
    var showResetDialog by remember { mutableStateOf(false) }

    val streakTitle = when (lang) {
        "uk" -> "Стрік без порно"
        "en" -> "Porn-Free Streak"
        else -> "Стрик без порно"
    }

    val streakMessage = remember(streak, lang, is18Plus) {
        AppStrings.getStreakMessage(streak, lang, is18Plus)
    }

    val daysLabel = when (lang) {
        "uk" -> if (streak % 10 == 1 && streak % 100 != 11) "День" else if (streak % 10 in 2..4 && streak % 100 !in 12..14) "Дні" else "Днів"
        "en" -> if (streak == 1) "Day" else "Days"
        else -> if (streak % 10 == 1 && streak % 100 != 11) "День" else if (streak % 10 in 2..4 && streak % 100 !in 12..14) "Дня" else "Дней"
    }

    val serviceTitle = when (lang) {
        "uk" -> "Служба захисту"
        "en" -> "Protection Service"
        else -> "Служба защиты"
    }

    val serviceActiveText = when (lang) {
        "uk" -> "УВІМКНЕНО"
        "en" -> "ENABLED"
        else -> "ВКЛЮЧЕНО"
    }

    val serviceInactiveText = when (lang) {
        "uk" -> "ВИМКНЕНО"
        "en" -> "DISABLED"
        else -> "ВЫКЛЮЧЕНО"
    }

    val accessibilityButtonText = when (lang) {
        "uk" -> "⚙️ Спеціальні можливості"
        "en" -> "⚙️ Accessibility Settings"
        else -> "⚙️ Спецвозможности"
    }

    val settingsTitle = when (lang) {
        "uk" -> "Налаштування блокувальника"
        "en" -> "Blocker Settings"
        else -> "Настройки блокировщика"
    }

    val defaultImagesTitle = when (lang) {
        "uk" -> "Стандартні картини блокування"
        "en" -> "Default Blocking Images"
        else -> "Стандартные картинки блокировки"
    }

    val photoButtonText = when (lang) {
        "uk" -> "🖼 Вибрати фото з галереї"
        "en" -> "🖼 Choose Custom Photo from Gallery"
        else -> "🖼 Выбрать фото из галереи"
    }

    val soundButtonText = when (lang) {
        "uk" -> "🔊 Вибрати звук блокування"
        "en" -> "🔊 Choose Custom Blocking Sound"
        else -> "🔊 Выбрать звук блокировки"
    }

    val soundStatusText = when (lang) {
        "uk" -> if (soundUri != null) "✓ Обрано власний звук" else "• Використовується стандартний сигнал"
        "en" -> if (soundUri != null) "✓ Custom sound selected" else "• Default alarm sound used"
        else -> if (soundUri != null) "✓ Выбран пользовательский звук" else "• Используется стандартный сигнал"
    }

    val relapseText = when (lang) {
        "uk" -> if (is18Plus) "Блядь, я зірвався..." else "Я зірвався..."
        "en" -> if (is18Plus) "Fuck, I relapsed..." else "I relapsed..."
        else -> if (is18Plus) "Блядь, я сорвался..." else "Я сорвался..."
    }

    val supportTitle = when (lang) {
        "uk" -> "Підтримати проєкт / GitHub"
        "en" -> "Support Project / GitHub"
        else -> "Поддержать проект / GitHub"
    }

    val resetDialogTitle = when (lang) {
        "uk" -> if (is18Plus) "Зрив..." else "Підтвердження зриву"
        "en" -> if (is18Plus) "Relapse..." else "Confirm Relapse"
        else -> if (is18Plus) "Срыв..." else "Подтверждение срыва"
    }

    val resetDialogConfirm = when (lang) {
        "uk" -> if (is18Plus) "Так, скинути стрик" else "Скинути стрик"
        "en" -> if (is18Plus) "Yes, reset streak" else "Reset streak"
        else -> if (is18Plus) "Да, сбросить стрик" else "Сбросить стрик"
    }

    val resetDialogCancel = when (lang) {
        "uk" -> "Скасувати"
        "en" -> "Cancel"
        else -> "Отмена"
    }

    val resetDialogText = remember(lang, is18Plus) {
        AppStrings.getStreakResetMessage(lang, is18Plus)
    }

    DisposableEffect(Unit) {
        isAccessibilityActive = isAccessibilityServiceEnabled(context, PornBlockerService::class.java)
        onDispose {}
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = resetDialogTitle,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = resetDialogText,
                    color = Color.LightGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStreak()
                        showResetDialog = false
                    }
                ) {
                    Text(
                        text = resetDialogConfirm,
                        color = Color(0xFFFF5555)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(resetDialogCancel, color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1C1C22)
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AntiPorn",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Surface(
                color = if (is18Plus) Color(0xFF3D1414) else Color(0xFF143D24),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { onChangeSettings() }
            ) {
                Text(
                    text = if (is18Plus) "🤬 18+" else "😇 Clean",
                    color = if (is18Plus) Color(0xFFFF6666) else Color(0xFF66FF99),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Streak Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF16161A)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = streakTitle,
                    color = Color.Gray,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "🔥 $streak $daysLabel",
                    color = Color(0xFF00FFAA),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = streakMessage,
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5555))
                ) {
                    Text(relapseText, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Accessibility Service Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = serviceTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (isAccessibilityActive) Color(0xFF1B4D2E) else Color(0xFF4D1B1B),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isAccessibilityActive) serviceActiveText else serviceInactiveText,
                            color = if (isAccessibilityActive) Color(0xFF00FF77) else Color(0xFFFF5555),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOpenAccessibility,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C36)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(accessibilityButtonText, color = Color.White)
                }
            }
        }

        // Customization Options
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF16161A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = settingsTitle,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Default Blocking Images Selector
                Text(
                    text = defaultImagesTitle,
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val defaultOptions = listOf(
                        "default_1" to (R.drawable.default_block_1 to "Shield"),
                        "default_2" to (R.drawable.default_block_2 to "Warning"),
                        "default_3" to (R.drawable.default_block_3 to "Lock")
                    )

                    defaultOptions.forEach { (key, pair) ->
                        val (resId, label) = pair
                        val isSelected = photoUri == key || (photoUri.isNullOrEmpty() && key == "default_1")

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    border = BorderStroke(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF00FF88) else Color.DarkGray
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    photoUri = key
                                    prefs.edit { putString("photoUri", key) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = label,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxSize()
                            ) {}
                            Text(
                                text = if (isSelected) "✓ $label" else label,
                                color = if (isSelected) Color(0xFF00FF88) else Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Gallery Photo Picker
                Button(
                    onClick = {
                        onPickImage()
                        photoUri = prefs.getString("photoUri", null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262630)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(photoButtonText, color = Color.White)
                }

                Spacer(Modifier.height(4.dp))

                // Sound Picker
                Button(
                    onClick = {
                        onPickAudio()
                        soundUri = prefs.getString("soundUri", null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262630)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(soundButtonText, color = Color.White)
                }
                Text(
                    text = soundStatusText,
                    color = if (soundUri != null) Color(0xFF00FF88) else Color.Gray,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        // Links / About
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF16161A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = supportTitle,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenLink("https://github.com") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GitHub", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { onOpenLink("https://ko-fi.com/qwadem") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ko-fi ☕", color = Color.White)
                    }
                }
            }
        }
    }
}
