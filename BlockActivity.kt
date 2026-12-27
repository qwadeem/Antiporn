package com.example.antiporn

import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter

class BlockActivity : ComponentActivity() {
    private var player: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val photoUri = prefs.getString("photoUri", null)
        val soundUri = prefs.getString("soundUri", null)
        val lang = prefs.getString("lang", "ru") ?: "ru"
        val is18Plus = prefs.getBoolean("is18Plus", false)

        setContent {
            MaterialTheme {
                BlockScreen(
                    photoUri = photoUri,
                    lang = lang,
                    is18Plus = is18Plus,
                    onClose = { finish() }
                )
            }
        }

        playSound(soundUri)
    }

    private fun playSound(soundUri: String?) {
        try {
            val uriToPlay = if (!soundUri.isNullOrEmpty()) {
                Uri.parse(soundUri)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            uriToPlay?.let { uri ->
                player = MediaPlayer().apply {
                    setDataSource(applicationContext, uri)
                    isLooping = false
                    prepare()
                    start()
                }
            }
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {}
        player = null
        super.onDestroy()
    }
}

@Composable
fun BlockScreen(
    photoUri: String?,
    lang: String,
    is18Plus: Boolean,
    onClose: () -> Unit
) {
    val blockTitle = when (lang) {
        "uk" -> if (is18Plus) "⛔ ЗАКРИЙ ЦЕ ЛАЙНО!" else "⛔ ПОРНО ЗАБЛОКОВАНО"
        "en" -> if (is18Plus) "⛔ CLOSE THIS SHIT!" else "⛔ PORN BLOCKED"
        else -> if (is18Plus) "⛔ ЗАКРОЙ ЭТО ДЕРЬМО!" else "⛔ ПОРНО ЗАБЛОКИРОВАНО"
    }

    val blockSubtext = when (lang) {
        "uk" -> if (is18Plus) "Не дрочи, сука! Збирай яйця в кулак і вертайся до справи!" else "Зупинись! Пам'ятай про свою мету та тримай стрик."
        "en" -> if (is18Plus) "Don't jerk off, damn it! Stay strong and get back to real life!" else "Stop! Remember your goal and keep your streak strong."
        else -> if (is18Plus) "Не дрочи, сука! Собирай яйца в кулак и возвращайся к делам!" else "Остановись! Помни о своей цели и береги свой стрик."
    }

    val closeText = when (lang) {
        "uk" -> if (is18Plus) "Я зрозумів, закрити" else "Закрити"
        "en" -> if (is18Plus) "Got it, close this" else "Close"
        else -> if (is18Plus) "Я понял, закрыть" else "Закрыть"
    }

    val defaultDrawableRes = when (photoUri) {
        "default_2" -> R.drawable.default_block_2
        "default_3" -> R.drawable.default_block_3
        "default_1" -> R.drawable.default_block_1
        else -> if (photoUri.isNullOrEmpty()) R.drawable.default_block_1 else null
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0000)),
        contentAlignment = Alignment.Center
    ) {
        if (defaultDrawableRes != null) {
            Image(
                painter = painterResource(id = defaultDrawableRes),
                contentDescription = "Default Block Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        } else if (!photoUri.isNullOrEmpty()) {
            Image(
                painter = rememberAsyncImagePainter(model = Uri.parse(photoUri)),
                contentDescription = "Custom Block Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = blockTitle,
                color = Color(0xFFFF3333),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = blockSubtext,
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            Spacer(Modifier.height(40.dp))
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC0000)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(56.dp)
            ) {
                Text(
                    text = closeText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
