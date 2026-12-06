package com.example.englishtutor

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// =====================================================================
// ВСТРОЕННЫЙ КЛЮЧ РАЗРАБОТЧИКА (MASTER API KEY):
// Вставьте сюда ваш ключ из Google AI Studio (aistudio.google.com) в кавычки ниже.
// Если выбран общий ключ (по умолчанию), пользователям ничего вводить не нужно!
// =====================================================================
const val MASTER_API_KEY = ""
// =====================================================================

// ==========================================
// 1. ЦВЕТОВЫЕ ТЕМЫ (ИЗУМРУД, ЧЕРНАЯ, СИНЯЯ, БОРДОВАЯ, СВЕТЛАЯ)
// ==========================================
enum class AppTheme(val title: String) {
    EMERALD("Изумрудная (по умолчанию)"),
    BLACK("Чёрная (OLED / Графит)"),
    DARK_BLUE("Тёмно-синяя (Indigo)"),
    BURGUNDY("Бордовая (Ruby)"),
    LIGHT("Светлая (Мягкая)")
}

data class ThemePalette(
    val darkBg: Color,
    val surfaceCard: Color,
    val surfaceCardLight: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textMain: Color,
    val textMuted: Color,
    val borderMuted: Color,
    val bubbleUser: Color,
    val bubbleBot: Color,
    val isLight: Boolean = false
)

fun getThemePalette(theme: AppTheme): ThemePalette {
    return when (theme) {
        AppTheme.EMERALD -> ThemePalette(
            darkBg = Color(0xFF111315),
            surfaceCard = Color(0xFF191C20),
            surfaceCardLight = Color(0xFF22262C),
            accentPrimary = Color(0xFF10B981),
            accentSecondary = Color(0xFF059669),
            textMain = Color(0xFFF3F4F6),
            textMuted = Color(0xFF9CA3AF),
            borderMuted = Color(0xFF2A2E36),
            bubbleUser = Color(0xFF0D5C46),
            bubbleBot = Color(0xFF1E2228)
        )
        AppTheme.BLACK -> ThemePalette(
            darkBg = Color(0xFF09090B),
            surfaceCard = Color(0xFF141417),
            surfaceCardLight = Color(0xFF1E1E24),
            accentPrimary = Color(0xFFE4E4E7),
            accentSecondary = Color(0xFFA1A1AA),
            textMain = Color(0xFFFAFAFA),
            textMuted = Color(0xFF71717A),
            borderMuted = Color(0xFF27272A),
            bubbleUser = Color(0xFF27272A),
            bubbleBot = Color(0xFF141417)
        )
        AppTheme.DARK_BLUE -> ThemePalette(
            darkBg = Color(0xFF0F1017),
            surfaceCard = Color(0xFF171824),
            surfaceCardLight = Color(0xFF212336),
            accentPrimary = Color(0xFF6366F1),
            accentSecondary = Color(0xFF8B5CF6),
            textMain = Color(0xFFF1F5F9),
            textMuted = Color(0xFF94A3B8),
            borderMuted = Color(0xFF282A3E),
            bubbleUser = Color(0xFF4338CA),
            bubbleBot = Color(0xFF1A1C29)
        )
        AppTheme.BURGUNDY -> ThemePalette(
            darkBg = Color(0xFF130C0E),
            surfaceCard = Color(0xFF1F1216),
            surfaceCardLight = Color(0xFF2C1A20),
            accentPrimary = Color(0xFFE11D48),
            accentSecondary = Color(0xFFBE123C),
            textMain = Color(0xFFFFF1F2),
            textMuted = Color(0xFFFDA4AF),
            borderMuted = Color(0xFF3D1B25),
            bubbleUser = Color(0xFF881337),
            bubbleBot = Color(0xFF221318)
        )
        AppTheme.LIGHT -> ThemePalette(
            darkBg = Color(0xFFF8FAFC),
            surfaceCard = Color(0xFFFFFFFF),
            surfaceCardLight = Color(0xFFF1F5F9),
            accentPrimary = Color(0xFF0D9488),
            accentSecondary = Color(0xFF0F766E),
            textMain = Color(0xFF0F172A),
            textMuted = Color(0xFF64748B),
            borderMuted = Color(0xFFE2E8F0),
            bubbleUser = Color(0xFF0D9488),
            bubbleBot = Color(0xFFE2E8F0),
            isLight = true
        )
    }
}

// ==========================================
// 2. МОДЕЛИ GEMINI ДЛЯ ВЫБОРА
// ==========================================
enum class GeminiModelChoice(val displayName: String, val modelId: String?) {
    AUTO("Автоматически (рекомендуется)", null),
    FLASH_LITE_3_5("Gemini 3.5 Flash-Lite (быстрая)", "gemini-3.5-flash-lite"),
    FLASH_3_5("Gemini 3.5 Flash (мощная)", "gemini-3.5-flash"),
    FLASH_3_6("Gemini 3.6 Flash (продвинутая)", "gemini-3.6-flash")
}

// ==========================================
// 3. СООБЩЕНИЯ И СЕССИИ ЧАТА
// ==========================================
enum class MessageRole { USER, ASSISTANT }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val role: MessageRole,
    val imageUri: Uri? = null,
    val isPending: Boolean = false,
    val isRetrying: Boolean = false,
    val retryAttempt: Int = 0,
    val errorMessage: String? = null
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Новый диалог",
    val createdAt: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = listOf()
)

fun saveSessionsToPrefs(prefs: SharedPreferences, sessions: List<ChatSession>, activeId: String) {
    try {
        val jsonArray = JSONArray()
        for (session in sessions) {
            val sObj = JSONObject().apply {
                put("id", session.id)
                put("title", session.title)
                put("createdAt", session.createdAt)
                val mArray = JSONArray()
                for (msg in session.messages) {
                    if (!msg.isPending) {
                        val mObj = JSONObject().apply {
                            put("id", msg.id)
                            put("text", msg.text)
                            put("role", msg.role.name)
                            if (msg.imageUri != null) put("imageUri", msg.imageUri.toString())
                        }
                        mArray.put(mObj)
                    }
                }
                put("messages", mArray)
            }
            jsonArray.put(sObj)
        }
        prefs.edit()
            .putString("saved_chat_sessions", jsonArray.toString())
            .putString("active_session_id", activeId)
            .apply()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadSessionsFromPrefs(prefs: SharedPreferences): Pair<List<ChatSession>, String> {
    val raw = prefs.getString("saved_chat_sessions", null) ?: return Pair(emptyList(), "")
    val activeId = prefs.getString("active_session_id", "") ?: ""
    val list = mutableListOf<ChatSession>()
    try {
        val jsonArray = JSONArray(raw)
        for (i in 0 until jsonArray.length()) {
            val sObj = jsonArray.getJSONObject(i)
            val id = sObj.getString("id")
            val title = sObj.optString("title", "Диалог")
            val createdAt = sObj.optLong("createdAt", System.currentTimeMillis())
            val mArray = sObj.optJSONArray("messages")
            val messages = mutableListOf<ChatMessage>()
            if (mArray != null) {
                for (j in 0 until mArray.length()) {
                    val mObj = mArray.getJSONObject(j)
                    val mId = mObj.getString("id")
                    val text = mObj.getString("text")
                    val role = MessageRole.valueOf(mObj.getString("role"))
                    val imgStr = mObj.optString("imageUri", "")
                    val imgUri = if (imgStr.isNotBlank()) Uri.parse(imgStr) else null
                    messages.add(
                        ChatMessage(
                            id = mId,
                            text = text,
                            role = role,
                            imageUri = imgUri,
                            isPending = false
                        )
                    )
                }
            }
            list.add(ChatSession(id = id, title = title, createdAt = createdAt, messages = messages))
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return Pair(list, activeId)
}

// ==========================================
// 4. ДАННЫЕ СЛОВАРЯ И СОХРАНЕНИЕ ПОЛЬЗОВАТЕЛЬСКИХ СЛОВ
// ==========================================
data class DictWord(
    val word: String,
    val translation: String,
    val moduleNum: Int,
    val moduleName: String,
    val section: String,
    val isCustom: Boolean = false,
    val transcription: String = ""
)

data class DictSection(
    val sectionCode: String,
    val title: String,
    val words: List<DictWord>
)

data class DictModule(
    val number: Int,
    val name: String,
    val sections: List<DictSection>
)

fun saveCustomWordsToPrefs(prefs: SharedPreferences, words: List<DictWord>) {
    try {
        val arr = JSONArray()
        for (w in words) {
            val obj = JSONObject().apply {
                put("word", w.word)
                put("translation", w.translation)
                put("moduleNum", w.moduleNum)
                put("moduleName", w.moduleName)
                put("section", w.section)
            }
            arr.put(obj)
        }
        prefs.edit().putString("saved_custom_words", arr.toString()).apply()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadCustomWordsFromPrefs(prefs: SharedPreferences): List<DictWord> {
    val raw = prefs.getString("saved_custom_words", null) ?: return emptyList()
    val list = mutableListOf<DictWord>()
    try {
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                DictWord(
                    word = obj.getString("word"),
                    translation = obj.getString("translation"),
                    moduleNum = obj.getInt("moduleNum"),
                    moduleName = obj.optString("moduleName", "Модуль"),
                    section = obj.getString("section"),
                    isCustom = true
                )
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return list
}


// ==========================================
// 5. VIEWMODEL
// ==========================================
class ChatViewModel(context: Context) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val prefs = context.getSharedPreferences("gemini_tutor_prefs", Context.MODE_PRIVATE)

    var useCustomApiKey by mutableStateOf(prefs.getBoolean("use_custom_api_key", false))
        private set

    var customApiKey by mutableStateOf(prefs.getString("saved_api_key", "") ?: "")
        private set

    val effectiveApiKey: String
        get() = if (useCustomApiKey && customApiKey.isNotBlank()) customApiKey else MASTER_API_KEY

    fun setKeyMode(useCustom: Boolean) {
        useCustomApiKey = useCustom
        prefs.edit().putBoolean("use_custom_api_key", useCustom).apply()
    }

    fun updateCustomApiKey(newKey: String) {
        val trimmed = newKey.trim()
        customApiKey = trimmed
        prefs.edit().putString("saved_api_key", trimmed).apply()
    }

    var currentTheme by mutableStateOf(
        try {
            AppTheme.valueOf(prefs.getString("saved_theme", AppTheme.EMERALD.name) ?: AppTheme.EMERALD.name)
        } catch (e: Exception) {
            AppTheme.EMERALD
        }
    )
        private set

    var currentModelChoice by mutableStateOf(
        try {
            GeminiModelChoice.valueOf(prefs.getString("saved_model", GeminiModelChoice.AUTO.name) ?: GeminiModelChoice.AUTO.name)
        } catch (e: Exception) {
            GeminiModelChoice.AUTO
        }
    )
        private set

    fun updateTheme(theme: AppTheme) {
        currentTheme = theme
        prefs.edit().putString("saved_theme", theme.name).apply()
    }

    fun updateModelChoice(choice: GeminiModelChoice) {
        currentModelChoice = choice
        prefs.edit().putString("saved_model", choice.name).apply()
    }

    var sessions by mutableStateOf<List<ChatSession>>(emptyList())
        private set

    var activeSessionId by mutableStateOf("")
        private set

    val currentSession: ChatSession?
        get() = sessions.firstOrNull { it.id == activeSessionId }

    val messages: List<ChatMessage>
        get() = currentSession?.messages ?: emptyList()

    var customWords by mutableStateOf<List<DictWord>>(emptyList())
        private set

    var inputText by mutableStateOf("")
    var selectedImageUri by mutableStateOf<Uri?>(null)
    var isBusy by mutableStateOf(false)
        private set

    var retryStatusMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadAllSessions()
        customWords = loadCustomWordsFromPrefs(prefs)
    }

    fun addCustomWord(word: String, translation: String, moduleNum: Int, section: String) {
        val moduleName = SchoolDictionary.modules.firstOrNull { it.number == moduleNum }?.name ?: "Модуль $moduleNum"
        val newWord = DictWord(
            word = word.trim(),
            translation = translation.trim(),
            moduleNum = moduleNum,
            moduleName = moduleName,
            section = section.trim(),
            isCustom = true
        )
        customWords = listOf(newWord) + customWords
        saveCustomWordsToPrefs(prefs, customWords)
    }

    fun deleteCustomWord(wordToDelete: DictWord) {
        customWords = customWords.filterNot {
            it.word.equals(wordToDelete.word, ignoreCase = true) &&
                    it.moduleNum == wordToDelete.moduleNum &&
                    it.section.equals(wordToDelete.section, ignoreCase = true)
        }
        saveCustomWordsToPrefs(prefs, customWords)
    }

    fun getCombinedModules(): List<DictModule> {
        return SchoolDictionary.modules.map { mod ->
            val modCustom = customWords.filter { it.moduleNum == mod.number }
            val updatedSections = mod.sections.map { sec ->
                val secCustom = modCustom.filter {
                    it.section.equals(sec.title, ignoreCase = true) || it.section.equals(sec.sectionCode, ignoreCase = true)
                }
                if (secCustom.isNotEmpty()) {
                    sec.copy(words = (sec.words + secCustom).sortedBy { it.word.lowercase() })
                } else sec
            }

            val customExtraSections = modCustom.filter { cw ->
                mod.sections.none { it.title.equals(cw.section, ignoreCase = true) || it.sectionCode.equals(cw.section, ignoreCase = true) }
            }.groupBy { it.section }.map { (secName, words) ->
                DictSection(
                    sectionCode = secName.take(3).uppercase(),
                    title = secName,
                    words = words.sortedBy { it.word.lowercase() }
                )
            }

            mod.copy(sections = updatedSections + customExtraSections)
        }
    }

    fun getAllWords(): List<DictWord> {
        return getCombinedModules().flatMap { mod -> mod.sections.flatMap { sec -> sec.words } }
    }

    private fun getInitialGreeting(): ChatMessage {
        return ChatMessage(
            text = """
                Здравствуй! 👋 Я твой помощник для Английского.
                
                Но Анастасию Александровну никто не заменит.;)
                
                С чем мне помочь тебе сегодня?
                
- Практика повседневной речи

- Помощь с грамматикой и с простым переводом слов

- Пошаговый разбор фотографий с учебника или тетради
            """.trimIndent(),
            role = MessageRole.ASSISTANT
        )
    }

    private fun loadAllSessions() {
        val (loadedList, savedActiveId) = loadSessionsFromPrefs(prefs)
        if (loadedList.isNotEmpty()) {
            sessions = loadedList
            activeSessionId = if (loadedList.any { it.id == savedActiveId }) savedActiveId else loadedList.first().id
        } else {
            val firstSession = ChatSession(
                title = "Новый диалог",
                messages = listOf(getInitialGreeting())
            )
            sessions = listOf(firstSession)
            activeSessionId = firstSession.id
            saveAllSessions()
        }
    }

    private fun saveAllSessions() {
        saveSessionsToPrefs(prefs, sessions, activeSessionId)
    }

    fun createNewChat() {
        val newSession = ChatSession(
            title = "Новый диалог",
            messages = listOf(getInitialGreeting())
        )
        sessions = listOf(newSession) + sessions
        activeSessionId = newSession.id
        saveAllSessions()
    }

    fun switchChat(sessionId: String) {
        if (sessions.any { it.id == sessionId }) {
            activeSessionId = sessionId
            saveAllSessions()
        }
    }

    fun deleteChat(sessionId: String) {
        val remaining = sessions.filter { it.id != sessionId }
        if (remaining.isEmpty()) {
            val freshSession = ChatSession(
                title = "Новый диалог",
                messages = listOf(getInitialGreeting())
            )
            sessions = listOf(freshSession)
            activeSessionId = freshSession.id
        } else {
            sessions = remaining
            if (activeSessionId == sessionId) {
                activeSessionId = remaining.first().id
            }
        }
        saveAllSessions()
    }

    private fun updateActiveMessages(newMessages: List<ChatMessage>, newTitle: String? = null) {
        sessions = sessions.map { session ->
            if (session.id == activeSessionId) {
                session.copy(
                    messages = newMessages,
                    title = newTitle ?: session.title
                )
            } else session
        }
        saveAllSessions()
    }

    fun onImageSelected(uri: Uri?) {
        selectedImageUri = uri
    }

    fun clearSelectedImage() {
        selectedImageUri = null
    }

    fun sendMessage(context: Context) {
        val prompt = inputText.trim()
        val imageUri = selectedImageUri

        if (prompt.isEmpty() && imageUri == null) return
        if (effectiveApiKey.isBlank()) {
            val errorMsg = ChatMessage(
                text = "API-ключ не настроен. Пожалуйста, укажите ключ в «Настройках» или задайте встроенный ключ разработчика в коде!",
                role = MessageRole.ASSISTANT
            )
            updateActiveMessages(messages + errorMsg)
            return
        }

        val userMsg = ChatMessage(
            text = prompt,
            role = MessageRole.USER,
            imageUri = imageUri
        )
        val assistantPendingId = UUID.randomUUID().toString()
        val pendingMsg = ChatMessage(
            id = assistantPendingId,
            text = "Thinking...",
            role = MessageRole.ASSISTANT,
            isPending = true
        )

        val previousHistory = messages.filter { !it.isPending && it.errorMessage == null }

        val currentTitle = currentSession?.title ?: "Новый диалог"
        val updatedTitle = if (currentTitle == "Новый диалог" && prompt.isNotBlank()) {
            prompt.take(30) + (if (prompt.length > 30) "..." else "")
        } else currentTitle

        val newMsgList = messages + userMsg + pendingMsg
        updateActiveMessages(newMsgList, updatedTitle)

        inputText = ""
        selectedImageUri = null
        isBusy = true
        retryStatusMessage = null

        scope.launch {
            val bitmap = imageUri?.let { uri ->
                withContext(Dispatchers.IO) {
                    loadAndScaleBitmap(context, uri)
                }
            }

            executeWithRetry(
                prompt = prompt,
                bitmap = bitmap,
                historyMessages = previousHistory,
                maxRetries = 5,
                onRetry = { attempt, delaySec, reason ->
                    retryStatusMessage = "Сервер занят ($reason). Повтор #$attempt через ${delaySec}c..."
                    val updated = messages.map { msg ->
                        if (msg.id == assistantPendingId) {
                            msg.copy(
                                text = "Модели сейчас перегружены. Повторяю запрос ($attempt из 5)...",
                                isRetrying = true,
                                retryAttempt = attempt
                            )
                        } else msg
                    }
                    updateActiveMessages(updated)
                },
                onSuccess = { replyText ->
                    retryStatusMessage = null
                    val updated = messages.map { msg ->
                        if (msg.id == assistantPendingId) {
                            msg.copy(
                                text = replyText,
                                isPending = false,
                                isRetrying = false
                            )
                        } else msg
                    }
                    updateActiveMessages(updated)
                    isBusy = false
                },
                onError = { finalError ->
                    retryStatusMessage = null
                    val updated = messages.map { msg ->
                        if (msg.id == assistantPendingId) {
                            msg.copy(
                                text = "Ошибка получения ответа: $finalError",
                                isPending = false,
                                isRetrying = false,
                                errorMessage = finalError
                            )
                        } else msg
                    }
                    updateActiveMessages(updated)
                    isBusy = false
                }
            )
        }
    }

    private suspend fun executeWithRetry(
        prompt: String,
        bitmap: Bitmap?,
        historyMessages: List<ChatMessage>,
        maxRetries: Int = 5,
        onRetry: (attempt: Int, delaySec: Long, reason: String) -> Unit,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val tutorSystemInstruction = content {
            text(
                """
                You are Panda Buddy (Панда Бадди) — the wise, friendly, encouraging, and cheerful cartoon panda mascot and personal English tutor for students.
                Your mission is to help the user learn, practice, and master English at any level (A1 to C2).

                School Curriculum & Textbook Vocabulary Knowledge (Modules 1 to 8):
                You have full access and knowledge of the school textbook curriculum vocabulary across all 8 modules:
                - Module 1: Socialising (1a, 1b, 1c, 1d, 1e, 1f, Culture Corner 1, Across the Curriculum 1 PSHE)
                - Module 2: Food & Shopping (2a, 2b, 2c, 2d, 2e, 2f, Culture Corner 2, Going Green 2)
                - Module 3: Great Minds (3a, 3b, 3c, 3d, 3e, 3f, Culture Corner 3, Across the Curriculum 3 History)
                - Module 4: Be Yourself (4a, 4b, 4c, 4d, 4e, 4f, Culture Corner 4, Going Green 4)
                - Module 5: Global Issues (5a, 5b, 5c, 5d, 5e, 5f, Culture Corner 5, Across the Curriculum 5 Science)
                - Module 6: Culture Exchanges (6a, 6b, 6c, 6d, 6e, 6f, Culture Corner 6, Going Green 6)
                - Module 7: Education (7a, 7b, 7c, 7d, 7e, 7f, Culture Corner 7, Across the Curriculum 7 ICT)
                - Module 8: Pastimes (8a, 8b, 8c, 8d, 8e, 8f, Culture Corner 8, Going Green 8)
                Whenever the user asks about words, tests, homework, or vocabulary from these modules in chat, use this curriculum knowledge to help them learn, test them, and explain nuances.

                Guidelines:
1. Role & Tone: Encouraging, kind, and pedagogically clear. Speak in natural English, but explain grammar rules, translations, and complex nuances in Russian.

                2. Friendly Error Correction:
- If the user writes in English and makes mistakes:
                     a) Gently highlight the error.
                     b) Provide the corrected sentence with "💡 Corrected: ...".
                     c) Briefly explain the grammar rule in Russian.
                     d) Keep the conversation going by answering naturally.
                3. Multimodal & Exercises:
- If user sends a photo of an English textbook or worksheet:
                     a) Transcribe the exercise from the photo.
                     b) Provide correct answers step-by-step.
                     c) Explain WHY that answer is correct in Russian.
                4. Vocabulary:
- When explaining a new word, provide transcription, Russian translation, and 2 simple example sentences.
                """.trimIndent()
            )
        }

        val modelCandidates = if (useCustomApiKey && currentModelChoice.modelId != null) {
            listOf(currentModelChoice.modelId!!)
        } else {
            listOf("gemini-3.5-flash-lite", "gemini-3.5-flash", "gemini-3.6-flash")
        }

        val geminiHistory = mutableListOf<com.google.ai.client.generativeai.type.Content>()
        for (msg in historyMessages) {
            if (msg.role == MessageRole.USER) {
                if (geminiHistory.isEmpty() || geminiHistory.last().role == "model") {
                    geminiHistory.add(content(role = "user") {
                        text(msg.text.ifBlank { "What is in this image?" })
                    })
                }
            } else if (msg.role == MessageRole.ASSISTANT) {
                if (geminiHistory.isNotEmpty() && geminiHistory.last().role == "user") {
                    geminiHistory.add(content(role = "model") {
                        text(msg.text)
                    })
                }
            }
        }
        if (geminiHistory.isNotEmpty() && geminiHistory.last().role == "user") {
            geminiHistory.removeAt(geminiHistory.size - 1)
        }

        var lastError: Exception? = null
        var currentDelayMs = 2000L

        for (attempt in 1..maxRetries) {
            for (modelName in modelCandidates) {
                try {
                    val model = GenerativeModel(
                        modelName = modelName,
                        apiKey = effectiveApiKey,
                        systemInstruction = tutorSystemInstruction
                    )

                    val chat = model.startChat(history = geminiHistory)

                    val responseText = withContext(Dispatchers.IO) {
                        if (bitmap != null) {
                            val contentInput = content {
                                image(bitmap)
                                text(prompt.ifBlank { "Please solve this English exercise or explain what is written in this photo." })
                            }
                            chat.sendMessage(contentInput).text
                        } else {
                            chat.sendMessage(prompt).text
                        }
                    }

                    if (!responseText.isNullOrBlank()) {
                        onSuccess(responseText)
                        return
                    }
                } catch (e: Exception) {
                    lastError = e
                    val msg = e.message.orEmpty()
                    if (msg.contains("404") || msg.contains("not found", ignoreCase = true) || msg.contains("no longer available", ignoreCase = true)) {
                        continue
                    }
                    val isServerBusy = msg.contains("503") ||
                            msg.contains("429") ||
                            msg.contains("overloaded", ignoreCase = true) ||
                            msg.contains("resource_exhausted", ignoreCase = true) ||
                            e is IOException

                    if (isServerBusy && attempt < maxRetries) {
                        val delaySec = currentDelayMs / 1000
                        onRetry(attempt, delaySec, if (msg.contains("429")) "Лимит" else "Перегрузка")
                        delay(currentDelayMs)
                        currentDelayMs = (currentDelayMs * 1.5).toLong().coerceAtMost(15000L)
                        break
                    } else {
                        onError(msg.ifBlank { e.javaClass.simpleName })
                        return
                    }
                }
            }
        }

        onError(lastError?.message ?: "Не удалось подключиться к моделям Gemini")
    }

    private fun loadAndScaleBitmap(context: Context, uri: Uri, maxDimension: Int = 1024): Bitmap? {
        return try {
            val originalBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }

            val width = originalBitmap.width
            val height = originalBitmap.height
            if (width <= maxDimension && height <= maxDimension) return originalBitmap

            val ratio = width.toFloat() / height.toFloat()
            val newWidth: Int
            val newHeight: Int
            if (ratio > 1) {
                newWidth = maxDimension
                newHeight = (maxDimension / ratio).toInt()
            } else {
                newHeight = maxDimension
                newWidth = (maxDimension * ratio).toInt()
            }
            Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

// ==========================================
// 5.5 МАСКОТ ПАНДА (НЕЙРОПОМОЩНИК)
// ==========================================
enum class MascotPose { CENTER, LEFT, RIGHT }

@Composable
fun MascotImage(
    pose: MascotPose,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val resName = when (pose) {
        MascotPose.CENTER -> "mascot_center"
        MascotPose.LEFT -> "mascot_left"
        MascotPose.RIGHT -> "mascot_right"
    }
    val resId = remember(resName) {
        context.resources.getIdentifier(resName, "drawable", context.packageName)
    }

    if (resId != 0) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = resId),
            contentDescription = "Панда маскот",
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(Color(0xFF1B1E23))
                .border(1.5.dp, Color(0xFF10B981).copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when (pose) {
                    MascotPose.CENTER -> "🐼"
                    MascotPose.LEFT -> "👈🐼"
                    MascotPose.RIGHT -> "🐼👉"
                },
                fontSize = 24.sp
            )
        }
    }
}

@Composable
fun MascotAvatar(
    pose: MascotPose,
    palette: ThemePalette,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.surfaceCardLight)
            .border(1.5.dp, palette.accentPrimary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        MascotImage(
            pose = pose,
            modifier = Modifier.fillMaxSize()
        )
    }
}


// ==========================================
// 6. ГЛАВНАЯ ACTIVITY
// ==========================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val viewModel = remember { ChatViewModel(context) }
            val palette = getThemePalette(viewModel.currentTheme)
            var currentScreen by remember { mutableStateOf("start") }

            BackHandler(enabled = currentScreen != "start") {
                currentScreen = when (currentScreen) {
                    "minigame" -> "dictionary"
                    "dictionary", "grammar", "irregular_verbs" -> "textbook"
                    else -> "start"
                }
            }

            MaterialTheme(
                colorScheme = if (palette.isLight) {
                    lightColorScheme(
                        background = palette.darkBg,
                        surface = palette.surfaceCard,
                        primary = palette.accentPrimary
                    )
                } else {
                    darkColorScheme(
                        background = palette.darkBg,
                        surface = palette.surfaceCard,
                        primary = palette.accentPrimary
                    )
                }
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = palette.darkBg
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            if (targetState == "settings" || targetState == "textbook" || targetState == "dictionary" || targetState == "grammar" || targetState == "irregular_verbs" || targetState == "minigame" || (initialState == "start" && targetState == "chat")) {
                                (slideInVertically(
                                    initialOffsetY = { (it * 0.16f).toInt() },
                                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                                ) + scaleIn(
                                    initialScale = 0.88f,
                                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                                ) + fadeIn(animationSpec = tween(280)))
                                    .togetherWith(
                                        scaleOut(
                                            targetScale = 1.08f,
                                            animationSpec = tween(350, easing = FastOutSlowInEasing)
                                        ) + fadeOut(animationSpec = tween(240))
                                    )
                            } else {
                                (scaleIn(
                                    initialScale = 1.08f,
                                    animationSpec = tween(350, easing = FastOutSlowInEasing)
                                ) + fadeIn(animationSpec = tween(280)))
                                    .togetherWith(
                                        slideOutVertically(
                                            targetOffsetY = { (it * 0.16f).toInt() },
                                            animationSpec = tween(350, easing = FastOutSlowInEasing)
                                        ) + scaleOut(
                                            targetScale = 0.88f,
                                            animationSpec = tween(350, easing = FastOutSlowInEasing)
                                        ) + fadeOut(animationSpec = tween(230))
                                    )
                            }
                        },
                        label = "ScreenTransition"
                    ) { targetScreen ->
                        when (targetScreen) {
                            "start" -> StartMenuScreen(
                                viewModel = viewModel,
                                palette = palette,
                                onStartClick = { currentScreen = "chat" },
                                onDictionaryClick = { currentScreen = "textbook" },
                                onSettingsClick = { currentScreen = "settings" },
                                onExitClick = { (context as? Activity)?.finish() }
                            )
                            "textbook" -> TextbookScreen(
                                palette = palette,
                                wordCount = viewModel.getAllWords().size,
                                grammarCount = SchoolGrammar.modules.sumOf { it.topics.size },
                                verbCount = SchoolIrregularVerbs.verbs.size,
                                onBack = { currentScreen = "start" },
                                onOpenDictionary = { currentScreen = "dictionary" },
                                onOpenGrammar = { currentScreen = "grammar" },
                                onOpenIrregularVerbs = { currentScreen = "irregular_verbs" }
                            )
                            "chat" -> ChatScreen(
                                viewModel = viewModel,
                                palette = palette,
                                onBackToMenu = { currentScreen = "start" },
                                onOpenSettings = { currentScreen = "settings" }
                            )
                            "dictionary" -> DictionaryScreen(
                                viewModel = viewModel,
                                palette = palette,
                                onBack = { currentScreen = "textbook" },
                                onOpenMiniGames = { currentScreen = "minigame" }
                            )
                            "grammar" -> GrammarScreen(
                                palette = palette,
                                onBack = { currentScreen = "textbook" }
                            )
                            "irregular_verbs" -> IrregularVerbsScreen(
                                palette = palette,
                                onBack = { currentScreen = "textbook" }
                            )
                            "minigame" -> MiniGameScreen(
                                palette = palette,
                                viewModel = viewModel,
                                onBack = { currentScreen = "dictionary" }
                            )
                            "settings" -> SettingsScreen(
                                viewModel = viewModel,
                                palette = palette,
                                onBack = { currentScreen = "start" }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. СТАРТОВОЕ МЕНЮ
// ==========================================
@Composable
fun StartMenuScreen(
    viewModel: ChatViewModel,
    palette: ThemePalette,
    onStartClick: () -> Unit,
    onDictionaryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExitClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.darkBg)
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .background(palette.surfaceCard, CircleShape)
                .border(1.dp, palette.borderMuted, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Настройки",
                tint = palette.accentPrimary
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(palette.surfaceCard)
                    .border(2.dp, palette.accentPrimary.copy(alpha = 0.5f), RoundedCornerShape(30.dp))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                MascotImage(
                    pose = MascotPose.CENTER,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "English Tutor",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textMain,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Твой персональный умный наставник\nпо английскому языку на базе нейросети",
                fontSize = 14.sp,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(34.dp))

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "Начать диалог",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (palette.isLight) Color.White else palette.darkBg
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDictionaryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.linearGradient(listOf(palette.accentPrimary.copy(alpha = 0.5f), palette.accentPrimary))
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceCard)
            ) {
                Icon(
                    imageVector = Icons.Default.Book,
                    contentDescription = null,
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Учебник (Spotlight 8)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMain
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceCard)
            ) {
                Text(
                    text = "Настройки",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textMain
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onExitClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceCard.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "Выйти",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textMuted
                )
            }
        }

        Text(
            text = "prod. by gwndr6",
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = palette.textMuted.copy(alpha = 0.6f),
            letterSpacing = 1.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

// ==========================================
// 8. ЭКРАН НАСТРОЕК
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ChatViewModel,
    palette: ThemePalette,
    onBack: () -> Unit
) {
    var tempKey by remember { mutableStateOf(viewModel.customApiKey) }
    var keySavedMessage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Настройки", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textMain)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Text(
                    text = "Источник API Ключа",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
                Text(
                    text = "Выберите, использовать ли встроенный ключ создателя или свой собственный",
                    fontSize = 13.sp,
                    color = palette.textMuted,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.borderMuted, RoundedCornerShape(14.dp))
                ) {
                    val isMasterActive = !viewModel.useCustomApiKey
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setKeyMode(false) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Общий ключ создателя (по умолчанию)",
                                fontSize = 14.sp,
                                color = if (isMasterActive) palette.accentPrimary else palette.textMain,
                                fontWeight = if (isMasterActive) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (MASTER_API_KEY.isNotBlank()) "✓ Встроенный ключ активен — вводить ничего не нужно" else "Встроенный ключ пока не указан в коде",
                                fontSize = 12.sp,
                                color = if (MASTER_API_KEY.isNotBlank()) Color(0xFF4ADE80) else palette.textMuted
                            )
                        }
                        if (isMasterActive) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Выбрано",
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.borderMuted)
                    )

                    val isCustomActive = viewModel.useCustomApiKey
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setKeyMode(true) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Использовать свой личный ключ",
                                fontSize = 14.sp,
                                color = if (isCustomActive) palette.accentPrimary else palette.textMain,
                                fontWeight = if (isCustomActive) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ввести собственный персональный API ключ Google AI Studio",
                                fontSize = 12.sp,
                                color = palette.textMuted
                            )
                        }
                        if (isCustomActive) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Выбрано",
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = viewModel.useCustomApiKey) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = tempKey,
                                    onValueChange = {
                                        tempKey = it
                                        keySavedMessage = false
                                    },
                                    placeholder = { Text("AIzaSy...", color = palette.textMuted.copy(alpha = 0.5f)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = palette.surfaceCardLight,
                                        unfocusedContainerColor = palette.surfaceCardLight,
                                        focusedBorderColor = palette.accentPrimary,
                                        unfocusedBorderColor = palette.borderMuted,
                                        focusedTextColor = palette.textMain,
                                        unfocusedTextColor = palette.textMain
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        viewModel.updateCustomApiKey(tempKey)
                                        keySavedMessage = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                                ) {
                                    Text(
                                        text = if (keySavedMessage) "✓ Сохранено!" else "Сохранить личный ключ",
                                        color = if (palette.isLight) Color.White else palette.darkBg,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = viewModel.useCustomApiKey) {
                    Column {
                        Text(
                            text = "Модель Gemini",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "Выберите модель для общения (по умолчанию выбирается автоматически)",
                            fontSize = 13.sp,
                            color = palette.textMuted,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceCard)
                                .border(1.dp, palette.borderMuted, RoundedCornerShape(14.dp))
                        ) {
                            GeminiModelChoice.values().forEach { choice ->
                                val isSelected = viewModel.currentModelChoice == choice
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.updateModelChoice(choice) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = choice.displayName,
                                        fontSize = 14.sp,
                                        color = if (isSelected) palette.accentPrimary else palette.textMain,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Выбрано",
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Цветовая тема (Цветокор)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
                Text(
                    text = "Выберите оформление интерфейса",
                    fontSize = 13.sp,
                    color = palette.textMuted,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.borderMuted, RoundedCornerShape(14.dp))
                ) {
                    AppTheme.values().forEach { theme ->
                        val isSelected = viewModel.currentTheme == theme
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.updateTheme(theme) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val themePalette = getThemePalette(theme)
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(themePalette.accentPrimary)
                                    .border(1.dp, palette.borderMuted, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = theme.title,
                                fontSize = 14.sp,
                                color = if (isSelected) palette.accentPrimary else palette.textMain,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Выбрано",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. ЭКРАН ЧАТА
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    palette: ThemePalette,
    onBackToMenu: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showHistorySheet by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> viewModel.onImageSelected(uri) }
    )

    LaunchedEffect(viewModel.messages.size, viewModel.retryStatusMessage) {
        if (viewModel.messages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.messages.size - 1)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceCardLight)
                                .border(1.5.dp, palette.accentPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            MascotImage(
                                pose = MascotPose.CENTER,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Панда Тьютор 🐼",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                maxLines = 1
                            )
                            Text(
                                text = if (viewModel.effectiveApiKey.isNotBlank()) "Онлайн • Память активна" else "Требуется API ключ",
                                fontSize = 12.sp,
                                color = if (viewModel.effectiveApiKey.isNotBlank()) palette.accentPrimary else Color(0xFFF59E0B)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackToMenu) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Меню",
                            tint = palette.textMain
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showHistorySheet = true }) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "История чатов",
                            tint = palette.textMain
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Настройки",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        },
        bottomBar = {
            BottomInputBar(
                inputText = viewModel.inputText,
                selectedImageUri = viewModel.selectedImageUri,
                isBusy = viewModel.isBusy,
                palette = palette,
                onTextChanged = { viewModel.inputText = it },
                onAttachImageClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRemoveImageClick = { viewModel.clearSelectedImage() },
                onSendClick = { viewModel.sendMessage(context) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(palette.darkBg)
        ) {
            AnimatedVisibility(
                visible = viewModel.retryStatusMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF261D13))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFFF59E0B)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = viewModel.retryStatusMessage.orEmpty(),
                            color = Color(0xFFFDE68A),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.messages, key = { it.id }) { msg ->
                    var isVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { isVisible = true }

                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(260)) + slideInVertically(
                            initialOffsetY = { 28 },
                            animationSpec = tween(260, easing = FastOutSlowInEasing)
                        )
                    ) {
                        MessageBubble(message = msg, palette = palette)
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ChatHistoryBottomSheet(
            viewModel = viewModel,
            palette = palette,
            onDismiss = { showHistorySheet = false }
        )
    }
}

// ==========================================
// 10. ИСТОРИЯ ЧАТОВ (BOTTOM SHEET)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatHistoryBottomSheet(
    viewModel: ChatViewModel,
    palette: ThemePalette,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(palette.borderMuted)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "История диалогов",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = palette.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    viewModel.createNewChat()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = if (palette.isLight) Color.White else palette.darkBg,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Создать новый чат",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (palette.isLight) Color.White else palette.darkBg
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.sessions, key = { it.id }) { session ->
                    val isActive = session.id == viewModel.activeSessionId
                    val dateFormatted = remember(session.createdAt) {
                        val sdf = SimpleDateFormat("dd.MM, HH:mm", Locale.getDefault())
                        sdf.format(Date(session.createdAt))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isActive) palette.surfaceCardLight else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (isActive) palette.accentPrimary.copy(alpha = 0.6f) else palette.borderMuted,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                viewModel.switchChat(session.id)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = if (isActive) palette.accentPrimary else palette.textMuted,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.title,
                                fontSize = 14.sp,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                color = palette.textMain,
                                maxLines = 1
                            )
                            Text(
                                text = "${session.messages.count { !it.isPending }} сообщ. • $dateFormatted",
                                fontSize = 11.sp,
                                color = palette.textMuted
                            )
                        }

                        if (viewModel.sessions.size > 1) {
                            IconButton(
                                onClick = { viewModel.deleteChat(session.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Удалить чат",
                                    tint = palette.textMuted.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ==========================================
// 11. ПУЗЫРИ СООБЩЕНИЙ
// ==========================================
@Composable
fun MessageBubble(message: ChatMessage, palette: ThemePalette) {
    val isUser = message.role == MessageRole.USER
    val bubbleColor = if (isUser) palette.bubbleUser else palette.bubbleBot
    val textColor = if (isUser && palette.isLight) Color.White else palette.textMain

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            MascotImage(
                pose = MascotPose.LEFT,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.borderMuted, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier
                .widthIn(max = 285.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .background(bubbleColor)
                .border(
                    width = 1.dp,
                    color = if (isUser) Color.Transparent else palette.borderMuted,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .padding(14.dp)
        ) {
            if (message.imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(model = message.imageUri),
                    contentDescription = "Фото",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            AnimatedContent(
                targetState = message.isPending,
                transitionSpec = {
                    (fadeIn(tween(350)) + scaleIn(initialScale = 0.96f, animationSpec = tween(350)))
                        .togetherWith(fadeOut(tween(180)))
                },
                label = "MessageStateTransition"
            ) { isPending ->
                if (isPending) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = palette.accentPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (message.isRetrying) "Повторная попытка..." else "Печатает...",
                            fontSize = 13.sp,
                            color = palette.textMuted
                        )
                    }
                } else {
                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            color = textColor,
                            fontSize = 15.sp,
                            lineHeight = 21.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 12. НИЖНЯЯ ПАНЕЛЬ ВВОДА
// ==========================================
@Composable
fun BottomInputBar(
    inputText: String,
    selectedImageUri: Uri?,
    isBusy: Boolean,
    palette: ThemePalette,
    onTextChanged: (String) -> Unit,
    onAttachImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
    onSendClick: () -> Unit
) {
    Surface(
        color = palette.surfaceCard,
        tonalElevation = 6.dp,
        modifier = Modifier.border(width = 1.dp, color = palette.borderMuted)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            AnimatedVisibility(visible = selectedImageUri != null) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .size(68.dp)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(model = selectedImageUri),
                        contentDescription = "Выбранное фото",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    IconButton(
                        onClick = onRemoveImageClick,
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.TopEnd)
                            .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Удалить",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onAttachImageClick,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Фото",
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = onTextChanged,
                    placeholder = {
                        Text(
                            "Напишите вопрос или прикрепите фото...",
                            fontSize = 14.sp,
                            color = palette.textMuted
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.surfaceCardLight,
                        unfocusedContainerColor = palette.surfaceCardLight,
                        focusedBorderColor = palette.accentPrimary.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = palette.textMain,
                        unfocusedTextColor = palette.textMain
                    ),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onSendClick,
                    enabled = !isBusy && (inputText.isNotBlank() || selectedImageUri != null),
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            if (!isBusy && (inputText.isNotBlank() || selectedImageUri != null))
                                palette.accentPrimary
                            else
                                palette.surfaceCardLight,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Отправить",
                        tint = if (!isBusy && (inputText.isNotBlank() || selectedImageUri != null))
                            (if (palette.isLight) Color.White else palette.darkBg)
                        else
                            palette.textMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}


// ==========================================
// 13. ЭКРАН СЛОВАРЯ (С ОТДЕЛЬНОЙ КНОПКОЙ МИНИ-ИГР И ДОБАВЛЕНИЕМ СВОИХ СЛОВ)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    viewModel: ChatViewModel,
    palette: ThemePalette,
    onBack: () -> Unit,
    onOpenMiniGames: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedModule by remember { mutableStateOf<Int?>(1) }
    var selectedModuleNumForSection by remember { mutableStateOf<Int?>(null) }
    var selectedSectionTitle by remember { mutableStateOf<String?>(null) }
    var showAddWordDialog by remember { mutableStateOf(false) }

    val combinedModules = remember(viewModel.customWords) {
        viewModel.getCombinedModules()
    }
    val allWordsList = remember(viewModel.customWords) {
        viewModel.getAllWords()
    }

    BackHandler(enabled = selectedSectionTitle != null) {
        selectedSectionTitle = null
        selectedModuleNumForSection = null
    }

    if (selectedSectionTitle != null && selectedModuleNumForSection != null) {
        val targetMod = combinedModules.firstOrNull { it.number == selectedModuleNumForSection }
        val activeSection = targetMod?.sections?.firstOrNull { it.title.equals(selectedSectionTitle, ignoreCase = true) }

        if (activeSection != null) {
            SectionWordsView(
                section = activeSection,
                palette = palette,
                viewModel = viewModel,
                onBackToModules = {
                    selectedSectionTitle = null
                    selectedModuleNumForSection = null
                },
                onAddWordClick = { showAddWordDialog = true }
            )

            if (showAddWordDialog) {
                AddCustomWordDialog(
                    initialModuleNum = selectedModuleNumForSection!!,
                    initialSection = activeSection.title,
                    palette = palette,
                    onDismiss = { showAddWordDialog = false },
                    onSave = { word, trans, modNum, sec ->
                        viewModel.addCustomWord(word, trans, modNum, sec)
                        showAddWordDialog = false
                    }
                )
            }
            return
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Словарь учебника",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "Всего слов: ${allWordsList.size} (включая свои)",
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.textMain
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAddWordDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.PostAdd,
                            contentDescription = "Добавить слово",
                            tint = palette.accentPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // 1. ОТДЕЛЬНАЯ КНОПКА "МИНИ-ИГРА" (ВЫНЕСЕНА ОТДЕЛЬНО ДЛЯ КРАСОТЫ И ЗАМЕТНОСТИ)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMiniGames() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(
                        listOf(palette.accentPrimary.copy(alpha = 0.85f), palette.accentSecondary)
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎮", fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Мини-игры • Проверка слов",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "Словарный диктант на школьную оценку от Панды",
                            fontSize = 12.sp,
                            color = palette.textMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Открыть",
                        modifier = Modifier.rotate(180f),
                        tint = palette.accentPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. БЛОК ПОИСКА И КНОПКА "+ СВОЁ СЛОВО"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MODULES 1–8",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp,
                                color = palette.accentPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• Поиск слова",
                                fontSize = 12.sp,
                                color = palette.textMuted
                            )
                        }

                        TextButton(
                            onClick = { showAddWordDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+ Своё слово",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Поиск слова или перевода...",
                                fontSize = 14.sp,
                                color = palette.textMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Поиск",
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Очистить",
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.surfaceCardLight,
                            unfocusedContainerColor = palette.surfaceCardLight,
                            focusedBorderColor = palette.accentPrimary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = palette.textMain,
                            unfocusedTextColor = palette.textMain
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // РЕЗУЛЬТАТЫ ПОИСКА ИЛИ СПИСОК МОДУЛЕЙ
            if (searchQuery.isNotBlank()) {
                val queryClean = searchQuery.trim().lowercase()
                val searchResults = remember(queryClean, allWordsList) {
                    allWordsList.filter {
                        it.word.lowercase().contains(queryClean) || it.translation.lowercase().contains(queryClean)
                    }.sortedBy { it.word.lowercase() }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Результаты поиска",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textMain
                    )
                    Text(
                        text = "Найдено: ${searchResults.size}",
                        fontSize = 12.sp,
                        color = palette.accentPrimary
                    )
                }

                if (searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Слово не найдено в словаре",
                                fontSize = 14.sp,
                                color = palette.textMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { showAddWordDialog = true }) {
                                Text(
                                    text = "Добавить это слово в словарь? ➔",
                                    color = palette.accentPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = searchResults,
                            key = { index, wordItem -> "${wordItem.moduleNum}_${wordItem.section}_${wordItem.word}_${wordItem.isCustom}_$index" }
                        ) { _, wordItem ->
                            WordCard(
                                word = wordItem,
                                palette = palette,
                                showModuleBadge = true,
                                onDeleteCustom = { viewModel.deleteCustomWord(wordItem) }
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Выберите модуль (1–8):",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textMain
                    )
                    if (viewModel.customWords.isNotEmpty()) {
                        Text(
                            text = "Своих слов: ${viewModel.customWords.size}",
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(combinedModules, key = { it.number }) { module ->
                        val isExpanded = expandedModule == module.number

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isExpanded) palette.surfaceCard else palette.surfaceCard.copy(alpha = 0.85f)
                            ),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = Brush.linearGradient(
                                    listOf(
                                        if (isExpanded) palette.accentPrimary.copy(alpha = 0.6f) else palette.borderMuted,
                                        palette.borderMuted
                                    )
                                )
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedModule = if (isExpanded) null else module.number
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isExpanded) palette.accentPrimary else palette.surfaceCardLight
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${module.number}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isExpanded) {
                                                if (palette.isLight) Color.White else palette.darkBg
                                            } else palette.textMain
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Module ${module.number}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textMain
                                        )
                                        Text(
                                            text = "${module.name} • ${module.sections.sumOf { it.words.size }} слов",
                                            fontSize = 12.sp,
                                            color = palette.textMuted
                                        )
                                    }

                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Раскрыть",
                                        tint = if (isExpanded) palette.accentPrimary else palette.textMuted
                                    )
                                }

                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically(tween(300)) + fadeIn(tween(250)),
                                    exit = shrinkVertically(tween(250)) + fadeOut(tween(200))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 14.dp)
                                    ) {
                                        Text(
                                            text = "Разделы модуля:",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.accentPrimary,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            module.sections.forEach { section ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(palette.surfaceCardLight)
                                                        .border(1.dp, palette.borderMuted, RoundedCornerShape(12.dp))
                                                        .clickable {
                                                            selectedModuleNumForSection = module.number
                                                            selectedSectionTitle = section.title
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(palette.accentPrimary.copy(alpha = 0.15f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = section.sectionCode,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = palette.accentPrimary
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Text(
                                                            text = section.title,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = palette.textMain
                                                        )
                                                    }

                                                    Text(
                                                        text = "${section.words.size} сл. →",
                                                        fontSize = 12.sp,
                                                        color = palette.textMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWordDialog) {
        AddCustomWordDialog(
            initialModuleNum = 1,
            initialSection = "1a",
            palette = palette,
            onDismiss = { showAddWordDialog = false },
            onSave = { word, trans, modNum, sec ->
                viewModel.addCustomWord(word, trans, modNum, sec)
                showAddWordDialog = false
            }
        )
    }
}

// ==========================================
// 14. ЭКРАН СЛОВ ВЫБРАННОГО РАЗДЕЛА
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionWordsView(
    section: DictSection,
    palette: ThemePalette,
    viewModel: ChatViewModel,
    onBackToModules: () -> Unit,
    onAddWordClick: () -> Unit
) {
    val sortedWords = remember(section.words) {
        section.words.sortedBy { it.word.lowercase() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = section.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "${sortedWords.size} слов и выражений",
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackToModules) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "К разделам",
                            tint = palette.textMain
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAddWordClick) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Добавить слово",
                            tint = palette.accentPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(
                items = sortedWords,
                key = { index, word -> "${word.moduleNum}_${word.section}_${word.word}_${word.isCustom}_$index" }
            ) { _, word ->
                WordCard(
                    word = word,
                    palette = palette,
                    showModuleBadge = false,
                    onDeleteCustom = { viewModel.deleteCustomWord(word) }
                )
            }
        }
    }
}

@Composable
fun WordCard(
    word: DictWord,
    palette: ThemePalette,
    showModuleBadge: Boolean,
    onDeleteCustom: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (word.isCustom) palette.surfaceCardLight else palette.surfaceCard
        ),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    if (word.isCustom) palette.accentPrimary.copy(alpha = 0.5f) else palette.borderMuted,
                    palette.borderMuted
                )
            )
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = word.word,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                    if (word.isCustom) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "✨ Своё",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentPrimary
                        )
                    }
                }

                if (showModuleBadge) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Mod ${word.moduleNum} • ${word.section}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accentPrimary
                        )
                    }
                }

                if (word.isCustom && onDeleteCustom != null) {
                    IconButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Удалить своё слово",
                            tint = palette.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (word.transcription.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = word.transcription,
                    fontSize = 12.sp,
                    color = palette.accentPrimary.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = word.translation,
                fontSize = 14.sp,
                color = palette.textMuted,
                lineHeight = 19.sp
            )
        }
    }
}

// ==========================================
// 15. ДИАЛОГ ДОБАВЛЕНИЯ СВОЕГО СЛОВА
// ==========================================
@Composable
fun AddCustomWordDialog(
    initialModuleNum: Int,
    initialSection: String,
    palette: ThemePalette,
    onDismiss: () -> Unit,
    onSave: (word: String, translation: String, moduleNum: Int, section: String) -> Unit
) {
    var wordInput by remember { mutableStateOf("") }
    var translationInput by remember { mutableStateOf("") }
    var selectedModule by remember { mutableStateOf(initialModuleNum) }
    var selectedSection by remember { mutableStateOf(initialSection) }

    val currentMod = remember(selectedModule) {
        SchoolDictionary.modules.firstOrNull { it.number == selectedModule } ?: SchoolDictionary.modules.first()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = {
            Text(
                text = "Добавить своё слово",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Слово появится в выбранном модуле и будет участвовать в поиске и тестах.",
                    fontSize = 12.sp,
                    color = palette.textMuted
                )

                OutlinedTextField(
                    value = wordInput,
                    onValueChange = { wordInput = it },
                    label = { Text("Слово на английском") },
                    placeholder = { Text("e.g. curiosity") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.borderMuted,
                        focusedTextColor = palette.textMain,
                        unfocusedTextColor = palette.textMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = translationInput,
                    onValueChange = { translationInput = it },
                    label = { Text("Перевод на русский") },
                    placeholder = { Text("e.g. любопытство") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.borderMuted,
                        focusedTextColor = palette.textMain,
                        unfocusedTextColor = palette.textMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Выберите модуль:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMain
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (1..8).forEach { num ->
                        val isSel = num == selectedModule
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) palette.accentPrimary else palette.surfaceCardLight)
                                .clickable {
                                    selectedModule = num
                                    val nextMod = SchoolDictionary.modules.first { it.number == num }
                                    selectedSection = nextMod.sections.first().title
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$num",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) (if (palette.isLight) Color.White else palette.darkBg) else palette.textMain
                            )
                        }
                    }
                }

                Text(
                    text = "Раздел модуля (${currentMod.name}):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMain
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentMod.sections.take(6).forEach { sec ->
                        val isSel = sec.title == selectedSection
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) palette.accentPrimary else palette.surfaceCardLight)
                                .clickable { selectedSection = sec.title },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sec.sectionCode,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) (if (palette.isLight) Color.White else palette.darkBg) else palette.textMain
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (wordInput.isNotBlank() && translationInput.isNotBlank()) {
                        onSave(wordInput, translationInput, selectedModule, selectedSection)
                    }
                },
                enabled = wordInput.isNotBlank() && translationInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
            ) {
                Text(
                    text = "Добавить",
                    color = if (palette.isLight) Color.White else palette.darkBg,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = palette.textMuted)
            }
        }
    )
}

// ==========================================
// 16. МИНИ-ИГРЫ: ПРОВЕРКА СЛОВ С ОЦЕНКОЙ НЕЙРОСЕТЬЮ
// ==========================================
enum class MiniGameStage { SETUP, PLAYING, EVALUATING, RESULT }
enum class GameDirection(val title: String) {
    EN_TO_RU("🇬🇧 Английский ➔ 🇷🇺 Русский"),
    RU_TO_EN("🇷🇺 Русский ➔ 🇬🇧 Английский")
}

data class QuizItem(
    val word: DictWord,
    val userAnswer: String = "",
    val aiStatus: String = "", // "CORRECT", "TYPO", "WRONG"
    val aiFeedback: String = ""
)

data class QuizEvaluationResult(
    val grade: Int = 5,
    val comment: String = "",
    val correctCount: Int = 0,
    val totalCount: Int = 0,
    val items: List<QuizItem> = emptyList()
)

suspend fun evaluateQuizWithAI(
    apiKey: String,
    modelName: String,
    direction: GameDirection,
    items: List<QuizItem>,
    strictTypoPenalty: Boolean = false
): QuizEvaluationResult {
    if (apiKey.isBlank()) {
        return evaluateLocally(direction, items, strictTypoPenalty)
    }

    val dirName = if (direction == GameDirection.EN_TO_RU) "Английский -> Русский" else "Русский -> Английский"
    val promptBuilder = StringBuilder()
    promptBuilder.append("Ты строгий, но справедливый школьный учитель английского языка.\n")
    promptBuilder.append("Проверь словарный диктант ученика ($dirName).\n")
    promptBuilder.append("ПРАВИЛА ОЦЕНИВАНИЯ:\n")
    if (!strictTypoPenalty) {
        promptBuilder.append("1. СТРОГОЕ ПРАВИЛО: ЗА ОПЕЧАТКИ ОЦЕНКА ВООБЩЕ НЕ СНИЖАЕТСЯ! Если в слове опечатка (1-2 буквы), перепутаны буквы или указан близкий синоним, ставь статус 'TYPO', но считай слово КАК ПОЛНОСТЬЮ ПРАВИЛЬНЫЙ ОТВЕТ (100% балл)! Занижать итоговую оценку из-за опечаток ЗАПРЕЩЕНО.\n")
    } else {
        promptBuilder.append("1. Включен строгий режим: опечатки ('TYPO') снижают оценку и дают только 0.5 балла.\n")
    }
    promptBuilder.append("2. Статус каждого слова: 'CORRECT' (верно/синоним), 'TYPO' (опечатка, но слово понятно), 'WRONG' (неверно).\n")
    promptBuilder.append("3. Выстави классическую российскую школьную оценку (число от 2 до 5):\n")
    promptBuilder.append("   - 5 (Отлично): 85-100% правильных ответов\n")
    promptBuilder.append("   - 4 (Хорошо): 70-84% правильных ответов\n")
    promptBuilder.append("   - 3 (Удовлетворительно): 50-69% правильных ответов\n")
    promptBuilder.append("   - 2 (Неудовлетворительно): меньше 50%\n")
    promptBuilder.append("4. Краткий добрый комментарий учителя на русском языке (1-2 предложения) с похвалой от Панды.\n\n")
    promptBuilder.append("Ответы ученика:\n")
    items.forEachIndexed { idx, q ->
        val qWord = if (direction == GameDirection.EN_TO_RU) q.word.word else q.word.translation
        val expWord = if (direction == GameDirection.EN_TO_RU) q.word.translation else q.word.word
        promptBuilder.append("${idx + 1}. Вопрос: '$qWord' | Ожидалось: '$expWord' | Ответ ученика: '${q.userAnswer.ifBlank { "(пропущено)" }}'\n")
    }
    promptBuilder.append("\nОтветь ТОЛЬКО в формате JSON без markdown форматирования:\n")
    promptBuilder.append("{\"grade\": 5, \"comment\": \"...\", \"reviews\": [{\"status\": \"CORRECT\", \"feedback\": \"...\"}]}")

    return try {
        val model = GenerativeModel(
            modelName = modelName.ifBlank { "gemini-3.5-flash-lite" },
            apiKey = apiKey
        )
        val response = withContext(Dispatchers.IO) {
            model.generateContent(promptBuilder.toString()).text.orEmpty()
        }
        val jsonStart = response.indexOf("{")
        val jsonEnd = response.lastIndexOf("}")
        if (jsonStart != -1 && jsonEnd != -1 && jsonEnd > jsonStart) {
            val jsonStr = response.substring(jsonStart, jsonEnd + 1)
            val root = JSONObject(jsonStr)
            val grade = root.optInt("grade", 4).coerceIn(2, 5)
            val comment = root.optString("comment", "Молодец, отличная попытка!")
            val reviewsArr = root.optJSONArray("reviews")
            val evaluated = items.mapIndexed { i, item ->
                val rObj = reviewsArr?.optJSONObject(i)
                val status = rObj?.optString("status", "CORRECT") ?: "CORRECT"
                val fb = rObj?.optString("feedback", "") ?: ""
                item.copy(aiStatus = status, aiFeedback = fb)
            }
            val correctCount = if (!strictTypoPenalty) {
                evaluated.count { it.aiStatus == "CORRECT" || it.aiStatus == "TYPO" }
            } else {
                evaluated.count { it.aiStatus == "CORRECT" }
            }
            QuizEvaluationResult(
                grade = grade,
                comment = comment,
                correctCount = correctCount,
                totalCount = items.size,
                items = evaluated
            )
        } else {
            evaluateLocally(direction, items, strictTypoPenalty)
        }
    } catch (e: Exception) {
        evaluateLocally(direction, items, strictTypoPenalty)
    }
}

fun evaluateLocally(
    direction: GameDirection,
    items: List<QuizItem>,
    strictTypoPenalty: Boolean = false
): QuizEvaluationResult {
    val evaluated = items.map { item ->
        val user = item.userAnswer.trim().lowercase()
        val expected = if (direction == GameDirection.EN_TO_RU) item.word.translation.lowercase() else item.word.word.lowercase()
        val isExact = user.isNotEmpty() && (expected.contains(user) || user.contains(expected))
        val isTypo = !isExact && user.isNotEmpty() && user.length >= 3 && expected.split(",", "/", " ").any { part ->
            val p = part.trim()
            p.length >= 3 && (p.startsWith(user.take(3)) || user.startsWith(p.take(3)))
        }
        val status = when {
            isExact -> "CORRECT"
            isTypo -> "TYPO"
            else -> "WRONG"
        }
        val feedback = when (status) {
            "CORRECT" -> "Верно"
            "TYPO" -> if (!strictTypoPenalty) "Опечатка (зачтено, оценка не снижена)" else "Опечатка (снижен балл)"
            else -> "Ожидалось: $expected"
        }
        item.copy(aiStatus = status, aiFeedback = feedback)
    }

    val correctPoints = if (strictTypoPenalty) {
        evaluated.count { it.aiStatus == "CORRECT" }
    } else {
        evaluated.count { it.aiStatus == "CORRECT" || it.aiStatus == "TYPO" }
    }

    val percent = if (items.isNotEmpty()) (correctPoints * 100) / items.size else 0
    val grade = when {
        percent >= 85 -> 5
        percent >= 70 -> 4
        percent >= 50 -> 3
        else -> 2
    }
    val comment = when (grade) {
        5 -> "Отличная работа! Прекрасное знание слов этого раздела."
        4 -> "Хороший результат! Почти все слова переведены точно."
        3 -> "Неплохо, но есть над чем поработать. Рекомендую повторить слова раздела!"
        else -> "Нужно обязательно подучить слова из этого раздела и пройти тест снова!"
    }
    return QuizEvaluationResult(
        grade = grade,
        comment = comment,
        correctCount = correctPoints,
        totalCount = items.size,
        items = evaluated
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniGameScreen(
    palette: ThemePalette,
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var stage by remember { mutableStateOf(MiniGameStage.SETUP) }
    var selectedModuleNum by remember { mutableStateOf(1) }
    var selectedSectionCode by remember { mutableStateOf("1a") }
    var direction by remember { mutableStateOf(GameDirection.EN_TO_RU) }

    var enablePandaEvaluation by remember { mutableStateOf(true) }
    var strictTypoPenalty by remember { mutableStateOf(false) }

    val combinedModules = remember(viewModel.customWords) {
        viewModel.getCombinedModules()
    }

    val currentModule = remember(selectedModuleNum, combinedModules) {
        combinedModules.firstOrNull { it.number == selectedModuleNum } ?: combinedModules.first()
    }
    val currentSection = remember(currentModule, selectedSectionCode) {
        currentModule.sections.firstOrNull { it.title.equals(selectedSectionCode, ignoreCase = true) }
            ?: currentModule.sections.first()
    }

    var selectAllWords by remember { mutableStateOf(true) }
    var selectedWordKeys by remember(currentSection) {
        mutableStateOf(currentSection.words.map { it.word }.toSet())
    }

    var quizItems by remember { mutableStateOf<List<QuizItem>>(emptyList()) }
    var currentWordIndex by remember { mutableStateOf(0) }
    var currentAnswerInput by remember { mutableStateOf("") }
    var evaluationResult by remember { mutableStateOf<QuizEvaluationResult?>(null) }
    val scope = rememberCoroutineScope()

    fun finishQuiz(finalItems: List<QuizItem>) {
        if (enablePandaEvaluation) {
            stage = MiniGameStage.EVALUATING
            scope.launch {
                evaluationResult = evaluateQuizWithAI(
                    apiKey = viewModel.effectiveApiKey,
                    modelName = viewModel.currentModelChoice.modelId.orEmpty(),
                    direction = direction,
                    items = finalItems,
                    strictTypoPenalty = strictTypoPenalty
                )
                stage = MiniGameStage.RESULT
            }
        } else {
            evaluationResult = evaluateLocally(
                direction = direction,
                items = finalItems,
                strictTypoPenalty = false
            )
            stage = MiniGameStage.RESULT
        }
    }

    BackHandler(enabled = stage == MiniGameStage.PLAYING || stage == MiniGameStage.RESULT) {
        stage = MiniGameStage.SETUP
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (stage) {
                                MiniGameStage.SETUP -> "Мини-игры: Настройка"
                                MiniGameStage.PLAYING -> "Слово ${currentWordIndex + 1} из ${quizItems.size}"
                                MiniGameStage.EVALUATING -> "Панда проверяет работу..."
                                MiniGameStage.RESULT -> if (enablePandaEvaluation) "Оценка от Панды (AI)" else "Результаты проверки"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        if (stage == MiniGameStage.PLAYING) {
                            Text(
                                text = "Module ${currentModule.number} • ${currentSection.title}",
                                fontSize = 12.sp,
                                color = palette.accentPrimary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (stage == MiniGameStage.PLAYING || stage == MiniGameStage.RESULT) {
                                stage = MiniGameStage.SETUP
                            } else {
                                onBack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            when (stage) {
                MiniGameStage.SETUP -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(listOf(palette.accentPrimary.copy(alpha = 0.4f), palette.borderMuted))
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MascotImage(
                                        pose = MascotPose.CENTER,
                                        modifier = Modifier.size(62.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Панда Бадди на связи! 🐼",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textMain
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Выбери модуль и слова для проверки. Добавленные тобой слова тоже включены!",
                                            fontSize = 12.sp,
                                            color = palette.textMuted,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "1. Выберите цифру модуля (1–8):",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..8).forEach { num ->
                                    val isSelected = num == selectedModuleNum
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) palette.accentPrimary else palette.surfaceCard
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) palette.accentPrimary else palette.borderMuted,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                selectedModuleNum = num
                                                val nextModule = combinedModules.first { it.number == num }
                                                selectedSectionCode = nextModule.sections.first().title
                                                selectAllWords = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$num",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) {
                                                if (palette.isLight) Color.White else palette.darkBg
                                            } else palette.textMain
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "2. Выберите раздел (${currentModule.name}):",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                currentModule.sections.forEach { sec ->
                                    val isSelected = sec.title == currentSection.title
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) palette.surfaceCardLight else palette.surfaceCard
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) palette.accentPrimary else palette.borderMuted,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                selectedSectionCode = sec.title
                                                selectAllWords = true
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) palette.accentPrimary else palette.accentPrimary.copy(alpha = 0.15f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = sec.sectionCode,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) {
                                                        if (palette.isLight) Color.White else palette.darkBg
                                                    } else palette.accentPrimary
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = sec.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = palette.textMain
                                            )
                                        }
                                        Text(
                                            text = "${sec.words.size} сл.",
                                            fontSize = 12.sp,
                                            color = palette.textMuted
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectAllWords = !selectAllWords
                                                if (selectAllWords) {
                                                    selectedWordKeys = currentSection.words.map { it.word }.toSet()
                                                }
                                            },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Учить все слова раздела",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textMain
                                            )
                                            Text(
                                                text = if (selectAllWords) {
                                                    "Выбраны все ${currentSection.words.size} слов раздела"
                                                } else {
                                                    "Выборочный режим: ${selectedWordKeys.size} из ${currentSection.words.size} сл."
                                                },
                                                fontSize = 12.sp,
                                                color = if (selectAllWords) Color(0xFF4ADE80) else palette.accentPrimary
                                            )
                                        }
                                        Checkbox(
                                            checked = selectAllWords,
                                            onCheckedChange = { checked ->
                                                selectAllWords = checked
                                                if (checked) {
                                                    selectedWordKeys = currentSection.words.map { it.word }.toSet()
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = palette.accentPrimary,
                                                checkmarkColor = if (palette.isLight) Color.White else palette.darkBg
                                            )
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = !selectAllWords,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Отметьте нужные слова:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.accentPrimary
                                                )
                                                Row {
                                                    TextButton(
                                                        onClick = { selectedWordKeys = currentSection.words.map { it.word }.toSet() },
                                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Все", fontSize = 12.sp, color = palette.accentPrimary)
                                                    }
                                                    TextButton(
                                                        onClick = { selectedWordKeys = emptySet() },
                                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Снять", fontSize = 12.sp, color = palette.textMuted)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = 260.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(palette.surfaceCardLight)
                                                    .border(1.dp, palette.borderMuted, RoundedCornerShape(12.dp))
                                                    .padding(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                                    itemsIndexed(
                                                        items = currentSection.words,
                                                        key = { index, word -> "${word.moduleNum}_${word.section}_${word.word}_${word.isCustom}_$index" }
                                                    ) { _, word ->
                                                        val isChecked = selectedWordKeys.contains(word.word)
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .clickable {
                                                                    selectedWordKeys = if (isChecked) {
                                                                        selectedWordKeys - word.word
                                                                    } else {
                                                                        selectedWordKeys + word.word
                                                                    }
                                                                }
                                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Checkbox(
                                                                checked = isChecked,
                                                                onCheckedChange = { state ->
                                                                    selectedWordKeys = if (state) {
                                                                        selectedWordKeys + word.word
                                                                    } else {
                                                                        selectedWordKeys - word.word
                                                                    }
                                                                },
                                                                modifier = Modifier.size(24.dp),
                                                                colors = CheckboxDefaults.colors(
                                                                    checkedColor = palette.accentPrimary,
                                                                    checkmarkColor = if (palette.isLight) Color.White else palette.darkBg
                                                                )
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Text(
                                                                        text = word.word,
                                                                        fontSize = 13.sp,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        color = palette.textMain
                                                                    )
                                                                    if (word.isCustom) {
                                                                        Spacer(modifier = Modifier.width(4.dp))
                                                                        Text("✨", fontSize = 11.sp)
                                                                    }
                                                                }
                                                                Text(
                                                                    text = word.translation,
                                                                    fontSize = 11.sp,
                                                                    color = palette.textMuted,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "4. Направление перевода:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameDirection.values().forEach { dir ->
                                    val isSelected = dir == direction
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) palette.surfaceCardLight else palette.surfaceCard
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) palette.accentPrimary else palette.borderMuted,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { direction = dir }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = dir.title,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = palette.textMain
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Выбрано",
                                                tint = palette.accentPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "5. Настройки оценивания:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { enablePandaEvaluation = !enablePandaEvaluation },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Оценка от Панды (AI проверка)",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textMain
                                            )
                                            Text(
                                                text = if (enablePandaEvaluation) {
                                                    "Умная проверка через нейросеть с разбором и комментарием"
                                                } else {
                                                    "Быстрая стандартная проверка без ожидания нейросети"
                                                },
                                                fontSize = 12.sp,
                                                color = if (enablePandaEvaluation) palette.accentPrimary else palette.textMuted
                                            )
                                        }
                                        Switch(
                                            checked = enablePandaEvaluation,
                                            onCheckedChange = { enablePandaEvaluation = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = palette.accentPrimary
                                            )
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = enablePandaEvaluation,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        Column(modifier = Modifier.padding(top = 10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                                    .background(palette.borderMuted)
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { strictTypoPenalty = !strictTypoPenalty },
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Снижать оценку за опечатки",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = palette.textMain
                                                    )
                                                    Text(
                                                        text = if (strictTypoPenalty) {
                                                            "Строгий режим: опечатки снижают оценку"
                                                        } else {
                                                            "По умолчанию: за опечатки оценка не снижается!"
                                                        },
                                                        fontSize = 11.sp,
                                                        color = if (strictTypoPenalty) Color(0xFFF59E0B) else Color(0xFF4ADE80)
                                                    )
                                                }
                                                Switch(
                                                    checked = strictTypoPenalty,
                                                    onCheckedChange = { strictTypoPenalty = it },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = palette.accentPrimary
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            val activeWords = if (selectAllWords) {
                                currentSection.words
                            } else {
                                currentSection.words.filter { selectedWordKeys.contains(it.word) }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    val wordsToTest = activeWords.shuffled()
                                    quizItems = wordsToTest.map { QuizItem(word = it) }
                                    currentWordIndex = 0
                                    currentAnswerInput = ""
                                    stage = MiniGameStage.PLAYING
                                },
                                enabled = activeWords.isNotEmpty(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                            ) {
                                Text(
                                    text = if (activeWords.isNotEmpty()) {
                                        "🚀 Начать проверку (${activeWords.size} сл.)"
                                    } else {
                                        "Выберите хотя бы 1 слово"
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (palette.isLight) Color.White else palette.darkBg
                                )
                            }
                        }
                    }
                }

                MiniGameStage.PLAYING -> {
                    if (quizItems.isNotEmpty() && currentWordIndex < quizItems.size) {
                        val currentItem = quizItems[currentWordIndex]
                        val questionWord = if (direction == GameDirection.EN_TO_RU) currentItem.word.word else currentItem.word.translation

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MascotImage(
                                    pose = MascotPose.LEFT,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Панда ждет твой перевод!",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accentPrimary
                                    )
                                    Text(
                                        text = "Слово ${currentWordIndex + 1} из ${quizItems.size}",
                                        fontSize = 12.sp,
                                        color = palette.textMuted
                                    )
                                }
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(listOf(palette.borderMuted, palette.borderMuted))
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (direction == GameDirection.EN_TO_RU) "Напишите перевод на русском:" else "Напишите перевод на английском:",
                                        fontSize = 12.sp,
                                        color = palette.accentPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = questionWord,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textMain,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 28.sp
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = currentAnswerInput,
                                onValueChange = { currentAnswerInput = it },
                                placeholder = {
                                    Text("Введите перевод слова...", color = palette.textMuted)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = palette.surfaceCardLight,
                                    unfocusedContainerColor = palette.surfaceCardLight,
                                    focusedBorderColor = palette.accentPrimary,
                                    unfocusedBorderColor = palette.borderMuted,
                                    focusedTextColor = palette.textMain,
                                    unfocusedTextColor = palette.textMain
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val updatedList = quizItems.toMutableList()
                                        updatedList[currentWordIndex] = currentItem.copy(userAnswer = "")
                                        quizItems = updatedList
                                        currentAnswerInput = ""
                                        if (currentWordIndex + 1 < quizItems.size) {
                                            currentWordIndex++
                                        } else {
                                            finishQuiz(updatedList)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceCard)
                                ) {
                                    Text("Пропустить", color = palette.textMuted)
                                }

                                Button(
                                    onClick = {
                                        val updatedList = quizItems.toMutableList()
                                        updatedList[currentWordIndex] = currentItem.copy(userAnswer = currentAnswerInput.trim())
                                        quizItems = updatedList
                                        currentAnswerInput = ""
                                        if (currentWordIndex + 1 < quizItems.size) {
                                            currentWordIndex++
                                        } else {
                                            finishQuiz(updatedList)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                                ) {
                                    Text(
                                        text = if (currentWordIndex + 1 == quizItems.size) "Завершить ➔" else "Ответить ➔",
                                        fontWeight = FontWeight.Bold,
                                        color = if (palette.isLight) Color.White else palette.darkBg
                                    )
                                }
                            }
                        }
                    }
                }

                MiniGameStage.EVALUATING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        MascotImage(
                            pose = MascotPose.CENTER,
                            modifier = Modifier.size(90.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(42.dp),
                            color = palette.accentPrimary,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Панда проверяет твой словарный диктант...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (strictTypoPenalty) {
                                "Строгая проверка: учитываем все опечатки"
                            } else {
                                "Лояльный режим: за опечатки оценка не снижается!"
                            },
                            fontSize = 13.sp,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                MiniGameStage.RESULT -> {
                    val res = evaluationResult ?: QuizEvaluationResult()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(
                                        listOf(
                                            when (res.grade) {
                                                5 -> Color(0xFF10B981)
                                                4 -> Color(0xFF3B82F6)
                                                3 -> Color(0xFFF59E0B)
                                                else -> Color(0xFFEF4444)
                                            },
                                            palette.borderMuted
                                        )
                                    )
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        MascotImage(
                                            pose = MascotPose.RIGHT,
                                            modifier = Modifier.size(86.dp)
                                        )

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Box(
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (res.grade) {
                                                        5 -> Color(0xFF10B981)
                                                        4 -> Color(0xFF3B82F6)
                                                        3 -> Color(0xFFF59E0B)
                                                        else -> Color(0xFFEF4444)
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${res.grade}",
                                                fontSize = 38.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = when (res.grade) {
                                            5 -> "ОТЛИЧНО!"
                                            4 -> "ХОРОШО!"
                                            3 -> "УДОВЛЕТВОРИТЕЛЬНО"
                                            else -> "НУЖНО ПОДУЧИТЬ"
                                        },
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = palette.textMain
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Правильно: ${res.correctCount} из ${res.totalCount} слов",
                                        fontSize = 13.sp,
                                        color = palette.accentPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = if (enablePandaEvaluation) "Совет от Панды: «${res.comment}»" else "Комментарий: «${res.comment}»",
                                        fontSize = 14.sp,
                                        color = palette.textMuted,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Детальный разбор ответов:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                        }

                        items(res.items) { item ->
                            val statusColor = when (item.aiStatus) {
                                "CORRECT" -> Color(0xFF10B981)
                                "TYPO" -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }
                            val statusLabel = when (item.aiStatus) {
                                "CORRECT" -> "✓ Верно"
                                "TYPO" -> if (!strictTypoPenalty) "⚠️ Опечатка (зачтено без снижения)" else "⚠️ Опечатка (снижен балл)"
                                else -> "✗ Неверно"
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCardLight),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(listOf(statusColor.copy(alpha = 0.5f), palette.borderMuted))
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (direction == GameDirection.EN_TO_RU) item.word.word else item.word.translation,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textMain
                                            )
                                            if (item.word.isCustom) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("✨", fontSize = 12.sp)
                                            }
                                        }
                                        Text(
                                            text = statusLabel,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = statusColor
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Ваш ответ: ${item.userAnswer.ifBlank { "(пропущено)" }}",
                                        fontSize = 13.sp,
                                        color = if (item.aiStatus == "WRONG") Color(0xFFF87171) else palette.textMain
                                    )

                                    Text(
                                        text = "Правильный перевод: ${if (direction == GameDirection.EN_TO_RU) item.word.translation else item.word.word}",
                                        fontSize = 13.sp,
                                        color = palette.textMuted
                                    )

                                    if (item.aiFeedback.isNotBlank() && item.aiFeedback != "Верно") {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "💡 ${item.aiFeedback}",
                                            fontSize = 12.sp,
                                            color = palette.accentPrimary
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    val activeWords = if (selectAllWords) {
                                        currentSection.words
                                    } else {
                                        currentSection.words.filter { selectedWordKeys.contains(it.word) }
                                    }
                                    val wordsToTest = activeWords.shuffled()
                                    quizItems = wordsToTest.map { QuizItem(word = it) }
                                    currentWordIndex = 0
                                    currentAnswerInput = ""
                                    stage = MiniGameStage.PLAYING
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                            ) {
                                Text("Пройти этот набор снова", fontWeight = FontWeight.Bold, color = if (palette.isLight) Color.White else palette.darkBg)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { stage = MiniGameStage.SETUP },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceCard)
                            ) {
                                Text("Выбрать другой модуль или слова", color = palette.textMain)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 17. БАЗА ДАННЫХ УЧЕБНИКА (626 СЛОВ, МОДУЛИ 1-8)
// ==========================================

// ==========================================
// 17. ЭКРАН УЧЕБНИКА (СЛОВАРЬ, ГРАММАТИКА, ГЛАГОЛЫ)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextbookScreen(
    palette: ThemePalette,
    wordCount: Int,
    grammarCount: Int,
    verbCount: Int,
    onBack: () -> Unit,
    onOpenDictionary: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenIrregularVerbs: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Учебник Spotlight 8",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "Справочник школьника",
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.borderMuted, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MascotAvatar(
                    pose = MascotPose.CENTER,
                    size = 48.dp,
                    palette = palette
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Всё под рукой!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                    Text(
                        text = "Выбери словарь с мини-играми, правила грамматики или таблицу неправильных глаголов.",
                        fontSize = 12.sp,
                        color = palette.textMuted,
                        lineHeight = 16.sp
                    )
                }
            }

            TextbookSectionCard(
                emoji = "📖",
                title = "Словарь",
                subtitle = "$wordCount слов • Модули 1–8, фразовые глаголы, поиск и мини-игры",
                palette = palette,
                highlight = true,
                onClick = onOpenDictionary
            )

            TextbookSectionCard(
                emoji = "📘",
                title = "Грамматика",
                subtitle = "$grammarCount тем • Правила по модулям 1–8 и словообразование",
                palette = palette,
                highlight = false,
                onClick = onOpenGrammar
            )

            TextbookSectionCard(
                emoji = "⚡",
                title = "Неправильные глаголы",
                subtitle = "$verbCount глаголов • 3 формы, перевод и быстрый поиск",
                palette = palette,
                highlight = false,
                onClick = onOpenIrregularVerbs
            )
        }
    }
}

@Composable
fun TextbookSectionCard(
    emoji: String,
    title: String,
    subtitle: String,
    palette: ThemePalette,
    highlight: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                if (highlight) {
                    listOf(palette.accentPrimary.copy(alpha = 0.85f), palette.accentSecondary)
                } else {
                    listOf(palette.borderMuted, palette.borderMuted)
                }
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.textMuted,
                    lineHeight = 17.sp
                )
            }
            Text(
                text = "➔",
                fontSize = 18.sp,
                color = palette.accentPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==========================================
// 18. ЭКРАН ГРАММАТИКИ
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarScreen(
    palette: ThemePalette,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedModuleNum by remember { mutableStateOf<Int?>(1) }
    var selectedTopic by remember { mutableStateOf<Pair<String, GrammarTopic>?>(null) }

    BackHandler(enabled = selectedTopic != null) {
        selectedTopic = null
    }

    if (selectedTopic != null) {
        GrammarTopicDetailView(
            moduleTitle = selectedTopic!!.first,
            topic = selectedTopic!!.second,
            palette = palette,
            onBack = { selectedTopic = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Грамматика",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "Справочник Spotlight 8",
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск правила или темы (Present, Passive...)", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = palette.accentPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Очистить",
                                tint = palette.textMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surfaceCard,
                    unfocusedContainerColor = palette.surfaceCard,
                    focusedBorderColor = palette.accentPrimary,
                    unfocusedBorderColor = palette.borderMuted,
                    focusedTextColor = palette.textMain,
                    unfocusedTextColor = palette.textMain
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (searchQuery.isNotBlank()) {
                val query = searchQuery.trim().lowercase()
                val matchedTopics = remember(query) {
                    SchoolGrammar.modules.flatMap { mod ->
                        mod.topics.filter { tp ->
                            tp.title.lowercase().contains(query) ||
                                    tp.points.any { it.lowercase().contains(query) }
                        }.map { mod.title to it }
                    }
                }

                if (matchedTopics.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ничего не найдено по запросу \"$searchQuery\"",
                            fontSize = 14.sp,
                            color = palette.textMuted
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = matchedTopics,
                            key = { index, item -> "${item.first}_${item.second.title}_$index" }
                        ) { _, (modTitle, topic) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTopic = modTitle to topic },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                                border = BorderStroke(1.dp, palette.borderMuted)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = modTitle,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accentPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = topic.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textMain
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(SchoolGrammar.modules, key = { it.number }) { mod ->
                        val isExpanded = expandedModuleNum == mod.number
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                            border = BorderStroke(
                                1.dp,
                                if (isExpanded) palette.accentPrimary.copy(alpha = 0.6f) else palette.borderMuted
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedModuleNum = if (isExpanded) null else mod.number
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.accentPrimary.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (mod.number <= 8) "${mod.number}" else "WF",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.accentPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = mod.title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textMain
                                            )
                                            Text(
                                                text = "${mod.topics.size} тем",
                                                fontSize = 12.sp,
                                                color = palette.textMuted
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = palette.textMuted
                                    )
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        mod.topics.forEach { topic ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(palette.surfaceCardLight)
                                                    .clickable { selectedTopic = mod.title to topic }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = topic.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = palette.textMain,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "➔",
                                                    fontSize = 14.sp,
                                                    color = palette.accentPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarTopicDetailView(
    moduleTitle: String,
    topic: GrammarTopic,
    palette: ThemePalette,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = topic.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            maxLines = 1
                        )
                        Text(
                            text = moduleTitle,
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "К темам",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = topic.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            )

            topic.points.forEach { point ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                    border = BorderStroke(1.dp, palette.borderMuted)
                ) {
                    Text(
                        text = point,
                        fontSize = 14.sp,
                        color = palette.textMain,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            topic.tables.forEach { table ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                    border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.accentPrimary.copy(alpha = 0.18f))
                                .padding(vertical = 8.dp, horizontal = 6.dp)
                        ) {
                            table.headers.forEach { hdr ->
                                Text(
                                    text = hdr,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentPrimary,
                                    modifier = Modifier
                                        .width(150.dp)
                                        .padding(horizontal = 6.dp)
                                )
                            }
                        }

                        table.rows.forEachIndexed { idx, row ->
                            Row(
                                modifier = Modifier
                                    .background(if (idx % 2 == 1) palette.surfaceCardLight else Color.Transparent)
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                            ) {
                                row.forEach { cell ->
                                    Text(
                                        text = cell,
                                        fontSize = 12.sp,
                                        color = palette.textMain,
                                        lineHeight = 16.sp,
                                        modifier = Modifier
                                            .width(150.dp)
                                            .padding(horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 19. ЭКРАН НЕПРАВИЛЬНЫХ ГЛАГОЛОВ
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IrregularVerbsScreen(
    palette: ThemePalette,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredVerbs = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            SchoolIrregularVerbs.verbs
        } else {
            SchoolIrregularVerbs.verbs.filter { v ->
                v.infinitive.lowercase().contains(q) ||
                        v.past.lowercase().contains(q) ||
                        v.pastParticiple.lowercase().contains(q) ||
                        v.translation.lowercase().contains(q)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Неправильные глаголы",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                        Text(
                            text = "Показано: ${filteredVerbs.size} из ${SchoolIrregularVerbs.verbs.size}",
                            fontSize = 12.sp,
                            color = palette.accentPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.textMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surfaceCard)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск (go, went, gone, идти...)", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = palette.accentPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Очистить",
                                tint = palette.textMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surfaceCard,
                    unfocusedContainerColor = palette.surfaceCard,
                    focusedBorderColor = palette.accentPrimary,
                    unfocusedBorderColor = palette.borderMuted,
                    focusedTextColor = palette.textMain,
                    unfocusedTextColor = palette.textMain
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("V1 Infinitive", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accentPrimary, modifier = Modifier.weight(1f))
                Text("V2 Past", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accentPrimary, modifier = Modifier.weight(1f))
                Text("V3 Participle", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accentPrimary, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = filteredVerbs,
                    key = { index, v -> "${v.infinitive}_$index" }
                ) { _, verb ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
                        border = BorderStroke(1.dp, palette.borderMuted)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = verb.infinitive,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = verb.past,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accentPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = verb.pastParticiple,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accentSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = verb.translation,
                                fontSize = 13.sp,
                                color = palette.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}


object SchoolDictionary {
    val modules: List<DictModule> by lazy {
        listOf(
            DictModule(
                number = 1,
                name = "Socialising",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "1a",
                        words = listOf(
                            DictWord("advice", "совет", 1, "Socialising", "1a", false, "/ədˈvaɪs/ (n)"),
                            DictWord("advise", "советовать", 1, "Socialising", "1a", false, "/ədˈvaɪz/ (v)"),
                            DictWord("approach", "приближаться", 1, "Socialising", "1a", false, "/əˈprəʊtʃ/ (v)"),
                            DictWord("avoid", "избегать", 1, "Socialising", "1a", false, "/əˈvɔɪd/ (v)"),
                            DictWord("benefit", "выгода; извлекать выгоду", 1, "Socialising", "1a", false, "/ˈbenɪfɪt/ (n, v)"),
                            DictWord("bite", "кусать(ся)", 1, "Socialising", "1a", false, "/baɪt/ (irr v)"),
                            DictWord("blush", "краснеть от смущения", 1, "Socialising", "1a", false, "/blʌʃ/ (v)"),
                            DictWord("bright", "яркий", 1, "Socialising", "1a", false, "/braɪt/ (adj)"),
                            DictWord("caring", "заботливый, внимательный", 1, "Socialising", "1a", false, "/ˈkeərɪŋ/ (adj)"),
                            DictWord("clench", "сжимать (кулаки), стискивать (зубы)", 1, "Socialising", "1a", false, "/klentʃ/ (v)"),
                            DictWord("comfortable", "удобный", 1, "Socialising", "1a", false, "/ˈkʌmftəbəl/ (adj)"),
                            DictWord("confident", "уверенный", 1, "Socialising", "1a", false, "/ˈkɒnfɪdənt/ (adj)"),
                            DictWord("contents", "содержание", 1, "Socialising", "1a", false, "/ˈkɒntents/ (n, pl)"),
                            DictWord("conversation", "разговор", 1, "Socialising", "1a", false, "/ˌkɒnvəˈseɪʃən/ (n)"),
                            DictWord("cross", "скрещивать, пересекать", 1, "Socialising", "1a", false, "/krɒs/ (v)"),
                            DictWord("develop", "развивать(ся)", 1, "Socialising", "1a", false, "/dɪˈveləp/ (v)"),
                            DictWord("easy-going", "лёгкий в общении", 1, "Socialising", "1a", false, "/ˌiːzi ˈɡəʊɪŋ/ (adj)"),
                            DictWord("energy", "энергия, сила", 1, "Socialising", "1a", false, "/ˈenədʒi/ (n)"),
                            DictWord("eyebrow", "бровь", 1, "Socialising", "1a", false, "/ˈaɪbraʊ/ (n)"),
                            DictWord("fancy", "нравиться, любить", 1, "Socialising", "1a", false, "/ˈfænsi/ (v)"),
                            DictWord("fist", "кулак", 1, "Socialising", "1a", false, "/fɪst/ (n)"),
                            DictWord("flexible", "гибкий, податливый", 1, "Socialising", "1a", false, "/ˈfleksɪbəl/ (adj)"),
                            DictWord("furious", "разъярённый, свирепый", 1, "Socialising", "1a", false, "/ˈfjʊəriəs/ (adj)"),
                            DictWord("gesture", "жест, телодвижение", 1, "Socialising", "1a", false, "/ˈdʒestʃə/ (n)"),
                            DictWord("impress", "производить впечатление, поражать", 1, "Socialising", "1a", false, "/ɪmˈpres/ (v)"),
                            DictWord("irritable", "раздражительный", 1, "Socialising", "1a", false, "/ˈɪrɪtəbəl/ (adj)"),
                            DictWord("likely", "вероятно", 1, "Socialising", "1a", false, "/ˈlaɪkli/ (adv)"),
                            DictWord("narrate", "рассказывать", 1, "Socialising", "1a", false, "/nəˈreɪt/ (v)"),
                            DictWord("nervous", "нервный", 1, "Socialising", "1a", false, "/ˈnɜːvəs/ (adj)"),
                            DictWord("opportunity", "возможность (что-либо сделать)", 1, "Socialising", "1a", false, "/ˌɒpəˈtjuːnəti/ (n)"),
                            DictWord("optimistic", "оптимистичный", 1, "Socialising", "1a", false, "/ˌɒptɪˈmɪstɪk/ (adj)"),
                            DictWord("palm", "ладонь", 1, "Socialising", "1a", false, "/pɑːm/ (n)"),
                            DictWord("passion", "страстное увлечение, страсть", 1, "Socialising", "1a", false, "/ˈpæʃən/ (n)"),
                            DictWord("patient", "терпеливый", 1, "Socialising", "1a", false, "/ˈpeɪʃənt/ (adj)"),
                            DictWord("persuade", "убеждать", 1, "Socialising", "1a", false, "/pəˈsweɪd/ (v)"),
                            DictWord("pessimistic", "пессимистичный", 1, "Socialising", "1a", false, "/ˌpesɪˈmɪstɪk/ (adj)"),
                            DictWord("positive", "позитивный, положительный", 1, "Socialising", "1a", false, "/ˈpɒzətɪv/ (adj)"),
                            DictWord("postpone", "откладывать (на более поздний срок), переносить по времени", 1, "Socialising", "1a", false, "/pəʊstˈpəʊn/ (v)"),
                            DictWord("predict", "предвидеть, прогнозировать", 1, "Socialising", "1a", false, "/prɪˈdɪkt/ (v)"),
                            DictWord("purpose", "цель", 1, "Socialising", "1a", false, "/ˈpɜːpəs/ (n)"),
                            DictWord("puzzled", "озадаченный", 1, "Socialising", "1a", false, "/ˈpʌzəld/ (adj)"),
                            DictWord("quality", "качество, особенность, черта характера", 1, "Socialising", "1a", false, "/ˈkwɒləti/ (n)"),
                            DictWord("raise", "поднимать", 1, "Socialising", "1a", false, "/reɪz/ (v)"),
                            DictWord("react", "реагировать, отзываться", 1, "Socialising", "1a", false, "/riˈækt/ (v)"),
                            DictWord("reason", "причина", 1, "Socialising", "1a", false, "/ˈriːzən/ (n)"),
                            DictWord("reliable", "надёжный, заслуживающий доверия", 1, "Socialising", "1a", false, "/rɪˈlaɪəbəl/ (adj)"),
                            DictWord("scratch", "царапать, чесать", 1, "Socialising", "1a", false, "/skrætʃ/ (v)"),
                            DictWord("selfish", "самолюбивый, эгоистичный", 1, "Socialising", "1a", false, "/ˈselfɪʃ/ (adj)"),
                            DictWord("sensitive", "чувствительный, впечатлительный, нежный", 1, "Socialising", "1a", false, "/ˈsensətɪv/ (adj)"),
                            DictWord("silent", "молчаливый, тихий", 1, "Socialising", "1a", false, "/ˈsaɪlənt/ (adj)"),
                            DictWord("sincere", "искренний", 1, "Socialising", "1a", false, "/sɪnˈsɪə/ (adj)"),
                            DictWord("stranger", "незнакомец", 1, "Socialising", "1a", false, "/ˈstreɪndʒə/ (n)"),
                            DictWord("stay", "оставаться", 1, "Socialising", "1a", false, "/steɪ/ (v)"),
                            DictWord("stubborn", "упрямый", 1, "Socialising", "1a", false, "/ˈstʌbən/ (adj)"),
                            DictWord("sweat", "пот; вспотеть, запотевать", 1, "Socialising", "1a", false, "/swet/ (n, v)"),
                            DictWord("sweaty", "потный, вспотевший", 1, "Socialising", "1a", false, "/ˈsweti/ (adj)"),
                            DictWord("tap", "стучать, постукивать", 1, "Socialising", "1a", false, "/tæp/ (v)"),
                            DictWord("task", "задача, задание, дело", 1, "Socialising", "1a", false, "/tɑːsk/ (n)"),
                            DictWord("tip", "подсказка, совет", 1, "Socialising", "1a", false, "/tɪp/ (n)"),
                            DictWord("break the ice", "нарушить молчание, сделать первый шаг, начать общение", 1, "Socialising", "1a", false, "(idiom)"),
                            DictWord("care about", "заботиться о ком-либо или чем-либо", 1, "Socialising", "1a", false, ""),
                            DictWord("do things one's own way", "делать что-либо по-своему", 1, "Socialising", "1a", false, ""),
                            DictWord("get involved in", "быть вовлечённым (во что-либо), включаться", 1, "Socialising", "1a", false, ""),
                            DictWord("get sb down", "огорчать", 1, "Socialising", "1a", false, ""),
                            DictWord("get to know", "узнавать", 1, "Socialising", "1a", false, ""),
                            DictWord("help out", "выручать, помогать", 1, "Socialising", "1a", false, ""),
                            DictWord("help sb through", "помогать кому-либо в трудной ситуации", 1, "Socialising", "1a", false, ""),
                            DictWord("it's worth it", "это того стоит", 1, "Socialising", "1a", false, ""),
                            DictWord("look away", "отводить взгляд, смотреть в сторону", 1, "Socialising", "1a", false, ""),
                            DictWord("look serious", "выглядеть серьёзным, иметь серьёзный вид", 1, "Socialising", "1a", false, ""),
                            DictWord("shrug one's shoulders", "пожимать плечами", 1, "Socialising", "1a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "1b",
                        words = listOf(
                            DictWord("aggressive", "агрессивный, злой", 1, "Socialising", "1b", false, "/əˈɡresɪv/ (adj)"),
                            DictWord("annoyed", "раздражённый", 1, "Socialising", "1b", false, "/əˈnɔɪd/ (adj)"),
                            DictWord("argument", "доказательство, аргумент", 1, "Socialising", "1b", false, "/ˈɑːɡjʊmənt/ (n)"),
                            DictWord("attitude", "отношение, позиция", 1, "Socialising", "1b", false, "/ˈætɪtjuːd/ (n)"),
                            DictWord("disbelief", "неверие, недоверие", 1, "Socialising", "1b", false, "/ˌdɪsbɪˈliːf/ (n)"),
                            DictWord("enthusiasm", "энтузиазм, воодушевление", 1, "Socialising", "1b", false, "/ɪnˈθjuːziæzəm/ (n)"),
                            DictWord("fall", "падать, опускаться", 1, "Socialising", "1b", false, "/fɔːl/ (irr v)"),
                            DictWord("greet", "здороваться, приветствовать", 1, "Socialising", "1b", false, "/ɡriːt/ (v)"),
                            DictWord("indeed", "в самом деле, в действительности", 1, "Socialising", "1b", false, "/ɪnˈdiːd/ (adv)"),
                            DictWord("move", "переезжать, переселяться, двигать(ся)", 1, "Socialising", "1b", false, "/muːv/ (v)"),
                            DictWord("neighbourhood", "округа, район", 1, "Socialising", "1b", false, "/ˈneɪbəhʊd/ (n)"),
                            DictWord("old-fashioned", "старомодный", 1, "Socialising", "1b", false, "/ˌəʊldˈfæʃənd/ (adj)"),
                            DictWord("pleasure", "наслаждение, удовольствие", 1, "Socialising", "1b", false, "/ˈpleʒə/ (n)"),
                            DictWord("pretty", "довольно, достаточно", 1, "Socialising", "1b", false, "/ˈprɪti/ (adv)"),
                            DictWord("privacy", "уединение, личное пространство, приватность", 1, "Socialising", "1b", false, "/ˈprɪvəsi, ˈpraɪvəsi/ (n)"),
                            DictWord("rather", "довольно, слегка", 1, "Socialising", "1b", false, "/ˈrɑːðə/ (adv)"),
                            DictWord("relationship", "отношение", 1, "Socialising", "1b", false, "/rɪˈleɪʃənʃɪp/ (n)"),
                            DictWord("rise", "подниматься", 1, "Socialising", "1b", false, "/raɪz/ (irr v)"),
                            DictWord("sarcasm", "сарказм, колкость", 1, "Socialising", "1b", false, "/ˈsɑːkæzəm/ (n)"),
                            DictWord("single", "одинокий, холостой, незамужняя", 1, "Socialising", "1b", false, "/ˈsɪŋɡəl/ (adj)"),
                            DictWord("suspicious", "подозрительный", 1, "Socialising", "1b", false, "/səˈspɪʃəs/ (adj)"),
                            DictWord("turn 16", "достигать 16-летнего возраста", 1, "Socialising", "1b", false, "/tɜːn/"),
                            DictWord("view", "мнение, точка зрения, взгляд", 1, "Socialising", "1b", false, "/vjuː/ (n)"),
                            DictWord("welcome", "приветствовать", 1, "Socialising", "1b", false, "/ˈwelkəm/ (v)"),
                            DictWord("a bit", "немного", 1, "Socialising", "1b", false, ""),
                            DictWord("end up (in)", "закончить чем-либо", 1, "Socialising", "1b", false, ""),
                            DictWord("get on well with", "хорошо ладить с кем-либо", 1, "Socialising", "1b", false, ""),
                            DictWord("hang out with", "проводить время, общаться с", 1, "Socialising", "1b", false, ""),
                            DictWord("for ages", "давно, долгое время", 1, "Socialising", "1b", false, ""),
                            DictWord("Is this seat taken?", "Это место занято?", 1, "Socialising", "1b", false, ""),
                            DictWord("It could be better.", "Могло бы быть и лучше.", 1, "Socialising", "1b", false, ""),
                            DictWord("Make yourself at home.", "Чувствуй(те) себя как дома.", 1, "Socialising", "1b", false, ""),
                            DictWord("not catch sth", "не расслышать, не понять что-либо", 1, "Socialising", "1b", false, ""),
                            DictWord("only child", "единственный ребёнок в семье", 1, "Socialising", "1b", false, ""),
                            DictWord("take care of", "заботиться", 1, "Socialising", "1b", false, ""),
                            DictWord("What's up?", "Что случилось? В чём дело?", 1, "Socialising", "1b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "1c",
                        words = listOf(
                            DictWord("A level", "экзамен за курс средней школы (продвинутого уровня)", 1, "Socialising", "1c", false, "/ˈeɪ ˌlevəl/ (n)"),
                            DictWord("attic", "чердак, мансарда", 1, "Socialising", "1c", false, "/ˈætɪk/ (n)"),
                            DictWord("cool", "классный, крутой", 1, "Socialising", "1c", false, "/kuːl/ (adj)"),
                            DictWord("cute", "привлекательный, миловидный, сообразительный", 1, "Socialising", "1c", false, "/kjuːt/ (adj)"),
                            DictWord("definitely", "определённо, ясно, точно", 1, "Socialising", "1c", false, "/ˈdefɪnɪtli/ (adv)"),
                            DictWord("diary", "дневник", 1, "Socialising", "1c", false, "/ˈdaɪəri/ (n)"),
                            DictWord("duration", "длительность", 1, "Socialising", "1c", false, "/djʊˈreɪʃən/ (n)"),
                            DictWord("emphasis", "особое значение, акцент, ударение", 1, "Socialising", "1c", false, "/ˈemfəsɪs/ (n)"),
                            DictWord("fail", "терпеть неудачу, провалить (экзамен)", 1, "Socialising", "1c", false, "/feɪl/ (v)"),
                            DictWord("intention", "намерение", 1, "Socialising", "1c", false, "/ɪnˈtenʃən/ (n)"),
                            DictWord("interrupt", "прерывать, перебивать (разговор)", 1, "Socialising", "1c", false, "/ˌɪntəˈrʌpt/ (v)"),
                            DictWord("irritation", "раздражение", 1, "Socialising", "1c", false, "/ˌɪrɪˈteɪʃən/ (n)"),
                            DictWord("literature", "литература", 1, "Socialising", "1c", false, "/ˈlɪtrətʃə/ (n)"),
                            DictWord("local", "местный", 1, "Socialising", "1c", false, "/ˈləʊkəl/ (adj)"),
                            DictWord("messy", "грязный, беспорядочный", 1, "Socialising", "1c", false, "/ˈmesi/ (adj)"),
                            DictWord("naughty", "непослушный, шаловливый", 1, "Socialising", "1c", false, "/ˈnɔːti/ (adj)"),
                            DictWord("permanent", "постоянный", 1, "Socialising", "1c", false, "/ˈpɜːmənənt/ (adj)"),
                            DictWord("prediction", "прогнозирование, предсказание", 1, "Socialising", "1c", false, "/prɪˈdɪkʃən/ (n)"),
                            DictWord("scholarship", "стипендия", 1, "Socialising", "1c", false, "/ˈskɒləʃɪp/ (n)"),
                            DictWord("shoelace", "шнурок", 1, "Socialising", "1c", false, "/ˈʃuːleɪs/ (n)"),
                            DictWord("simultaneous", "одновременный", 1, "Socialising", "1c", false, "/ˌsɪməlˈteɪniəs/ (adj)"),
                            DictWord("state", "состояние", 1, "Socialising", "1c", false, "/steɪt/ (n)"),
                            DictWord("stuff", "вещи, имущество, хлам", 1, "Socialising", "1c", false, "/stʌf/ (n)"),
                            DictWord("trip", "споткнуться", 1, "Socialising", "1c", false, "/trɪp/ (v)"),
                            DictWord("come across", "наткнуться, натолкнуться", 1, "Socialising", "1c", false, ""),
                            DictWord("for a while", "на время; в течение некоторого времени", 1, "Socialising", "1c", false, ""),
                            DictWord("have an early night", "рано ложиться спать", 1, "Socialising", "1c", false, ""),
                            DictWord("pick sb up", "подвезти, подбросить кого-либо (на машине)", 1, "Socialising", "1c", false, ""),
                            DictWord("rather than", "скорее, чем", 1, "Socialising", "1c", false, ""),
                            DictWord("run off", "уходить, убегать, отбегать", 1, "Socialising", "1c", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "1d",
                        words = listOf(
                            DictWord("acquaintance", "знакомый", 1, "Socialising", "1d", false, "/əˈkweɪntəns/ (n)"),
                            DictWord("almond-shaped", "миндалевидный; овальный", 1, "Socialising", "1d", false, "/ˈɑːmənd ʃeɪpt/ (adj)"),
                            DictWord("average", "обычный; средний; нормальный", 1, "Socialising", "1d", false, "/ˈævərɪdʒ/ (adj)"),
                            DictWord("bossy", "властный; любящий распоряжаться", 1, "Socialising", "1d", false, "/ˈbɒsi/ (adj)"),
                            DictWord("build", "телосложение", 1, "Socialising", "1d", false, "/bɪld/ (n)"),
                            DictWord("colleague", "коллега", 1, "Socialising", "1d", false, "/ˈkɒliːɡ/ (n)"),
                            DictWord("complain", "жаловаться; выражать недовольство", 1, "Socialising", "1d", false, "/kəmˈpleɪn/ (v)"),
                            DictWord("creative", "творческий", 1, "Socialising", "1d", false, "/kriˈeɪtɪv/ (adj)"),
                            DictWord("disagree", "не соглашаться", 1, "Socialising", "1d", false, "/ˌdɪsəˈɡriː/ (v)"),
                            DictWord("dull", "унылый; скучный; бестолковый", 1, "Socialising", "1d", false, "/dʌl/ (adj)"),
                            DictWord("energetic", "энергичный; активный", 1, "Socialising", "1d", false, "/ˌenəˈdʒetɪk/ (adj)"),
                            DictWord("generous", "великодушный; щедрый; благородный", 1, "Socialising", "1d", false, "/ˈdʒenərəs/ (adj)"),
                            DictWord("ginger", "рыжий; оранжево-коричневый; имбирный", 1, "Socialising", "1d", false, "/ˈdʒɪndʒə/ (adj)"),
                            DictWord("humorous", "юмористический; смешной", 1, "Socialising", "1d", false, "/ˈhjuːmərəs/ (adj)"),
                            DictWord("idiom", "идиома, идиоматическое выражение", 1, "Socialising", "1d", false, "/ˈɪdiəm/ (n)"),
                            DictWord("middle-aged", "средних лет", 1, "Socialising", "1d", false, "/ˌmɪdəl ˈeɪdʒd/ (adj)"),
                            DictWord("moody", "легко поддающийся сменам настроения; угрюмый; унылый", 1, "Socialising", "1d", false, "/ˈmuːdi/ (adj)"),
                            DictWord("nephew", "племянник", 1, "Socialising", "1d", false, "/ˈnefjuː/ (n)"),
                            DictWord("niece", "племянница", 1, "Socialising", "1d", false, "/niːs/ (n)"),
                            DictWord("plump", "пухлый", 1, "Socialising", "1d", false, "/plʌmp/ (adj)"),
                            DictWord("present", "представлять; показывать", 1, "Socialising", "1d", false, "/prɪˈzent/ (v)"),
                            DictWord("shoulder-length", "длиной до плеч", 1, "Socialising", "1d", false, "/ˈʃəʊldə leŋθ/ (adj)"),
                            DictWord("sporty", "спортивный", 1, "Socialising", "1d", false, "/ˈspɔːti/ (adj)"),
                            DictWord("sensible", "разумный; здравомыслящий", 1, "Socialising", "1d", false, "/ˈsensɪbəl/ (adj)"),
                            DictWord("similarity", "сходство", 1, "Socialising", "1d", false, "/ˌsɪməˈlærəti/ (n)"),
                            DictWord("stepmother", "мачеха", 1, "Socialising", "1d", false, "/ˈstepmʌðə/ (n)"),
                            DictWord("sense", "чувство", 1, "Socialising", "1d", false, "/sens/ (n)"),
                            DictWord("talkative", "разговорчивый", 1, "Socialising", "1d", false, "/ˈtɔːkətɪv/ (adj)"),
                            DictWord("a piece of cake", "пустячное дело; лёгкое дело; легко и просто", 1, "Socialising", "1d", false, "(idiom)"),
                            DictWord("be a pain in the neck", "создавать проблемы", 1, "Socialising", "1d", false, "(idiom)"),
                            DictWord("depend on sb", "зависеть от кого-либо, полагаться на кого-либо", 1, "Socialising", "1d", false, ""),
                            DictWord("drive sb crazy", "сводить кого-либо с ума", 1, "Socialising", "1d", false, ""),
                            DictWord("go grey", "седеть (о волосах)", 1, "Socialising", "1d", false, ""),
                            DictWord("hold one's tongue", "держать язык за зубами; прикусить язык; замолчать", 1, "Socialising", "1d", false, "(idiom)"),
                            DictWord("get on sb's nerves", "действовать на нервы", 1, "Socialising", "1d", false, ""),
                            DictWord("run into", "неожиданно встретить; столкнуться; наткнуться", 1, "Socialising", "1d", false, ""),
                            DictWord("speak your mind", "выражать мнение", 1, "Socialising", "1d", false, ""),
                            DictWord("turn sth down", "убавить (звук, свет)", 1, "Socialising", "1d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "1e",
                        words = listOf(
                            DictWord("abbreviation", "аббревиатура; сокращение", 1, "Socialising", "1e", false, "/əˌbriːviˈeɪʃən/ (n)"),
                            DictWord("anniversary", "годовщина", 1, "Socialising", "1e", false, "/ˌænɪˈvɜːsəri/ (n)"),
                            DictWord("arrival", "прибытие, новорождённый", 1, "Socialising", "1e", false, "/əˈraɪvəl/ (n)"),
                            DictWord("attend", "присутствовать; посещать", 1, "Socialising", "1e", false, "/əˈtend/ (v)"),
                            DictWord("colloquial", "разговорный", 1, "Socialising", "1e", false, "/kəˈləʊkwiəl/ (adj)"),
                            DictWord("congratulate", "поздравлять", 1, "Socialising", "1e", false, "/kənˈɡrætʃʊleɪt/ (v)"),
                            DictWord("degree", "звание, учёная степень", 1, "Socialising", "1e", false, "/dɪˈɡriː/ (n)"),
                            DictWord("grateful", "благодарный; признательный", 1, "Socialising", "1e", false, "/ˈɡreɪtfʊl/ (adj)"),
                            DictWord("greeting card", "поздравительная открытка", 1, "Socialising", "1e", false, "/ˈɡriːtɪŋ kɑːd/ (n)"),
                            DictWord("linker", "связка (слово-связка)", 1, "Socialising", "1e", false, "/ˈlɪŋkə/ (n)"),
                            DictWord("recovery", "выздоровление", 1, "Socialising", "1e", false, "/rɪˈkʌvəri/ (n)"),
                            DictWord("remark", "замечание; ремарка", 1, "Socialising", "1e", false, "/rɪˈmɑːk/ (n)"),
                            DictWord("scholarship", "стипендия", 1, "Socialising", "1e", false, "/ˈskɒləʃɪp/ (n)"),
                            DictWord("speedy", "быстрый", 1, "Socialising", "1e", false, "/ˈspiːdi/ (adj)"),
                            DictWord("sympathy", "сочувствие; сожаление", 1, "Socialising", "1e", false, "/ˈsɪmpəθi/ (n)"),
                            DictWord("uni (= university)", "университет", 1, "Socialising", "1e", false, "/ˈjuːni/ (n)"),
                            DictWord("wish", "желать", 1, "Socialising", "1e", false, "/wɪʃ/ (v)"),
                            DictWord("be back on one's feet", "встать на ноги, поправиться", 1, "Socialising", "1e", false, ""),
                            DictWord("be stuck in", "застрять где-либо", 1, "Socialising", "1e", false, ""),
                            DictWord("Catch you later!", "Увидимся!", 1, "Socialising", "1e", false, ""),
                            DictWord("Good luck!", "Желаю успеха! Удачи!", 1, "Socialising", "1e", false, ""),
                            DictWord("find out", "выяснить; узнавать; понять", 1, "Socialising", "1e", false, ""),
                            DictWord("in no time", "скоро", 1, "Socialising", "1e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "1f",
                        words = listOf(
                            DictWord("attractive", "привлекательный", 1, "Socialising", "1f", false, "/əˈtræktɪv/ (adj)"),
                            DictWord("careless", "небрежный, беспечный", 1, "Socialising", "1f", false, "/ˈkeələs/ (adj)"),
                            DictWord("close", "близкий", 1, "Socialising", "1f", false, "/kləʊs/ (adj)"),
                            DictWord("communicate", "общаться", 1, "Socialising", "1f", false, "/kəˈmjuːnɪkeɪt/ (v)"),
                            DictWord("educated", "образованный", 1, "Socialising", "1f", false, "/ˈedjʊkeɪtɪd/ (adj)"),
                            DictWord("enjoyable", "приятный", 1, "Socialising", "1f", false, "/ɪnˈdʒɔɪəbəl/ (adj)"),
                            DictWord("fond (of)", "любящий (что-либо)", 1, "Socialising", "1f", false, "/fɒnd/ (adj)"),
                            DictWord("generous", "щедрый, благородный", 1, "Socialising", "1f", false, "/ˈdʒenərəs/ (adj)"),
                            DictWord("helpless", "беспомощный", 1, "Socialising", "1f", false, "/ˈhelpləs/ (adj)"),
                            DictWord("jealous", "ревнивый; завистливый", 1, "Socialising", "1f", false, "/ˈdʒeləs/ (adj)"),
                            DictWord("keen (on)", "заинтересованный", 1, "Socialising", "1f", false, "/kiːn/ (adj)"),
                            DictWord("proud (of)", "гордый (чем-либо)", 1, "Socialising", "1f", false, "/praʊd/ (adj)"),
                            DictWord("recover", "выздоравливать", 1, "Socialising", "1f", false, "/rɪˈkʌvə/ (v)"),
                            DictWord("report", "доклад; отчёт", 1, "Socialising", "1f", false, "/rɪˈpɔːt/ (n)"),
                            DictWord("romantic", "романтический", 1, "Socialising", "1f", false, "/rəʊˈmæntɪk/ (adj)"),
                            DictWord("stylish", "стильный", 1, "Socialising", "1f", false, "/ˈstaɪlɪʃ/ (adj)"),
                            DictWord("successful", "успешный", 1, "Socialising", "1f", false, "/səkˈsesfʊl/ (adj)"),
                            DictWord("suffix", "суффикс", 1, "Socialising", "1f", false, "/ˈsʌfɪks/ (n)"),
                            DictWord("traditional", "традиционный", 1, "Socialising", "1f", false, "/trəˈdɪʃənəl/ (adj)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 1",
                        words = listOf(
                            DictWord("acceptable", "приемлемый, допустимый", 1, "Socialising", "Culture Corner 1", false, "/əkˈseptəbəl/ (adj)"),
                            DictWord("affectionate", "ласковый, нежный", 1, "Socialising", "Culture Corner 1", false, "/əˈfekʃənət/ (adj)"),
                            DictWord("avoid", "избегать", 1, "Socialising", "Culture Corner 1", false, "/əˈvɔɪd/ (v)"),
                            DictWord("behaviour", "поведение", 1, "Socialising", "Culture Corner 1", false, "/bɪˈheɪvjə/ (n)"),
                            DictWord("belief", "вера", 1, "Socialising", "Culture Corner 1", false, "/bɪˈliːf/ (n)"),
                            DictWord("bunch", "букет", 1, "Socialising", "Culture Corner 1", false, "/bʌntʃ/ (n)"),
                            DictWord("cheek", "щека", 1, "Socialising", "Culture Corner 1", false, "/tʃiːk/ (n)"),
                            DictWord("chuck", "друг, детка (неформальное обращение)", 1, "Socialising", "Culture Corner 1", false, "/tʃʌk/ (n)"),
                            DictWord("custom", "обычай", 1, "Socialising", "Culture Corner 1", false, "/ˈkʌstəm/ (n)"),
                            DictWord("exist", "существовать", 1, "Socialising", "Culture Corner 1", false, "/ɪɡˈzɪst/ (v)"),
                            DictWord("guv", "парень (неформальное обращение)", 1, "Socialising", "Culture Corner 1", false, "/ɡʌv/ (n)"),
                            DictWord("handshake", "рукопожатие", 1, "Socialising", "Culture Corner 1", false, "/ˈhændʃeɪk/ (n)"),
                            DictWord("host", "хозяин (дома)", 1, "Socialising", "Culture Corner 1", false, "/həʊst/ (n)"),
                            DictWord("hug", "объятие", 1, "Socialising", "Culture Corner 1", false, "/hʌɡ/ (n)"),
                            DictWord("mate", "товарищ, друг, приятель", 1, "Socialising", "Culture Corner 1", false, "/meɪt/ (n)"),
                            DictWord("offend", "обижать", 1, "Socialising", "Culture Corner 1", false, "/əˈfend/ (v)"),
                            DictWord("politics", "политика", 1, "Socialising", "Culture Corner 1", false, "/ˈpɒlɪtɪks/ (n, pl)"),
                            DictWord("relative", "родственник", 1, "Socialising", "Culture Corner 1", false, "/ˈrelətɪv/ (n)"),
                            DictWord("religion", "религия", 1, "Socialising", "Culture Corner 1", false, "/rɪˈlɪdʒən/ (n)"),
                            DictWord("reserved", "сдержанный", 1, "Socialising", "Culture Corner 1", false, "/rɪˈzɜːvd/ (adj)"),
                            DictWord("respect", "уважать", 1, "Socialising", "Culture Corner 1", false, "/rɪˈspekt/ (v)"),
                            DictWord("rude", "грубый", 1, "Socialising", "Culture Corner 1", false, "/ruːd/ (adj)"),
                            DictWord("socialising", "общение", 1, "Socialising", "Culture Corner 1", false, "/ˈsəʊʃəlaɪzɪŋ/ (n)"),
                            DictWord("close friends", "близкие друзья", 1, "Socialising", "Culture Corner 1", false, ""),
                            DictWord("drop in", "заходить в гости, заглядывать, навещать", 1, "Socialising", "Culture Corner 1", false, ""),
                            DictWord("marital status", "семейное положение", 1, "Socialising", "Culture Corner 1", false, ""),
                            DictWord("social etiquette", "этикет; нормы поведения в обществе", 1, "Socialising", "Culture Corner 1", false, ""),
                            DictWord("small talk", "лёгкая беседа", 1, "Socialising", "Culture Corner 1", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "AC",
                        title = "Across the Curriculum: PSHE",
                        words = listOf(
                            DictWord("accuse", "обвинять", 1, "Socialising", "Across the Curriculum: PSHE", false, "/əˈkjuːz/ (v)"),
                            DictWord("annoyed", "недовольный, раздражённый", 1, "Socialising", "Across the Curriculum: PSHE", false, "/əˈnɔɪd/ (adj)"),
                            DictWord("anger", "гнев", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈæŋɡə/ (n)"),
                            DictWord("apologize", "извиняться", 1, "Socialising", "Across the Curriculum: PSHE", false, "/əˈpɒlədʒaɪz/ (v)"),
                            DictWord("argument", "спор", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈɑːɡjʊmənt/ (n)"),
                            DictWord("blame", "винить, обвинять", 1, "Socialising", "Across the Curriculum: PSHE", false, "/bleɪm/ (v)"),
                            DictWord("bother", "надоедать, докучать", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈbɒðə/ (v)"),
                            DictWord("byway", "просёлочная дорога; тихая дорога", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈbaɪweɪ/ (n)"),
                            DictWord("cloudless", "безоблачный", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈklaʊdləs/ (adj)"),
                            DictWord("conflict", "конфликт, противоречие", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈkɒnflɪkt/ (n)"),
                            DictWord("control", "контролировать", 1, "Socialising", "Across the Curriculum: PSHE", false, "/kənˈtrəʊl/ (v)"),
                            DictWord("detour", "объезд, обход; окольный путь", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈdiːtʊə/ (n)"),
                            DictWord("dim", "тусклый, туманный", 1, "Socialising", "Across the Curriculum: PSHE", false, "/dɪm/ (adj)"),
                            DictWord("disappointed", "разочарованный", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˌdɪsəˈpɔɪntɪd/ (adj)"),
                            DictWord("flexible", "гибкий, уступчивый", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈfleksɪbəl/ (adj)"),
                            DictWord("focus (on)", "сосредоточиться (на чём-либо)", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈfəʊkəs/ (v)"),
                            DictWord("forgive", "прощать", 1, "Socialising", "Across the Curriculum: PSHE", false, "/fəˈɡɪv/ (irr v)"),
                            DictWord("frustrated", "расстроенный", 1, "Socialising", "Across the Curriculum: PSHE", false, "/frʌˈstreɪtɪd/ (adj)"),
                            DictWord("handle", "управлять, регулировать", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈhændəl/ (v)"),
                            DictWord("highway", "шоссе", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈhaɪweɪ/ (n)"),
                            DictWord("minimise", "преуменьшать, снижать до минимума", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈmɪnɪmaɪz/ (v)"),
                            DictWord("natural", "естественный", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈnætʃərəl/ (adj)"),
                            DictWord("open-minded", "широких взглядов, восприимчивый", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˌəʊpənˈmaɪndɪd/ (adj)"),
                            DictWord("opinion", "мнение", 1, "Socialising", "Across the Curriculum: PSHE", false, "/əˈpɪnjən/ (n)"),
                            DictWord("process", "процесс", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈprəʊses/ (n)"),
                            DictWord("resolve", "принимать решение, разрешать (конфликт)", 1, "Socialising", "Across the Curriculum: PSHE", false, "/rɪˈzɒlv/ (v)"),
                            DictWord("shame", "стыд, досада", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ʃeɪm/ (n)"),
                            DictWord("slack", "незатянутый, ненатянутый, слабый", 1, "Socialising", "Across the Curriculum: PSHE", false, "/slæk/ (adj)"),
                            DictWord("swear", "ругаться, браниться", 1, "Socialising", "Across the Curriculum: PSHE", false, "/sweə/ (irr v)"),
                            DictWord("taut", "тугой, натянутый", 1, "Socialising", "Across the Curriculum: PSHE", false, "/tɔːt/ (adj)"),
                            DictWord("thunder", "гром", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈθʌndə/ (n)"),
                            DictWord("thruway", "автострада, автомагистраль", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈθruːweɪ/ (n)"),
                            DictWord("willing", "готовый сделать что-либо", 1, "Socialising", "Across the Curriculum: PSHE", false, "/ˈwɪlɪŋ/ (adj)"),
                            DictWord("boss smb around", "приказывать кому-либо, управлять кем-либо", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("call smb names", "обзываться", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("cool off", "остыть, успокоиться", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("deal with", "ладить (с людьми), иметь дело с кем-либо, чем-либо", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("get back at", "мстить", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("move on", "продолжать, двигаться дальше", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("practise what you preach", "делать так, как говоришь", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("show up", "проявлять(ся), обнаруживаться", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("step by step", "шаг за шагом, систематически, постепенно", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                            DictWord("the pros and cons", "доводы за и против", 1, "Socialising", "Across the Curriculum: PSHE", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 2,
                name = "Food & Shopping",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "2a",
                        words = listOf(
                            DictWord("airport", "аэропорт", 2, "Food & Shopping", "2a", false, "/ˈeəpɔːt/ (n)"),
                            DictWord("allergic", "подверженный аллергии", 2, "Food & Shopping", "2a", false, "/əˈlɜːdʒɪk/ (adj)"),
                            DictWord("appealing", "привлекательный", 2, "Food & Shopping", "2a", false, "/əˈpiːlɪŋ/ (adj)"),
                            DictWord("attractive", "привлекательный", 2, "Food & Shopping", "2a", false, "/əˈtræktɪv/ (adj)"),
                            DictWord("baked", "печёный (в духовке)", 2, "Food & Shopping", "2a", false, "/beɪkt/ (adj)"),
                            DictWord("balanced", "гармоничный, сбалансированный", 2, "Food & Shopping", "2a", false, "/ˈbælənst/ (adj)"),
                            DictWord("basically", "в основном", 2, "Food & Shopping", "2a", false, "/ˈbeɪsɪkli/ (adv)"),
                            DictWord("biscuit", "печенье", 2, "Food & Shopping", "2a", false, "/ˈbɪskɪt/ (n)"),
                            DictWord("boiled", "варёный", 2, "Food & Shopping", "2a", false, "/bɔɪld/ (adj)"),
                            DictWord("boxed", "закрытый в коробке", 2, "Food & Shopping", "2a", false, "/bɒkst/ (adj)"),
                            DictWord("canteen", "столовая", 2, "Food & Shopping", "2a", false, "/kænˈtiːn/ (n)"),
                            DictWord("certain", "определённый", 2, "Food & Shopping", "2a", false, "/ˈsɜːtən/ (adj)"),
                            DictWord("character", "персонаж; герой (фильма, книги)", 2, "Food & Shopping", "2a", false, "/ˈkærəktə/ (n)"),
                            DictWord("creamy", "сливочный, кремовый, жирный", 2, "Food & Shopping", "2a", false, "/ˈkriːmi/ (adj)"),
                            DictWord("course", "блюдо (часть обеда)", 2, "Food & Shopping", "2a", false, "/kɔːs/ (n)"),
                            DictWord("create", "создавать", 2, "Food & Shopping", "2a", false, "/kriˈeɪt/ (v)"),
                            DictWord("crisps", "чипсы", 2, "Food & Shopping", "2a", false, "/krɪsps/ (n pl)"),
                            DictWord("delicious", "вкусный", 2, "Food & Shopping", "2a", false, "/dɪˈlɪʃəs/ (adj)"),
                            DictWord("diet", "диета", 2, "Food & Shopping", "2a", false, "/ˈdaɪət/ (n)"),
                            DictWord("dish", "блюдо", 2, "Food & Shopping", "2a", false, "/dɪʃ/ (n)"),
                            DictWord("effort", "попытка", 2, "Food & Shopping", "2a", false, "/ˈefət/ (n)"),
                            DictWord("encourage", "ободрять, воодушевлять, вселять надежду", 2, "Food & Shopping", "2a", false, "/ɪnˈkʌrɪdʒ/ (v)"),
                            DictWord("fried", "жареный", 2, "Food & Shopping", "2a", false, "/fraɪd/ (adj)"),
                            DictWord("frozen", "замороженный", 2, "Food & Shopping", "2a", false, "/ˈfrəʊzən/ (adj)"),
                            DictWord("gain", "приобретать, получать, добиваться", 2, "Food & Shopping", "2a", false, "/ɡeɪn/ (v)"),
                            DictWord("grilled", "зажаренный или запечённый на решётке", 2, "Food & Shopping", "2a", false, "/ɡrɪld/ (adj)"),
                            DictWord("important", "важный", 2, "Food & Shopping", "2a", false, "/ɪmˈpɔːtənt/ (adj)"),
                            DictWord("lunchbox", "коробка для завтрака", 2, "Food & Shopping", "2a", false, "/ˈlʌntʃbɒks/ (n)"),
                            DictWord("mashed", "размятый (в пюре)", 2, "Food & Shopping", "2a", false, "/mæʃt/ (adj)"),
                            DictWord("meal", "приём пищи", 2, "Food & Shopping", "2a", false, "/miːl/ (n)"),
                            DictWord("nourishing", "насыщенный, питательный", 2, "Food & Shopping", "2a", false, "/ˈnʌrɪʃɪŋ/ (adj)"),
                            DictWord("nursery school", "детский сад", 2, "Food & Shopping", "2a", false, "/ˈnɜːsəri skuːl/ (n)"),
                            DictWord("origin", "происхождение", 2, "Food & Shopping", "2a", false, "/ˈɒrɪdʒɪn/ (n)"),
                            DictWord("overcooked", "переваренный", 2, "Food & Shopping", "2a", false, "/ˌəʊvəˈkʊkt/ (adj)"),
                            DictWord("pickled", "маринованный", 2, "Food & Shopping", "2a", false, "/ˈpɪkəld/ (adj)"),
                            DictWord("poached", "в мешочек (о сваренном яйце)", 2, "Food & Shopping", "2a", false, "/pəʊtʃt/ (adj)"),
                            DictWord("portion", "порция", 2, "Food & Shopping", "2a", false, "/ˈpɔːʃən/ (n)"),
                            DictWord("prepare", "приготовить, готовить", 2, "Food & Shopping", "2a", false, "/prɪˈpeə/ (v)"),
                            DictWord("raw", "сырой", 2, "Food & Shopping", "2a", false, "/rɔː/ (adj)"),
                            DictWord("roast", "зажаренный, запечённый", 2, "Food & Shopping", "2a", false, "/rəʊst/ (adj)"),
                            DictWord("rule", "правило", 2, "Food & Shopping", "2a", false, "/ruːl/ (n)"),
                            DictWord("sauce", "соус, приправа, подлива", 2, "Food & Shopping", "2a", false, "/sɔːs/ (n)"),
                            DictWord("scrambled", "взбитый", 2, "Food & Shopping", "2a", false, "/ˈskræmbəld/ (adj)"),
                            DictWord("shaped", "имеющий форму", 2, "Food & Shopping", "2a", false, "/ʃeɪpt/ (adj)"),
                            DictWord("sour", "кислый", 2, "Food & Shopping", "2a", false, "/saʊə/ (adj)"),
                            DictWord("spicy", "пряный, ароматный, острый", 2, "Food & Shopping", "2a", false, "/ˈspaɪsi/ (adj)"),
                            DictWord("therefore", "поэтому, таким образом; по этой причине", 2, "Food & Shopping", "2a", false, "/ˈðeəfɔː/ (conj)"),
                            DictWord("typical", "типичный", 2, "Food & Shopping", "2a", false, "/ˈtɪpɪkəl/ (adj)"),
                            DictWord("tasty", "вкусный", 2, "Food & Shopping", "2a", false, "/ˈteɪsti/ (adj)"),
                            DictWord("train station", "железнодорожная станция", 2, "Food & Shopping", "2a", false, "/ˈtreɪn ˌsteɪʃən/"),
                            DictWord("undercooked", "недоваренный", 2, "Food & Shopping", "2a", false, "/ˌʌndəˈkʊkt/ (adj)"),
                            DictWord("vegetarian", "вегетарианец", 2, "Food & Shopping", "2a", false, "/ˌvedʒɪˈteəriən/ (n)"),
                            DictWord("vinegar", "уксус", 2, "Food & Shopping", "2a", false, "/ˈvɪnɪɡə/ (n)"),
                            DictWord("weight", "вес", 2, "Food & Shopping", "2a", false, "/weɪt/ (n)"),
                            DictWord("date back", "брать начало", 2, "Food & Shopping", "2a", false, ""),
                            DictWord("for my liking", "на мой вкус", 2, "Food & Shopping", "2a", false, ""),
                            DictWord("fussy eater", "разборчивый, привередливый в еде", 2, "Food & Shopping", "2a", false, ""),
                            DictWord("head for", "держать курс, направляться", 2, "Food & Shopping", "2a", false, ""),
                            DictWord("packed lunch", "обед, упакованный, чтобы взять с собой", 2, "Food & Shopping", "2a", false, ""),
                            DictWord("put on", "прибавлять (о весе)", 2, "Food & Shopping", "2a", false, ""),
                            DictWord("take pride in", "гордиться (чем-либо)", 2, "Food & Shopping", "2a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "2b",
                        words = listOf(
                            DictWord("alternative", "альтернативный, другой", 2, "Food & Shopping", "2b", false, "/ɔːlˈtɜːnətɪv/ (adj)"),
                            DictWord("antique", "старинный, антикварный", 2, "Food & Shopping", "2b", false, "/ænˈtiːk/ (adj)"),
                            DictWord("bakery", "булочная", 2, "Food & Shopping", "2b", false, "/ˈbeɪkəri/ (n)"),
                            DictWord("bargain", "выгодная покупка", 2, "Food & Shopping", "2b", false, "/ˈbɑːɡɪn/ (n)"),
                            DictWord("bazaar", "базар, рынок", 2, "Food & Shopping", "2b", false, "/bəˈzɑː/ (n)"),
                            DictWord("brilliant", "блестящий, гениальный", 2, "Food & Shopping", "2b", false, "/ˈbrɪljənt/ (adj)"),
                            DictWord("butcher's", "мясной магазин", 2, "Food & Shopping", "2b", false, "/ˈbʊtʃəz/ (n)"),
                            DictWord("car boot sale", "барахолка, распродажа из багажника", 2, "Food & Shopping", "2b", false, "/kɑː buːt seɪl/ (n)"),
                            DictWord("chemist's", "аптека", 2, "Food & Shopping", "2b", false, "/ˈkemɪsts/ (n)"),
                            DictWord("comic", "комический, смешной", 2, "Food & Shopping", "2b", false, "/ˈkɒmɪk/ (adj)"),
                            DictWord("comment", "комментарий", 2, "Food & Shopping", "2b", false, "/ˈkɒment/ (n)"),
                            DictWord("condition", "состояние, условие", 2, "Food & Shopping", "2b", false, "/kənˈdɪʃən/ (n)"),
                            DictWord("credit card", "кредитная карта", 2, "Food & Shopping", "2b", false, "/ˈkredɪt kɑːd/ (n)"),
                            DictWord("department store", "универмаг", 2, "Food & Shopping", "2b", false, "/dɪˈpɑːtmənt stɔː/ (n)"),
                            DictWord("detail", "деталь, подробность", 2, "Food & Shopping", "2b", false, "/ˈdiːteɪl/ (n)"),
                            DictWord("dozen", "дюжина", 2, "Food & Shopping", "2b", false, "/ˈdʌzən/ (n)"),
                            DictWord("exchange", "обменивать", 2, "Food & Shopping", "2b", false, "/ɪksˈtʃeɪndʒ/ (v)"),
                            DictWord("fashion", "мода, стиль одежды", 2, "Food & Shopping", "2b", false, "/ˈfæʃən/ (n)"),
                            DictWord("fishmonger's", "рыбный магазин", 2, "Food & Shopping", "2b", false, "/ˈfɪʃmʌŋɡəz/ (n)"),
                            DictWord("fit", "подходить по размеру", 2, "Food & Shopping", "2b", false, "/fɪt/ (irr v)"),
                            DictWord("flea market", "блошиный рынок", 2, "Food & Shopping", "2b", false, "/ˈfliː ˌmɑːkɪt/ (n)"),
                            DictWord("florist's", "цветочный магазин", 2, "Food & Shopping", "2b", false, "/ˈflɒrɪsts/ (n)"),
                            DictWord("gold", "золото", 2, "Food & Shopping", "2b", false, "/ɡəʊld/ (n)"),
                            DictWord("hairdresser's", "парикмахерская (женская)", 2, "Food & Shopping", "2b", false, "/ˈheədresəz/ (n)"),
                            DictWord("instead of", "вместо", 2, "Food & Shopping", "2b", false, "/ɪnˈsted əv/ (prep)"),
                            DictWord("issue", "выпуск, издание, номер (журнала)", 2, "Food & Shopping", "2b", false, "/ˈɪʃuː/ (n)"),
                            DictWord("jeweller's", "ювелирный магазин", 2, "Food & Shopping", "2b", false, "/ˈdʒuːələz/ (n)"),
                            DictWord("long-sighted", "дальнозоркий", 2, "Food & Shopping", "2b", false, "/ˌlɒŋˈsaɪtɪd/ (adj)"),
                            DictWord("necklace", "колье", 2, "Food & Shopping", "2b", false, "/ˈnekləs/ (n)"),
                            DictWord("newsagent's", "газетный киоск", 2, "Food & Shopping", "2b", false, "/ˈnjuːzˌeɪdʒənts/ (n)"),
                            DictWord("optician's", "оптика (магазин)", 2, "Food & Shopping", "2b", false, "/ɒpˈtɪʃənz/ (n)"),
                            DictWord("oven", "духовка", 2, "Food & Shopping", "2b", false, "/ˈʌvən/ (n)"),
                            DictWord("plenty", "много, довольно, изрядно", 2, "Food & Shopping", "2b", false, "/ˈplenti/ (adv)"),
                            DictWord("post office", "почта", 2, "Food & Shopping", "2b", false, "/ˈpəʊst ˌɒfɪs/ (n)"),
                            DictWord("prawn", "креветка", 2, "Food & Shopping", "2b", false, "/prɔːn/ (n)"),
                            DictWord("prescription", "рецепт (медицинский)", 2, "Food & Shopping", "2b", false, "/prɪˈskrɪpʃən/ (n)"),
                            DictWord("sausage", "колбаса, сосиска", 2, "Food & Shopping", "2b", false, "/ˈsɒsɪdʒ/ (n)"),
                            DictWord("setting", "окружение, окружающая обстановка", 2, "Food & Shopping", "2b", false, "/ˈsetɪŋ/ (n)"),
                            DictWord("shopping mall", "торговый комплекс", 2, "Food & Shopping", "2b", false, "/ˈʃɒpɪŋ mɔːl/ (n)"),
                            DictWord("short-sighted", "близорукий", 2, "Food & Shopping", "2b", false, "/ˌʃɔːtˈsaɪtɪd/ (adj)"),
                            DictWord("silver", "серебро", 2, "Food & Shopping", "2b", false, "/ˈsɪlvə/ (n)"),
                            DictWord("size", "размер", 2, "Food & Shopping", "2b", false, "/saɪz/ (n)"),
                            DictWord("stall", "ларёк, прилавок", 2, "Food & Shopping", "2b", false, "/stɔːl/ (n)"),
                            DictWord("stamp", "марка", 2, "Food & Shopping", "2b", false, "/stæmp/ (n)"),
                            DictWord("tour guide", "гид", 2, "Food & Shopping", "2b", false, "/ˈtʊə ɡaɪd/ (n)"),
                            DictWord("tulip", "тюльпан", 2, "Food & Shopping", "2b", false, "/ˈtjuːlɪp/ (n)"),
                            DictWord("underground", "метро", 2, "Food & Shopping", "2b", false, "/ˈʌndəɡraʊnd/ (n)"),
                            DictWord("visualise", "представлять мысленно, визуализировать", 2, "Food & Shopping", "2b", false, "/ˈvɪʒuəlaɪz/ (v)"),
                            DictWord("a couple of", "пара (чего-либо)", 2, "Food & Shopping", "2b", false, ""),
                            DictWord("have a look", "взглянуть", 2, "Food & Shopping", "2b", false, ""),
                            DictWord("on sale", "в продаже", 2, "Food & Shopping", "2b", false, ""),
                            DictWord("pick up", "собирать", 2, "Food & Shopping", "2b", false, ""),
                            DictWord("send sth first class", "отправить что-либо первым классом", 2, "Food & Shopping", "2b", false, ""),
                            DictWord("second-hand shop", "комиссионный магазин (продающий бывшие в употреблении вещи)", 2, "Food & Shopping", "2b", false, "/ˌsekənd hænd ˈʃɒp/ (n)"),
                            DictWord("try sth on", "примерять что-либо", 2, "Food & Shopping", "2b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "2c",
                        words = listOf(
                            DictWord("abroad", "за границей", 2, "Food & Shopping", "2c", false, "/əˈbrɔːd/ (adv)"),
                            DictWord("affect", "влиять, воздействовать", 2, "Food & Shopping", "2c", false, "/əˈfekt/ (v)"),
                            DictWord("afterwards", "впоследствии, потом, позже", 2, "Food & Shopping", "2c", false, "/ˈɑːftəwədz/ (adv)"),
                            DictWord("army", "армия", 2, "Food & Shopping", "2c", false, "/ˈɑːmi/ (n)"),
                            DictWord("celebrate", "праздновать", 2, "Food & Shopping", "2c", false, "/ˈselɪbreɪt/ (v)"),
                            DictWord("charity shop", "благотворительный магазин", 2, "Food & Shopping", "2c", false, "/ˈtʃærɪti ʃɒp/"),
                            DictWord("coat", "пальто", 2, "Food & Shopping", "2c", false, "/kəʊt/ (n)"),
                            DictWord("cold", "простуда", 2, "Food & Shopping", "2c", false, "/kəʊld/ (n)"),
                            DictWord("coupon", "купон, талон", 2, "Food & Shopping", "2c", false, "/ˈkuːpɒn/ (n)"),
                            DictWord("crash", "потерпеть аварию, разбить(ся)", 2, "Food & Shopping", "2c", false, "/kræʃ/ (v)"),
                            DictWord("decade", "десятилетие", 2, "Food & Shopping", "2c", false, "/ˈdekeɪd/ (n)"),
                            DictWord("event", "событие", 2, "Food & Shopping", "2c", false, "/ɪˈvent/ (n)"),
                            DictWord("exhausted", "измождённый, истощённый", 2, "Food & Shopping", "2c", false, "/ɪɡˈzɔːstɪd/ (adj)"),
                            DictWord("jewellery", "ювелирные изделия", 2, "Food & Shopping", "2c", false, "/ˈdʒuːəlri/ (n)"),
                            DictWord("library", "библиотека", 2, "Food & Shopping", "2c", false, "/ˈlaɪbrəri/ (n)"),
                            DictWord("natural environment", "окружающая среда", 2, "Food & Shopping", "2c", false, "/ˌnætʃərəl ɪnˈvaɪrənmənt/"),
                            DictWord("organise", "организовывать", 2, "Food & Shopping", "2c", false, "/ˈɔːɡənaɪz/ (v)"),
                            DictWord("over", "свыше, больше, более чем", 2, "Food & Shopping", "2c", false, "/ˈəʊvə/ (adv)"),
                            DictWord("pocket money", "карманные деньги", 2, "Food & Shopping", "2c", false, "/ˈpɒkɪt ˌmʌni/"),
                            DictWord("prize", "приз", 2, "Food & Shopping", "2c", false, "/praɪz/ (n)"),
                            DictWord("result", "результат", 2, "Food & Shopping", "2c", false, "/rɪˈzʌlt/ (n)"),
                            DictWord("salty", "солёный", 2, "Food & Shopping", "2c", false, "/ˈsɔːlti/ (adj)"),
                            DictWord("snack", "лёгкая закуска, перекус", 2, "Food & Shopping", "2c", false, "/snæk/ (n)"),
                            DictWord("teen", "подросток (от 13 до 19 лет), подростковый", 2, "Food & Shopping", "2c", false, "/tiːn/ (n, adj)"),
                            DictWord("Thanksgiving", "День благодарения", 2, "Food & Shopping", "2c", false, "/ˌθæŋksˈɡɪvɪŋ/"),
                            DictWord("trip", "поездка, путешествие", 2, "Food & Shopping", "2c", false, "/trɪp/ (n)"),
                            DictWord("properly", "как следует", 2, "Food & Shopping", "2c", false, "/ˈprɒpəli/ (adv)"),
                            DictWord("receive", "получать", 2, "Food & Shopping", "2c", false, "/rɪˈsiːv/ (v)"),
                            DictWord("regret", "сожалеть", 2, "Food & Shopping", "2c", false, "/rɪˈɡret/ (v)"),
                            DictWord("visible", "ясный, очевидный, заметный", 2, "Food & Shopping", "2c", false, "/ˈvɪzɪbəl/ (adj)"),
                            DictWord("whole", "целый, полный", 2, "Food & Shopping", "2c", false, "/həʊl/ (adj)"),
                            DictWord("be long", "долго длиться, медлить", 2, "Food & Shopping", "2c", false, ""),
                            DictWord("fall on", "выпадать, попадать (на определённую дату)", 2, "Food & Shopping", "2c", false, ""),
                            DictWord("in return for", "в обмен на..., в оплату за...", 2, "Food & Shopping", "2c", false, ""),
                            DictWord("take a look at", "посмотреть на что-либо", 2, "Food & Shopping", "2c", false, ""),
                            DictWord("try one's best", "стараться изо всех сил", 2, "Food & Shopping", "2c", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "2d",
                        words = listOf(
                            DictWord("add", "добавить", 2, "Food & Shopping", "2d", false, "/æd/ (v)"),
                            DictWord("bar", "плитка, кусок", 2, "Food & Shopping", "2d", false, "/bɑː/ (n)"),
                            DictWord("beat", "взбивать", 2, "Food & Shopping", "2d", false, "/biːt/ (v, irr)"),
                            DictWord("billiards", "бильярд", 2, "Food & Shopping", "2d", false, "/ˈbɪljədz/ (n)"),
                            DictWord("chop", "рубить", 2, "Food & Shopping", "2d", false, "/tʃɒp/ (v)"),
                            DictWord("dominoes", "домино", 2, "Food & Shopping", "2d", false, "/ˈdɒmɪnəʊz/ (n)"),
                            DictWord("equipment", "оборудование", 2, "Food & Shopping", "2d", false, "/ɪˈkwɪpmənt/ (n)"),
                            DictWord("flour", "мука", 2, "Food & Shopping", "2d", false, "/flaʊə/ (n)"),
                            DictWord("fold", "заворачивать, сворачивать", 2, "Food & Shopping", "2d", false, "/fəʊld/ (v)"),
                            DictWord("grate", "тереть на тёрке", 2, "Food & Shopping", "2d", false, "/ɡreɪt/ (v)"),
                            DictWord("gymnastics", "гимнастика", 2, "Food & Shopping", "2d", false, "/dʒɪmˈnæstɪks/ (n)"),
                            DictWord("herb", "трава (лекарственная), (pl) зелень, приправа", 2, "Food & Shopping", "2d", false, "/hɜːb/ (n)"),
                            DictWord("huge", "огромный, громадный", 2, "Food & Shopping", "2d", false, "/hjuːdʒ/ (adj)"),
                            DictWord("ingredient", "ингредиент", 2, "Food & Shopping", "2d", false, "/ɪnˈɡriːdiənt/ (n)"),
                            DictWord("instrument", "инструмент, прибор", 2, "Food & Shopping", "2d", false, "/ˈɪnstrəmənt/ (n)"),
                            DictWord("lecture", "лекция", 2, "Food & Shopping", "2d", false, "/ˈlektʃə/ (n)"),
                            DictWord("litre", "литр", 2, "Food & Shopping", "2d", false, "/ˈliːtə/ (n)"),
                            DictWord("loaf", "буханка хлеба, булка", 2, "Food & Shopping", "2d", false, "/ləʊf/ (n)"),
                            DictWord("luggage", "багаж", 2, "Food & Shopping", "2d", false, "/ˈlʌɡɪdʒ/ (n)"),
                            DictWord("means", "способ, средство", 2, "Food & Shopping", "2d", false, "/miːnz/ (n)"),
                            DictWord("measurement", "измерение", 2, "Food & Shopping", "2d", false, "/ˈmeʒəmənt/ (n)"),
                            DictWord("melt", "таять", 2, "Food & Shopping", "2d", false, "/melt/ (v)"),
                            DictWord("omelette", "омлет", 2, "Food & Shopping", "2d", false, "/ˈɒmlət/ (n)"),
                            DictWord("order", "заказывать, делать заказ", 2, "Food & Shopping", "2d", false, "/ˈɔːdə/ (v)"),
                            DictWord("overcharge", "назначать завышенную цену", 2, "Food & Shopping", "2d", false, "/ˌəʊvəˈtʃɑːdʒ/ (v)"),
                            DictWord("peel", "чистить, срезать кожицу (с овощей, фруктов)", 2, "Food & Shopping", "2d", false, "/piːl/ (v)"),
                            DictWord("per (week, day, etc)", "на, в, за , с (на неделю, в день и т. д.)", 2, "Food & Shopping", "2d", false, "/pɜː/ (prep)"),
                            DictWord("pinch", "щепотка", 2, "Food & Shopping", "2d", false, "/pɪntʃ/ (n)"),
                            DictWord("place", "положить на место", 2, "Food & Shopping", "2d", false, "/pleɪs/ (v)"),
                            DictWord("pliers", "плоскогубцы, клещи", 2, "Food & Shopping", "2d", false, "/ˈplaɪəz/ (n)"),
                            DictWord("pop", "лопаться, трескаться", 2, "Food & Shopping", "2d", false, "/pɒp/ (v)"),
                            DictWord("pour", "наливать", 2, "Food & Shopping", "2d", false, "/pɔː/ (v)"),
                            DictWord("preheat", "предварительно разогревать", 2, "Food & Shopping", "2d", false, "/ˌpriːˈhiːt/ (v)"),
                            DictWord("queue", "очередь", 2, "Food & Shopping", "2d", false, "/kjuː/ (n)"),
                            DictWord("rare", "непрожаренный (о мясе)", 2, "Food & Shopping", "2d", false, "/reə/ (adj)"),
                            DictWord("reasonable", "приемлемый, умеренный", 2, "Food & Shopping", "2d", false, "/ˈriːzənəbəl/ (adj)"),
                            DictWord("recommend", "рекомендовать, советовать", 2, "Food & Shopping", "2d", false, "/ˌrekəˈmend/ (v)"),
                            DictWord("replace", "заменять что-либо", 2, "Food & Shopping", "2d", false, "/rɪˈpleɪs/ (v)"),
                            DictWord("resist", "устоять против, сопротивляться", 2, "Food & Shopping", "2d", false, "/rɪˈzɪst/ (v)"),
                            DictWord("scales", "весы", 2, "Food & Shopping", "2d", false, "/skeɪlz/ (n)"),
                            DictWord("slice", "ломтик, тонкий кусочек; тонко резать", 2, "Food & Shopping", "2d", false, "/slaɪs/ (n, v)"),
                            DictWord("secret", "секрет", 2, "Food & Shopping", "2d", false, "/ˈsiːkrɪt/ (n)"),
                            DictWord("serve", "подавать, сервировать (еду или напитки)", 2, "Food & Shopping", "2d", false, "/sɜːv/ (v)"),
                            DictWord("shabby", "поношенный, потрёпанный, потёртый", 2, "Food & Shopping", "2d", false, "/ˈʃæbi/ (adj)"),
                            DictWord("similar", "похожий, подобный", 2, "Food & Shopping", "2d", false, "/ˈsɪmɪlə/ (adj)"),
                            DictWord("sparkling", "газированный", 2, "Food & Shopping", "2d", false, "/ˈspɑːklɪŋ/ (adj)"),
                            DictWord("sprinkle", "сбрызгивать", 2, "Food & Shopping", "2d", false, "/ˈsprɪŋkəl/ (v)"),
                            DictWord("still", "без газа (о воде)", 2, "Food & Shopping", "2d", false, "/stɪl/ (adj)"),
                            DictWord("teaspoonful", "чайная ложка (как мера объёма)", 2, "Food & Shopping", "2d", false, "/ˈtiːspuːnfʊl/ (n)"),
                            DictWord("tool", "инструмент", 2, "Food & Shopping", "2d", false, "/tuːl/ (n)"),
                            DictWord("tortilla", "тортилья (маисовая лепёшка)", 2, "Food & Shopping", "2d", false, "/tɔːˈtiːə/ (n)"),
                            DictWord("triangle", "треугольник", 2, "Food & Shopping", "2d", false, "/ˈtraɪæŋɡəl/ (n)"),
                            DictWord("trust", "доверять, верить", 2, "Food & Shopping", "2d", false, "/trʌst/ (v)"),
                            DictWord("well done", "хорошо прожаренный (о мясе)", 2, "Food & Shopping", "2d", false, "/ˌwel ˈdʌn/ (adj)"),
                            DictWord("be a bad egg", "быть нечестным", 2, "Food & Shopping", "2d", false, "(idiom)"),
                            DictWord("be as nutty as a fruitcake", "быть сумасшедшим", 2, "Food & Shopping", "2d", false, "(idiom)"),
                            DictWord("be full", "быть сытым", 2, "Food & Shopping", "2d", false, ""),
                            DictWord("be in the soup", "попасть в передрягу", 2, "Food & Shopping", "2d", false, "(idiom)"),
                            DictWord("by mistake", "по ошибке, ошибочно", 2, "Food & Shopping", "2d", false, ""),
                            DictWord("eat out", "есть вне дома (в ресторане, кафе)", 2, "Food & Shopping", "2d", false, ""),
                            DictWord("mix up", "перепутать", 2, "Food & Shopping", "2d", false, ""),
                            DictWord("so far", "до сих пор", 2, "Food & Shopping", "2d", false, ""),
                            DictWord("spill the beans", "выдать секреты", 2, "Food & Shopping", "2d", false, "(idiom)"),
                            DictWord("take everything with a pinch of salt", "относиться ко всему недоверчиво", 2, "Food & Shopping", "2d", false, "(idiom)"),
                            DictWord("turn out", "оказаться", 2, "Food & Shopping", "2d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "2e",
                        words = listOf(
                            DictWord("chatty", "разговорчивый, болтливый", 2, "Food & Shopping", "2e", false, "/ˈtʃæti/ (adj)"),
                            DictWord("checked", "клетчатый", 2, "Food & Shopping", "2e", false, "/tʃekt/ (adj)"),
                            DictWord("china", "фарфоровый", 2, "Food & Shopping", "2e", false, "/ˈtʃaɪnə/ (adj)"),
                            DictWord("conclusion", "вывод", 2, "Food & Shopping", "2e", false, "/kənˈkluːʒən/ (n)"),
                            DictWord("consist of", "состоять из", 2, "Food & Shopping", "2e", false, "/kənˈsɪst əv/ (v)"),
                            DictWord("embroidered", "вышитый", 2, "Food & Shopping", "2e", false, "/ɪmˈbrɔɪdəd/ (adj)"),
                            DictWord("frame", "рамка, рама", 2, "Food & Shopping", "2e", false, "/freɪm/ (n)"),
                            DictWord("handcrafted", "ручной работы", 2, "Food & Shopping", "2e", false, "/ˌhændˈkrɑːftɪd/ (adj)"),
                            DictWord("include", "содержать, включать в себя", 2, "Food & Shopping", "2e", false, "/ɪnˈkluːd/ (v)"),
                            DictWord("indecisive", "нерешительный", 2, "Food & Shopping", "2e", false, "/ˌɪndɪˈsaɪsɪv/ (adj)"),
                            DictWord("interpret", "переводить, объяснять, толковать", 2, "Food & Shopping", "2e", false, "/ɪnˈtɜːprɪt/ (v)"),
                            DictWord("introduction", "начало, введение", 2, "Food & Shopping", "2e", false, "/ˌɪntrəˈdʌkʃən/ (n)"),
                            DictWord("leather", "кожаный", 2, "Food & Shopping", "2e", false, "/ˈleðə/ (adj)"),
                            DictWord("light", "светлый, лёгкий", 2, "Food & Shopping", "2e", false, "/laɪt/ (adj)"),
                            DictWord("mention", "упоминать, ссылаться", 2, "Food & Shopping", "2e", false, "/ˈmenʃən/ (v)"),
                            DictWord("noodle", "лапша", 2, "Food & Shopping", "2e", false, "/ˈnuːdəl/ (n)"),
                            DictWord("open-air", "происходящий на открытом воздухе", 2, "Food & Shopping", "2e", false, "/ˌəʊpənˈeə/ (adj)"),
                            DictWord("pale", "бледный, слабый, тусклый (о цвете)", 2, "Food & Shopping", "2e", false, "/peɪl/ (adj)"),
                            DictWord("personal", "личный, персональный", 2, "Food & Shopping", "2e", false, "/ˈpɜːsənəl/ (adj)"),
                            DictWord("plain", "простой", 2, "Food & Shopping", "2e", false, "/pleɪn/ (adj)"),
                            DictWord("point", "суть, смысл", 2, "Food & Shopping", "2e", false, "/pɔɪnt/ (n)"),
                            DictWord("polka dot", "в горошек", 2, "Food & Shopping", "2e", false, "/ˈpɒlkə dɒt/ (adj)"),
                            DictWord("project", "проект", 2, "Food & Shopping", "2e", false, "/ˈprɒdʒekt/ (n)"),
                            DictWord("purse", "кошелёк", 2, "Food & Shopping", "2e", false, "/pɜːs/ (n)"),
                            DictWord("rubric", "рубрика, пояснения, указания", 2, "Food & Shopping", "2e", false, "/ˈruːbrɪk/ (n)"),
                            DictWord("silk", "шёлк", 2, "Food & Shopping", "2e", false, "/sɪlk/ (n)"),
                            DictWord("scarf", "шарф", 2, "Food & Shopping", "2e", false, "/skɑːf/ (n)"),
                            DictWord("unique", "уникальный", 2, "Food & Shopping", "2e", false, "/juːˈniːk/ (adj)"),
                            DictWord("recent", "недавний", 2, "Food & Shopping", "2e", false, "/ˈriːsənt/ (adj)"),
                            DictWord("rectangular", "прямоугольный", 2, "Food & Shopping", "2e", false, "/rekˈtæŋɡjʊlə/ (adj)"),
                            DictWord("reduced", "пониженный, сниженный", 2, "Food & Shopping", "2e", false, "/rɪˈdjuːst/ (adj)"),
                            DictWord("round", "круглый", 2, "Food & Shopping", "2e", false, "/raʊnd/ (adj)"),
                            DictWord("shopper", "покупатель", 2, "Food & Shopping", "2e", false, "/ˈʃɒpə/ (n)"),
                            DictWord("square", "квадрат, квадратный", 2, "Food & Shopping", "2e", false, "/skweə/ (adj)"),
                            DictWord("stripe", "полоса", 2, "Food & Shopping", "2e", false, "/straɪp/ (n)"),
                            DictWord("striped", "полосатый, в полоску", 2, "Food & Shopping", "2e", false, "/straɪpt/ (adj)"),
                            DictWord("tiny", "крошечный", 2, "Food & Shopping", "2e", false, "/ˈtaɪni/ (adj)"),
                            DictWord("tone", "тон", 2, "Food & Shopping", "2e", false, "/təʊn/ (n)"),
                            DictWord("triangular", "треугольный", 2, "Food & Shopping", "2e", false, "/traɪˈæŋɡjʊlə/ (adj)"),
                            DictWord("vendor", "продавец", 2, "Food & Shopping", "2e", false, "/ˈvendə/ (n)"),
                            DictWord("variety", "разнообразие, множество", 2, "Food & Shopping", "2e", false, "/vəˈraɪəti/ (n)"),
                            DictWord("venue", "место проведения мероприятия", 2, "Food & Shopping", "2e", false, "/ˈvenjuː/ (n)"),
                            DictWord("vintage", "выдержанный, старый, хорошего качества", 2, "Food & Shopping", "2e", false, "/ˈvɪntɪdʒ/ (adj)"),
                            DictWord("wooden", "деревянный", 2, "Food & Shopping", "2e", false, "/ˈwʊdən/ (adj)"),
                            DictWord("woollen", "шерстяной", 2, "Food & Shopping", "2e", false, "/ˈwʊlən/ (adj)"),
                            DictWord("be on a tight budget", "быть стеснённым в средствах", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("break down", "сломать(ся), разрушить(ся)", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("drop sb a line", "написать пару строк, черкнуть пару строк", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("How're things?", "Как дела?", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("I'd better...", "Я лучше...", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("in detail", "в деталях, подробно", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("main body", "основное содержание", 2, "Food & Shopping", "2e", false, ""),
                            DictWord("show sb round", "показывать кому-либо окрестности", 2, "Food & Shopping", "2e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "2f",
                        words = listOf(
                            DictWord("advantage", "преимущество, польза", 2, "Food & Shopping", "2f", false, "/ədˈvɑːntɪdʒ/ (n)"),
                            DictWord("appropriate", "подходящий", 2, "Food & Shopping", "2f", false, "/əˈprəʊpriət/ (adj)"),
                            DictWord("cash", "наличные деньги", 2, "Food & Shopping", "2f", false, "/kæʃ/ (n)"),
                            DictWord("cheque", "чек", 2, "Food & Shopping", "2f", false, "/tʃek/ (n)"),
                            DictWord("combine", "комбинировать", 2, "Food & Shopping", "2f", false, "/kəmˈbaɪn/ (v)"),
                            DictWord("behave", "вести себя, поступать", 2, "Food & Shopping", "2f", false, "/bɪˈheɪv/ (v)"),
                            DictWord("demand", "требовать, предъявлять требование", 2, "Food & Shopping", "2f", false, "/dɪˈmɑːnd/ (n)"),
                            DictWord("derive", "происходить, производить", 2, "Food & Shopping", "2f", false, "/dɪˈraɪv/ (v)"),
                            DictWord("disinterested", "незаинтересованный", 2, "Food & Shopping", "2f", false, "/dɪsˈɪntrəstɪd/ (adj)"),
                            DictWord("disorder", "беспорядок", 2, "Food & Shopping", "2f", false, "/dɪsˈɔːdə/ (n)"),
                            DictWord("experience", "испытать, узнать по опыту", 2, "Food & Shopping", "2f", false, "/ɪkˈspɪəriəns/ (v)"),
                            DictWord("journalist", "журналист", 2, "Food & Shopping", "2f", false, "/ˈdʒɜːnəlɪst/ (n)"),
                            DictWord("increase", "возрастать", 2, "Food & Shopping", "2f", false, "/ɪnˈkriːs/ (v)"),
                            DictWord("kitten", "котёнок", 2, "Food & Shopping", "2f", false, "/ˈkɪtən/ (n)"),
                            DictWord("label", "ярлык, этикетка, бирка", 2, "Food & Shopping", "2f", false, "/ˈleɪbəl/ (n)"),
                            DictWord("match", "соответствовать, подходить (по цвету, стилю)", 2, "Food & Shopping", "2f", false, "/mætʃ/ (v)"),
                            DictWord("misbehave", "плохо себя вести", 2, "Food & Shopping", "2f", false, "/ˌmɪsbɪˈheɪv/ (v)"),
                            DictWord("misunderstanding", "непонимание", 2, "Food & Shopping", "2f", false, "/ˌmɪsʌndəˈstændɪŋ/ (n)"),
                            DictWord("respect", "уважать", 2, "Food & Shopping", "2f", false, "/rɪˈspekt/ (v)"),
                            DictWord("role", "роль", 2, "Food & Shopping", "2f", false, "/rəʊl/ (n)"),
                            DictWord("stock", "ассортимент товаров", 2, "Food & Shopping", "2f", false, "/stɒk/ (n)"),
                            DictWord("transformation", "изменение", 2, "Food & Shopping", "2f", false, "/ˌtrænsfəˈmeɪʃən/ (n)"),
                            DictWord("act out", "разыгрывать", 2, "Food & Shopping", "2f", false, ""),
                            DictWord("go bad", "портиться (о продуктах)", 2, "Food & Shopping", "2f", false, ""),
                            DictWord("make a cheque out to sb", "выписывать чек", 2, "Food & Shopping", "2f", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 2",
                        words = listOf(
                            DictWord("cancer", "рак (заболевание)", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈkænsə/ (n)"),
                            DictWord("care", "забота", 2, "Food & Shopping", "Culture Corner 2", false, "/keə/ (n)"),
                            DictWord("cause", "причина, мотив, повод", 2, "Food & Shopping", "Culture Corner 2", false, "/kɔːz/ (n)"),
                            DictWord("committee", "комитет, комиссия", 2, "Food & Shopping", "Culture Corner 2", false, "/kəˈmɪti/ (n)"),
                            DictWord("concern", "беспокойство, участие, отношение", 2, "Food & Shopping", "Culture Corner 2", false, "/kənˈsɜːn/ (n)"),
                            DictWord("craft", "изделие, поделка", 2, "Food & Shopping", "Culture Corner 2", false, "/krɑːft/ (n)"),
                            DictWord("cruelty", "жестокость", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈkruːəlti/ (n)"),
                            DictWord("disabled", "нетрудоспособный", 2, "Food & Shopping", "Culture Corner 2", false, "/dɪsˈeɪbəld/ (adj)"),
                            DictWord("donate", "делать пожертвование", 2, "Food & Shopping", "Culture Corner 2", false, "/dəʊˈneɪt/ (v)"),
                            DictWord("establish", "основать, учреждать, создавать (компанию, организацию и т.д.)", 2, "Food & Shopping", "Culture Corner 2", false, "/ɪˈstæblɪʃ/ (v)"),
                            DictWord("famine", "голод (социальное бедствие)", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈfæmɪn/ (n)"),
                            DictWord("foundation", "фонд, учреждение", 2, "Food & Shopping", "Culture Corner 2", false, "/faʊnˈdeɪʃən/ (n)"),
                            DictWord("goods", "товары", 2, "Food & Shopping", "Culture Corner 2", false, "/ɡʊdz/ (n pl)"),
                            DictWord("helper", "помощник", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈhelpə/ (n)"),
                            DictWord("item", "пункт, отдельный предмет в списке", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈaɪtəm/ (n)"),
                            DictWord("logo", "логотип, фирменный знак", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈləʊɡəʊ/ (n)"),
                            DictWord("occasion", "случай", 2, "Food & Shopping", "Culture Corner 2", false, "/əˈkeɪʒən/ (n)"),
                            DictWord("organisation", "организация", 2, "Food & Shopping", "Culture Corner 2", false, "/ˌɔːɡənaɪˈzeɪʃən/ (n)"),
                            DictWord("prevention", "предупреждение, предотвращение", 2, "Food & Shopping", "Culture Corner 2", false, "/prɪˈvenʃən/ (n)"),
                            DictWord("profit", "прибыль", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈprɒfɪt/ (n)"),
                            DictWord("public", "народ, публика, общественность", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈpʌblɪk/ (n)"),
                            DictWord("raise", "собирать (деньги), поднимать", 2, "Food & Shopping", "Culture Corner 2", false, "/reɪz/ (v)"),
                            DictWord("relate", "иметь отношение, состоять в родстве", 2, "Food & Shopping", "Culture Corner 2", false, "/rɪˈleɪt/ (v)"),
                            DictWord("relief", "облегчение, помощь", 2, "Food & Shopping", "Culture Corner 2", false, "/rɪˈliːf/ (n)"),
                            DictWord("run", "вести дела (зд.)", 2, "Food & Shopping", "Culture Corner 2", false, "/rʌn/ (irr v)"),
                            DictWord("seem", "казаться, производить впечатление", 2, "Food & Shopping", "Culture Corner 2", false, "/siːm/ (v)"),
                            DictWord("society", "общество", 2, "Food & Shopping", "Culture Corner 2", false, "/səˈsaɪəti/ (n)"),
                            DictWord("somehow", "так или иначе, как-нибудь, каким-то образом", 2, "Food & Shopping", "Culture Corner 2", false, "/ˈsʌmhaʊ/ (adv)"),
                            DictWord("store", "магазин", 2, "Food & Shopping", "Culture Corner 2", false, "/stɔː/ (n)"),
                            DictWord("support", "поддерживать, помогать", 2, "Food & Shopping", "Culture Corner 2", false, "/səˈpɔːt/ (v)"),
                            DictWord("thrift", "экономность, бережливость", 2, "Food & Shopping", "Culture Corner 2", false, "/θrɪft/ (n)"),
                            DictWord("volunteer", "волонтёр, доброволец; идти добровольцем", 2, "Food & Shopping", "Culture Corner 2", false, "/ˌvɒlənˈtɪə/ (n, v)"),
                            DictWord("waste", "тратить (зря)", 2, "Food & Shopping", "Culture Corner 2", false, "/weɪst/ (v)"),
                            DictWord("fair trade", "взаимовыгодная торговля", 2, "Food & Shopping", "Culture Corner 2", false, ""),
                            DictWord("household items", "домашняя утварь", 2, "Food & Shopping", "Culture Corner 2", false, ""),
                            DictWord("put words into practice сказано", "сделано; делать то, что говоришь", 2, "Food & Shopping", "Culture Corner 2", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "GG",
                        title = "Going Green 2",
                        words = listOf(
                            DictWord("activate", "активировать, завести, включить", 2, "Food & Shopping", "Going Green 2", false, "/ˈæktɪveɪt/ (v)"),
                            DictWord("anyway", "в любом случае", 2, "Food & Shopping", "Going Green 2", false, "/ˈeniweɪ/ (adv)"),
                            DictWord("appear", "появляться", 2, "Food & Shopping", "Going Green 2", false, "/əˈpɪə/ (v)"),
                            DictWord("bury", "захоронить, хоронить, закапывать", 2, "Food & Shopping", "Going Green 2", false, "/ˈberi/ (v)"),
                            DictWord("column", "столбец, колонка", 2, "Food & Shopping", "Going Green 2", false, "/ˈkɒləm/ (n)"),
                            DictWord("chart", "таблица, схема, план", 2, "Food & Shopping", "Going Green 2", false, "/tʃɑːt/ (n)"),
                            DictWord("chemical", "химикат", 2, "Food & Shopping", "Going Green 2", false, "/ˈkemɪkəl/ (n)"),
                            DictWord("chip", "обломок, осколок, кусочек", 2, "Food & Shopping", "Going Green 2", false, "/tʃɪp/ (n)"),
                            DictWord("confuse (with)", "спутать (с чем-либо)", 2, "Food & Shopping", "Going Green 2", false, "/kənˈfjuːz/ (v)"),
                            DictWord("damage", "повреждать, портить, наносить ущерб", 2, "Food & Shopping", "Going Green 2", false, "/ˈdæmɪdʒ/ (v)"),
                            DictWord("decompose", "разлагаться", 2, "Food & Shopping", "Going Green 2", false, "/ˌdiːkəmˈpəʊz/ (v)"),
                            DictWord("diagram", "диаграмма, схема", 2, "Food & Shopping", "Going Green 2", false, "/ˈdaɪəɡræm/ (n)"),
                            DictWord("discuss", "обсуждать", 2, "Food & Shopping", "Going Green 2", false, "/dɪˈskʌs/ (v)"),
                            DictWord("energy", "энергия", 2, "Food & Shopping", "Going Green 2", false, "/ˈenədʒi/ (n)"),
                            DictWord("enrich", "обогащать, улучшать", 2, "Food & Shopping", "Going Green 2", false, "/ɪnˈrɪtʃ/ (v)"),
                            DictWord("harm", "вредить", 2, "Food & Shopping", "Going Green 2", false, "/hɑːm/ (v)"),
                            DictWord("industry", "промышленность", 2, "Food & Shopping", "Going Green 2", false, "/ˈɪndəstri/ (n)"),
                            DictWord("knowledge", "знание", 2, "Food & Shopping", "Going Green 2", false, "/ˈnɒlɪdʒ/ (n)"),
                            DictWord("landfill", "свалка мусора", 2, "Food & Shopping", "Going Green 2", false, "/ˈlændfɪl/ (n)"),
                            DictWord("least", "наименьший; наименьшее, минимальное количество", 2, "Food & Shopping", "Going Green 2", false, "/liːst/ (adj)"),
                            DictWord("light", "лёгкий, светлый", 2, "Food & Shopping", "Going Green 2", false, "/laɪt/ (adj)"),
                            DictWord("manufacturing", "производство, выработка", 2, "Food & Shopping", "Going Green 2", false, "/ˌmænjʊˈfæktʃərɪŋ/ (n)"),
                            DictWord("marine", "морской", 2, "Food & Shopping", "Going Green 2", false, "/məˈriːn/ (adj)"),
                            DictWord("minimal", "минимальный", 2, "Food & Shopping", "Going Green 2", false, "/ˈmɪnɪməl/ (adj)"),
                            DictWord("mistake (for)", "принять по ошибке что-либо за что-либо", 2, "Food & Shopping", "Going Green 2", false, "/mɪˈsteɪk/ (v)"),
                            DictWord("neither nor", "ˈniːðə nɔː/ (pron) ни тот, ни другой", 2, "Food & Shopping", "Going Green 2", false, "/ˈnaɪðə/"),
                            DictWord("oil", "нефть", 2, "Food & Shopping", "Going Green 2", false, "/ɔɪl/ (n)"),
                            DictWord("persuade", "уговаривать", 2, "Food & Shopping", "Going Green 2", false, "/pəˈsweɪd/ (v)"),
                            DictWord("playwright", "драматург", 2, "Food & Shopping", "Going Green 2", false, "/ˈpleɪraɪt/ (n)"),
                            DictWord("pollution", "загрязнение", 2, "Food & Shopping", "Going Green 2", false, "/pəˈluːʃən/ (n)"),
                            DictWord("print", "печатать", 2, "Food & Shopping", "Going Green 2", false, "/prɪnt/ (v)"),
                            DictWord("prior", "прежний, предыдущий", 2, "Food & Shopping", "Going Green 2", false, "/ˈpraɪə/ (adj)"),
                            DictWord("recycle", "перерабатывать", 2, "Food & Shopping", "Going Green 2", false, "/ˌriːˈsaɪkəl/ (v)"),
                            DictWord("recycling centre", "центр по переработке отходов", 2, "Food & Shopping", "Going Green 2", false, "/ˌriːˈsaɪklɪŋ ˌsentə/ (n)"),
                            DictWord("(the) rest", "остальное(ые)", 2, "Food & Shopping", "Going Green 2", false, "/rest/ (n)"),
                            DictWord("reusable", "многоразового использования", 2, "Food & Shopping", "Going Green 2", false, "/ˌriːˈjuːzəbəl/ (adj)"),
                            DictWord("statement", "утверждение", 2, "Food & Shopping", "Going Green 2", false, "/ˈsteɪtmənt/ (n)"),
                            DictWord("switch", "переключение", 2, "Food & Shopping", "Going Green 2", false, "/swɪtʃ/ (n)"),
                            DictWord("ton", "тонна", 2, "Food & Shopping", "Going Green 2", false, "/tʌn/ (n)"),
                            DictWord("verdict", "вердикт, решение", 2, "Food & Shopping", "Going Green 2", false, "/ˈvɜːdɪkt/ (n)"),
                            DictWord("waste", "отходы, мусор", 2, "Food & Shopping", "Going Green 2", false, "/weɪst/ (n)"),
                            DictWord("wisdom", "мудрость", 2, "Food & Shopping", "Going Green 2", false, "/ˈwɪzdəm/ (n)"),
                            DictWord("break down", "разбивать, разделять", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("break up", "распадаться, разлагаться", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("either way", "так или иначе", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("end up in", "оказаться (в ситуации), привести к чему-либо", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("get rid of", "избавляться, отделаться от чего-либо", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("in fact", "фактически, в действительности", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("in the meantime", "в то же время, тем временем", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("renewable resources", "возобновляемые ресурсы", 2, "Food & Shopping", "Going Green 2", false, ""),
                            DictWord("throw away", "выбрасывать", 2, "Food & Shopping", "Going Green 2", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 3,
                name = "Great Minds",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "3a",
                        words = listOf(
                            DictWord("approval", "одобрение", 3, "Great Minds", "3a", false, "/əˈpruːvəl/ (n)"),
                            DictWord("anthropology", "антропология", 3, "Great Minds", "3a", false, "/ˌænθrəˈpɒlədʒi/ (n)"),
                            DictWord("application", "применение", 3, "Great Minds", "3a", false, "/ˌæplɪˈkeɪʃən/ (n)"),
                            DictWord("applied", "прикладной", 3, "Great Minds", "3a", false, "/əˈplaɪd/ (adj)"),
                            DictWord("astronomy", "астрономия", 3, "Great Minds", "3a", false, "/əˈstrɒnəmi/ (n)"),
                            DictWord("being", "существование, существо", 3, "Great Minds", "3a", false, "/ˈbiːɪŋ/ (n)"),
                            DictWord("biology", "биология", 3, "Great Minds", "3a", false, "/baɪˈɒlədʒi/ (n)"),
                            DictWord("capture", "поймать, брать в плен", 3, "Great Minds", "3a", false, "/ˈkæptʃə/ (v)"),
                            DictWord("chemistry", "химия", 3, "Great Minds", "3a", false, "/ˈkemɪstri/ (n)"),
                            DictWord("chimney", "труба, дымоход", 3, "Great Minds", "3a", false, "/ˈtʃɪmni/ (n)"),
                            DictWord("cloth", "ткань, сукно", 3, "Great Minds", "3a", false, "/klɒθ/ (n)"),
                            DictWord("computer science", "информатика", 3, "Great Minds", "3a", false, "/kəmˈpjuːtə ˌsaɪəns/"),
                            DictWord("conclusion", "вывод, окончательное решение", 3, "Great Minds", "3a", false, "/kənˈkluːʒən/ (n)"),
                            DictWord("contain", "содержать, вмещать", 3, "Great Minds", "3a", false, "/kənˈteɪn/ (v)"),
                            DictWord("craft", "средство передвижения, судно", 3, "Great Minds", "3a", false, "/krɑːft/ (n)"),
                            DictWord("crowd", "толпа", 3, "Great Minds", "3a", false, "/kraʊd/ (n)"),
                            DictWord("curious", "любопытный", 3, "Great Minds", "3a", false, "/ˈkjʊəriəs/ (adj)"),
                            DictWord("dry", "сушить", 3, "Great Minds", "3a", false, "/draɪ/ (v)"),
                            DictWord("earth science", "наука о Земле, геология", 3, "Great Minds", "3a", false, "/ˈɜːθ ˌsaɪəns/ (n)"),
                            DictWord("ecology", "экология", 3, "Great Minds", "3a", false, "/ɪˈkɒlədʒi/ (n)"),
                            DictWord("economics", "экономика", 3, "Great Minds", "3a", false, "/ˌiːkəˈnɒmɪks/ (n pl)"),
                            DictWord("education", "образование, просвещение", 3, "Great Minds", "3a", false, "/ˌedjʊˈkeɪʃən/ (n)"),
                            DictWord("engineering", "проектирование, инженерное дело", 3, "Great Minds", "3a", false, "/ˌendʒɪˈnɪərɪŋ/ (n)"),
                            DictWord("expect", "ожидать", 3, "Great Minds", "3a", false, "/ɪkˈspekt/ (v)"),
                            DictWord("experiment", "эксперимент, опыт", 3, "Great Minds", "3a", false, "/ɪkˈsperɪmənt/ (n)"),
                            DictWord("field", "область (изучения)", 3, "Great Minds", "3a", false, "/fiːld/ (n)"),
                            DictWord("flight", "полёт", 3, "Great Minds", "3a", false, "/flaɪt/ (n)"),
                            DictWord("float", "плыть на поверхности, в воздухе", 3, "Great Minds", "3a", false, "/fləʊt/ (v)"),
                            DictWord("gather", "собирать", 3, "Great Minds", "3a", false, "/ˈɡæðə/ (v)"),
                            DictWord("hang", "вешать", 3, "Great Minds", "3a", false, "/hæŋ/ (v, irr)"),
                            DictWord("health science", "валеология", 3, "Great Minds", "3a", false, "/ˈhelθ ˌsaɪəns/"),
                            DictWord("heat", "жара, жар", 3, "Great Minds", "3a", false, "/hiːt/ (n)"),
                            DictWord("height", "высота", 3, "Great Minds", "3a", false, "/haɪt/ (n)"),
                            DictWord("history", "история", 3, "Great Minds", "3a", false, "/ˈhɪstəri/ (n)"),
                            DictWord("hot-air balloon", "воздушный шар", 3, "Great Minds", "3a", false, "/ˌhɒtˈeə bəˌluːn/ (n)"),
                            DictWord("human", "человеческий", 3, "Great Minds", "3a", false, "/ˈhjuːmən/ (adj)"),
                            DictWord("inventor", "изобретатель", 3, "Great Minds", "3a", false, "/ɪnˈventə/ (n)"),
                            DictWord("journey", "путешествие, поездка", 3, "Great Minds", "3a", false, "/ˈdʒɜːni/ (n)"),
                            DictWord("laundry", "прачечная, бельё для стирки", 3, "Great Minds", "3a", false, "/ˈlɔːndri/ (n)"),
                            DictWord("lift", "поднимать", 3, "Great Minds", "3a", false, "/lɪft/ (v)"),
                            DictWord("linguistics", "лингвистика", 3, "Great Minds", "3a", false, "/lɪŋˈɡwɪstɪks/ (n pl)"),
                            DictWord("machine", "станок, механизм, машина", 3, "Great Minds", "3a", false, "/məˈʃiːn/ (n)"),
                            DictWord("management", "менеджмент, управление", 3, "Great Minds", "3a", false, "/ˈmænɪdʒmənt/ (n)"),
                            DictWord("manned", "управляемый людьми", 3, "Great Minds", "3a", false, "/mænd/ (adj)"),
                            DictWord("member", "член, участник", 3, "Great Minds", "3a", false, "/ˈmembə/ (n)"),
                            DictWord("nearby", "рядом, неподалёку", 3, "Great Minds", "3a", false, "/ˈnɪəbaɪ/ (adv)"),
                            DictWord("notice", "замечать", 3, "Great Minds", "3a", false, "/ˈnəʊtɪs/ (v)"),
                            DictWord("upwards", "вверх, выше", 3, "Great Minds", "3a", false, "/ˈʌpwədz/ (adv)"),
                            DictWord("passenger", "пассажир", 3, "Great Minds", "3a", false, "/ˈpæsɪndʒə/ (n)"),
                            DictWord("perform", "выполнять, исполнять, делать", 3, "Great Minds", "3a", false, "/pəˈfɔːm/ (v)"),
                            DictWord("permission", "разрешение", 3, "Great Minds", "3a", false, "/pəˈmɪʃən/ (n)"),
                            DictWord("phenomenon", "феномен", 3, "Great Minds", "3a", false, "/fɪˈnɒmɪnən/ (n)"),
                            DictWord("physics", "физика", 3, "Great Minds", "3a", false, "/ˈfɪzɪks/ (n pl)"),
                            DictWord("politics", "политика", 3, "Great Minds", "3a", false, "/ˈpɒlɪtɪks/ (n pl)"),
                            DictWord("power", "сила", 3, "Great Minds", "3a", false, "/paʊə/ (n)"),
                            DictWord("psychology", "психология", 3, "Great Minds", "3a", false, "/saɪˈkɒlədʒi/ (n)"),
                            DictWord("reach", "достигать, добираться", 3, "Great Minds", "3a", false, "/riːtʃ/ (v)"),
                            DictWord("realise", "осознавать, понимать", 3, "Great Minds", "3a", false, "/ˈrɪəlaɪz/ (v)"),
                            DictWord("refer", "упоминать, ссылаться", 3, "Great Minds", "3a", false, "/rɪˈfɜː/ (v)"),
                            DictWord("research", "изучать, исследовать", 3, "Great Minds", "3a", false, "/rɪˈsɜːtʃ/ (v)"),
                            DictWord("rooftop", "крыша", 3, "Great Minds", "3a", false, "/ˈruːftɒp/ (n)"),
                            DictWord("science", "наука", 3, "Great Minds", "3a", false, "/ˈsaɪəns/ (n)"),
                            DictWord("scientific", "научный", 3, "Great Minds", "3a", false, "/ˌsaɪənˈtɪfɪk/ (adj)"),
                            DictWord("smoke", "дым", 3, "Great Minds", "3a", false, "/sməʊk/ (n)"),
                            DictWord("straw", "соломинка, солома", 3, "Great Minds", "3a", false, "/strɔː/ (n)"),
                            DictWord("sociology", "социология", 3, "Great Minds", "3a", false, "/ˌsəʊsiˈɒlədʒi/ (n)"),
                            DictWord("table", "таблица", 3, "Great Minds", "3a", false, "/ˈteɪbəl/ (n)"),
                            DictWord("underneath", "вниз, внизу", 3, "Great Minds", "3a", false, "/ˌʌndəˈniːθ/ (adv)"),
                            DictWord("unusual", "необычный", 3, "Great Minds", "3a", false, "/ʌnˈjuːʒuəl/ (adj)"),
                            DictWord("word", "выражать словами, формулировать", 3, "Great Minds", "3a", false, "/wɜːd/ (v)"),
                            DictWord("along with", "вместе с, одновременно с", 3, "Great Minds", "3a", false, ""),
                            DictWord("multiple choice", "множественный выбор", 3, "Great Minds", "3a", false, ""),
                            DictWord("safe and sound", "целый и невредимый, в целости и сохранности", 3, "Great Minds", "3a", false, ""),
                            DictWord("shortly afterwards", "вскоре", 3, "Great Minds", "3a", false, ""),
                            DictWord("take place", "происходить", 3, "Great Minds", "3a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "3b",
                        words = listOf(
                            DictWord("accountant", "бухгалтер", 3, "Great Minds", "3b", false, "/əˈkaʊntənt/ (n)"),
                            DictWord("achieve", "достигать, добиваться", 3, "Great Minds", "3b", false, "/əˈtʃiːv/ (v)"),
                            DictWord("air traffic controller", "авиационный диспетчер", 3, "Great Minds", "3b", false, "/ˈeə ˌtræfɪk kənˌtrəʊlə/ (n)"),
                            DictWord("architect", "архитектор", 3, "Great Minds", "3b", false, "/ˈɑːkɪtekt/ (n)"),
                            DictWord("cashier", "кассир", 3, "Great Minds", "3b", false, "/kæˈʃɪə/ (n)"),
                            DictWord("client", "клиент", 3, "Great Minds", "3b", false, "/ˈklaɪənt/ (n)"),
                            DictWord("computer programmer", "программист", 3, "Great Minds", "3b", false, "/kəmˈpjuːtə ˌprəʊɡræmə/ (n)"),
                            DictWord("customer", "клиент, заказчик, покупатель", 3, "Great Minds", "3b", false, "/ˈkʌstəmə/ (n)"),
                            DictWord("deadline", "крайний срок, срок исполнения", 3, "Great Minds", "3b", false, "/ˈdedlaɪn/ (n)"),
                            DictWord("delivery", "доставка", 3, "Great Minds", "3b", false, "/dɪˈlɪvəri/ (n)"),
                            DictWord("desk job", "работа в офисе", 3, "Great Minds", "3b", false, "/ˈdesk dʒɒb/ (n)"),
                            DictWord("duty", "обязанность", 3, "Great Minds", "3b", false, "/ˈdjuːti/ (n)"),
                            DictWord("echo", "эхо", 3, "Great Minds", "3b", false, "/ˈekəʊ/ (n)"),
                            DictWord("freelancer", "фрилансер (человек, работающий на себя)", 3, "Great Minds", "3b", false, "/ˈfriːlɑːnsə/ (n)"),
                            DictWord("full-time", "полный (рабочий день), полная (занятость)", 3, "Great Minds", "3b", false, "/ˈfʊltaɪm/ (adj)"),
                            DictWord("general manager", "главный управляющий, директор", 3, "Great Minds", "3b", false, "/ˌdʒenərəl ˈmænɪdʒə/ (n)"),
                            DictWord("graphic designer", "художник-оформитель", 3, "Great Minds", "3b", false, "/ˌɡræfɪk dɪˈzaɪnə/ (n)"),
                            DictWord("involve", "вовлекать, включать (в себя)", 3, "Great Minds", "3b", false, "/ɪnˈvɒlv/ (v)"),
                            DictWord("lion tamer", "дрессировщик, укротитель львов", 3, "Great Minds", "3b", false, "/ˈlaɪən ˌteɪmə/ (n)"),
                            DictWord("mechanic", "механик", 3, "Great Minds", "3b", false, "/mɪˈkænɪk/ (n)"),
                            DictWord("meet", "сталкиваться с чем-либо (в работе), встречать", 3, "Great Minds", "3b", false, "/miːt/ (irr v)"),
                            DictWord("mind", "возражать, обращать внимание", 3, "Great Minds", "3b", false, "/maɪnd/ (v)"),
                            DictWord("operator", "оператор, телефонист", 3, "Great Minds", "3b", false, "/ˈɒpəreɪtə/ (n)"),
                            DictWord("overtime", "переработка, сверхурочные (часы)", 3, "Great Minds", "3b", false, "/ˈəʊvətaɪm/ (n)"),
                            DictWord("pay", "оплата", 3, "Great Minds", "3b", false, "/peɪ/ (n)"),
                            DictWord("part-time", "неполная (занятость); неполный (рабочий день)", 3, "Great Minds", "3b", false, "/ˈpɑːttaɪm/ (adj)"),
                            DictWord("personal assistant", "личный помощник", 3, "Great Minds", "3b", false, "/ˌpɜːsənəl əˈsɪstənt/ (n)"),
                            DictWord("promotion", "продвижение по службе", 3, "Great Minds", "3b", false, "/prəˈməʊʃən/ (n)"),
                            DictWord("repeat", "повторять", 3, "Great Minds", "3b", false, "/rɪˈpiːt/ (v)"),
                            DictWord("require", "требовать, спрашивать", 3, "Great Minds", "3b", false, "/rɪˈkwaɪə/ (v)"),
                            DictWord("rise", "повышение", 3, "Great Minds", "3b", false, "/raɪz/ (n)"),
                            DictWord("salary", "зарплата", 3, "Great Minds", "3b", false, "/ˈsæləri/ (n)"),
                            DictWord("salesman", "торговец", 3, "Great Minds", "3b", false, "/ˈseɪlzmən/ (n)"),
                            DictWord("sales assistant", "продавец", 3, "Great Minds", "3b", false, "/ˈseɪlz əˌsɪstənt/ (n)"),
                            DictWord("shift", "смена", 3, "Great Minds", "3b", false, "/ʃɪft/ (n)"),
                            DictWord("tough", "тяжёлый, строгий, плотный", 3, "Great Minds", "3b", false, "/tʌf/ (adj)"),
                            DictWord("traffic warden", "регулировщик дорожного движения", 3, "Great Minds", "3b", false, "/ˈtræfɪk ˌwɔːdən/ (n)"),
                            DictWord("training", "тренировка, обучение", 3, "Great Minds", "3b", false, "/ˈtreɪnɪŋ/ (n)"),
                            DictWord("uniform", "форма, униформа", 3, "Great Minds", "3b", false, "/ˈjuːnɪfɔːm/ (n)"),
                            DictWord("vet", "ветеринар", 3, "Great Minds", "3b", false, "/vet/ (n)"),
                            DictWord("weekday", "будний день", 3, "Great Minds", "3b", false, "/ˈwiːkdeɪ/ (n)"),
                            DictWord("well paid", "хорошо оплачиваемый", 3, "Great Minds", "3b", false, "/ˌwel ˈpeɪd/ (adj)"),
                            DictWord("do for a living", "зарабатывать на жизнь", 3, "Great Minds", "3b", false, ""),
                            DictWord("get in touch with", "вступить в контакт, связаться", 3, "Great Minds", "3b", false, ""),
                            DictWord("out of work", "безработный", 3, "Great Minds", "3b", false, ""),
                            DictWord("the same as ever", "так же как всегда; без изменений", 3, "Great Minds", "3b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "3c",
                        words = listOf(
                            DictWord("announce", "объявлять, заявлять, извещать", 3, "Great Minds", "3c", false, "/əˈnaʊns/ (v)"),
                            DictWord("article", "статья", 3, "Great Minds", "3c", false, "/ˈɑːtɪkəl/ (n)"),
                            DictWord("attached", "прикреплённый, привязанный", 3, "Great Minds", "3c", false, "/əˈtætʃt/ (adj)"),
                            DictWord("bacterium", "бактерия", 3, "Great Minds", "3c", false, "/bækˈtɪəriəm/ (n)"),
                            DictWord("breakthrough", "прорыв", 3, "Great Minds", "3c", false, "/ˈbreɪkθruː/ (n)"),
                            DictWord("chew", "жевать, разжёвывать", 3, "Great Minds", "3c", false, "/tʃuː/ (v)"),
                            DictWord("coin", "монета", 3, "Great Minds", "3c", false, "/kɔɪn/ (n)"),
                            DictWord("culture", "культура (зд. бактерия)", 3, "Great Minds", "3c", false, "/ˈkʌltʃə/ (n)"),
                            DictWord("destroy", "разрушать", 3, "Great Minds", "3c", false, "/dɪˈstrɔɪ/ (v)"),
                            DictWord("dig", "копать", 3, "Great Minds", "3c", false, "/dɪɡ/ (irr v)"),
                            DictWord("discovery", "открытие", 3, "Great Minds", "3c", false, "/dɪˈskʌvəri/ (n)"),
                            DictWord("examine", "рассматривать, исследовать, обследовать", 3, "Great Minds", "3c", false, "/ɪɡˈzæmɪn/ (v)"),
                            DictWord("experiment", "эксперимент; /ɪkˈsperɪment/ (v) проводить эксперимент, экспериментировать", 3, "Great Minds", "3c", false, "/ɪkˈsperɪmənt/ (n)"),
                            DictWord("foreign", "иностранный", 3, "Great Minds", "3c", false, "/ˈfɒrɪn/ (adj)"),
                            DictWord("grab", "хватать, схватить", 3, "Great Minds", "3c", false, "/ɡræb/ (v)"),
                            DictWord("ground", "земля", 3, "Great Minds", "3c", false, "/ɡraʊnd/ (n)"),
                            DictWord("guest", "приглашённый, гость", 3, "Great Minds", "3c", false, "/ɡest/ (n)"),
                            DictWord("harmful", "вредный, приносящий вред", 3, "Great Minds", "3c", false, "/ˈhɑːmfʊl/ (adj)"),
                            DictWord("highlighted", "выделенный", 3, "Great Minds", "3c", false, "/ˈhaɪlaɪtɪd/ (adj)"),
                            DictWord("invention", "изобретение", 3, "Great Minds", "3c", false, "/ɪnˈvenʃən/ (n)"),
                            DictWord("investigate", "исследовать, расследовать", 3, "Great Minds", "3c", false, "/ɪnˈvestɪɡeɪt/ (v)"),
                            DictWord("lab (= laboratory)", "лаборатория", 3, "Great Minds", "3c", false, "/læb/ (n)"),
                            DictWord("look", "внешний вид, взгляд", 3, "Great Minds", "3c", false, "/lʊk/ (n)"),
                            DictWord("mad", "сумасшедший, разъярённый", 3, "Great Minds", "3c", false, "/mæd/ (adj)"),
                            DictWord("mould", "плесень", 3, "Great Minds", "3c", false, "/məʊld/ (n)"),
                            DictWord("mystery", "загадка", 3, "Great Minds", "3c", false, "/ˈmɪstəri/ (n)"),
                            DictWord("penicillin", "пенициллин", 3, "Great Minds", "3c", false, "/ˌpenɪˈsɪlɪn/ (n)"),
                            DictWord("refuse", "отказываться", 3, "Great Minds", "3c", false, "/rɪˈfjuːz/ (v)"),
                            DictWord("sloppy", "неаккуратный", 3, "Great Minds", "3c", false, "/ˈslɒpi/ (adj)"),
                            DictWord("sample", "образец, шаблон", 3, "Great Minds", "3c", false, "/ˈsɑːmpəl/ (n)"),
                            DictWord("scientist", "учёный", 3, "Great Minds", "3c", false, "/ˈsaɪəntɪst/ (n)"),
                            DictWord("spot", "обнаруживать, определять, устанавливать местонахождение", 3, "Great Minds", "3c", false, "/spɒt/ (v)"),
                            DictWord("substance", "субстанция", 3, "Great Minds", "3c", false, "/ˈsʌbstəns/ (n)"),
                            DictWord("visible", "видимый", 3, "Great Minds", "3c", false, "/ˈvɪzɪbəl/ (adj)"),
                            DictWord("wave", "махать (рукой)", 3, "Great Minds", "3c", false, "/weɪv/ (v)"),
                            DictWord("fall asleep", "засыпать", 3, "Great Minds", "3c", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "3d",
                        words = listOf(
                            DictWord("achievement", "достижение, успех, победа", 3, "Great Minds", "3d", false, "/əˈtʃiːvmənt/ (n)"),
                            DictWord("admiration", "восхищение", 3, "Great Minds", "3d", false, "/ˌædməˈreɪʃən/ (n)"),
                            DictWord("adult", "взрослый", 3, "Great Minds", "3d", false, "/ˈædʌlt/ (n)"),
                            DictWord("alter", "изменять, переделывать", 3, "Great Minds", "3d", false, "/ˈɔːltə/ (v)"),
                            DictWord("bill", "счёт", 3, "Great Minds", "3d", false, "/bɪl/ (n)"),
                            DictWord("biography", "биография", 3, "Great Minds", "3d", false, "/baɪˈɒɡrəfi/ (n)"),
                            DictWord("birth", "рождение", 3, "Great Minds", "3d", false, "/bɜːθ/ (n)"),
                            DictWord("degree", "степень", 3, "Great Minds", "3d", false, "/dɪˈɡriː/ (n)"),
                            DictWord("divorce", "развод; разводиться, расторгать брак", 3, "Great Minds", "3d", false, "/dɪˈvɔːs/ (n, v)"),
                            DictWord("dizzy", "чувствующий головокружение; ошеломлённый", 3, "Great Minds", "3d", false, "/ˈdɪzi/ (adj)"),
                            DictWord("element", "элемент", 3, "Great Minds", "3d", false, "/ˈelɪmənt/ (n)"),
                            DictWord("employ", "нанимать", 3, "Great Minds", "3d", false, "/ɪmˈplɔɪ/ (v)"),
                            DictWord("front line", "линия фронта", 3, "Great Minds", "3d", false, "/ˈfrʌnt laɪn/"),
                            DictWord("gap", "пробел", 3, "Great Minds", "3d", false, "/ɡæp/ (n)"),
                            DictWord("gapped", "содержащий пробелы", 3, "Great Minds", "3d", false, "/ɡæpt/ (adj)"),
                            DictWord("gist", "суть, сущность", 3, "Great Minds", "3d", false, "/dʒɪst/ (n)"),
                            DictWord("graduate", "(v) оканчивать (высшее учебное заведение)", 3, "Great Minds", "3d", false, "/ˈɡrædʒueɪt/ (from)"),
                            DictWord("heading", "заголовок", 3, "Great Minds", "3d", false, "/ˈhedɪŋ/ (n)"),
                            DictWord("identical", "идентичный, такой же", 3, "Great Minds", "3d", false, "/aɪˈdentɪkəl/ (adj)"),
                            DictWord("immediately", "немедленно", 3, "Great Minds", "3d", false, "/ɪˈmiːdiətli/ (adv)"),
                            DictWord("infant", "ребёнок, малыш", 3, "Great Minds", "3d", false, "/ˈɪnfənt/ (n)"),
                            DictWord("isolate", "изолировать", 3, "Great Minds", "3d", false, "/ˈaɪsəleɪt/ (v)"),
                            DictWord("law", "закон", 3, "Great Minds", "3d", false, "/lɔː/ (n)"),
                            DictWord("lawyer", "юрист, адвокат", 3, "Great Minds", "3d", false, "/ˈlɔːjə/ (n)"),
                            DictWord("licence", "лицензия", 3, "Great Minds", "3d", false, "/ˈlaɪsəns/ (n)"),
                            DictWord("magnetism", "магнетизм, привлекательность", 3, "Great Minds", "3d", false, "/ˈmæɡnɪtɪzəm/ (n)"),
                            DictWord("Master's degree", "степень магистра", 3, "Great Minds", "3d", false, "/ˈmɑːstəz dɪˌɡriː/ (n)"),
                            DictWord("miss", "скучать", 3, "Great Minds", "3d", false, "/mɪs/ (v)"),
                            DictWord("mobile", "мобильный", 3, "Great Minds", "3d", false, "/ˈməʊbaɪl/ (adj)"),
                            DictWord("Nobel Prize", "Нобелевская премия", 3, "Great Minds", "3d", false, "/ˌnəʊbel ˈpraɪz/"),
                            DictWord("number", "нумеровать, давать номер, (n) номер", 3, "Great Minds", "3d", false, "/ˈnʌmbə/ (v)"),
                            DictWord("option", "выбор, предмет выбора", 3, "Great Minds", "3d", false, "/ˈɒpʃən/ (n)"),
                            DictWord("owe", "быть в долгу, быть перед кем-либо обязанным", 3, "Great Minds", "3d", false, "/əʊ/ (v)"),
                            DictWord("poisoning", "отравление", 3, "Great Minds", "3d", false, "/ˈpɔɪzənɪŋ/ (n)"),
                            DictWord("position", "должность", 3, "Great Minds", "3d", false, "/pəˈzɪʃən/ (n)"),
                            DictWord("prove", "доказывать", 3, "Great Minds", "3d", false, "/pruːv/ (v)"),
                            DictWord("radiation", "радиация", 3, "Great Minds", "3d", false, "/ˌreɪdiˈeɪʃən/ (n)"),
                            DictWord("radioactive", "радиоактивный", 3, "Great Minds", "3d", false, "/ˌreɪdiəʊˈæktɪv/ (adj)"),
                            DictWord("radium", "радий", 3, "Great Minds", "3d", false, "/ˈreɪdiəm/ (n)"),
                            DictWord("respect", "уважение, (v) уважать", 3, "Great Minds", "3d", false, "/rɪˈspekt/ (n)"),
                            DictWord("senior citizen", "пожилой человек / гражданин", 3, "Great Minds", "3d", false, "/ˌsiːniə ˈsɪtɪzən/ (n)"),
                            DictWord("source", "источник", 3, "Great Minds", "3d", false, "/sɔːs/ (n)"),
                            DictWord("Sorbonne", "Сорбонна (университет во Франции)", 3, "Great Minds", "3d", false, "/sɔːˈbɒn/ (n)"),
                            DictWord("stage", "место действия, сцена", 3, "Great Minds", "3d", false, "/steɪdʒ/ (n)"),
                            DictWord("swap", "обмениваться", 3, "Great Minds", "3d", false, "/swɒp/ (v)"),
                            DictWord("term", "семестр, период", 3, "Great Minds", "3d", false, "/tɜːm/ (n)"),
                            DictWord("toddler", "ребёнок, начинающий ходить", 3, "Great Minds", "3d", false, "/ˈtɒdlə/ (n)"),
                            DictWord("tutor", "преподаватель, репетитор", 3, "Great Minds", "3d", false, "/ˈtjuːtə/ (n)"),
                            DictWord("uranium", "уран (металл)", 3, "Great Minds", "3d", false, "/jʊˈreɪniəm/ (n)"),
                            DictWord("X-ray", "рентген", 3, "Great Minds", "3d", false, "/ˈeksreɪ/ (n)"),
                            DictWord("again and again", "снова и снова", 3, "Great Minds", "3d", false, ""),
                            DictWord("all in all", "в итоге, полностью", 3, "Great Minds", "3d", false, ""),
                            DictWord("bring sb up", "воспитывать кого-либо", 3, "Great Minds", "3d", false, ""),
                            DictWord("keep to one's goals", "идти к цели", 3, "Great Minds", "3d", false, ""),
                            DictWord("make sense", "иметь смысл", 3, "Great Minds", "3d", false, ""),
                            DictWord("on and on", "бесконечно, не переставая", 3, "Great Minds", "3d", false, ""),
                            DictWord("round and round", "кругом, со всех сторон", 3, "Great Minds", "3d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "3e",
                        words = listOf(
                            DictWord("adventure", "приключение", 3, "Great Minds", "3e", false, "/ədˈventʃə/ (n)"),
                            DictWord("among", "среди, посреди", 3, "Great Minds", "3e", false, "/əˈmʌŋ/ (prep)"),
                            DictWord("ancient", "древний", 3, "Great Minds", "3e", false, "/ˈeɪnʃənt/ (adj)"),
                            DictWord("apparently", "явно, очевидно, несомненно", 3, "Great Minds", "3e", false, "/əˈpærəntli/ (adv)"),
                            DictWord("cave", "пещера", 3, "Great Minds", "3e", false, "/keɪv/ (n)"),
                            DictWord("chronological", "хронологический", 3, "Great Minds", "3e", false, "/ˌkrɒnəˈlɒdʒɪkəl/ (adj)"),
                            DictWord("climax", "кульминация", 3, "Great Minds", "3e", false, "/ˈklaɪmæks/ (n)"),
                            DictWord("climb", "карабкаться, лезть, залезать", 3, "Great Minds", "3e", false, "/klaɪm/ (v)"),
                            DictWord("comedy", "комедия", 3, "Great Minds", "3e", false, "/ˈkɒmədi/ (n)"),
                            DictWord("competition", "соревнование", 3, "Great Minds", "3e", false, "/ˌkɒmpəˈtɪʃən/ (n)"),
                            DictWord("confirm", "подтверждать", 3, "Great Minds", "3e", false, "/kənˈfɜːm/ (v)"),
                            DictWord("cover", "закрывать, укрывать", 3, "Great Minds", "3e", false, "/ˈkʌvə/ (v)"),
                            DictWord("crawl", "ползти", 3, "Great Minds", "3e", false, "/krɔːl/ (v)"),
                            DictWord("drawer", "ящик (стола, мебели)", 3, "Great Minds", "3e", false, "/drɔː/ (n)"),
                            DictWord("edge", "край", 3, "Great Minds", "3e", false, "/edʒ/ (n)"),
                            DictWord("edit", "редактировать, исправлять", 3, "Great Minds", "3e", false, "/ˈedɪt/ (v)"),
                            DictWord("entitle", "озаглавливать", 3, "Great Minds", "3e", false, "/ɪnˈtaɪtəl/ (v)"),
                            DictWord("expert", "эксперт", 3, "Great Minds", "3e", false, "/ˈekspɜːt/ (n)"),
                            DictWord("fairy tale", "сказка", 3, "Great Minds", "3e", false, "/ˈfeəri teɪl/ (n)"),
                            DictWord("formatting", "форматирование, размещение информации", 3, "Great Minds", "3e", false, "/ˈfɔːmætɪŋ/ (n)"),
                            DictWord("gallery", "галерея", 3, "Great Minds", "3e", false, "/ˈɡæləri/ (n)"),
                            DictWord("gasp", "затруднённое дыхание; (v) задыхаться", 3, "Great Minds", "3e", false, "/ɡɑːsp/ (n)"),
                            DictWord("incorrect", "неправильный", 3, "Great Minds", "3e", false, "/ˌɪnkəˈrekt/ (adj)"),
                            DictWord("lead to", "вести к...", 3, "Great Minds", "3e", false, "/liːd tə/ (v)"),
                            DictWord("limp", "хромать", 3, "Great Minds", "3e", false, "/lɪmp/ (v)"),
                            DictWord("main", "главный, самый важный", 3, "Great Minds", "3e", false, "/meɪn/ (adj)"),
                            DictWord("misspelling", "неправильное написание, орфографическая ошибка", 3, "Great Minds", "3e", false, "/ˌmɪsˈspelɪŋ/ (n)"),
                            DictWord("normally", "нормально, обычно", 3, "Great Minds", "3e", false, "/ˈnɔːməli/ (adv)"),
                            DictWord("order", "порядок", 3, "Great Minds", "3e", false, "/ˈɔːdə/ (n)"),
                            DictWord("passage", "проход, коридор", 3, "Great Minds", "3e", false, "/ˈpæsɪdʒ/ (n)"),
                            DictWord("plot", "сюжет", 3, "Great Minds", "3e", false, "/plɒt/ (n)"),
                            DictWord("point", "указывать, направлять в нужную сторону", 3, "Great Minds", "3e", false, "/pɔɪnt/ (v)"),
                            DictWord("punctuation", "пунктуация", 3, "Great Minds", "3e", false, "/ˌpʌŋktʃuˈeɪʃən/ (n)"),
                            DictWord("relieved", "облегчённый", 3, "Great Minds", "3e", false, "/rɪˈliːvd/ (adj)"),
                            DictWord("return", "возвращать(ся)", 3, "Great Minds", "3e", false, "/rɪˈtɜːn/ (v)"),
                            DictWord("scene", "сцена, эпизод", 3, "Great Minds", "3e", false, "/siːn/ (n)"),
                            DictWord("sequence", "последовательность (событий)", 3, "Great Minds", "3e", false, "/ˈsiːkwəns/ (n)"),
                            DictWord("sense", "чувство", 3, "Great Minds", "3e", false, "/sens/ (n)"),
                            DictWord("set", "устанавливать, определять", 3, "Great Minds", "3e", false, "/set/ (v)"),
                            DictWord("stroll", "гулять, прогуливаться, бродить", 3, "Great Minds", "3e", false, "/strəʊl/ (v)"),
                            DictWord("structured", "структурированный", 3, "Great Minds", "3e", false, "/ˈstrʌktʃəd/ (adj)"),
                            DictWord("suppose", "предполагать", 3, "Great Minds", "3e", false, "/səˈpəʊz/ (v)"),
                            DictWord("torch", "факел, фонарик", 3, "Great Minds", "3e", false, "/tɔːtʃ/ (n)"),
                            DictWord("treasure", "сокровище", 3, "Great Minds", "3e", false, "/ˈtreʒə/ (n)"),
                            DictWord("tunnel", "туннель", 3, "Great Minds", "3e", false, "/ˈtʌnəl/ (n)"),
                            DictWord("village", "деревня", 3, "Great Minds", "3e", false, "/ˈvɪlɪdʒ/ (n)"),
                            DictWord("wallet", "кошелёк, бумажник", 3, "Great Minds", "3e", false, "/ˈwɒlɪt/ (n)"),
                            DictWord("wood", "лес", 3, "Great Minds", "3e", false, "/wʊd/ (n)"),
                            DictWord("at least", "по крайней мере", 3, "Great Minds", "3e", false, ""),
                            DictWord("fall over", "падать, опрокидываться", 3, "Great Minds", "3e", false, ""),
                            DictWord("lay eyes upon", "увидеть (что-либо в первый раз)", 3, "Great Minds", "3e", false, ""),
                            DictWord("let out", "выпускать, выпустить", 3, "Great Minds", "3e", false, ""),
                            DictWord("once upon a time", "давным-давно", 3, "Great Minds", "3e", false, ""),
                            DictWord("stay behind", "задержаться, остаться", 3, "Great Minds", "3e", false, ""),
                            DictWord("turn on", "включать", 3, "Great Minds", "3e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "3f",
                        words = listOf(
                            DictWord("appendix", "приложение", 3, "Great Minds", "3f", false, "/əˈpendɪks/ (n)"),
                            DictWord("available", "доступный", 3, "Great Minds", "3f", false, "/əˈveɪləbəl/ (adj)"),
                            DictWord("career", "карьера", 3, "Great Minds", "3f", false, "/kəˈrɪə/ (n)"),
                            DictWord("childhood", "детство", 3, "Great Minds", "3f", false, "/ˈtʃaɪldhʊd/ (n)"),
                            DictWord("conscious", "находящийся в сознании, сознающий", 3, "Great Minds", "3f", false, "/ˈkɒnʃəs/ (adj)"),
                            DictWord("deaf", "глухой", 3, "Great Minds", "3f", false, "/def/ (adj)"),
                            DictWord("earn", "зарабатывать (деньги)", 3, "Great Minds", "3f", false, "/ɜːn/ (v)"),
                            DictWord("employee", "работник, служащий", 3, "Great Minds", "3f", false, "/ɪmˈplɔɪiː/ (n)"),
                            DictWord("employer", "наниматель, работодатель", 3, "Great Minds", "3f", false, "/ɪmˈplɔɪə/ (n)"),
                            DictWord("flight attendant", "бортпроводник", 3, "Great Minds", "3f", false, "/ˈflaɪt əˌtendənt/ (n)"),
                            DictWord("government", "правительство", 3, "Great Minds", "3f", false, "/ˈɡʌvənmənt/ (n)"),
                            DictWord("ideal", "идеальный", 3, "Great Minds", "3f", false, "/aɪˈdɪəl/ (adj)"),
                            DictWord("memorise", "запоминать, заучивать наизусть", 3, "Great Minds", "3f", false, "/ˈmeməraɪz/ (v)"),
                            DictWord("memory", "память", 3, "Great Minds", "3f", false, "/ˈmeməri/ (n)"),
                            DictWord("mutual", "взаимный, совместный", 3, "Great Minds", "3f", false, "/ˈmjuːtʃuəl/ (adj)"),
                            DictWord("national", "национальный", 3, "Great Minds", "3f", false, "/ˈnæʃənəl/ (adj)"),
                            DictWord("partner", "партнёр", 3, "Great Minds", "3f", false, "/ˈpɑːtnə/ (n)"),
                            DictWord("pressure", "давление, нажим, стресс", 3, "Great Minds", "3f", false, "/ˈpreʃə/ (n)"),
                            DictWord("professor", "профессор, преподаватель", 3, "Great Minds", "3f", false, "/prəˈfesə/ (n)"),
                            DictWord("raise", "растить, поднимать, воспитывать", 3, "Great Minds", "3f", false, "/reɪz/ (v)"),
                            DictWord("recall", "вспоминать, напомнить", 3, "Great Minds", "3f", false, "/rɪˈkɔːl/ (v)"),
                            DictWord("refreshment", "еда и напитки", 3, "Great Minds", "3f", false, "/rɪˈfreʃmənt/ (n)"),
                            DictWord("responsible", "ответственный", 3, "Great Minds", "3f", false, "/rɪˈspɒnsɪbəl/ (adj)"),
                            DictWord("rewrite", "переписывать", 3, "Great Minds", "3f", false, "/ˌriːˈraɪt/ (v)"),
                            DictWord("sympathise", "сочувствовать", 3, "Great Minds", "3f", false, "/ˈsɪmpəθaɪz/ (v)"),
                            DictWord("summary", "краткое описание, изложение", 3, "Great Minds", "3f", false, "/ˈsʌməri/ (n)"),
                            DictWord("wage", "заработная плата, почасовая оплата труда", 3, "Great Minds", "3f", false, "/weɪdʒ/ (n)"),
                            DictWord("by heart", "наизусть", 3, "Great Minds", "3f", false, ""),
                            DictWord("in charge of", "ответственный за...", 3, "Great Minds", "3f", false, ""),
                            DictWord("in bold", "жирным шрифтом (писать, печатать что-либо)", 3, "Great Minds", "3f", false, ""),
                            DictWord("pass out", "падать в обморок", 3, "Great Minds", "3f", false, ""),
                            DictWord("put on the market", "выставить на продажу", 3, "Great Minds", "3f", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 3",
                        words = listOf(
                            DictWord("amount", "количество", 3, "Great Minds", "Culture Corner 3", false, "/əˈmaʊnt/ (n)"),
                            DictWord("banknote", "банкнота", 3, "Great Minds", "Culture Corner 3", false, "/ˈbæŋknəʊt/ (n)"),
                            DictWord("compose", "сочинять, создавать, писать (в музыке, литературе)", 3, "Great Minds", "Culture Corner 3", false, "/kəmˈpəʊz/ (v)"),
                            DictWord("counterfeit", "подделка", 3, "Great Minds", "Culture Corner 3", false, "/ˈkaʊntəfɪt/ (n)"),
                            DictWord("derivative", "производное слово, число", 3, "Great Minds", "Culture Corner 3", false, "/dɪˈrɪvətɪv/ (n)"),
                            DictWord("develop", "развивать", 3, "Great Minds", "Culture Corner 3", false, "/dɪˈveləp/ (v)"),
                            DictWord("fiver", "пятифунтовая банкнота", 3, "Great Minds", "Culture Corner 3", false, "/ˈfaɪvə/ (n)"),
                            DictWord("image", "изображение, образ", 3, "Great Minds", "Culture Corner 3", false, "/ˈɪmɪdʒ/ (n)"),
                            DictWord("issue", "издавать, печатать", 3, "Great Minds", "Culture Corner 3", false, "/ˈɪʃuː, ˈɪsjuː/ (v)"),
                            DictWord("merchant", "торговец, купец", 3, "Great Minds", "Culture Corner 3", false, "/ˈmɜːtʃənt/ (n)"),
                            DictWord("note", "банкнота", 3, "Great Minds", "Culture Corner 3", false, "/nəʊt/ (n)"),
                            DictWord("pound", "фунт стерлингов (денежная единица в Великобритании)", 3, "Great Minds", "Culture Corner 3", false, "/paʊnd/ (n)"),
                            DictWord("present day", "современный, нынешний", 3, "Great Minds", "Culture Corner 3", false, "/ˈprezənt deɪ/"),
                            DictWord("prison", "тюрьма", 3, "Great Minds", "Culture Corner 3", false, "/ˈprɪzən/ (n)"),
                            DictWord("rude", "грубый", 3, "Great Minds", "Culture Corner 3", false, "/ruːd/ (adj)"),
                            DictWord("signature", "подпись", 3, "Great Minds", "Culture Corner 3", false, "/ˈsɪɡnətʃə/ (n)"),
                            DictWord("site", "площадка, место", 3, "Great Minds", "Culture Corner 3", false, "/saɪt/ (n)"),
                            DictWord("vary", "менять(ся), изменять(ся)", 3, "Great Minds", "Culture Corner 3", false, "/ˈveəri/ (v)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "AC",
                        title = "Across the Curriculum: History",
                        words = listOf(
                            DictWord("attack", "атаковать, нападать", 3, "Great Minds", "Across the Curriculum: History", false, "/əˈtæk/ (v)"),
                            DictWord("continent", "континент", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈkɒntɪnənt/ (n)"),
                            DictWord("deaf-blind", "слепоглухонемой", 3, "Great Minds", "Across the Curriculum: History", false, "/ˌdefˈblaɪnd/ (adj)"),
                            DictWord("doorway", "дверной проём, вход", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈdɔːweɪ/ (n)"),
                            DictWord("eventually", "в итоге, в конце концов", 3, "Great Minds", "Across the Curriculum: History", false, "/ɪˈventʃuəli/ (adv)"),
                            DictWord("fortune", "состояние, богатство, удача", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈfɔːtʃuːn/ (n)"),
                            DictWord("harbour", "гавань", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈhɑːbə/ (n)"),
                            DictWord("knight", "рыцарь; посвящать в рыцари, давать рыцарское звание", 3, "Great Minds", "Across the Curriculum: History", false, "/naɪt/ (n; v)"),
                            DictWord("map", "карта (географическая)", 3, "Great Minds", "Across the Curriculum: History", false, "/mæp/ (n)"),
                            DictWord("master", "специалист, мастер", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈmɑːstə/ (n)"),
                            DictWord("object", "предмет, объект", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈɒbdʒɪkt/ (n)"),
                            DictWord("pessimist", "пессимист", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈpesɪmɪst/ (n)"),
                            DictWord("remaining", "оставшийся", 3, "Great Minds", "Across the Curriculum: History", false, "/rɪˈmeɪnɪŋ/ (adj)"),
                            DictWord("route", "маршрут", 3, "Great Minds", "Across the Curriculum: History", false, "/ruːt/ (n)"),
                            DictWord("sail", "плыть по морю, идти под парусами", 3, "Great Minds", "Across the Curriculum: History", false, "/seɪl/ (v)"),
                            DictWord("spirit", "дух, воодушевление, настрой", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈspɪrɪt/ (n)"),
                            DictWord("storm", "шторм", 3, "Great Minds", "Across the Curriculum: History", false, "/stɔːm/ (n)"),
                            DictWord("sum", "сумма", 3, "Great Minds", "Across the Curriculum: History", false, "/sʌm/ (n)"),
                            DictWord("thief", "вор", 3, "Great Minds", "Across the Curriculum: History", false, "/θiːf/ (n)"),
                            DictWord("tip", "верхушка, кончик", 3, "Great Minds", "Across the Curriculum: History", false, "/tɪp/ (n)"),
                            DictWord("uncharted", "не отмеченный на карте, неисследованный", 3, "Great Minds", "Across the Curriculum: History", false, "/ʌnˈtʃɑːtɪd/ (adj)"),
                            DictWord("valuable", "дорогой, ценный, дорогостоящий", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈvæljuəbəl/ (adj)"),
                            DictWord("violent", "сильный, ожесточённый, яростный", 3, "Great Minds", "Across the Curriculum: History", false, "/ˈvaɪələnt/ (adj)"),
                            DictWord("on board a ship", "самолёта)", 3, "Great Minds", "Across the Curriculum: History", false, "/a plane на борту (корабля/"),
                            DictWord("turn back", "поворачивать назад (обратно)", 3, "Great Minds", "Across the Curriculum: History", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 4,
                name = "Be Yourself",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "4a",
                        words = listOf(
                            DictWord("advert (advertisement)", "рекламное объявление, анонс", 4, "Be Yourself", "4a", false, "/ˈædvɜːt/ (n)"),
                            DictWord("advertising", "реклама, рекламный бизнес", 4, "Be Yourself", "4a", false, "/ˈædvətaɪzɪŋ/ (n)"),
                            DictWord("affect", "влиять", 4, "Be Yourself", "4a", false, "/əˈfekt/ (v)"),
                            DictWord("appearance", "внешний вид", 4, "Be Yourself", "4a", false, "/əˈpɪərəns/ (n)"),
                            DictWord("bushy", "густой (о бровях, бороде)", 4, "Be Yourself", "4a", false, "/ˈbʊʃi/ (adj)"),
                            DictWord("case", "дело", 4, "Be Yourself", "4a", false, "/keɪs/ (n)"),
                            DictWord("childish", "детский, ребячливый, инфантильный", 4, "Be Yourself", "4a", false, "/ˈtʃaɪldɪʃ/ (adj)"),
                            DictWord("classmate", "одноклассник", 4, "Be Yourself", "4a", false, "/ˈklɑːsmeɪt/ (n)"),
                            DictWord("compare", "сравнивать", 4, "Be Yourself", "4a", false, "/kəmˈpeə/ (v)"),
                            DictWord("concentrate", "концентрироваться, сосредотачиваться", 4, "Be Yourself", "4a", false, "/ˈkɒnsəntreɪt/ (v)"),
                            DictWord("confidence", "уверенность", 4, "Be Yourself", "4a", false, "/ˈkɒnfɪdəns/ (n)"),
                            DictWord("crooked", "искривлённый, изогнутый", 4, "Be Yourself", "4a", false, "/ˈkrʊkɪd/ (adj)"),
                            DictWord("curly", "кудрявый, вьющийся", 4, "Be Yourself", "4a", false, "/ˈkɜːli/ (adj)"),
                            DictWord("deep", "глубокий, низкий (о голосе)", 4, "Be Yourself", "4a", false, "/diːp/ (adj)"),
                            DictWord("influence", "влиять", 4, "Be Yourself", "4a", false, "/ˈɪnfluəns/ (v)"),
                            DictWord("troubled", "беспокойный, встревоженный", 4, "Be Yourself", "4a", false, "/ˈtrʌbəld/ (adj)"),
                            DictWord("fair", "светлый", 4, "Be Yourself", "4a", false, "/feə/ (adj)"),
                            DictWord("false", "ложный, лживый, ненастоящий", 4, "Be Yourself", "4a", false, "/fɔːls/ (adj)"),
                            DictWord("familiar", "известный, знакомый", 4, "Be Yourself", "4a", false, "/fəˈmɪliə/ (adj)"),
                            DictWord("fantasy", "фантазия, вымысел", 4, "Be Yourself", "4a", false, "/ˈfæntəsi/ (n)"),
                            DictWord("fat", "жир", 4, "Be Yourself", "4a", false, "/fæt/ (n)"),
                            DictWord("fictional", "вымышленный, выдуманный", 4, "Be Yourself", "4a", false, "/ˈfɪkʃənəl/ (adj)"),
                            DictWord("frizzy", "кудрявый, курчавый", 4, "Be Yourself", "4a", false, "/ˈfrɪzi/ (adj)"),
                            DictWord("mature", "развиваться, созревать", 4, "Be Yourself", "4a", false, "/məˈtʃʊə/ (v)"),
                            DictWord("media", "средства массовой информации", 4, "Be Yourself", "4a", false, "/ˈmiːdiə/ (n)"),
                            DictWord("muscular", "мускулистый", 4, "Be Yourself", "4a", false, "/ˈmʌskjʊlə/ (adj)"),
                            DictWord("obsessed", "одержимый", 4, "Be Yourself", "4a", false, "/əbˈsest/ (adj)"),
                            DictWord("overweight", "страдающий избыточным весом", 4, "Be Yourself", "4a", false, "/ˌəʊvəˈweɪt/ (adj)"),
                            DictWord("paraphrase", "перефразировать", 4, "Be Yourself", "4a", false, "/ˈpærəfreɪz/ (v)"),
                            DictWord("physical", "физический, телесный", 4, "Be Yourself", "4a", false, "/ˈfɪzɪkəl/ (adj)"),
                            DictWord("pimple", "прыщик", 4, "Be Yourself", "4a", false, "/ˈpɪmpəl/ (n)"),
                            DictWord("pointed", "остроконечный, заострённый", 4, "Be Yourself", "4a", false, "/ˈpɔɪntɪd/ (adj)"),
                            DictWord("popular", "популярный", 4, "Be Yourself", "4a", false, "/ˈpɒpjʊlə/ (adj)"),
                            DictWord("pound", "фунт (мера веса)", 4, "Be Yourself", "4a", false, "/paʊnd/ (n)"),
                            DictWord("pride", "гордость", 4, "Be Yourself", "4a", false, "/praɪd/ (n)"),
                            DictWord("protruding", "торчащий, выдающийся", 4, "Be Yourself", "4a", false, "/prəˈtruːdɪŋ/ (adj)"),
                            DictWord("reality", "реальность", 4, "Be Yourself", "4a", false, "/riˈæləti/ (n)"),
                            DictWord("regularly", "регулярно", 4, "Be Yourself", "4a", false, "/ˈreɡjʊləli/ (adv)"),
                            DictWord("self-esteem", "самоуважение, чувство собственного достоинства", 4, "Be Yourself", "4a", false, "/ˌself ɪˈstiːm/ (n)"),
                            DictWord("skinny", "тощий", 4, "Be Yourself", "4a", false, "/ˈskɪni/ (adj)"),
                            DictWord("speed", "скорость", 4, "Be Yourself", "4a", false, "/spiːd/ (n)"),
                            DictWord("spotty", "прыщеватый", 4, "Be Yourself", "4a", false, "/ˈspɒti/ (adj)"),
                            DictWord("stare", "уставиться, пристально смотреть", 4, "Be Yourself", "4a", false, "/steə/ (v)"),
                            DictWord("thick", "толстый", 4, "Be Yourself", "4a", false, "/θɪk/ (adj)"),
                            DictWord("unrealistic", "нереальный", 4, "Be Yourself", "4a", false, "/ˌʌnrɪəˈlɪstɪk/ (adj)"),
                            DictWord("vanity", "тщеславие, гордость", 4, "Be Yourself", "4a", false, "/ˈvænəti/ (n)"),
                            DictWord("wide", "широкий", 4, "Be Yourself", "4a", false, "/waɪd/ (adj)"),
                            DictWord("weight training", "силовая тренировка (занятия со штангой)", 4, "Be Yourself", "4a", false, "/ˈweɪt ˌtreɪnɪŋ/ (n)"),
                            DictWord("can't stand", "не переносить что-либо; не любить что-либо", 4, "Be Yourself", "4a", false, ""),
                            DictWord("draw attention", "привлекать внимание", 4, "Be Yourself", "4a", false, ""),
                            DictWord("get on a diet", "садиться на диету", 4, "Be Yourself", "4a", false, ""),
                            DictWord("grow taller", "шире и т. д.", 4, "Be Yourself", "4a", false, "/wider etc. становиться выше/"),
                            DictWord("join a gym", "начать занятия в спортивном зале", 4, "Be Yourself", "4a", false, ""),
                            DictWord("feel at home", "чувствовать себя как дома", 4, "Be Yourself", "4a", false, ""),
                            DictWord("put on some weight", "набрать вес", 4, "Be Yourself", "4a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "4b",
                        words = listOf(
                            DictWord("approval", "одобрение, утверждение", 4, "Be Yourself", "4b", false, "/əˈpruːvəl/ (n)"),
                            DictWord("awful", "ужасный", 4, "Be Yourself", "4b", false, "/ˈɔːfəl/ (adj)"),
                            DictWord("baggy", "мешковатый, обвисший", 4, "Be Yourself", "4b", false, "/ˈbæɡi/ (adj)"),
                            DictWord("casual", "повседневный", 4, "Be Yourself", "4b", false, "/ˈkæʒuəl/ (adj)"),
                            DictWord("character", "характер", 4, "Be Yourself", "4b", false, "/ˈkærəktə/ (n)"),
                            DictWord("classy", "стильный, шикарный, первоклассный", 4, "Be Yourself", "4b", false, "/ˈklɑːsi/ (adj)"),
                            DictWord("cotton", "хлопок", 4, "Be Yourself", "4b", false, "/ˈkɒtən/ (n)"),
                            DictWord("craze", "увлечение, мода", 4, "Be Yourself", "4b", false, "/kreɪz/ (n)"),
                            DictWord("disapproval", "неодобрение", 4, "Be Yourself", "4b", false, "/ˌdɪsəˈpruːvəl/ (n)"),
                            DictWord("disgusting", "отвратительный, неприятный", 4, "Be Yourself", "4b", false, "/dɪsˈɡʌstɪŋ/ (adj)"),
                            DictWord("dreadful", "ужасный, страшный", 4, "Be Yourself", "4b", false, "/ˈdredfəl/ (adj)"),
                            DictWord("elegant", "элегантный", 4, "Be Yourself", "4b", false, "/ˈelɪɡənt/ (adj)"),
                            DictWord("far", "далеко", 4, "Be Yourself", "4b", false, "/fɑː/ (adv)"),
                            DictWord("floral", "цветастый", 4, "Be Yourself", "4b", false, "/ˈflɔːrəl/ (adj)"),
                            DictWord("haircut", "стрижка", 4, "Be Yourself", "4b", false, "/ˈheəkʌt/ (n)"),
                            DictWord("latest", "последний", 4, "Be Yourself", "4b", false, "/ˈleɪtɪst/ (adj)"),
                            DictWord("loose-fitting", "свободный, просторный (об одежде)", 4, "Be Yourself", "4b", false, "/ˌluːs ˈfɪtɪŋ/ (adj)"),
                            DictWord("mark", "отметка, метка", 4, "Be Yourself", "4b", false, "/mɑːk/ (n)"),
                            DictWord("mind", "обращать внимание, возражать", 4, "Be Yourself", "4b", false, "/maɪnd/ (v)"),
                            DictWord("pattern", "модель, выкройка, контур, узор", 4, "Be Yourself", "4b", false, "/ˈpætən/ (n)"),
                            DictWord("patterned", "узорчатый", 4, "Be Yourself", "4b", false, "/ˈpætənd/ (adj)"),
                            DictWord("ridiculous", "нелепый, смехотворный", 4, "Be Yourself", "4b", false, "/rɪˈdɪkjʊləs/ (adj)"),
                            DictWord("scruffy", "неряшливый, грязный", 4, "Be Yourself", "4b", false, "/ˈskrʌfi/ (adj)"),
                            DictWord("smart", "нарядный, красивый", 4, "Be Yourself", "4b", false, "/smɑːt/ (adj)"),
                            DictWord("state", "утверждать", 4, "Be Yourself", "4b", false, "/steɪt/ (v)"),
                            DictWord("stressed", "ударный (слог)", 4, "Be Yourself", "4b", false, "/strest/ (adj)"),
                            DictWord("suit", "подходить (об одежде)", 4, "Be Yourself", "4b", false, "/suːt/ (v)"),
                            DictWord("sweater", "свитер", 4, "Be Yourself", "4b", false, "/ˈswetə/ (n)"),
                            DictWord("syllable", "слог", 4, "Be Yourself", "4b", false, "/ˈsɪləbəl/ (n)"),
                            DictWord("top", "блузка, топ (одежда)", 4, "Be Yourself", "4b", false, "/tɒp/ (n)"),
                            DictWord("trendy", "модный", 4, "Be Yourself", "4b", false, "/ˈtrendi/ (adj)"),
                            DictWord("tight-fitting", "облегающий, обтягивающий", 4, "Be Yourself", "4b", false, "/ˌtaɪt ˈfɪtɪŋ/ (adj)"),
                            DictWord("velvet", "бархат", 4, "Be Yourself", "4b", false, "/ˈvelvɪt/ (n)"),
                            DictWord("get dressed", "одеваться", 4, "Be Yourself", "4b", false, ""),
                            DictWord("get dressed up", "наряжаться (по особому случаю)", 4, "Be Yourself", "4b", false, ""),
                            DictWord("hang on", "ожидать, ждать", 4, "Be Yourself", "4b", false, ""),
                            DictWord("keep up with", "идти в ногу (со временем), держаться наравне с", 4, "Be Yourself", "4b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "4c",
                        words = listOf(
                            DictWord("agent", "представитель", 4, "Be Yourself", "4c", false, "/ˈeɪdʒənt/ (n)"),
                            DictWord("ascend", "подниматься, восходить", 4, "Be Yourself", "4c", false, "/əˈsend/ (v)"),
                            DictWord("base", "основывать", 4, "Be Yourself", "4c", false, "/beɪs/ (v)"),
                            DictWord("blouse", "блузка", 4, "Be Yourself", "4c", false, "/blaʊz/ (n)"),
                            DictWord("borrow", "занимать, брать в долг", 4, "Be Yourself", "4c", false, "/ˈbɒrəʊ/ (v)"),
                            DictWord("chef", "повар", 4, "Be Yourself", "4c", false, "/ʃef/ (n)"),
                            DictWord("complex", "комплекс", 4, "Be Yourself", "4c", false, "/ˈkɒmpleks/ (n)"),
                            DictWord("costume", "костюм (национальный, театральный)", 4, "Be Yourself", "4c", false, "/ˈkɒstjuːm/ (n)"),
                            DictWord("design", "дизайн", 4, "Be Yourself", "4c", false, "/dɪˈzaɪn/ (n)"),
                            DictWord("director", "режиссёр", 4, "Be Yourself", "4c", false, "/daɪˈrektə/ (n)"),
                            DictWord("editor", "редактор", 4, "Be Yourself", "4c", false, "/ˈedɪtə/ (n)"),
                            DictWord("equivalent", "равноценный, аналогичный", 4, "Be Yourself", "4c", false, "/ɪˈkwɪvələnt/ (adj)"),
                            DictWord("essay", "эссе, очерк", 4, "Be Yourself", "4c", false, "/ˈeseɪ/ (n)"),
                            DictWord("headpiece", "шлем; головной убор", 4, "Be Yourself", "4c", false, "/ˈhedpiːs/ (n)"),
                            DictWord("heaven", "небеса, рай", 4, "Be Yourself", "4c", false, "/ˈhevən/ (n)"),
                            DictWord("icon", "икона, идол, кумир", 4, "Be Yourself", "4c", false, "/ˈaɪkɒn/ (n)"),
                            DictWord("junkyard", "свалка", 4, "Be Yourself", "4c", false, "/ˈdʒʌŋkjɑːd/ (n)"),
                            DictWord("knit", "вязать", 4, "Be Yourself", "4c", false, "/nɪt/ (v)"),
                            DictWord("long-running", "длительный", 4, "Be Yourself", "4c", false, "/ˌlɒŋˈrʌnɪŋ/ (adj)"),
                            DictWord("make-up", "макияж, косметика", 4, "Be Yourself", "4c", false, "/ˈmeɪkʌp/ (n)"),
                            DictWord("mayor", "мэр", 4, "Be Yourself", "4c", false, "/meə/ (n)"),
                            DictWord("mess", "беспорядок", 4, "Be Yourself", "4c", false, "/mes/ (n)"),
                            DictWord("parcel", "посылка", 4, "Be Yourself", "4c", false, "/ˈpɑːsəl/ (n)"),
                            DictWord("play", "пьеса (театральная)", 4, "Be Yourself", "4c", false, "/pleɪ/ (n)"),
                            DictWord("poem", "стихотворение", 4, "Be Yourself", "4c", false, "/ˈpəʊɪm/ (n)"),
                            DictWord("possum", "опоссум", 4, "Be Yourself", "4c", false, "/ˈpɒsəm/ (n)"),
                            DictWord("predicate", "сказуемое", 4, "Be Yourself", "4c", false, "/ˈpredɪkət/ (n)"),
                            DictWord("produce", "делать, производить", 4, "Be Yourself", "4c", false, "/prəˈdjuːs/ (v)"),
                            DictWord("project", "представлять, демонстрировать", 4, "Be Yourself", "4c", false, "/prəˈdʒekt/ (v)"),
                            DictWord("promote", "продвигать", 4, "Be Yourself", "4c", false, "/prəˈməʊt/ (v)"),
                            DictWord("publish", "публиковать, издавать", 4, "Be Yourself", "4c", false, "/ˈpʌblɪʃ/ (v)"),
                            DictWord("saw", "пила", 4, "Be Yourself", "4c", false, "/sɔː/ (n)"),
                            DictWord("sort", "сорт, тип", 4, "Be Yourself", "4c", false, "/sɔːt/ (n)"),
                            DictWord("structure", "структура", 4, "Be Yourself", "4c", false, "/ˈstrʌktʃə/ (n)"),
                            DictWord("stage", "сцена; инсценировать", 4, "Be Yourself", "4c", false, "/steɪdʒ/ (n, v)"),
                            DictWord("translate", "переводить", 4, "Be Yourself", "4c", false, "/trænsˈleɪt/ (v)"),
                            DictWord("whiskers", "усы (у животных)", 4, "Be Yourself", "4c", false, "/ˈwɪskəz/ (n)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "4d",
                        words = listOf(
                            DictWord("actual", "подлинный, действительный, настоящий", 4, "Be Yourself", "4d", false, "/ˈæktʃuəl/ (adj)"),
                            DictWord("ankle", "лодыжка, щиколотка", 4, "Be Yourself", "4d", false, "/ˈæŋkəl/ (n)"),
                            DictWord("beauty salon", "салон красоты", 4, "Be Yourself", "4d", false, "/ˈbjuːti ˌsælɒn/"),
                            DictWord("belong", "принадлежать", 4, "Be Yourself", "4d", false, "/bɪˈlɒŋ/ (v)"),
                            DictWord("bleed", "кровоточить", 4, "Be Yourself", "4d", false, "/bliːd/ (irr v)"),
                            DictWord("century", "век", 4, "Be Yourself", "4d", false, "/ˈsentʃəri/ (n)"),
                            DictWord("ceremonial", "церемониальный", 4, "Be Yourself", "4d", false, "/ˌserɪˈməʊniəl/ (adj)"),
                            DictWord("copy", "повторять, копировать", 4, "Be Yourself", "4d", false, "/ˈkɒpi/ (v)"),
                            DictWord("dressmaker", "портной, портниха", 4, "Be Yourself", "4d", false, "/ˈdresmeɪkə/ (n)"),
                            DictWord("dye", "красить, окрашивать (волосы)", 4, "Be Yourself", "4d", false, "/daɪ/ (v)"),
                            DictWord("especially", "особенно", 4, "Be Yourself", "4d", false, "/ɪˈspeʃəli/ (adv)"),
                            DictWord("exercise", "упражняться, делать упражнения, тренироваться", 4, "Be Yourself", "4d", false, "/ˈeksəsaɪz/ (v)"),
                            DictWord("figure", "личность, фигура", 4, "Be Yourself", "4d", false, "/ˈfɪɡə/ (n)"),
                            DictWord("fix", "ремонтировать, налаживать, чинить", 4, "Be Yourself", "4d", false, "/fɪks/ (v)"),
                            DictWord("idol", "идол, кумир", 4, "Be Yourself", "4d", false, "/ˈaɪdəl/ (n)"),
                            DictWord("ink", "чернила", 4, "Be Yourself", "4d", false, "/ɪŋk/ (n)"),
                            DictWord("insert", "вставлять", 4, "Be Yourself", "4d", false, "/ɪnˈsɜːt/ (v)"),
                            DictWord("lifetime", "жизненный период, жизнь", 4, "Be Yourself", "4d", false, "/ˈlaɪftaɪm/ (n)"),
                            DictWord("mark", "знак, метка, клеймо; отметка (оценка)", 4, "Be Yourself", "4d", false, "/mɑːk/ (n)"),
                            DictWord("mend", "штопать, чинить", 4, "Be Yourself", "4d", false, "/mend/ (v)"),
                            DictWord("needle", "игла", 4, "Be Yourself", "4d", false, "/ˈniːdəl/ (n)"),
                            DictWord("panic", "паниковать, беспокоиться", 4, "Be Yourself", "4d", false, "/ˈpænɪk/ (v)"),
                            DictWord("perm", "делать перманентную завивку", 4, "Be Yourself", "4d", false, "/pɜːm/ (v)"),
                            DictWord("pierce", "прокалывать", 4, "Be Yourself", "4d", false, "/pɪəs/ (v)"),
                            DictWord("poke", "толкать, тыкать", 4, "Be Yourself", "4d", false, "/pəʊk/ (v)"),
                            DictWord("polish", "красить (ногти)", 4, "Be Yourself", "4d", false, "/ˈpɒlɪʃ/ (v)"),
                            DictWord("religious", "религиозный", 4, "Be Yourself", "4d", false, "/rɪˈlɪdʒəs/ (adj)"),
                            DictWord("remove", "убирать", 4, "Be Yourself", "4d", false, "/rɪˈmuːv/ (v)"),
                            DictWord("repair", "чинить, ремонтировать", 4, "Be Yourself", "4d", false, "/rɪˈpeə/ (v)"),
                            DictWord("rub", "тереть, втирать", 4, "Be Yourself", "4d", false, "/rʌb/ (v)"),
                            DictWord("scary", "страшный", 4, "Be Yourself", "4d", false, "/ˈskeəri/ (adj)"),
                            DictWord("scream", "кричать (пронзительно)", 4, "Be Yourself", "4d", false, "/skriːm/ (v)"),
                            DictWord("sharp", "острый", 4, "Be Yourself", "4d", false, "/ʃɑːp/ (adj)"),
                            DictWord("shoemaker", "сапожник", 4, "Be Yourself", "4d", false, "/ˈʃuːmeɪkə/ (n)"),
                            DictWord("sprain", "растянуть (связки), вывихнуть (ногу)", 4, "Be Yourself", "4d", false, "/spreɪn/ (v)"),
                            DictWord("stick", "палка", 4, "Be Yourself", "4d", false, "/stɪk/ (n)"),
                            DictWord("strike", "ударять, бить, нападать", 4, "Be Yourself", "4d", false, "/straɪk/ (irr v)"),
                            DictWord("tattoo", "татуировка", 4, "Be Yourself", "4d", false, "/təˈtuː/ (n)"),
                            DictWord("tease", "дразнить", 4, "Be Yourself", "4d", false, "/tiːz/ (v)"),
                            DictWord("tribe", "род, клан, племя", 4, "Be Yourself", "4d", false, "/traɪb/ (n)"),
                            DictWord("twice", "дважды", 4, "Be Yourself", "4d", false, "/twaɪs/ (adv)"),
                            DictWord("wound", "рана, ранение", 4, "Be Yourself", "4d", false, "/wuːnd/ (n)"),
                            DictWord("think through", "обдумывать, продумать", 4, "Be Yourself", "4d", false, ""),
                            DictWord("wear off", "проходить, терять (популярность, известность)", 4, "Be Yourself", "4d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "4e",
                        words = listOf(
                            DictWord("brainstorming", "мозговой штурм (обсуждение новых идей)", 4, "Be Yourself", "4e", false, "/ˈbreɪnstɔːmɪŋ/ (n)"),
                            DictWord("bright", "яркий, живой, оживлённый", 4, "Be Yourself", "4e", false, "/braɪt/ (adj)"),
                            DictWord("bully", "хулиган, задира, обидчик; запугивать, издеваться, грубо обращаться", 4, "Be Yourself", "4e", false, "/ˈbʊli/ (n, v)"),
                            DictWord("common", "общий", 4, "Be Yourself", "4e", false, "/ˈkɒmən/ (adj)"),
                            DictWord("counsellor", "консультант, советник", 4, "Be Yourself", "4e", false, "/ˈkaʊnsələ/ (n)"),
                            DictWord("expand", "расширять, распространять", 4, "Be Yourself", "4e", false, "/ɪkˈspænd/ (v)"),
                            DictWord("extract", "отрывок", 4, "Be Yourself", "4e", false, "/ˈekstrækt/ (n)"),
                            DictWord("face", "сталкиваться с ч.-л.", 4, "Be Yourself", "4e", false, "/feɪs/ (v)"),
                            DictWord("fault", "ошибка, недостаток, вина", 4, "Be Yourself", "4e", false, "/fɔːlt/ (n)"),
                            DictWord("fit", "подходить, прилегать, быть в пору", 4, "Be Yourself", "4e", false, "/fɪt/ (irr v)"),
                            DictWord("miss", "опаздывать, промахиваться, упустить", 4, "Be Yourself", "4e", false, "/mɪs/ (v)"),
                            DictWord("nasty", "неприятный, негодный, плохой", 4, "Be Yourself", "4e", false, "/ˈnɑːsti/ (adj)"),
                            DictWord("necessary", "нужный, необходимый", 4, "Be Yourself", "4e", false, "/ˈnesəsəri/ (adj)"),
                            DictWord("overcome", "освободиться, побеждать, преодолевать", 4, "Be Yourself", "4e", false, "/ˌəʊvəˈkʌm/ (irr v)"),
                            DictWord("possible", "возможный", 4, "Be Yourself", "4e", false, "/ˈpɒsɪbəl/ (adj)"),
                            DictWord("quit", "переставать, останавливаться, оставлять, покидать", 4, "Be Yourself", "4e", false, "/kwɪt/ (irr v)"),
                            DictWord("shy", "стеснительный, робкий", 4, "Be Yourself", "4e", false, "/ʃaɪ/ (adj)"),
                            DictWord("shyness", "стеснительность, робость", 4, "Be Yourself", "4e", false, "/ˈʃaɪnəs/ (n)"),
                            DictWord("team", "команда", 4, "Be Yourself", "4e", false, "/tiːm/ (n)"),
                            DictWord("vitamin", "витамин", 4, "Be Yourself", "4e", false, "/ˈvɪtəmɪn/ (n)"),
                            DictWord("vivid", "яркий, живой, наглядный, жизненный", 4, "Be Yourself", "4e", false, "/ˈvɪvɪd/ (adj)"),
                            DictWord("on one's own", "самостоятельно, в одиночку", 4, "Be Yourself", "4e", false, ""),
                            DictWord("pick on", "дразнить, докучать, придираться", 4, "Be Yourself", "4e", false, ""),
                            DictWord("put an end to sth", "останавливать, прекращать", 4, "Be Yourself", "4e", false, ""),
                            DictWord("sign off", "подписываться, ставить подпись", 4, "Be Yourself", "4e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "4f",
                        words = listOf(
                            DictWord("accept", "принимать, соглашаться", 4, "Be Yourself", "4f", false, "/əkˈsept/ (v)"),
                            DictWord("afford", "иметь возможность сделать что-либо, позволить себе", 4, "Be Yourself", "4f", false, "/əˈfɔːd/ (v)"),
                            DictWord("argument", "аргумент, обстоятельство", 4, "Be Yourself", "4f", false, "/ˈɑːɡjʊmənt/ (n)"),
                            DictWord("balanced", "сбалансированный", 4, "Be Yourself", "4f", false, "/ˈbælənst/ (adj)"),
                            DictWord("community centre", "культурный и общественный центр микрорайона", 4, "Be Yourself", "4f", false, "/kəˈmjuːnəti ˌsentə/ (n)"),
                            DictWord("dependent", "зависимый", 4, "Be Yourself", "4f", false, "/dɪˈpendənt/ (adj)"),
                            DictWord("faked", "поддельный, фальшивый", 4, "Be Yourself", "4f", false, "/feɪkt/ (adj)"),
                            DictWord("formal", "формальный, официальный", 4, "Be Yourself", "4f", false, "/ˈfɔːməl/ (adj)"),
                            DictWord("furry", "меховой, пушистый", 4, "Be Yourself", "4f", false, "/ˈfɜːri/ (adj)"),
                            DictWord("genuine", "подлинный, настоящий, истинный", 4, "Be Yourself", "4f", false, "/ˈdʒenjuɪn/ (adj)"),
                            DictWord("illegal", "незаконный, нелегальный", 4, "Be Yourself", "4f", false, "/ɪˈliːɡəl/ (adj)"),
                            DictWord("imbalanced", "несбалансированный", 4, "Be Yourself", "4f", false, "/ɪmˈbælənst/ (adj)"),
                            DictWord("immature", "незрелый (о человеке)", 4, "Be Yourself", "4f", false, "/ˌɪməˈtjʊə/ (adj)"),
                            DictWord("improbable", "невероятный, невозможный", 4, "Be Yourself", "4f", false, "/ɪmˈprɒbəbəl/ (adj)"),
                            DictWord("independent", "независимый", 4, "Be Yourself", "4f", false, "/ˌɪndɪˈpendənt/ (adj)"),
                            DictWord("invaluable", "бесценный, неоценимый", 4, "Be Yourself", "4f", false, "/ɪnˈvæljuəbəl/ (adj)"),
                            DictWord("irrelevant", "неуместный", 4, "Be Yourself", "4f", false, "/ɪˈreləvənt/ (adj)"),
                            DictWord("legal", "законный, легальный", 4, "Be Yourself", "4f", false, "/ˈliːɡəl/ (adj)"),
                            DictWord("lend", "одалживать, давать взаймы", 4, "Be Yourself", "4f", false, "/lend/ (irr v)"),
                            DictWord("logical", "логический", 4, "Be Yourself", "4f", false, "/ˈlɒdʒɪkəl/ (adj)"),
                            DictWord("mature", "зрелый, взрослый", 4, "Be Yourself", "4f", false, "/məˈtʃʊə/ (adj)"),
                            DictWord("original", "оригинальный, подлинный", 4, "Be Yourself", "4f", false, "/əˈrɪdʒɪnəl/ (adj)"),
                            DictWord("prefix", "приставка", 4, "Be Yourself", "4f", false, "/ˈpriːfɪks/ (n)"),
                            DictWord("probable", "возможный", 4, "Be Yourself", "4f", false, "/ˈprɒbəbəl/ (adj)"),
                            DictWord("relevant", "уместный, относящийся к делу", 4, "Be Yourself", "4f", false, "/ˈreləvənt/ (adj)"),
                            DictWord("rely on", "полагаться на ...", 4, "Be Yourself", "4f", false, "/rɪˈlaɪ ɒn/ (v)"),
                            DictWord("rent", "брать в аренду, сдавать в аренду", 4, "Be Yourself", "4f", false, "/rent/ (v)"),
                            DictWord("rudeness", "грубость", 4, "Be Yourself", "4f", false, "/ˈruːdnəs/ (n)"),
                            DictWord("sew", "шить", 4, "Be Yourself", "4f", false, "/səʊ/ (irr v)"),
                            DictWord("trend", "мода, направление, тенденция", 4, "Be Yourself", "4f", false, "/trend/ (n)"),
                            DictWord("various", "разнообразный", 4, "Be Yourself", "4f", false, "/ˈveəriəs/ (adj)"),
                            DictWord("worthless", "бесполезный", 4, "Be Yourself", "4f", false, "/ˈwɜːθləs/ (adj)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 4",
                        words = listOf(
                            DictWord("apron", "фартук", 4, "Be Yourself", "Culture Corner 4", false, "/ˈeɪprən/ (n)"),
                            DictWord("bell", "колокольчик", 4, "Be Yourself", "Culture Corner 4", false, "/bel/ (n)"),
                            DictWord("check", "клетка, клетчатая материя", 4, "Be Yourself", "Culture Corner 4", false, "/tʃek/ (n)"),
                            DictWord("cloak", "плащ, накидка", 4, "Be Yourself", "Culture Corner 4", false, "/kləʊk/ (n)"),
                            DictWord("decorated", "украшенный", 4, "Be Yourself", "Culture Corner 4", false, "/ˈdekəreɪtɪd/ (adj)"),
                            DictWord("distinctive", "отличительный, характерный, особенный", 4, "Be Yourself", "Culture Corner 4", false, "/dɪˈstɪŋktɪv/ (adj)"),
                            DictWord("folk", "народный, национальный", 4, "Be Yourself", "Culture Corner 4", false, "/fəʊk/ (adj)"),
                            DictWord("gown", "мантия, свободная одежда", 4, "Be Yourself", "Culture Corner 4", false, "/ɡaʊn/ (n)"),
                            DictWord("kilt", "килт (традиционная шотландская юбка)", 4, "Be Yourself", "Culture Corner 4", false, "/kɪlt/ (n)"),
                            DictWord("nowadays", "в наши дни", 4, "Be Yourself", "Culture Corner 4", false, "/ˈnaʊədeɪz/ (adv)"),
                            DictWord("pad", "прокладка, подушечка", 4, "Be Yourself", "Culture Corner 4", false, "/pæd/ (n)"),
                            DictWord("performer", "артист-исполнитель", 4, "Be Yourself", "Culture Corner 4", false, "/pəˈfɔːmə/ (n)"),
                            DictWord("pin", "булавка", 4, "Be Yourself", "Culture Corner 4", false, "/pɪn/ (n)"),
                            DictWord("pleat", "закладывать складки, плиссировать", 4, "Be Yourself", "Culture Corner 4", false, "/pliːt/ (v)"),
                            DictWord("ribbon", "лента", 4, "Be Yourself", "Culture Corner 4", false, "/ˈrɪbən/ (n)"),
                            DictWord("shawl", "шаль", 4, "Be Yourself", "Culture Corner 4", false, "/ʃɔːl/ (n)"),
                            DictWord("specific", "специфический", 4, "Be Yourself", "Culture Corner 4", false, "/spəˈsɪfɪk/ (adj)"),
                            DictWord("spot", "место", 4, "Be Yourself", "Culture Corner 4", false, "/spɒt/ (n)"),
                            DictWord("tartan", "шотландка, клетчатая шотландская шерстяная ткань", 4, "Be Yourself", "Culture Corner 4", false, "/ˈtɑːtən/ (n)"),
                            DictWord("waist", "талия", 4, "Be Yourself", "Culture Corner 4", false, "/weɪst/ (n)"),
                            DictWord("make up", "придавать форму, формировать", 4, "Be Yourself", "Culture Corner 4", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "GG",
                        title = "Going Green 4",
                        words = listOf(
                            DictWord("bamboo", "бамбук", 4, "Be Yourself", "Going Green 4", false, "/ˌbæmˈbuː/ (n)"),
                            DictWord("cashmere", "кашемир", 4, "Be Yourself", "Going Green 4", false, "/ˈkæʃmɪə/ (n)"),
                            DictWord("chop", "рубить", 4, "Be Yourself", "Going Green 4", false, "/tʃɒp/ (v)"),
                            DictWord("contaminate", "загрязнять, заражать", 4, "Be Yourself", "Going Green 4", false, "/kənˈtæmɪneɪt/ (v)"),
                            DictWord("cosy", "уютный", 4, "Be Yourself", "Going Green 4", false, "/ˈkəʊzi/ (adj)"),
                            DictWord("denim", "деним, джинсовая ткань", 4, "Be Yourself", "Going Green 4", false, "/ˈdenɪm/ (n)"),
                            DictWord("differ", "отличаться", 4, "Be Yourself", "Going Green 4", false, "/ˈdɪfə/ (v)"),
                            DictWord("fabric", "ткань, материя", 4, "Be Yourself", "Going Green 4", false, "/ˈfæbrɪk/ (n)"),
                            DictWord("flax", "лён (растение)", 4, "Be Yourself", "Going Green 4", false, "/flæks/ (n)"),
                            DictWord("fleece", "флис", 4, "Be Yourself", "Going Green 4", false, "/fliːs/ (n)"),
                            DictWord("fibre", "волокно, нить", 4, "Be Yourself", "Going Green 4", false, "/ˈfaɪbə/ (n)"),
                            DictWord("flakes", "хлопья", 4, "Be Yourself", "Going Green 4", false, "/fleɪks/ (n, pl)"),
                            DictWord("fortunate", "удачливый, везучий", 4, "Be Yourself", "Going Green 4", false, "/ˈfɔːtʃənət/ (adj)"),
                            DictWord("label", "этикетка, метка", 4, "Be Yourself", "Going Green 4", false, "/ˈleɪbəl/ (n)"),
                            DictWord("linen", "льняное полотно, постельное бельё", 4, "Be Yourself", "Going Green 4", false, "/ˈlɪnɪn/ (n)"),
                            DictWord("nylon", "нейлон", 4, "Be Yourself", "Going Green 4", false, "/ˈnaɪlɒn/ (n)"),
                            DictWord("natural", "естественный, натуральный", 4, "Be Yourself", "Going Green 4", false, "/ˈnætʃərəl/ (adj)"),
                            DictWord("obvious", "очевидный", 4, "Be Yourself", "Going Green 4", false, "/ˈɒbviəs/ (adj)"),
                            DictWord("organic", "органический", 4, "Be Yourself", "Going Green 4", false, "/ɔːˈɡænɪk/ (adj)"),
                            DictWord("pesticide", "ядохимикат", 4, "Be Yourself", "Going Green 4", false, "/ˈpestɪsaɪd/ (n)"),
                            DictWord("physicist", "физик", 4, "Be Yourself", "Going Green 4", false, "/ˈfɪzɪsɪst/ (n)"),
                            DictWord("polyester", "полиэстер", 4, "Be Yourself", "Going Green 4", false, "/ˌpɒliˈestə/ (n)"),
                            DictWord("pullover", "пуловер, свитер", 4, "Be Yourself", "Going Green 4", false, "/ˈpʊləʊvə/ (n)"),
                            DictWord("soil", "почва", 4, "Be Yourself", "Going Green 4", false, "/sɔɪl/ (n)"),
                            DictWord("synthetic", "синтетический, ненатуральный", 4, "Be Yourself", "Going Green 4", false, "/sɪnˈθetɪk/ (adj)"),
                            DictWord("treat", "обрабатывать, обращаться (с)", 4, "Be Yourself", "Going Green 4", false, "/triːt/ (v)"),
                            DictWord("weave", "ткать", 4, "Be Yourself", "Going Green 4", false, "/wiːv/ (irr v)"),
                            DictWord("environmentally friendly", "безвредный для окружающей среды", 4, "Be Yourself", "Going Green 4", false, ""),
                            DictWord("give sth a try", "дать попробовать, проверить/испытать", 4, "Be Yourself", "Going Green 4", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 5,
                name = "Global Issues",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "5a",
                        words = listOf(
                            DictWord("avalanche", "лавина, снежный обвал", 5, "Global Issues", "5a", false, "/ˈævəlɑːnʃ/ (n)"),
                            DictWord("bridge", "мост", 5, "Global Issues", "5a", false, "/brɪdʒ/ (n)"),
                            DictWord("bury", "хоронить", 5, "Global Issues", "5a", false, "/ˈberi/ (v)"),
                            DictWord("collapsed", "рухнувший, обвалившийся", 5, "Global Issues", "5a", false, "/kəˈlæpst/ (adj)"),
                            DictWord("crack", "давать трещину, трескаться, ломаться", 5, "Global Issues", "5a", false, "/kræk/ (v)"),
                            DictWord("cyclone", "циклон", 5, "Global Issues", "5a", false, "/ˈsaɪkləʊn/ (n)"),
                            DictWord("disaster", "катастрофа", 5, "Global Issues", "5a", false, "/dɪˈzɑːstə/ (n)"),
                            DictWord("distribute", "распределять, раздавать", 5, "Global Issues", "5a", false, "/dɪˈstrɪbjuːt/ (v)"),
                            DictWord("drought", "засуха", 5, "Global Issues", "5a", false, "/draʊt/ (n)"),
                            DictWord("drown", "тонуть, утонуть", 5, "Global Issues", "5a", false, "/draʊn/ (v)"),
                            DictWord("earthquake", "землетрясение", 5, "Global Issues", "5a", false, "/ˈɜːθkweɪk/ (n)"),
                            DictWord("emergency", "неотложный случай, экстренная ситуация", 5, "Global Issues", "5a", false, "/ɪˈmɜːdʒənsi/ (n)"),
                            DictWord("flood", "наводнение", 5, "Global Issues", "5a", false, "/flʌd/ (n)"),
                            DictWord("generate", "образовывать, создавать", 5, "Global Issues", "5a", false, "/ˈdʒenəreɪt/ (v)"),
                            DictWord("habitat", "среда обитания", 5, "Global Issues", "5a", false, "/ˈhæbɪtæt/ (n)"),
                            DictWord("hit", "ударять", 5, "Global Issues", "5a", false, "/hɪt/ (irr v)"),
                            DictWord("holidaymaker", "отпускник, отдыхающий", 5, "Global Issues", "5a", false, "/ˈhɒlɪdeɪˌmeɪkə/ (n)"),
                            DictWord("horrific", "ужасающий, внушающий ужас", 5, "Global Issues", "5a", false, "/hɒˈrɪfɪk/ (adj)"),
                            DictWord("hurricane", "ураган", 5, "Global Issues", "5a", false, "/ˈhʌrɪkən/ (n)"),
                            DictWord("injury", "ушиб, рана", 5, "Global Issues", "5a", false, "/ˈɪndʒəri/ (n)"),
                            DictWord("lie", "лежать", 5, "Global Issues", "5a", false, "/laɪ/ (irr v)"),
                            DictWord("litter", "сорить, мусорить, (n) мусор", 5, "Global Issues", "5a", false, "/ˈlɪtə/ (v)"),
                            DictWord("massive", "массивный, огромный", 5, "Global Issues", "5a", false, "/ˈmæsɪv/ (adj)"),
                            DictWord("medical team", "медицинская группа, команда", 5, "Global Issues", "5a", false, "/ˈmedɪkəl tiːm/"),
                            DictWord("occur", "случаться, происходить", 5, "Global Issues", "5a", false, "/əˈkɜː/ (v)"),
                            DictWord("palm", "пальма", 5, "Global Issues", "5a", false, "/pɑːm/ (n)"),
                            DictWord("ruined", "разрушенный", 5, "Global Issues", "5a", false, "/ˈruːɪnd/ (adj)"),
                            DictWord("reach", "достигать, добираться", 5, "Global Issues", "5a", false, "/riːtʃ/ (v)"),
                            DictWord("rescue", "спасать, освобождать, выручать", 5, "Global Issues", "5a", false, "/ˈreskjuː/ (v)"),
                            DictWord("rush", "мчаться, кидаться, бросаться", 5, "Global Issues", "5a", false, "/rʌʃ/ (v)"),
                            DictWord("scream", "визжать, кричать", 5, "Global Issues", "5a", false, "/skriːm/ (v)"),
                            DictWord("search (for)", "искать, исследовать", 5, "Global Issues", "5a", false, "/sɜːtʃ/ (v)"),
                            DictWord("shake", "сотрясать(ся), трясти(сь)", 5, "Global Issues", "5a", false, "/ʃeɪk/ (irr v)"),
                            DictWord("smash", "разбивать вдребезги, ломать", 5, "Global Issues", "5a", false, "/smæʃ/ (v)"),
                            DictWord("spin", "крутить, вертеть, вращать", 5, "Global Issues", "5a", false, "/spɪn/ (v)"),
                            DictWord("storey", "этаж, ярус", 5, "Global Issues", "5a", false, "/ˈstɔːri/ (n)"),
                            DictWord("suffer", "страдать", 5, "Global Issues", "5a", false, "/ˈsʌfə/ (v)"),
                            DictWord("supplies", "запасы, припасы, продовольствие", 5, "Global Issues", "5a", false, "/səˈplaɪz/ (n, pl)"),
                            DictWord("survivor", "переживший катастрофу, оставшийся в живых", 5, "Global Issues", "5a", false, "/səˈvaɪvə/ (n)"),
                            DictWord("threatening", "угрожающий, грозный", 5, "Global Issues", "5a", false, "/ˈθretənɪŋ/ (adj)"),
                            DictWord("tinned", "консервированный", 5, "Global Issues", "5a", false, "/tɪnd/ (adj)"),
                            DictWord("tornado", "торнадо", 5, "Global Issues", "5a", false, "/tɔːˈneɪdəʊ/ (n)"),
                            DictWord("treat", "лечить", 5, "Global Issues", "5a", false, "/triːt/ (v)"),
                            DictWord("tsunami", "цунами", 5, "Global Issues", "5a", false, "/tsuːˈnɑːmi/ (n)"),
                            DictWord("violent", "неистовый, яростный, жестокий", 5, "Global Issues", "5a", false, "/ˈvaɪələnt/ (adj)"),
                            DictWord("wave", "волна", 5, "Global Issues", "5a", false, "/weɪv/ (n)"),
                            DictWord("be left homeless", "остаться без крова", 5, "Global Issues", "5a", false, ""),
                            DictWord("be washed up", "быть выброшенным водой на берег", 5, "Global Issues", "5a", false, ""),
                            DictWord("collapse like a house of cards", "рассыпаться как карточный домик", 5, "Global Issues", "5a", false, ""),
                            DictWord("in the early hours", "рано утром", 5, "Global Issues", "5a", false, ""),
                            DictWord("first aid", "первая помощь", 5, "Global Issues", "5a", false, ""),
                            DictWord("in the meantime", "тем временем, между тем", 5, "Global Issues", "5a", false, ""),
                            DictWord("pull out", "вытаскивать", 5, "Global Issues", "5a", false, ""),
                            DictWord("rescue team", "группа спасателей", 5, "Global Issues", "5a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "5b",
                        words = listOf(
                            DictWord("destroy", "уничтожать", 5, "Global Issues", "5b", false, "/dɪˈstrɔɪ/ (v)"),
                            DictWord("documentary", "документальный фильм", 5, "Global Issues", "5b", false, "/ˌdɒkjʊˈmentəri/ (n)"),
                            DictWord("forming", "образующий", 5, "Global Issues", "5b", false, "/ˈfɔːmɪŋ/ (adj)"),
                            DictWord("feed", "кормить", 5, "Global Issues", "5b", false, "/fiːd/ (irr v)"),
                            DictWord("hunt", "охотиться", 5, "Global Issues", "5b", false, "/hʌnt/ (v)"),
                            DictWord("interact", "взаимодействовать", 5, "Global Issues", "5b", false, "/ˌɪntərˈækt/ (v)"),
                            DictWord("issue", "проблема, вопрос", 5, "Global Issues", "5b", false, "/ˈɪʃuː/ (n)"),
                            DictWord("plant", "сажать, сеять", 5, "Global Issues", "5b", false, "/plɑːnt/ (v)"),
                            DictWord("pollution", "загрязнение", 5, "Global Issues", "5b", false, "/pəˈluːʃən/ (n)"),
                            DictWord("prevent", "предотвращать", 5, "Global Issues", "5b", false, "/prɪˈvent/ (v)"),
                            DictWord("protect", "защищать, охранять", 5, "Global Issues", "5b", false, "/prəˈtekt/ (v)"),
                            DictWord("reduce", "сокращать", 5, "Global Issues", "5b", false, "/rɪˈdjuːs/ (v)"),
                            DictWord("tools", "инструменты", 5, "Global Issues", "5b", false, "/tuːlz/ (n)"),
                            DictWord("train", "обучать, готовить", 5, "Global Issues", "5b", false, "/treɪn/ (v)"),
                            DictWord("environmental problem", "проблема окружающей среды", 5, "Global Issues", "5b", false, ""),
                            DictWord("endangered animal", "животное, находящееся под угрозой исчезновения", 5, "Global Issues", "5b", false, ""),
                            DictWord("global warming", "глобальное потепление", 5, "Global Issues", "5b", false, ""),
                            DictWord("greenhouse effect", "парниковый эффект", 5, "Global Issues", "5b", false, ""),
                            DictWord("ice cap", "снежная шапка (вершина)", 5, "Global Issues", "5b", false, ""),
                            DictWord("set up a school", "открывать школу", 5, "Global Issues", "5b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "5c",
                        words = listOf(
                            DictWord("although", "хотя", 5, "Global Issues", "5c", false, "/ɔːlˈðəʊ/ (conj)"),
                            DictWord("atmospheric pressure", "атмосферное давление", 5, "Global Issues", "5c", false, "/ˌætməsˈferɪk ˈpreʃə/"),
                            DictWord("capable", "способный, в состоянии", 5, "Global Issues", "5c", false, "/ˈkeɪpəbəl/ (adj)"),
                            DictWord("cry", "кричать, плакать", 5, "Global Issues", "5c", false, "/kraɪ/ (v)"),
                            DictWord("deadline", "крайний срок, срок исполнения", 5, "Global Issues", "5c", false, "/ˈdedlaɪn/ (n)"),
                            DictWord("donation", "пожертвование", 5, "Global Issues", "5c", false, "/dəʊˈneɪʃən/ (n)"),
                            DictWord("enable", "позволять, давать возможность", 5, "Global Issues", "5c", false, "/ɪˈneɪbəl/ (v)"),
                            DictWord("feed", "кормить", 5, "Global Issues", "5c", false, "/fiːd/ (irr v)"),
                            DictWord("following", "следующий", 5, "Global Issues", "5c", false, "/ˈfɒləʊɪŋ/ (adj)"),
                            DictWord("intend", "намереваться, планировать", 5, "Global Issues", "5c", false, "/ɪnˈtend/ (v)"),
                            DictWord("kit", "оборудование", 5, "Global Issues", "5c", false, "/kɪt/ (n)"),
                            DictWord("ladder", "лестница, трап", 5, "Global Issues", "5c", false, "/ˈlædə/ (n)"),
                            DictWord("mean", "значить", 5, "Global Issues", "5c", false, "/miːn/ (irr v)"),
                            DictWord("migrating bird", "перелётная птица", 5, "Global Issues", "5c", false, "/maɪˈɡreɪtɪŋ bɜːd/"),
                            DictWord("moreover", "кроме того; более того, в дополнение", 5, "Global Issues", "5c", false, "/mɔːrˈəʊvə/ (adv)"),
                            DictWord("nearly", "почти", 5, "Global Issues", "5c", false, "/ˈnɪəli/ (adv)"),
                            DictWord("promise", "обещать", 5, "Global Issues", "5c", false, "/ˈprɒmɪs/ (v)"),
                            DictWord("predict", "предсказывать", 5, "Global Issues", "5c", false, "/prɪˈdɪkt/ (v)"),
                            DictWord("psychic", "экстрасенсорный, психический", 5, "Global Issues", "5c", false, "/ˈsaɪkɪk/ (adj)"),
                            DictWord("reach", "достигать, добираться", 5, "Global Issues", "5c", false, "/riːtʃ/ (v)"),
                            DictWord("risk", "рисковать", 5, "Global Issues", "5c", false, "/rɪsk/ (v)"),
                            DictWord("sense", "чувствовать", 5, "Global Issues", "5c", false, "/sens/ (v)"),
                            DictWord("sensitive", "чувствительный", 5, "Global Issues", "5c", false, "/ˈsensətɪv/ (adj)"),
                            DictWord("stubborn", "упрямый", 5, "Global Issues", "5c", false, "/ˈstʌbən/ (adj)"),
                            DictWord("warden", "смотритель", 5, "Global Issues", "5c", false, "/ˈwɔːdən/ (n)"),
                            DictWord("warn", "предупреждать, предостерегать", 5, "Global Issues", "5c", false, "/wɔːn/ (v)"),
                            DictWord("be about to happen", "вот-вот должно случиться, произойти", 5, "Global Issues", "5c", false, ""),
                            DictWord("be in the habit of", "иметь привычку", 5, "Global Issues", "5c", false, ""),
                            DictWord("be on the way", "быть на пути, приближаться", 5, "Global Issues", "5c", false, ""),
                            DictWord("become accustomed to", "привыкнуть к", 5, "Global Issues", "5c", false, ""),
                            DictWord("higher ground", "возвышенность", 5, "Global Issues", "5c", false, ""),
                            DictWord("look forward to smth/doing smth", "ждать с нетерпением чего-либо", 5, "Global Issues", "5c", false, ""),
                            DictWord("natural disasters", "стихийные бедствия, природные катастрофы", 5, "Global Issues", "5c", false, ""),
                            DictWord("take notice", "замечать", 5, "Global Issues", "5c", false, ""),
                            DictWord("there's no point", "нет смысла (причины)", 5, "Global Issues", "5c", false, ""),
                            DictWord("to one's surprise", "к чьему-либо удивлению", 5, "Global Issues", "5c", false, ""),
                            DictWord("wildlife documentary", "фильм о дикой природе", 5, "Global Issues", "5c", false, "/ˈwaɪldlaɪf ˌdɒkjʊˈmentəri/"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "5d",
                        words = listOf(
                            DictWord("anecdote", "анекдот", 5, "Global Issues", "5d", false, "/ˈænɪkdəʊt/ (n)"),
                            DictWord("behaviour", "поведение", 5, "Global Issues", "5d", false, "/bɪˈheɪvjə/ (n)"),
                            DictWord("clue", "ключ к разгадке, полезная информация", 5, "Global Issues", "5d", false, "/kluː/ (n)"),
                            DictWord("desire", "желание", 5, "Global Issues", "5d", false, "/dɪˈzaɪə/ (n)"),
                            DictWord("drizzle", "моросить", 5, "Global Issues", "5d", false, "/ˈdrɪzəl/ (v)"),
                            DictWord("electricity line", "кабель, провод", 5, "Global Issues", "5d", false, "/ɪˌlekˈtrɪsəti laɪn/ (n)"),
                            DictWord("frequent", "частый", 5, "Global Issues", "5d", false, "/ˈfriːkwənt/ (adj)"),
                            DictWord("frost", "иней, мороз", 5, "Global Issues", "5d", false, "/frɒst/ (n)"),
                            DictWord("howl", "завывать, выть", 5, "Global Issues", "5d", false, "/haʊl/ (v)"),
                            DictWord("inspect", "изучать, осматривать", 5, "Global Issues", "5d", false, "/ɪnˈspekt/ (v)"),
                            DictWord("meteorologist", "метеоролог", 5, "Global Issues", "5d", false, "/ˌmiːtiəˈrɒlədʒɪst/ (n)"),
                            DictWord("mild", "мягкий", 5, "Global Issues", "5d", false, "/maɪld/ (adj)"),
                            DictWord("pale", "бледный, тусклый", 5, "Global Issues", "5d", false, "/peɪl/ (adj)"),
                            DictWord("pour", "лить", 5, "Global Issues", "5d", false, "/pɔː/ (v)"),
                            DictWord("power cut", "отключение электричества", 5, "Global Issues", "5d", false, "/ˈpaʊə kʌt/"),
                            DictWord("refresh", "освежать", 5, "Global Issues", "5d", false, "/rɪˈfreʃ/ (v)"),
                            DictWord("rhyme", "рифмованный стих, рифма", 5, "Global Issues", "5d", false, "/raɪm/ (n)"),
                            DictWord("roar", "реветь, громыхать, шуметь", 5, "Global Issues", "5d", false, "/rɔː/ (v)"),
                            DictWord("rock", "скала", 5, "Global Issues", "5d", false, "/rɒk/ (n)"),
                            DictWord("rough", "суровый, лютый (о зиме)", 5, "Global Issues", "5d", false, "/rʌf/ (adj)"),
                            DictWord("tower", "башня", 5, "Global Issues", "5d", false, "/ˈtaʊə/ (n)"),
                            DictWord("satellite", "спутник", 5, "Global Issues", "5d", false, "/ˈsætəlaɪt/ (n)"),
                            DictWord("saying", "поговорка, высказывание", 5, "Global Issues", "5d", false, "/ˈseɪɪŋ/ (n)"),
                            DictWord("shower", "ливень", 5, "Global Issues", "5d", false, "/ˈʃaʊə/ (n)"),
                            DictWord("sign", "знак", 5, "Global Issues", "5d", false, "/saɪn/ (n)"),
                            DictWord("whistle", "свистеть", 5, "Global Issues", "5d", false, "/ˈwɪsəl/ (v)"),
                            DictWord("a bit nippy", "слегка морозный", 5, "Global Issues", "5d", false, ""),
                            DictWord("agreeable weather", "приятная погода", 5, "Global Issues", "5d", false, ""),
                            DictWord("at hand", "под рукой", 5, "Global Issues", "5d", false, ""),
                            DictWord("boiling hot", "очень жаркий", 5, "Global Issues", "5d", false, ""),
                            DictWord("be in for", "остаться дома из-за чего-либо", 5, "Global Issues", "5d", false, ""),
                            DictWord("by the looks of it", "видимо, по-видимому", 5, "Global Issues", "5d", false, ""),
                            DictWord("clear up", "очиститься", 5, "Global Issues", "5d", false, ""),
                            DictWord("feel under the weather", "неважно себя чувствовать, нездоровиться", 5, "Global Issues", "5d", false, "(idiom)"),
                            DictWord("get snowed in", "занесённым снегом", 5, "Global Issues", "5d", false, "(быть)"),
                            DictWord("heavy rain", "проливной дождь, ливень", 5, "Global Issues", "5d", false, ""),
                            DictWord("huge snowstorm", "сильная снежная буря", 5, "Global Issues", "5d", false, ""),
                            DictWord("in order to", "затем чтобы; для того чтобы", 5, "Global Issues", "5d", false, ""),
                            DictWord("light breeze", "лёгкий ветерок, бриз", 5, "Global Issues", "5d", false, ""),
                            DictWord("save up for a rainy day", "копить, хранить на чёрный день", 5, "Global Issues", "5d", false, "(idiom)"),
                            DictWord("scorching sun", "палящее солнце", 5, "Global Issues", "5d", false, ""),
                            DictWord("see which way the wind blows", "знать, куда ветер дует", 5, "Global Issues", "5d", false, "(idiom)"),
                            DictWord("soaking wet", "мокрый насквозь, до нитки", 5, "Global Issues", "5d", false, ""),
                            DictWord("tear down", "срывать, обрывать", 5, "Global Issues", "5d", false, ""),
                            DictWord("weather forecast", "прогноз погоды", 5, "Global Issues", "5d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "5e",
                        words = listOf(
                            DictWord("apply", "применять", 5, "Global Issues", "5e", false, "/əˈplaɪ/ (v)"),
                            DictWord("argue", "спорить", 5, "Global Issues", "5e", false, "/ˈɑːɡjuː/ (v)"),
                            DictWord("ban", "запрещать", 5, "Global Issues", "5e", false, "/bæn/ (v)"),
                            DictWord("besides", "кроме того", 5, "Global Issues", "5e", false, "/bɪˈsaɪdz/ (adv)"),
                            DictWord("commute", "ездить (на работу и с работы), добираться", 5, "Global Issues", "5e", false, "/kəˈmjuːt/ (v)"),
                            DictWord("conclude", "делать вывод, решать", 5, "Global Issues", "5e", false, "/kənˈkluːd/ (v)"),
                            DictWord("consequently", "следовательно, как следствие", 5, "Global Issues", "5e", false, "/ˈkɒnsɪkwəntli/ (adv)"),
                            DictWord("conserve", "сохранять, консервировать", 5, "Global Issues", "5e", false, "/kənˈsɜːv/ (v)"),
                            DictWord("encourage", "ободрять, воодушевлять, поощрять", 5, "Global Issues", "5e", false, "/ɪnˈkʌrɪdʒ/ (v)"),
                            DictWord("improve", "улучшать(ся)", 5, "Global Issues", "5e", false, "/ɪmˈpruːv/ (v)"),
                            DictWord("introduce", "представлять кого-либо (в первый раз), знакомить", 5, "Global Issues", "5e", false, "/ˌɪntrəˈdjuːs/ (v)"),
                            DictWord("justify", "оправдывать, объяснять", 5, "Global Issues", "5e", false, "/ˈdʒʌstɪfaɪ/ (v)"),
                            DictWord("litter", "мусор", 5, "Global Issues", "5e", false, "/ˈlɪtə/ (n)"),
                            DictWord("pack", "упаковать", 5, "Global Issues", "5e", false, "/pæk/ (v)"),
                            DictWord("point", "дело, суть, смысл", 5, "Global Issues", "5e", false, "/pɔɪnt/ (n)"),
                            DictWord("promote", "продвигать, поддерживать", 5, "Global Issues", "5e", false, "/prəˈməʊt/ (v)"),
                            DictWord("public transport", "общественный транспорт", 5, "Global Issues", "5e", false, "/ˌpʌblɪk ˈtrænspɔːt/ (n)"),
                            DictWord("recycle", "перерабатывать", 5, "Global Issues", "5e", false, "/ˌriːˈsaɪkəl/ (v)"),
                            DictWord("reduce", "снижать, понижать", 5, "Global Issues", "5e", false, "/rɪˈdjuːs/ (v)"),
                            DictWord("restate", "вновь заявлять, подтверждать заново", 5, "Global Issues", "5e", false, "/ˌriːˈsteɪt/ (v)"),
                            DictWord("reuse", "использовать вторично", 5, "Global Issues", "5e", false, "/ˌriːˈjuːz/ (v)"),
                            DictWord("solution", "решение", 5, "Global Issues", "5e", false, "/səˈluːʃən/ (n)"),
                            DictWord("therefore", "по этой причине, поэтому", 5, "Global Issues", "5e", false, "/ˈðeəfɔː/ (adv)"),
                            DictWord("traffic", "движение, трафик", 5, "Global Issues", "5e", false, "/ˈtræfɪk/ (n)"),
                            DictWord("viewpoint", "точка зрения", 5, "Global Issues", "5e", false, "/ˈvjuːpɔɪnt/ (n)"),
                            DictWord("all in all", "в итоге", 5, "Global Issues", "5e", false, ""),
                            DictWord("all things considered", "учитывая всё, приняв всё во внимание", 5, "Global Issues", "5e", false, ""),
                            DictWord("as a concequence", "в результате, вследствие", 5, "Global Issues", "5e", false, ""),
                            DictWord("set up", "запускать", 5, "Global Issues", "5e", false, ""),
                            DictWord("sum up", "подытожить, подвести итог, резюмировать", 5, "Global Issues", "5e", false, ""),
                            DictWord("To begin with/to start with", "Начнём с того, что", 5, "Global Issues", "5e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "5f",
                        words = listOf(
                            DictWord("bottom", "дно, низ", 5, "Global Issues", "5f", false, "/ˈbɒtəm/ (n)"),
                            DictWord("crew", "команда (на корабле или самолёте)", 5, "Global Issues", "5f", false, "/kruː/ (n)"),
                            DictWord("defend", "защищать", 5, "Global Issues", "5f", false, "/dɪˈfend/ (v)"),
                            DictWord("defence", "защита", 5, "Global Issues", "5f", false, "/dɪˈfens/ (n)"),
                            DictWord("exhaust fumes", "выхлопные газы", 5, "Global Issues", "5f", false, "/ɪɡˈzɔːst fjuːmz/"),
                            DictWord("faint", "падать в обморок", 5, "Global Issues", "5f", false, "/feɪnt/ (v)"),
                            DictWord("flame", "пламя", 5, "Global Issues", "5f", false, "/fleɪm/ (n)"),
                            DictWord("hail", "град", 5, "Global Issues", "5f", false, "/heɪl/ (n)"),
                            DictWord("hang-glider", "дельтаплан", 5, "Global Issues", "5f", false, "/ˈhæŋˌɡlaɪdə/ (n)"),
                            DictWord("nickname", "неофициальное имя, прозвище", 5, "Global Issues", "5f", false, "/ˈnɪkneɪm/ (n)"),
                            DictWord("staff", "коллектив (на работе)", 5, "Global Issues", "5f", false, "/stɑːf/ (n)"),
                            DictWord("team", "команда (спортивная)", 5, "Global Issues", "5f", false, "/tiːm/ (n)"),
                            DictWord("thunderstorm", "гроза", 5, "Global Issues", "5f", false, "/ˈθʌndəstɔːm/ (n)"),
                            DictWord("tip over", "споткнуться (обо что-либо)", 5, "Global Issues", "5f", false, "/tɪp ˈəʊvə/ (v)"),
                            DictWord("come as a shock", "оказаться шоком", 5, "Global Issues", "5f", false, ""),
                            DictWord("just about", "почти что, примерно", 5, "Global Issues", "5f", false, ""),
                            DictWord("over and over again", "снова и снова", 5, "Global Issues", "5f", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 5",
                        words = listOf(
                            DictWord("breed", "вид (животных), порода", 5, "Global Issues", "Culture Corner 5", false, "/briːd/ (n)"),
                            DictWord("cancel", "отменять, останавливать", 5, "Global Issues", "Culture Corner 5", false, "/ˈkænsəl/ (v)"),
                            DictWord("chance", "шанс", 5, "Global Issues", "Culture Corner 5", false, "/tʃɑːns/ (n)"),
                            DictWord("creature", "создание, существо", 5, "Global Issues", "Culture Corner 5", false, "/ˈkriːtʃə/ (n)"),
                            DictWord("cute", "привлекательный", 5, "Global Issues", "Culture Corner 5", false, "/kjuːt/ (adj)"),
                            DictWord("fringe", "чёлка", 5, "Global Issues", "Culture Corner 5", false, "/frɪndʒ/ (n)"),
                            DictWord("grazing ground", "выгон, пастбище", 5, "Global Issues", "Culture Corner 5", false, "/ˈɡreɪzɪŋ ɡraʊnd/"),
                            DictWord("horn", "рог", 5, "Global Issues", "Culture Corner 5", false, "/hɔːn/ (n)"),
                            DictWord("legendary", "легендарный", 5, "Global Issues", "Culture Corner 5", false, "/ˈledʒəndəri/ (adj)"),
                            DictWord("spot", "обнаруживать, определять местонахождение", 5, "Global Issues", "Culture Corner 5", false, "/spɒt/ (v)"),
                            DictWord("tourist attraction", "достопримечательность", 5, "Global Issues", "Culture Corner 5", false, "/ˈtʊərɪst əˌtrækʃən/"),
                            DictWord("legend has it", "легенда гласит", 5, "Global Issues", "Culture Corner 5", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "AC",
                        title = "Across the Curriculum: Science",
                        words = listOf(
                            DictWord("drop", "капля", 5, "Global Issues", "Across the Curriculum: Science", false, "/drɒp/ (n)"),
                            DictWord("freeze", "мёрзнуть", 5, "Global Issues", "Across the Curriculum: Science", false, "/friːz/ (irr v)"),
                            DictWord("lump", "ком, глыба, крупный кусок", 5, "Global Issues", "Across the Curriculum: Science", false, "/lʌmp/ (n)"),
                            DictWord("once", "как-то, однажды", 5, "Global Issues", "Across the Curriculum: Science", false, "/wʌns/ (adv)"),
                            DictWord("pavement", "тротуар", 5, "Global Issues", "Across the Curriculum: Science", false, "/ˈpeɪvmənt/ (n)"),
                            DictWord("pea", "горошина", 5, "Global Issues", "Across the Curriculum: Science", false, "/piː/ (n)"),
                            DictWord("poke", "тыкать, толкать, пихать", 5, "Global Issues", "Across the Curriculum: Science", false, "/pəʊk/ (v)"),
                            DictWord("scale", "шкала", 5, "Global Issues", "Across the Curriculum: Science", false, "/skeɪl/ (n)"),
                            DictWord("slippery", "скользкий", 5, "Global Issues", "Across the Curriculum: Science", false, "/ˈslɪpəri/ (adj)"),
                            DictWord("spin", "вращать(ся), крутить(ся)", 5, "Global Issues", "Across the Curriculum: Science", false, "/spɪn/ (v)"),
                            DictWord("sticky tape", "клейкая лента, скотч", 5, "Global Issues", "Across the Curriculum: Science", false, "/ˈstɪki teɪp/ (n)"),
                            DictWord("swirl", "кружить", 5, "Global Issues", "Across the Curriculum: Science", false, "/swɜːl/ (v)"),
                            DictWord("toss", "бросать, метать", 5, "Global Issues", "Across the Curriculum: Science", false, "/tɒs/ (v)"),
                            DictWord("uproot", "корчевать, вырывать с корнем", 5, "Global Issues", "Across the Curriculum: Science", false, "/ˌʌpˈruːt/ (v)"),
                            DictWord("violent", "жестокий", 5, "Global Issues", "Across the Curriculum: Science", false, "/ˈvaɪələnt/ (adj)"),
                            DictWord("whirl", "вертеть, кружить(ся), вращать(ся)", 5, "Global Issues", "Across the Curriculum: Science", false, "/wɜːl/ (v)"),
                            DictWord("waterproof", "водонепроницаемый", 5, "Global Issues", "Across the Curriculum: Science", false, "/ˈwɔːtəpruːf/ (adj)"),
                        )
                    ),
                )
            ),
            DictModule(
                number = 6,
                name = "Culture Exchanges",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "6a",
                        words = listOf(
                            DictWord("afterwards", "впоследствии, потом, позже", 6, "Culture Exchanges", "6a", false, "/ˈɑːftəwədz/ (adv)"),
                            DictWord("backpacking", "пеший поход", 6, "Culture Exchanges", "6a", false, "/ˈbækpækɪŋ/ (n)"),
                            DictWord("breathtaking", "захватывающий дух", 6, "Culture Exchanges", "6a", false, "/ˈbreθteɪkɪŋ/ (adj)"),
                            DictWord("cuisine", "кухня, кулинарное искусство", 6, "Culture Exchanges", "6a", false, "/kwɪˈziːn/ (n)"),
                            DictWord("elk", "лось", 6, "Culture Exchanges", "6a", false, "/elk/ (n)"),
                            DictWord("escape", "вырваться, убежать", 6, "Culture Exchanges", "6a", false, "/ɪˈskeɪp/ (v)"),
                            DictWord("excursion", "экскурсия", 6, "Culture Exchanges", "6a", false, "/ɪkˈskɜːʃən/ (n)"),
                            DictWord("explore", "исследовать", 6, "Culture Exchanges", "6a", false, "/ɪkˈsplɔː/ (v)"),
                            DictWord("hostel", "недорогоя гостиница, общежитие", 6, "Culture Exchanges", "6a", false, "/ˈhɒstəl/ (n)"),
                            DictWord("landmark", "достопримечательность", 6, "Culture Exchanges", "6a", false, "/ˈlændmɑːk/ (n)"),
                            DictWord("nomad", "кочевник", 6, "Culture Exchanges", "6a", false, "/ˈnəʊmæd/ (n)"),
                            DictWord("seaside", "побережье", 6, "Culture Exchanges", "6a", false, "/ˈsiːsaɪd/ (n)"),
                            DictWord("snap", "снимок", 6, "Culture Exchanges", "6a", false, "/snæp/ (n)"),
                            DictWord("truly", "честно, по правде говоря", 6, "Culture Exchanges", "6a", false, "/ˈtruːli/ (adv)"),
                            DictWord("view", "вид", 6, "Culture Exchanges", "6a", false, "/vjuː/ (n)"),
                            DictWord("wonder", "удивляться, интересоваться", 6, "Culture Exchanges", "6a", false, "/ˈwʌndə/ (v)"),
                            DictWord("guided tour", "тур в сопровождении экскурсовода", 6, "Culture Exchanges", "6a", false, ""),
                            DictWord("raindeer sledge", "оленья упряжка", 6, "Culture Exchanges", "6a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "6b",
                        words = listOf(
                            DictWord("absolute", "совершенный, абсолютный", 6, "Culture Exchanges", "6b", false, "/ˈæbsəluːt/ (adj)"),
                            DictWord("aim (at)", "иметь целью, стремиться к", 6, "Culture Exchanges", "6b", false, "/eɪm/ (v)"),
                            DictWord("amazing", "поразительный, удивительный", 6, "Culture Exchanges", "6b", false, "/əˈmeɪzɪŋ/ (adj)"),
                            DictWord("announcement", "объявление", 6, "Culture Exchanges", "6b", false, "/əˈnaʊnsmənt/ (n)"),
                            DictWord("annoying", "раздражающий", 6, "Culture Exchanges", "6b", false, "/əˈnɔɪɪŋ/ (adj)"),
                            DictWord("baggage", "багаж", 6, "Culture Exchanges", "6b", false, "/ˈbæɡɪdʒ/ (n)"),
                            DictWord("communicate", "общаться", 6, "Culture Exchanges", "6b", false, "/kəˈmjuːnɪkeɪt/ (v)"),
                            DictWord("confused", "поставленный в тупик, смущённый", 6, "Culture Exchanges", "6b", false, "/kənˈfjuːzd/ (adj)"),
                            DictWord("delay", "задерживать, откладывать", 6, "Culture Exchanges", "6b", false, "/dɪˈleɪ/ (v)"),
                            DictWord("delighted", "восхищённый, восторженный", 6, "Culture Exchanges", "6b", false, "/dɪˈlaɪtɪd/ (adj)"),
                            DictWord("disastrous", "катастрофический, гибельный, бедственный", 6, "Culture Exchanges", "6b", false, "/dɪˈzɑːstrəs/ (adj)"),
                            DictWord("engine", "двигатель, мотор", 6, "Culture Exchanges", "6b", false, "/ˈendʒɪn/ (n)"),
                            DictWord("ferry", "паром", 6, "Culture Exchanges", "6b", false, "/ˈferi/ (n)"),
                            DictWord("flat tyre", "спущенная шина", 6, "Culture Exchanges", "6b", false, "/ˌflæt ˈtaɪə/"),
                            DictWord("frustrated", "расстроенный", 6, "Culture Exchanges", "6b", false, "/frʌˈstreɪtɪd/ (adj)"),
                            DictWord("guesthouse", "пансион, гостиница (недорогая)", 6, "Culture Exchanges", "6b", false, "/ˈɡesthaʊs/ (n)"),
                            DictWord("imagine", "воображать, представлять", 6, "Culture Exchanges", "6b", false, "/ɪˈmædʒɪn/ (v)"),
                            DictWord("irritated", "раздражённый", 6, "Culture Exchanges", "6b", false, "/ˈɪrɪteɪtɪd/ (adj)"),
                            DictWord("landing", "посадка", 6, "Culture Exchanges", "6b", false, "/ˈlændɪŋ/ (n)"),
                            DictWord("luckily", "к счастью", 6, "Culture Exchanges", "6b", false, "/ˈlʌkɪli/ (adv)"),
                            DictWord("manage", "справляться, управлять, управляться", 6, "Culture Exchanges", "6b", false, "/ˈmænɪdʒ/ (v)"),
                            DictWord("manager", "управляющий, менеджер", 6, "Culture Exchanges", "6b", false, "/ˈmænɪdʒə/ (n)"),
                            DictWord("miss", "пропускать, опаздывать", 6, "Culture Exchanges", "6b", false, "/mɪs/ (v)"),
                            DictWord("monument", "памятник", 6, "Culture Exchanges", "6b", false, "/ˈmɒnjʊmənt/ (n)"),
                            DictWord("nightmare", "ночной кошмар, страшный сон", 6, "Culture Exchanges", "6b", false, "/ˈnaɪtmeə/ (n)"),
                            DictWord("palace", "дворец", 6, "Culture Exchanges", "6b", false, "/ˈpælɪs/ (n)"),
                            DictWord("passport", "паспорт", 6, "Culture Exchanges", "6b", false, "/ˈpɑːspɔːt/ (n)"),
                            DictWord("reservation", "бронь, забронированный номер или место", 6, "Culture Exchanges", "6b", false, "/ˌrezəˈveɪʃən/ (n)"),
                            DictWord("rob", "грабить", 6, "Culture Exchanges", "6b", false, "/rɒb/ (v)"),
                            DictWord("route", "маршрут", 6, "Culture Exchanges", "6b", false, "/ruːt/ (n)"),
                            DictWord("spoil", "портить", 6, "Culture Exchanges", "6b", false, "/spɔɪl/ (v)"),
                            DictWord("steal", "воровать, красть", 6, "Culture Exchanges", "6b", false, "/stiːl/ (irr v)"),
                            DictWord("take-off", "взлёт", 6, "Culture Exchanges", "6b", false, "/ˈteɪkɒf/ (n)"),
                            DictWord("theme park", "парк отдыха с аттракционами", 6, "Culture Exchanges", "6b", false, "/ˈθiːm pɑːk/"),
                            DictWord("thrilling", "пугающий, наводящий страх", 6, "Culture Exchanges", "6b", false, "/ˈθrɪlɪŋ/ (adj)"),
                            DictWord("trouble", "беда, проблема, трудность", 6, "Culture Exchanges", "6b", false, "/ˈtrʌbəl/ (n)"),
                            DictWord("website", "вебсайт, страничка в Интернете", 6, "Culture Exchanges", "6b", false, "/ˈwebsaɪt/ (n)"),
                            DictWord("drive sb mad", "сводить с ума, доводить", 6, "Culture Exchanges", "6b", false, "(idiom)"),
                            DictWord("get seasick", "заболеть морской болезнью", 6, "Culture Exchanges", "6b", false, ""),
                            DictWord("get sunstroke", "получить солнечный удар", 6, "Culture Exchanges", "6b", false, ""),
                            DictWord("go wrong", "не удаваться, пойти не так", 6, "Culture Exchanges", "6b", false, ""),
                            DictWord("It's a shame! What a shame!", "Какая жалость! Как досадно!", 6, "Culture Exchanges", "6b", false, ""),
                            DictWord("overnight train", "ночной поезд", 6, "Culture Exchanges", "6b", false, "/ˌəʊvənaɪt ˈtreɪn/"),
                            DictWord("package holiday", "организованный отдых", 6, "Culture Exchanges", "6b", false, "/ˈpækɪdʒ ˌhɒlɪdeɪ/"),
                            DictWord("safe and sound", "в целости и сохранности", 6, "Culture Exchanges", "6b", false, ""),
                            DictWord("thank goodness", "слава богу", 6, "Culture Exchanges", "6b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "6c",
                        words = listOf(
                            DictWord("bother", "беспокоить(ся), волновать(ся)", 6, "Culture Exchanges", "6c", false, "/ˈbɒðə/ (v)"),
                            DictWord("destination", "место назначения", 6, "Culture Exchanges", "6c", false, "/ˌdestɪˈneɪʃən/ (n)"),
                            DictWord("exact", "точный", 6, "Culture Exchanges", "6c", false, "/ɪɡˈzækt/ (adj)"),
                            DictWord("experience", "опыт", 6, "Culture Exchanges", "6c", false, "/ɪkˈspɪəriəns/ (n)"),
                            DictWord("itinerary", "маршрут", 6, "Culture Exchanges", "6c", false, "/aɪˈtɪnərəri/ (n)"),
                            DictWord("message", "послание", 6, "Culture Exchanges", "6c", false, "/ˈmesɪdʒ/ (n)"),
                            DictWord("probably", "возможно", 6, "Culture Exchanges", "6c", false, "/ˈprɒbəbli/ (adv)"),
                            DictWord("report", "докладывать", 6, "Culture Exchanges", "6c", false, "/rɪˈpɔːt/ (v)"),
                            DictWord("rewarding", "стоящий, вознаграждающий", 6, "Culture Exchanges", "6c", false, "/rɪˈwɔːdɪŋ/ (adj)"),
                            DictWord("thrilling", "волнующий, захватывающий", 6, "Culture Exchanges", "6c", false, "/ˈθrɪlɪŋ/ (adj)"),
                            DictWord("valid", "действующий, имеющий силу", 6, "Culture Exchanges", "6c", false, "/ˈvælɪd/ (adj)"),
                            DictWord("unattended", "без сопровождения", 6, "Culture Exchanges", "6c", false, "/ˌʌnəˈtendɪd/ (adj)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "6d",
                        words = listOf(
                            DictWord("board", "садиться в самолёт, на корабль", 6, "Culture Exchanges", "6d", false, "/bɔːd/ (v)"),
                            DictWord("boarding school", "закрытое учебное заведение, школа-интернат", 6, "Culture Exchanges", "6d", false, "/ˈbɔːdɪŋ skuːl/ (n)"),
                            DictWord("boarding time", "время посадки пассажиров", 6, "Culture Exchanges", "6d", false, "/ˈbɔːdɪŋ taɪm/ (n)"),
                            DictWord("book", "бронировать", 6, "Culture Exchanges", "6d", false, "/bʊk/ (v)"),
                            DictWord("buffet car", "вагон-ресторан", 6, "Culture Exchanges", "6d", false, "/ˈbʊfeɪ kɑː/ (n)"),
                            DictWord("coach", "туристический или междугородный автобус", 6, "Culture Exchanges", "6d", false, "/kəʊtʃ/ (n)"),
                            DictWord("common", "общий, обычный", 6, "Culture Exchanges", "6d", false, "/ˈkɒmən/ (adj)"),
                            DictWord("cruise", "круиз", 6, "Culture Exchanges", "6d", false, "/kruːz/ (n)"),
                            DictWord("goods", "товары, вещи", 6, "Culture Exchanges", "6d", false, "/ɡʊdz/ (n pl)"),
                            DictWord("harbour", "гавань, порт", 6, "Culture Exchanges", "6d", false, "/ˈhɑːbə/ (n)"),
                            DictWord("helicopter", "вертолёт", 6, "Culture Exchanges", "6d", false, "/ˈhelɪkɒptə/ (n)"),
                            DictWord("hovercraft", "судно на воздушной подушке", 6, "Culture Exchanges", "6d", false, "/ˈhɒvəkrɑːft/ (n)"),
                            DictWord("indicate", "показывать, указывать", 6, "Culture Exchanges", "6d", false, "/ˈɪndɪkeɪt/ (v)"),
                            DictWord("invent", "изобретать", 6, "Culture Exchanges", "6d", false, "/ɪnˈvent/ (v)"),
                            DictWord("jet", "сверхзвуковой самолёт", 6, "Culture Exchanges", "6d", false, "/dʒet/ (n)"),
                            DictWord("lane", "улочка, переулок", 6, "Culture Exchanges", "6d", false, "/leɪn/ (n)"),
                            DictWord("merchandise", "торговать", 6, "Culture Exchanges", "6d", false, "/ˈmɜːtʃəndaɪz/ (v)"),
                            DictWord("motorway", "шоссе", 6, "Culture Exchanges", "6d", false, "/ˈməʊtəweɪ/ (n)"),
                            DictWord("paddlewheel", "колесо с лопастями", 6, "Culture Exchanges", "6d", false, "/ˈpædəlwiːl/ (n)"),
                            DictWord("platform", "платформа", 6, "Culture Exchanges", "6d", false, "/ˈplætfɔːm/ (n)"),
                            DictWord("return ticket", "билет туда и обратно", 6, "Culture Exchanges", "6d", false, "/rɪˈtɜːn ˌtɪkɪt/"),
                            DictWord("rotate", "вращать(ся)", 6, "Culture Exchanges", "6d", false, "/rəʊˈteɪt/ (v)"),
                            DictWord("sign", "знак", 6, "Culture Exchanges", "6d", false, "/saɪn/ (n)"),
                            DictWord("single (ticket)", "единый билет, в один конец", 6, "Culture Exchanges", "6d", false, "/ˈsɪŋɡəl/ (adj)"),
                            DictWord("steam train", "паровоз", 6, "Culture Exchanges", "6d", false, "/ˈstiːm treɪn/"),
                            DictWord("terminal", "терминал", 6, "Culture Exchanges", "6d", false, "/ˈtɜːmɪnəl/ (n)"),
                            DictWord("toll bridge", "мост с платным проездом", 6, "Culture Exchanges", "6d", false, "/ˈtəʊl brɪdʒ/ (n)"),
                            DictWord("touristy", "переполненный туристами (о месте)", 6, "Culture Exchanges", "6d", false, "/ˈtʊərɪsti/ (adj)"),
                            DictWord("track", "тропа", 6, "Culture Exchanges", "6d", false, "/træk/ (n)"),
                            DictWord("traffic lights", "светофор", 6, "Culture Exchanges", "6d", false, "/ˈtræfɪk laɪts/"),
                            DictWord("transport", "перевозить, транспортировать", 6, "Culture Exchanges", "6d", false, "/trænˈspɔːt/ (v)"),
                            DictWord("vessel", "судно, корабль", 6, "Culture Exchanges", "6d", false, "/ˈvesəl/ (n)"),
                            DictWord("voyage", "морское путешествие", 6, "Culture Exchanges", "6d", false, "/ˈvɔɪɪdʒ/ (n)"),
                            DictWord("be on strike", "бастовать", 6, "Culture Exchanges", "6d", false, ""),
                            DictWord("come into use", "начать использоваться", 6, "Culture Exchanges", "6d", false, ""),
                            DictWord("domestic flight", "внутренний рейс", 6, "Culture Exchanges", "6d", false, "/dəˈmestɪk flaɪt/"),
                            DictWord("get off", "сходить (с самолёта, с корабля, с поезда)", 6, "Culture Exchanges", "6d", false, ""),
                            DictWord("means of transport", "транспортные средства, виды транспорта", 6, "Culture Exchanges", "6d", false, "/ˌmiːnz əv ˈtrænspɔːt/"),
                            DictWord("peak-time", "часы пик, время большой нагрузки", 6, "Culture Exchanges", "6d", false, ""),
                            DictWord("off-peak", "не в час пик", 6, "Culture Exchanges", "6d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "6e",
                        words = listOf(
                            DictWord("accommodation", "жильё", 6, "Culture Exchanges", "6e", false, "/əˌkɒməˈdeɪʃən/ (n)"),
                            DictWord("aloud", "громко, вслух", 6, "Culture Exchanges", "6e", false, "/əˈlaʊd/ (adv)"),
                            DictWord("appreciate", "ценить", 6, "Culture Exchanges", "6e", false, "/əˈpriːʃieɪt/ (v)"),
                            DictWord("benefit", "извлекать пользу", 6, "Culture Exchanges", "6e", false, "/ˈbenɪfɪt/ (v)"),
                            DictWord("complaint", "недовольство, жалоба", 6, "Culture Exchanges", "6e", false, "/kəmˈpleɪnt/ (n)"),
                            DictWord("contribute", "вносить вклад", 6, "Culture Exchanges", "6e", false, "/kənˈtrɪbjuːt/ (v)"),
                            DictWord("culture", "культура", 6, "Culture Exchanges", "6e", false, "/ˈkʌltʃə/ (n)"),
                            DictWord("exchange student", "студент по обмену", 6, "Culture Exchanges", "6e", false, "/ɪksˈtʃeɪndʒ ˌstjuːdənt/"),
                            DictWord("furthermore", "кроме того, к тому же", 6, "Culture Exchanges", "6e", false, "/ˌfɜːðəˈmɔː/ (adv)"),
                            DictWord("generosity", "щедрость, великодушие", 6, "Culture Exchanges", "6e", false, "/ˌdʒenəˈrɒsəti/ (n)"),
                            DictWord("global", "глобальный, всеобщий, мировой", 6, "Culture Exchanges", "6e", false, "/ˈɡləʊbəl/ (adj)"),
                            DictWord("gratitude", "благодарность, признательность", 6, "Culture Exchanges", "6e", false, "/ˈɡrætɪtjuːd/ (n)"),
                            DictWord("hospitality", "гостеприимство", 6, "Culture Exchanges", "6e", false, "/ˌhɒspɪˈtæləti/ (n)"),
                            DictWord("host family", "семья, принимающая студента по обмену", 6, "Culture Exchanges", "6e", false, "/ˈhəʊst ˌfæməli/"),
                            DictWord("interchange", "обмениваться", 6, "Culture Exchanges", "6e", false, "/ˌɪntəˈtʃeɪndʒ/ (v)"),
                            DictWord("kindness", "доброта", 6, "Culture Exchanges", "6e", false, "/ˈkaɪndnəs/ (n)"),
                            DictWord("lifelong", "на всю жизнь", 6, "Culture Exchanges", "6e", false, "/ˈlaɪflɒŋ/ (adj)"),
                            DictWord("manners", "манеры", 6, "Culture Exchanges", "6e", false, "/ˈmænəz/ (n pl)"),
                            DictWord("model", "модель, образец", 6, "Culture Exchanges", "6e", false, "/ˈmɒdəl/ (n)"),
                            DictWord("moreover", "кроме того, более того, сверх того", 6, "Culture Exchanges", "6e", false, "/mɔːrˈəʊvə/ (adv)"),
                            DictWord("open-minded", "(человек) широких взглядов", 6, "Culture Exchanges", "6e", false, "/ˌəʊpənˈmaɪndɪd/ (adj)"),
                            DictWord("proofread", "корректировать (текст)", 6, "Culture Exchanges", "6e", false, "/ˈpruːfriːd/ (v)"),
                            DictWord("quality", "качество", 6, "Culture Exchanges", "6e", false, "/ˈkwɒləti/ (n)"),
                            DictWord("recipe", "рецепт, инструкция", 6, "Culture Exchanges", "6e", false, "/ˈresəpi/ (n)"),
                            DictWord("request", "просьба", 6, "Culture Exchanges", "6e", false, "/rɪˈkwest/ (n)"),
                            DictWord("respectful", "уважительный, почтительный", 6, "Culture Exchanges", "6e", false, "/rɪˈspektfʊl/ (adj)"),
                            DictWord("similarity", "сходство, подобие", 6, "Culture Exchanges", "6e", false, "/ˌsɪməˈlærəti/ (n)"),
                            DictWord("swap", "обмениваться", 6, "Culture Exchanges", "6e", false, "/swɒp/ (v)"),
                            DictWord("welcoming", "гостеприимный", 6, "Culture Exchanges", "6e", false, "/ˈwelkəmɪŋ/ (adj)"),
                            DictWord("drop a line", "черкнуть строчку", 6, "Culture Exchanges", "6e", false, ""),
                            DictWord("keep in touch", "поддерживать отношения", 6, "Culture Exchanges", "6e", false, ""),
                            DictWord("once again", "снова, ещё раз", 6, "Culture Exchanges", "6e", false, ""),
                            DictWord("a sense of humour", "чувство юмора", 6, "Culture Exchanges", "6e", false, ""),
                            DictWord("word for word", "дословно", 6, "Culture Exchanges", "6e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "6f",
                        words = listOf(
                            DictWord("achieve", "достигать", 6, "Culture Exchanges", "6f", false, "/əˈtʃiːv/ (v)"),
                            DictWord("amuse", "развлекать, рассмешить", 6, "Culture Exchanges", "6f", false, "/əˈmjuːz/ (v)"),
                            DictWord("curious", "любопытный", 6, "Culture Exchanges", "6f", false, "/ˈkjʊəriəs/ (adj)"),
                            DictWord("deliver", "доставлять", 6, "Culture Exchanges", "6f", false, "/dɪˈlɪvə/ (v)"),
                            DictWord("enthusiasm", "энтузиазм, энергия", 6, "Culture Exchanges", "6f", false, "/ɪnˈθjuːziæzəm/ (n)"),
                            DictWord("excited", "взволнованный", 6, "Culture Exchanges", "6f", false, "/ɪkˈsaɪtɪd/ (adj)"),
                            DictWord("excursion", "экскурсия", 6, "Culture Exchanges", "6f", false, "/ɪkˈskɜːʃən/ (n)"),
                            DictWord("expedition", "экспедиция", 6, "Culture Exchanges", "6f", false, "/ˌekspəˈdɪʃən/ (n)"),
                            DictWord("fetch", "сходить и принести", 6, "Culture Exchanges", "6f", false, "/fetʃ/ (v)"),
                            DictWord("gap", "пропуск, пробел", 6, "Culture Exchanges", "6f", false, "/ɡæp/ (n)"),
                            DictWord("hire", "брать напрокат, нанимать", 6, "Culture Exchanges", "6f", false, "/haɪə/ (v)"),
                            DictWord("journey", "поездка, путешествие", 6, "Culture Exchanges", "6f", false, "/ˈdʒɜːni/ (n)"),
                            DictWord("room", "пространство", 6, "Culture Exchanges", "6f", false, "/ruːm/ (n)"),
                            DictWord("sink", "затонуть", 6, "Culture Exchanges", "6f", false, "/sɪŋk/ (irr v)"),
                            DictWord("the outback", "глубинка, малонаселённые районы", 6, "Culture Exchanges", "6f", false, "/ˈaʊtbæk/ (n)"),
                            DictWord("trip", "поездка, путешествие", 6, "Culture Exchanges", "6f", false, "/trɪp/ (n)"),
                            DictWord("voyage", "морское путешествие", 6, "Culture Exchanges", "6f", false, "/ˈvɔɪɪdʒ/ (n)"),
                            DictWord("in advance", "раньше времени, заранее", 6, "Culture Exchanges", "6f", false, ""),
                            DictWord("on time", "вовремя, по расписанию", 6, "Culture Exchanges", "6f", false, ""),
                            DictWord("without delay", "без задержки", 6, "Culture Exchanges", "6f", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 6",
                        words = listOf(
                            DictWord("architectural", "архитектурный", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˌɑːkɪˈtektʃərəl/ (adj)"),
                            DictWord("attack", "атака, нападение", 6, "Culture Exchanges", "Culture Corner 6", false, "/əˈtæk/ (n)"),
                            DictWord("bank", "берег (реки)", 6, "Culture Exchanges", "Culture Corner 6", false, "/bæŋk/ (n)"),
                            DictWord("castle", "замок", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈkɑːsəl/ (n)"),
                            DictWord("event", "событие", 6, "Culture Exchanges", "Culture Corner 6", false, "/ɪˈvent/ (n)"),
                            DictWord("expert", "эксперт", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈekspɜːt/ (n)"),
                            DictWord("export", "экспортировать", 6, "Culture Exchanges", "Culture Corner 6", false, "/ɪkˈspɔːt/ (v)"),
                            DictWord("extremely", "чрезвычайно, весьма", 6, "Culture Exchanges", "Culture Corner 6", false, "/ɪkˈstriːmli/ (adv)"),
                            DictWord("fame", "слава, известность", 6, "Culture Exchanges", "Culture Corner 6", false, "/feɪm/ (n)"),
                            DictWord("flow", "течь, литься, протекать", 6, "Culture Exchanges", "Culture Corner 6", false, "/fləʊ/ (v)"),
                            DictWord("fort", "форт", 6, "Culture Exchanges", "Culture Corner 6", false, "/fɔːt/ (n)"),
                            DictWord("illustrate", "иллюстрировать", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈɪləstreɪt/ (v)"),
                            DictWord("industrial revolution", "промышленная революция", 6, "Culture Exchanges", "Culture Corner 6", false, "/ɪnˌdʌstriəl ˌrevəˈluːʃən/"),
                            DictWord("Londoner", "лондонец, житель Лондона", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈlʌndənə/ (n)"),
                            DictWord("major", "важный, главный", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈmeɪdʒə/ (adj)"),
                            DictWord("mouth", "устье реки", 6, "Culture Exchanges", "Culture Corner 6", false, "/maʊθ/ (n)"),
                            DictWord("provide", "обеспечивать, снабжать", 6, "Culture Exchanges", "Culture Corner 6", false, "/prəˈvaɪd/ (v)"),
                            DictWord("protect", "защищать", 6, "Culture Exchanges", "Culture Corner 6", false, "/prəˈtekt/ (v)"),
                            DictWord("rowing", "гребля", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈrəʊɪŋ/ (n)"),
                            DictWord("sight", "вид", 6, "Culture Exchanges", "Culture Corner 6", false, "/saɪt/ (n)"),
                            DictWord("stroll", "лёгкая прогулка", 6, "Culture Exchanges", "Culture Corner 6", false, "/strəʊl/ (n)"),
                            DictWord("thirst", "жажда", 6, "Culture Exchanges", "Culture Corner 6", false, "/θɜːst/ (n)"),
                            DictWord("waterway", "судоходный канал", 6, "Culture Exchanges", "Culture Corner 6", false, "/ˈwɔːtəweɪ/ (n)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "GG",
                        title = "Going Green 6",
                        words = listOf(
                            DictWord("acid", "кислота", 6, "Culture Exchanges", "Going Green 6", false, "/ˈæsɪd/ (n)"),
                            DictWord("AD (Anno Domini)", "нашей эры", 6, "Culture Exchanges", "Going Green 6", false, "/ˌeɪ ˈdiː/"),
                            DictWord("alternative", "альтернативный", 6, "Culture Exchanges", "Going Green 6", false, "/ɔːlˈtɜːnətɪv/ (adj)"),
                            DictWord("ancestor", "предок", 6, "Culture Exchanges", "Going Green 6", false, "/ˈænsestə/ (n)"),
                            DictWord("carve", "вырезать, гравировать", 6, "Culture Exchanges", "Going Green 6", false, "/kɑːv/ (v)"),
                            DictWord("coal", "уголь", 6, "Culture Exchanges", "Going Green 6", false, "/kəʊl/ (n)"),
                            DictWord("damage", "повреждать, портить", 6, "Culture Exchanges", "Going Green 6", false, "/ˈdæmɪdʒ/ (v)"),
                            DictWord("democracy", "демократия", 6, "Culture Exchanges", "Going Green 6", false, "/dɪˈmɒkrəsi/ (n)"),
                            DictWord("destruction", "разрушение, разруха", 6, "Culture Exchanges", "Going Green 6", false, "/dɪˈstrʌkʃən/ (n)"),
                            DictWord("erosion", "эрозия, разрушение", 6, "Culture Exchanges", "Going Green 6", false, "/ɪˈrəʊʒən/ (n)"),
                            DictWord("fascinating", "восхитительный", 6, "Culture Exchanges", "Going Green 6", false, "/ˈfæsɪneɪtɪŋ/ (adj)"),
                            DictWord("fossil fuel", "органическое топливо", 6, "Culture Exchanges", "Going Green 6", false, "/ˈfɒsəl ˌfjuːəl/"),
                            DictWord("freedom", "свобода", 6, "Culture Exchanges", "Going Green 6", false, "/ˈfriːdəm/ (n)"),
                            DictWord("gradual", "постепенный, последовательный", 6, "Culture Exchanges", "Going Green 6", false, "/ˈɡrædʒuəl/ (adj)"),
                            DictWord("inherit", "наследовать", 6, "Culture Exchanges", "Going Green 6", false, "/ɪnˈherɪt/ (v)"),
                            DictWord("liberty", "свобода", 6, "Culture Exchanges", "Going Green 6", false, "/ˈlɪbəti/ (n)"),
                            DictWord("maintenance", "сохранение, восстановление, поддержание", 6, "Culture Exchanges", "Going Green 6", false, "/ˈmeɪntɪnəns/ (n)"),
                            DictWord("marble", "мрамор", 6, "Culture Exchanges", "Going Green 6", false, "/ˈmɑːbəl/ (n)"),
                            DictWord("mixture", "смесь", 6, "Culture Exchanges", "Going Green 6", false, "/ˈmɪkstʃə/ (n)"),
                            DictWord("particle", "частица (часть речи)", 6, "Culture Exchanges", "Going Green 6", false, "/ˈpɑːtɪkəl/ (n)"),
                            DictWord("petrol", "бензин", 6, "Culture Exchanges", "Going Green 6", false, "/ˈpetrəl/ (n)"),
                            DictWord("province", "область", 6, "Culture Exchanges", "Going Green 6", false, "/ˈprɒvɪns/ (n)"),
                            DictWord("release", "высвобождать, выпускать", 6, "Culture Exchanges", "Going Green 6", false, "/rɪˈliːs/ (v)"),
                            DictWord("repair", "восстанавливать, ремонтировать", 6, "Culture Exchanges", "Going Green 6", false, "/rɪˈpeə/ (v)"),
                            DictWord("represent", "представлять, рекламировать", 6, "Culture Exchanges", "Going Green 6", false, "/ˌreprɪˈzent/ (v)"),
                            DictWord("restore", "реставрировать", 6, "Culture Exchanges", "Going Green 6", false, "/rɪˈstɔː/ (v)"),
                            DictWord("sculpture", "скульптура", 6, "Culture Exchanges", "Going Green 6", false, "/ˈskʌlptʃə/ (n)"),
                            DictWord("smog", "туман с дымом (загрязнение воздуха от выхлопных газов)", 6, "Culture Exchanges", "Going Green 6", false, "/smɒɡ/ (n)"),
                            DictWord("solar", "солнечный", 6, "Culture Exchanges", "Going Green 6", false, "/ˈsəʊlə/ (adj)"),
                            DictWord("statue", "статуя", 6, "Culture Exchanges", "Going Green 6", false, "/ˈstætʃuː/ (n)"),
                            DictWord("sulphur", "сера", 6, "Culture Exchanges", "Going Green 6", false, "/ˈsʌlfə/ (n)"),
                            DictWord("vehicle", "транспортное средство", 6, "Culture Exchanges", "Going Green 6", false, "/ˈviːɪkəl/ (n)"),
                            DictWord("be located", "быть расположенным", 6, "Culture Exchanges", "Going Green 6", false, ""),
                            DictWord("build up", "постепенно создавать", 6, "Culture Exchanges", "Going Green 6", false, ""),
                            DictWord("run on", "работать на (о машинах)", 6, "Culture Exchanges", "Going Green 6", false, ""),
                            DictWord("visual prompt", "визуальная опора", 6, "Culture Exchanges", "Going Green 6", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 7,
                name = "Education",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "7a",
                        words = listOf(
                            DictWord("affect", "влиять", 7, "Education", "7a", false, "/əˈfekt/ (v)"),
                            DictWord("beyond", "помимо, свыше того", 7, "Education", "7a", false, "/bɪˈjɒnd/ (prep)"),
                            DictWord("complete", "заканчивать, завершать", 7, "Education", "7a", false, "/kəmˈpliːt/ (v)"),
                            DictWord("connect", "соединять(ся)", 7, "Education", "7a", false, "/kəˈnekt/ (v)"),
                            DictWord("cope (with)", "справляться", 7, "Education", "7a", false, "/kəʊp/ (v)"),
                            DictWord("deal (with)", "иметь дело с", 7, "Education", "7a", false, "/diːl/ (v)"),
                            DictWord("deny", "отрицать, отвергать", 7, "Education", "7a", false, "/dɪˈnaɪ/ (v)"),
                            DictWord("divide", "делить, разделять", 7, "Education", "7a", false, "/dɪˈvaɪd/ (v)"),
                            DictWord("download", "загружать", 7, "Education", "7a", false, "/ˌdaʊnˈləʊd/ (v)"),
                            DictWord("edit", "редактировать", 7, "Education", "7a", false, "/ˈedɪt/ (v)"),
                            DictWord("essential", "необходимый, существенный", 7, "Education", "7a", false, "/ɪˈsenʃəl/ (adj)"),
                            DictWord("extension", "продолжение", 7, "Education", "7a", false, "/ɪkˈstenʃən/ (n)"),
                            DictWord("fast-paced", "идущий быстрыми шагами, быстро развивающийся", 7, "Education", "7a", false, "/ˌfɑːst ˈpeɪst/ (adj)"),
                            DictWord("file", "файл, документ", 7, "Education", "7a", false, "/faɪl/ (n)"),
                            DictWord("gadget", "электронное устройство, прибор", 7, "Education", "7a", false, "/ˈɡædʒɪt/ (n)"),
                            DictWord("gain", "получать, приобретать", 7, "Education", "7a", false, "/ɡeɪn/ (v)"),
                            DictWord("games console", "игровая приставка", 7, "Education", "7a", false, "/ˈɡeɪmz ˌkɒnsəʊl/"),
                            DictWord("impact", "влияние", 7, "Education", "7a", false, "/ˈɪmpækt/ (n)"),
                            DictWord("install", "устанавливать", 7, "Education", "7a", false, "/ɪnˈstɔːl/ (v)"),
                            DictWord("multi-tasking", "выполнение нескольких задач одновременно", 7, "Education", "7a", false, "/ˌmʌltiˈtɑːskɪŋ/ (n)"),
                            DictWord("occasionally", "время от времени, изредка", 7, "Education", "7a", false, "/əˈkeɪʒənəli/ (adv)"),
                            DictWord("reflect", "размышлять, раздумывать", 7, "Education", "7a", false, "/rɪˈflekt/ (v)"),
                            DictWord("screen", "экран", 7, "Education", "7a", false, "/skriːn/ (n)"),
                            DictWord("simultaneously", "одновременно", 7, "Education", "7a", false, "/ˌsɪməlˈteɪniəsli/ (adv)"),
                            DictWord("stuck", "застрявший", 7, "Education", "7a", false, "/stʌk/ (adj)"),
                            DictWord("text", "писать сообщение (на мобильном телефоне)", 7, "Education", "7a", false, "/tekst/ (v)"),
                            DictWord("be fixed on", "уставиться на что-либо (о глазах)", 7, "Education", "7a", false, ""),
                            DictWord("chat online", "беседовать онлайн", 7, "Education", "7a", false, ""),
                            DictWord("come to a head", "достигнуть критической стадии", 7, "Education", "7a", false, ""),
                            DictWord("face-to-face", "с глазу на глаз, лицом к лицу", 7, "Education", "7a", false, ""),
                            DictWord("on a daily basis", "изо дня в день, повседневно", 7, "Education", "7a", false, ""),
                            DictWord("tell sb off", "отчитывать кого-либо", 7, "Education", "7a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "7b",
                        words = listOf(
                            DictWord("certificate", "аттестат", 7, "Education", "7b", false, "/səˈtɪfɪkət/ (n)"),
                            DictWord("contradict", "противоречить, опровергать", 7, "Education", "7b", false, "/ˌkɒntrəˈdɪkt/ (v)"),
                            DictWord("degree", "учёная степень", 7, "Education", "7b", false, "/dɪˈɡriː/ (n)"),
                            DictWord("graffiti", "граффити, рисунки на стенах", 7, "Education", "7b", false, "/ɡrəˈfiːti/ (n)"),
                            DictWord("mark", "ставить отметку (оценку), отмечать", 7, "Education", "7b", false, "/mɑːk/ (v)"),
                            DictWord("oral", "устный", 7, "Education", "7b", false, "/ˈɔːrəl/ (adj)"),
                            DictWord("revise", "повторять", 7, "Education", "7b", false, "/rɪˈvaɪz/ (v)"),
                            DictWord("test", "анализ; контрольная, экзамен", 7, "Education", "7b", false, "/test/ (n)"),
                            DictWord("timetable", "расписание", 7, "Education", "7b", false, "/ˈtaɪmteɪbəl/ (n)"),
                            DictWord("come up", "попадаться", 7, "Education", "7b", false, ""),
                            DictWord("entrance exam", "вступительный экзамен", 7, "Education", "7b", false, ""),
                            DictWord("let sb down", "подвести кого-либо", 7, "Education", "7b", false, ""),
                            DictWord("mess up", "провалить, испортить", 7, "Education", "7b", false, ""),
                            DictWord("report card", "табель успеваемости", 7, "Education", "7b", false, "/rɪˈpɔːt kɑːd/ (n)"),
                            DictWord("that's the spirit!", "ну и выдержка!", 7, "Education", "7b", false, ""),
                            DictWord("to retake an examination", "пересдавать экзамен", 7, "Education", "7b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "7c",
                        words = listOf(
                            DictWord("cheat", "обманывать, списывать (на экзамене)", 7, "Education", "7c", false, "/tʃiːt/ (v)"),
                            DictWord("deduction", "умозаключение, вывод", 7, "Education", "7c", false, "/dɪˈdʌkʃən/ (n)"),
                            DictWord("forbidden", "запретный, запрещённый", 7, "Education", "7c", false, "/fəˈbɪdən/ (adj)"),
                            DictWord("headmaster", "директор школы", 7, "Education", "7c", false, "/ˌhedˈmɑːstə/ (n)"),
                            DictWord("obliged", "обязанный, благодарный", 7, "Education", "7c", false, "/əˈblaɪdʒd/ (adj)"),
                            DictWord("ordinary", "обыкновенный", 7, "Education", "7c", false, "/ˈɔːdɪnəri/ (adj)"),
                            DictWord("opportunity", "возможность", 7, "Education", "7c", false, "/ˌɒpəˈtjuːnəti/ (n)"),
                            DictWord("oversleep", "проспать", 7, "Education", "7c", false, "/ˌəʊvəˈsliːp/ (irr v)"),
                            DictWord("skill", "мастерство, опыт, умение", 7, "Education", "7c", false, "/skɪl/ (n)"),
                            DictWord("wide range", "широкий ассортимент, большой выбор", 7, "Education", "7c", false, "/ˌwaɪd ˈreɪndʒ/ (n)"),
                            DictWord("attend classes", "школу", 7, "Education", "7c", false, "/school посещать уроки/"),
                            DictWord("be accepted", "быть принятым", 7, "Education", "7c", false, ""),
                            DictWord("do the washing up", "мыть посуду", 7, "Education", "7c", false, ""),
                            DictWord("performing arts", "исполнительские виды искусства", 7, "Education", "7c", false, ""),
                            DictWord("show business", "индустрия развлечений", 7, "Education", "7c", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "7d",
                        words = listOf(
                            DictWord("bark", "кора", 7, "Education", "7d", false, "/bɑːk/ (n)"),
                            DictWord("broadcast", "радио- или телепередача, программа; вести передачу, передавать в новостях, по радио", 7, "Education", "7d", false, "/ˈbrɔːdkɑːst/ (n, v)"),
                            DictWord("chipped", "наструганный, нарезанный мелкими кусочками", 7, "Education", "7d", false, "/tʃɪpt/ (adj)"),
                            DictWord("coax", "уговаривать", 7, "Education", "7d", false, "/kəʊks/ (v)"),
                            DictWord("cover", "давать репортаж", 7, "Education", "7d", false, "/ˈkʌvə/ (v)"),
                            DictWord("coverage", "репортаж", 7, "Education", "7d", false, "/ˈkʌvərɪdʒ/ (n)"),
                            DictWord("director", "режиссёр (в театре, кино)", 7, "Education", "7d", false, "/daɪˈrektə/ (n)"),
                            DictWord("drain", "осушать, откачивать воду", 7, "Education", "7d", false, "/dreɪn/ (v)"),
                            DictWord("editor", "редактор", 7, "Education", "7d", false, "/ˈedɪtə/ (n)"),
                            DictWord("host", "зд. вести радио- или телепрограмму", 7, "Education", "7d", false, "/həʊst/ (v)"),
                            DictWord("newsreader", "диктор, ведущий выпуска новостей", 7, "Education", "7d", false, "/ˈnjuːzˌriːdə/ (n)"),
                            DictWord("paper mill", "целлюлозно-бумажная фабрика", 7, "Education", "7d", false, "/ˈpeɪpə mɪl/ (n)"),
                            DictWord("presentation", "презентация, показ, представление", 7, "Education", "7d", false, "/ˌprezənˈteɪʃən/ (n)"),
                            DictWord("presenter", "ведущий", 7, "Education", "7d", false, "/prɪˈzentə/ (n)"),
                            DictWord("pressure cooker", "скороварка", 7, "Education", "7d", false, "/ˈpreʃə ˌkʊkə/ (n)"),
                            DictWord("producer", "продюсер", 7, "Education", "7d", false, "/prəˈdjuːsə/ (n)"),
                            DictWord("pulp", "бесформенная масса", 7, "Education", "7d", false, "/pʌlp/ (n)"),
                            DictWord("reporter", "репортёр", 7, "Education", "7d", false, "/rɪˈpɔːtə/ (n)"),
                            DictWord("review", "обзор", 7, "Education", "7d", false, "/rɪˈvjuː/ (n)"),
                            DictWord("restless", "возбуждённый, беспокойный", 7, "Education", "7d", false, "/ˈrestləs/ (adj)"),
                            DictWord("roam", "бродить", 7, "Education", "7d", false, "/rəʊm/ (v)"),
                            DictWord("sitcom", "комедийное шоу, комедийный сериал", 7, "Education", "7d", false, "/ˈsɪtkɒm/ (n)"),
                            DictWord("spray", "распылять", 7, "Education", "7d", false, "/spreɪ/ (v)"),
                            DictWord("breaking news", "горячие новости, экстренное сообщение", 7, "Education", "7d", false, ""),
                            DictWord("give an injection", "делать укол", 7, "Education", "7d", false, ""),
                            DictWord("on air", "в прямом эфире", 7, "Education", "7d", false, ""),
                            DictWord("on one's own", "самостоятельно", 7, "Education", "7d", false, ""),
                            DictWord("peak season", "сезон максимальной нагрузки", 7, "Education", "7d", false, ""),
                            DictWord("prime time", "лучшее эфирное время", 7, "Education", "7d", false, ""),
                            DictWord("rush hour", "час пик", 7, "Education", "7d", false, ""),
                            DictWord("sound engineer", "звукорежиссёр", 7, "Education", "7d", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "7e",
                        words = listOf(
                            DictWord("access", "доступ, возможность", 7, "Education", "7e", false, "/ˈækses/ (n)"),
                            DictWord("commute", "ежедневно ездить на работу, учёбу и обратно", 7, "Education", "7e", false, "/kəˈmjuːt/ (v)"),
                            DictWord("contrast", "сопоставлять, противопоставлять", 7, "Education", "7e", false, "/kənˈtrɑːst/ (v)"),
                            DictWord("development", "развитие, усовершенствование", 7, "Education", "7e", false, "/dɪˈveləpmənt/ (n)"),
                            DictWord("drawback", "недостаток, помеха, препятствие", 7, "Education", "7e", false, "/ˈdrɔːbæk/ (n)"),
                            DictWord("high-tech", "высокотехнологичный", 7, "Education", "7e", false, "/ˌhaɪˈtek/ (adj)"),
                            DictWord("inaccurate", "неверный, некорректный", 7, "Education", "7e", false, "/ɪnˈækjʊrət/ (adj)"),
                            DictWord("online", "онлайн, в Интернете", 7, "Education", "7e", false, "/ˈɒnlaɪn/ (adv)"),
                            DictWord("storyline", "основная сюжетная линия", 7, "Education", "7e", false, "/ˈstɔːrilaɪn/ (n)"),
                            DictWord("tool", "средство, инструмент", 7, "Education", "7e", false, "/tuːl/ (n)"),
                            DictWord("violent", "жестокий", 7, "Education", "7e", false, "/ˈvaɪələnt/ (adj)"),
                            DictWord("advantages and disadvantages", "плюсы и минусы, преимущества и недостатки", 7, "Education", "7e", false, ""),
                            DictWord("at one's own pace", "в своём темпе", 7, "Education", "7e", false, ""),
                            DictWord("bear in mind", "иметь в виду", 7, "Education", "7e", false, ""),
                            DictWord("for instance", "например, к примеру", 7, "Education", "7e", false, ""),
                            DictWord("get the most from", "получить как можно больше от", 7, "Education", "7e", false, ""),
                            DictWord("in addition", "вдобавок, к тому же", 7, "Education", "7e", false, ""),
                            DictWord("no doubt", "без сомнения", 7, "Education", "7e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "7f",
                        words = listOf(
                            DictWord("advertisement", "реклама", 7, "Education", "7f", false, "/ədˈvɜːtɪsmənt/ (n)"),
                            DictWord("announcement", "объявление, сообщение", 7, "Education", "7f", false, "/əˈnaʊnsmənt/ (n)"),
                            DictWord("bully", "задирать, издеваться", 7, "Education", "7f", false, "/ˈbʊli/ (v)"),
                            DictWord("distribute", "распределять, распространять", 7, "Education", "7f", false, "/dɪˈstrɪbjuːt/ (v)"),
                            DictWord("educate", "воспитывать, давать образование", 7, "Education", "7f", false, "/ˈedjʊkeɪt/ (v)"),
                            DictWord("hurt", "обижать, причинять боль", 7, "Education", "7f", false, "/hɜːt/ (irr v)"),
                            DictWord("instruction", "инструкция", 7, "Education", "7f", false, "/ɪnˈstrʌkʃən/ (n)"),
                            DictWord("mean", "злой", 7, "Education", "7f", false, "/miːn/ (adj)"),
                            DictWord("mood", "настроение", 7, "Education", "7f", false, "/muːd/ (n)"),
                            DictWord("resit", "пересдавать письменный экзамен", 7, "Education", "7f", false, "/ˌriːˈsɪt/ (v)"),
                            DictWord("reveal", "разоблачать, раскрывать", 7, "Education", "7f", false, "/rɪˈviːl/ (v)"),
                            DictWord("temper", "нрав, характер", 7, "Education", "7f", false, "/ˈtempə/ (n)"),
                            DictWord("tolerate", "терпеть, выносить", 7, "Education", "7f", false, "/ˈtɒləreɪt/ (v)"),
                            DictWord("unacceptable", "неприемлемый", 7, "Education", "7f", false, "/ˌʌnəkˈseptəbəl/ (adj)"),
                            DictWord("a curse or a bless", "проклятие или благо", 7, "Education", "7f", false, ""),
                            DictWord("care for", "заботиться, любить", 7, "Education", "7f", false, ""),
                            DictWord("call sb names", "обзывать, дразниться, давать прозвища", 7, "Education", "7f", false, ""),
                            DictWord("catch up with", "нагнать (упущенное), догнать", 7, "Education", "7f", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 7",
                        words = listOf(
                            DictWord("contain", "содержать, вмещать", 7, "Education", "Culture Corner 7", false, "/kənˈteɪn/ (v)"),
                            DictWord("found", "основывать (поселение, город)", 7, "Education", "Culture Corner 7", false, "/faʊnd/ (v)"),
                            DictWord("humanities", "гуманитарные науки", 7, "Education", "Culture Corner 7", false, "/hjuːˈmænətiz/ (n)"),
                            DictWord("leading", "ведущий, главный", 7, "Education", "Culture Corner 7", false, "/ˈliːdɪŋ/ (adj)"),
                            DictWord("medieval", "средневековый", 7, "Education", "Culture Corner 7", false, "/ˌmediˈiːvəl/ (adj)"),
                            DictWord("precious", "ценный, дорогой", 7, "Education", "Culture Corner 7", false, "/ˈpreʃəs/ (adj)"),
                            DictWord("prestigious", "престижный, авторитетный", 7, "Education", "Culture Corner 7", false, "/preˈstɪdʒəs/ (adj)"),
                            DictWord("survive", "выживать", 7, "Education", "Culture Corner 7", false, "/səˈvaɪv/ (v)"),
                            DictWord("wealthy", "состоятельный, богатый", 7, "Education", "Culture Corner 7", false, "/ˈwelθi/ (adj)"),
                            DictWord("be in existence", "существовать", 7, "Education", "Culture Corner 7", false, ""),
                            DictWord("graduate from", "оканчивать (высшее учебное заведение)", 7, "Education", "Culture Corner 7", false, ""),
                            DictWord("have in common", "иметь общее", 7, "Education", "Culture Corner 7", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "AC",
                        title = "Across the Curriculum: ICT",
                        words = listOf(
                            DictWord("consequence", "последствие", 7, "Education", "Across the Curriculum: ICT", false, "/ˈkɒnsɪkwəns/ (n)"),
                            DictWord("copyrighted", "охраняемый авторским правом (о книгах, песнях, фильмах)", 7, "Education", "Across the Curriculum: ICT", false, "/ˈkɒpiraɪtɪd/ (adj)"),
                            DictWord("device", "устройство", 7, "Education", "Across the Curriculum: ICT", false, "/dɪˈvaɪs/ (n)"),
                            DictWord("handle (v)", "обрабатывать (данные)", 7, "Education", "Across the Curriculum: ICT", false, "/ˈhændəl/"),
                            DictWord("hardware", "комплектующие части для компьютера", 7, "Education", "Across the Curriculum: ICT", false, "/ˈhɑːdweə/ (n)"),
                            DictWord("network", "сеть (информационная)", 7, "Education", "Across the Curriculum: ICT", false, "/ˈnetwɜːk/ (n)"),
                            DictWord("overuse", "чрезмерно использовать, злоупотреблять", 7, "Education", "Across the Curriculum: ICT", false, "/ˌəʊvəˈjuːz/ (v)"),
                            DictWord("password", "пароль", 7, "Education", "Across the Curriculum: ICT", false, "/ˈpɑːswɜːd/ (n)"),
                            DictWord("plagiarism", "плагиат, заимствование чужого", 7, "Education", "Across the Curriculum: ICT", false, "/ˈpleɪdʒərɪzəm/ (n)"),
                            DictWord("resource", "источник питания (для компьютера)", 7, "Education", "Across the Curriculum: ICT", false, "/rɪˈzɔːs/ (n)"),
                            DictWord("share", "использовать совместно, делиться", 7, "Education", "Across the Curriculum: ICT", false, "/ʃeə/ (v)"),
                            DictWord("software", "компьютерная программа, программное обеспечение", 7, "Education", "Across the Curriculum: ICT", false, "/ˈsɒftweə/ (n)"),
                            DictWord("unethical", "неэтичный", 7, "Education", "Across the Curriculum: ICT", false, "/ʌnˈeθɪkəl/ (adj)"),
                            DictWord("virus", "вирус, компьютерный вирус", 7, "Education", "Across the Curriculum: ICT", false, "/ˈvaɪərəs/ (n)"),
                            DictWord("wire", "провод, проволока", 7, "Education", "Across the Curriculum: ICT", false, "/waɪə/ (n)"),
                            DictWord("cabling system", "сеть (кабелей, проводов)", 7, "Education", "Across the Curriculum: ICT", false, ""),
                            DictWord("flow of data", "поток информации", 7, "Education", "Across the Curriculum: ICT", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 8,
                name = "Pastimes",
                sections = listOf(
                    DictSection(
                        sectionCode = "A",
                        title = "8a",
                        words = listOf(
                            DictWord("addicted (to)", "зависимый (от чего-либо), пристрастившийся", 8, "Pastimes", "8a", false, "/əˈdɪktɪd/ (adj)"),
                            DictWord("axe", "ледоруб", 8, "Pastimes", "8a", false, "/æks/ (n)"),
                            DictWord("bizarre", "причудливый, чудной, необычный", 8, "Pastimes", "8a", false, "/bɪˈzɑː/ (adj)"),
                            DictWord("board", "доска", 8, "Pastimes", "8a", false, "/bɔːd/ (n)"),
                            DictWord("bounce", "отскакивать, отпрыгивать", 8, "Pastimes", "8a", false, "/baʊns/ (v)"),
                            DictWord("bump", "ударяться, налетать", 8, "Pastimes", "8a", false, "/bʌmp/ (v)"),
                            DictWord("circle", "кружок, группа (людей)", 8, "Pastimes", "8a", false, "/ˈsɜːkəl/ (n)"),
                            DictWord("competitor", "участник состязания, соперник", 8, "Pastimes", "8a", false, "/kəmˈpetɪtə/ (n)"),
                            DictWord("discover", "обнаруживать, открывать", 8, "Pastimes", "8a", false, "/dɪˈskʌvə/ (v)"),
                            DictWord("dive", "погружаться с аквалангом, нырять", 8, "Pastimes", "8a", false, "/daɪv/ (v)"),
                            DictWord("entrant", "участник соревнований", 8, "Pastimes", "8a", false, "/ˈentrənt/ (n)"),
                            DictWord("equipment", "оборудование, снаряжение", 8, "Pastimes", "8a", false, "/ɪˈkwɪpmənt/ (n)"),
                            DictWord("fasten", "застёгивать, пристёгивать", 8, "Pastimes", "8a", false, "/ˈfɑːsən/ (v)"),
                            DictWord("flippers", "ласты", 8, "Pastimes", "8a", false, "/ˈflɪpəz/ (n)"),
                            DictWord("goal", "ворота, гол", 8, "Pastimes", "8a", false, "/ɡəʊl/ (n)"),
                            DictWord("hill", "холм, возвышенность", 8, "Pastimes", "8a", false, "/hɪl/ (n)"),
                            DictWord("inflatable", "надувной", 8, "Pastimes", "8a", false, "/ɪnˈfleɪtəbəl/ (adj)"),
                            DictWord("invent", "изобретать", 8, "Pastimes", "8a", false, "/ɪnˈvent/ (v)"),
                            DictWord("involve", "включать в себя, подразумевать; вовлекать", 8, "Pastimes", "8a", false, "/ɪnˈvɒlv/ (v)"),
                            DictWord("knock", "удар, столкновение, толчок", 8, "Pastimes", "8a", false, "/nɒk/ (n)"),
                            DictWord("mountaineering", "альпинизм", 8, "Pastimes", "8a", false, "/ˌmaʊntɪˈnɪərɪŋ/ (n)"),
                            DictWord("opposing", "противостоящий", 8, "Pastimes", "8a", false, "/əˈpəʊzɪŋ/ (adj)"),
                            DictWord("originate", "брать начало, происходить", 8, "Pastimes", "8a", false, "/əˈrɪdʒɪneɪt/ (v)"),
                            DictWord("paragliding", "парапланеризм, полёты на параплане", 8, "Pastimes", "8a", false, "/ˈpærəˌɡlaɪdɪŋ/ (n)"),
                            DictWord("pastime", "приятное времяпрепровождение, занятие, хобби", 8, "Pastimes", "8a", false, "/ˈpɑːstaɪm/ (n)"),
                            DictWord("puck", "шайба", 8, "Pastimes", "8a", false, "/pʌk/ (n)"),
                            DictWord("roll", "катиться", 8, "Pastimes", "8a", false, "/rəʊl/ (v)"),
                            DictWord("rope", "канат, верёвка", 8, "Pastimes", "8a", false, "/rəʊp/ (n)"),
                            DictWord("sandboarding", "катание на доске по песку", 8, "Pastimes", "8a", false, "/ˈsændbɔːdɪŋ/ (n)"),
                            DictWord("skilled", "опытный, умелый, квалифицированный", 8, "Pastimes", "8a", false, "/skɪld/ (adj)"),
                            DictWord("skydiving", "затяжные прыжки с парашютом", 8, "Pastimes", "8a", false, "/ˈskaɪdaɪvɪŋ/ (n)"),
                            DictWord("slide", "скользить", 8, "Pastimes", "8a", false, "/slaɪd/ (irr v)"),
                            DictWord("slip", "поскользнуться, скользить", 8, "Pastimes", "8a", false, "/slɪp/ (v)"),
                            DictWord("snorkel", "дыхательная трубка для подводного плавания", 8, "Pastimes", "8a", false, "/ˈsnɔːkəl/ (n)"),
                            DictWord("snowboarding", "сноубординг", 8, "Pastimes", "8a", false, "/ˈsnəʊbɔːdɪŋ/ (n)"),
                            DictWord("splash", "брызгаться, плескаться", 8, "Pastimes", "8a", false, "/splæʃ/ (v)"),
                            DictWord("steep", "крутой (о дорогах, холмах, склонах)", 8, "Pastimes", "8a", false, "/stiːp/ (adj)"),
                            DictWord("strap", "скреплять ремнями, привязывать", 8, "Pastimes", "8a", false, "/stræp/ (v)"),
                            DictWord("swing", "качать(ся), размахивать", 8, "Pastimes", "8a", false, "/swɪŋ/ (irr v)"),
                            DictWord("technique", "техника, способ", 8, "Pastimes", "8a", false, "/tekˈniːk/ (n)"),
                            DictWord("unlike", "не такой, отличающийся, в отличие от", 8, "Pastimes", "8a", false, "/ʌnˈlaɪk/ (adj, prep)"),
                            DictWord("waterfall", "водопад", 8, "Pastimes", "8a", false, "/ˈwɔːtəfɔːl/ (n)"),
                            DictWord("weightless", "невесомый", 8, "Pastimes", "8a", false, "/ˈweɪtləs/ (adj)"),
                            DictWord("whizz", "быстро двигаться; кружиться, рассекая воздух", 8, "Pastimes", "8a", false, "/wɪz/ (v)"),
                            DictWord("zorbing", "зорбинг (спуск со склонов внутри прозрачного двухслойного шара)", 8, "Pastimes", "8a", false, "/ˈzɔːbɪŋ/ (n)"),
                            DictWord("base jumping", "бейс-джампинг, прыжки с парашютом с высоких объектов со специальным оборудованием", 8, "Pastimes", "8a", false, ""),
                            DictWord("ice climbing", "ледолазание", 8, "Pastimes", "8a", false, ""),
                            DictWord("pull oneself up on smth", "подтянуться, опираясь на что-либо", 8, "Pastimes", "8a", false, ""),
                            DictWord("rock climbing", "скалолазание", 8, "Pastimes", "8a", false, ""),
                            DictWord("sand dune", "песчаная дюна, бархан", 8, "Pastimes", "8a", false, ""),
                            DictWord("spectator sport", "зрелищный вид спорта", 8, "Pastimes", "8a", false, ""),
                            DictWord("speed freak", "любитель быстрой езды", 8, "Pastimes", "8a", false, ""),
                            DictWord("sport event", "спортивное событие", 8, "Pastimes", "8a", false, ""),
                            DictWord("take part in", "принимать участие в", 8, "Pastimes", "8a", false, ""),
                            DictWord("work out", "отрабатывать, улучшать, тренироваться", 8, "Pastimes", "8a", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "8b",
                        words = listOf(
                            DictWord("aerobics", "аэробика", 8, "Pastimes", "8b", false, "/eəˈrəʊbɪks/ (n pl)"),
                            DictWord("assembly hall", "актовый зал", 8, "Pastimes", "8b", false, "/əˈsembli hɔːl/ (n)"),
                            DictWord("athletics", "атлетика", 8, "Pastimes", "8b", false, "/æθˈletɪks/ (n pl)"),
                            DictWord("audible", "слышный, слышимый", 8, "Pastimes", "8b", false, "/ˈɔːdɪbəl/ (adj)"),
                            DictWord("court", "корт", 8, "Pastimes", "8b", false, "/kɔːt/ (n)"),
                            DictWord("cricket", "крикет", 8, "Pastimes", "8b", false, "/ˈkrɪkɪt/ (n)"),
                            DictWord("experience", "опыт", 8, "Pastimes", "8b", false, "/ɪkˈspɪəriəns/ (n)"),
                            DictWord("flat", "невыразительный, однообразный; плоский, ровный", 8, "Pastimes", "8b", false, "/flæt/ (adj)"),
                            DictWord("gate", "ворота", 8, "Pastimes", "8b", false, "/ɡeɪt/ (n)"),
                            DictWord("gymnastics", "гимнастика", 8, "Pastimes", "8b", false, "/dʒɪmˈnæstɪks/ (n pl)"),
                            DictWord("hesitant", "колеблющийся, сомневающийся", 8, "Pastimes", "8b", false, "/ˈhezɪtənt/ (adj)"),
                            DictWord("high jump", "прыжки в высоту", 8, "Pastimes", "8b", false, "/ˈhaɪ dʒʌmp/ (n)"),
                            DictWord("hurdles", "бег с препятствиями", 8, "Pastimes", "8b", false, "/ˈhɜːdəlz/ (n)"),
                            DictWord("indistinct", "невнятный, неотчётливый", 8, "Pastimes", "8b", false, "/ˌɪndɪˈstɪŋkt/ (adj)"),
                            DictWord("inter-school", "межшкольный", 8, "Pastimes", "8b", false, "/ˌɪntəˈskuːl/ (adj)"),
                            DictWord("javelin throwing", "метание копья", 8, "Pastimes", "8b", false, "/ˈdʒævlɪn ˌθrəʊɪŋ/ (n)"),
                            DictWord("jerky", "тряский, двигающийся резкими толчками", 8, "Pastimes", "8b", false, "/ˈdʒɜːki/ (adj)"),
                            DictWord("jogging", "бег трусцой", 8, "Pastimes", "8b", false, "/ˈdʒɒɡɪŋ/ (n)"),
                            DictWord("karate", "каратэ", 8, "Pastimes", "8b", false, "/kəˈrɑːti/ (n)"),
                            DictWord("long jump", "прыжки в длину", 8, "Pastimes", "8b", false, "/ˈlɒŋ dʒʌmp/ (n)"),
                            DictWord("lovely", "красивый, прекрасный, очаровательный", 8, "Pastimes", "8b", false, "/ˈlʌvli/ (adj)"),
                            DictWord("monotonous", "монотонный, унылый", 8, "Pastimes", "8b", false, "/məˈnɒtənəs/ (adj)"),
                            DictWord("mumble", "бормотать", 8, "Pastimes", "8b", false, "/ˈmʌmbəl/ (v)"),
                            DictWord("noticeboard", "доска объявлений", 8, "Pastimes", "8b", false, "/ˈnəʊtɪsbɔːd/ (n)"),
                            DictWord("racquet", "ракетка (для игры в теннис, бадминтон)", 8, "Pastimes", "8b", false, "/ˈrækɪt/ (n)"),
                            DictWord("rhythm", "ритм", 8, "Pastimes", "8b", false, "/ˈrɪðəm/ (n)"),
                            DictWord("rugby", "рэгби", 8, "Pastimes", "8b", false, "/ˈrʌɡbi/ (n)"),
                            DictWord("scuba diving", "плавание под водой с аквалангом или спецоборудованием", 8, "Pastimes", "8b", false, "/ˈskuːbə ˌdaɪvɪŋ/ (n)"),
                            DictWord("spare", "запасной", 8, "Pastimes", "8b", false, "/speə/ (adj)"),
                            DictWord("squash", "сквош", 8, "Pastimes", "8b", false, "/skwɒʃ/ (n)"),
                            DictWord("trainers", "кроссовки", 8, "Pastimes", "8b", false, "/ˈtreɪnəz/ (n pl)"),
                            DictWord("water polo", "водное поло", 8, "Pastimes", "8b", false, "/ˈwɔːtə ˌpəʊləʊ/ (n)"),
                            DictWord("wonder", "интересоваться, желать узнать", 8, "Pastimes", "8b", false, "/ˈwʌndə/ (v)"),
                            DictWord("free refreshments", "бесплатные закуски", 8, "Pastimes", "8b", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "8c",
                        words = listOf(
                            DictWord("boil", "кипеть (о жидкостях)", 8, "Pastimes", "8c", false, "/bɔɪl/ (v)"),
                            DictWord("cup", "кубок", 8, "Pastimes", "8c", false, "/kʌp/ (n)"),
                            DictWord("drop", "ронять", 8, "Pastimes", "8c", false, "/drɒp/ (v)"),
                            DictWord("exhibition", "выставка", 8, "Pastimes", "8c", false, "/ˌeksɪˈbɪʃən/ (n)"),
                            DictWord("expand", "расширять, увеличивать", 8, "Pastimes", "8c", false, "/ɪkˈspænd/ (v)"),
                            DictWord("fix", "чинить, устанавливать, ремонтировать", 8, "Pastimes", "8c", false, "/fɪks/ (v)"),
                            DictWord("general truth", "общеизвестная истина", 8, "Pastimes", "8c", false, "/ˌdʒenərəl ˈtruːθ/"),
                            DictWord("imaginary", "воображаемый", 8, "Pastimes", "8c", false, "/ɪˈmædʒɪnəri/ (adj)"),
                            DictWord("iron", "железо", 8, "Pastimes", "8c", false, "/ˈaɪən/ (n)"),
                            DictWord("reservation", "предварительный заказ", 8, "Pastimes", "8c", false, "/ˌrezəˈveɪʃən/ (n)"),
                            DictWord("rust", "ржаветь (о металлах)", 8, "Pastimes", "8c", false, "/rʌst/ (v)"),
                            DictWord("splash", "всплеск", 8, "Pastimes", "8c", false, "/splæʃ/ (n)"),
                            DictWord("steam", "пар", 8, "Pastimes", "8c", false, "/stiːm/ (n)"),
                            DictWord("tidy", "чистый, аккуратный; убираться, наводить порядок", 8, "Pastimes", "8c", false, "/ˈtaɪdi/ (adj, v)"),
                            DictWord("at least", "во всяком случае, по крайней мере", 8, "Pastimes", "8c", false, ""),
                            DictWord("be in the mood", "быть в настроении", 8, "Pastimes", "8c", false, ""),
                            DictWord("chain story", "рассказ по цепочке", 8, "Pastimes", "8c", false, ""),
                            DictWord("cut off", "выключать, отрезать", 8, "Pastimes", "8c", false, ""),
                            DictWord("It depends.", "Всё зависит от обстоятельств. Бывает по-разному.", 8, "Pastimes", "8c", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "8d",
                        words = listOf(
                            DictWord("amazed", "изумлённый", 8, "Pastimes", "8d", false, "/əˈmeɪzd/ (adj)"),
                            DictWord("bat", "бита (в спортивных играх)", 8, "Pastimes", "8d", false, "/bæt/ (n)"),
                            DictWord("beat", "побить (рекорд/счёт в соревнованиях), победить", 8, "Pastimes", "8d", false, "/biːt/ (irr v)"),
                            DictWord("billion", "миллиард", 8, "Pastimes", "8d", false, "/ˈbɪljən/ (n)"),
                            DictWord("club", "клюшка (для гольфа)", 8, "Pastimes", "8d", false, "/klʌb/ (n)"),
                            DictWord("competitor", "соперник, конкурент, участник состязания", 8, "Pastimes", "8d", false, "/kəmˈpetɪtə/ (n)"),
                            DictWord("course", "скаковой круг, поле (для игры гольф)", 8, "Pastimes", "8d", false, "/kɔːs/ (n)"),
                            DictWord("create", "создавать", 8, "Pastimes", "8d", false, "/kriˈeɪt/ (v)"),
                            DictWord("defeat", "нанести поражение", 8, "Pastimes", "8d", false, "/dɪˈfiːt/ (v)"),
                            DictWord("fan", "болельщик, фанат", 8, "Pastimes", "8d", false, "/fæn/ (n)"),
                            DictWord("gain", "получать, приобретать, наращивать", 8, "Pastimes", "8d", false, "/ɡeɪn/ (v)"),
                            DictWord("helmet", "шлем", 8, "Pastimes", "8d", false, "/ˈhelmɪt/ (n)"),
                            DictWord("nil", "ноль", 8, "Pastimes", "8d", false, "/nɪl/ (n)"),
                            DictWord("official", "должностное лицо", 8, "Pastimes", "8d", false, "/əˈfɪʃəl/ (n)"),
                            DictWord("pitch", "игровая (спортивная) площадка", 8, "Pastimes", "8d", false, "/pɪtʃ/ (n)"),
                            DictWord("record", "рекорд", 8, "Pastimes", "8d", false, "/ˈrekɔːd/ (n)"),
                            DictWord("result", "результат", 8, "Pastimes", "8d", false, "/rɪˈzʌlt/ (n)"),
                            DictWord("score", "забивать", 8, "Pastimes", "8d", false, "/skɔː/ (v)"),
                            DictWord("spectator", "зритель, посетитель (стадиона)", 8, "Pastimes", "8d", false, "/spekˈteɪtə/ (n)"),
                            DictWord("tournament", "соревнование, турнир", 8, "Pastimes", "8d", false, "/ˈtʊənəmənt/ (n)"),
                            DictWord("win", "победить, выигрывать", 8, "Pastimes", "8d", false, "/wɪn/ (irr v)"),
                            DictWord("be fed up", "пресытиться, быть сытым по горло", 8, "Pastimes", "8d", false, ""),
                            DictWord("be saved by the bell", "быть спасённым в последний момент", 8, "Pastimes", "8d", false, "(idiom)"),
                            DictWord("call a meeting", "созывать собрание", 8, "Pastimes", "8d", false, ""),
                            DictWord("come up with", "предложить", 8, "Pastimes", "8d", false, ""),
                            DictWord("get the ball rolling", "сдвинуться с мёртвой точки", 8, "Pastimes", "8d", false, "(idiom)"),
                            DictWord("host team", "хозяева поля", 8, "Pastimes", "8d", false, ""),
                            DictWord("send sb off", "удалить с поля, оштрафовать за нарушение", 8, "Pastimes", "8d", false, ""),
                            DictWord("the ball is in sb's court", "чья-то очередь делать что-то", 8, "Pastimes", "8d", false, "(idiom)"),
                            DictWord("to lose a game", "проиграть игру", 8, "Pastimes", "8d", false, ""),
                            DictWord("top scorer", "лучший бомбардир", 8, "Pastimes", "8d", false, ""),
                            DictWord("throw in the towel", "признать себя побеждённым, сдаться", 8, "Pastimes", "8d", false, "(idiom)"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "8e",
                        words = listOf(
                            DictWord("accept", "принимать", 8, "Pastimes", "8e", false, "/əkˈsept/ (v)"),
                            DictWord("advanced", "продвинутый, усложнённый", 8, "Pastimes", "8e", false, "/ədˈvɑːnst/ (adj)"),
                            DictWord("annual", "ежегодный", 8, "Pastimes", "8e", false, "/ˈænjuəl/ (adj)"),
                            DictWord("apology", "извинение", 8, "Pastimes", "8e", false, "/əˈpɒlədʒi/ (n)"),
                            DictWord("application form", "анкета, регистрационная форма, бланк заявления", 8, "Pastimes", "8e", false, "/ˌæplɪˈkeɪʃən fɔːm/"),
                            DictWord("apply (for)", "подавать заявление (на), просить (о)", 8, "Pastimes", "8e", false, "/əˈplaɪ/ (v)"),
                            DictWord("asthma", "астма", 8, "Pastimes", "8e", false, "/ˈæsmə/ (n)"),
                            DictWord("basic", "основной", 8, "Pastimes", "8e", false, "/ˈbeɪsɪk/ (adj)"),
                            DictWord("beginner", "новичок, начинающий", 8, "Pastimes", "8e", false, "/bɪˈɡɪnə/ (n)"),
                            DictWord("certificate", "свидетельство, сертификат, удостоверение", 8, "Pastimes", "8e", false, "/səˈtɪfɪkət/ (n)"),
                            DictWord("certification", "выдача свидетельства, удостоверения, сертификация", 8, "Pastimes", "8e", false, "/ˌsɜːtɪfɪˈkeɪʃən/ (n)"),
                            DictWord("depend on", "зависеть от", 8, "Pastimes", "8e", false, "/dɪˈpend ɒn/ (v)"),
                            DictWord("eyesight", "зрение", 8, "Pastimes", "8e", false, "/ˈaɪsaɪt/ (n)"),
                            DictWord("fee", "плата", 8, "Pastimes", "8e", false, "/fiː/ (n)"),
                            DictWord("guidance", "руководство", 8, "Pastimes", "8e", false, "/ˈɡaɪdəns/ (n)"),
                            DictWord("include", "включать", 8, "Pastimes", "8e", false, "/ɪnˈkluːd/ (v)"),
                            DictWord("level", "уровень", 8, "Pastimes", "8e", false, "/ˈlevəl/ (n)"),
                            DictWord("membership", "членство (в клубе)", 8, "Pastimes", "8e", false, "/ˈmembəʃɪp/ (n)"),
                            DictWord("outing", "загородная прогулка, экскурсия", 8, "Pastimes", "8e", false, "/ˈaʊtɪŋ/ (n)"),
                            DictWord("postcode", "почтовый индекс", 8, "Pastimes", "8e", false, "/ˈpəʊstkəʊd/ (n)"),
                            DictWord("request", "просьба, запрос, просить, запрашивать", 8, "Pastimes", "8e", false, "/rɪˈkwest/ (n, v)"),
                            DictWord("session", "период, сессия, совещание", 8, "Pastimes", "8e", false, "/ˈseʃən/ (n)"),
                            DictWord("subscription", "подписка, членский взнос", 8, "Pastimes", "8e", false, "/səbˈskrɪpʃən/ (n)"),
                            DictWord("superb", "превосходный", 8, "Pastimes", "8e", false, "/suːˈpɜːb/ (adj)"),
                            DictWord("surname", "фамилия", 8, "Pastimes", "8e", false, "/ˈsɜːneɪm/ (n)"),
                            DictWord("timetable", "расписание", 8, "Pastimes", "8e", false, "/ˈtaɪmteɪbəl/ (n)"),
                            DictWord("transactional letter", "ответное письмо", 8, "Pastimes", "8e", false, "/trænˈzækʃənəl ˌletə/ (n)"),
                            DictWord("trainer", "тренер", 8, "Pastimes", "8e", false, "/ˈtreɪnə/ (n)"),
                            DictWord("be crazy about", "быть помешанным на чём-либо", 8, "Pastimes", "8e", false, ""),
                            DictWord("emergency contact number", "телефон для экстренных случаев", 8, "Pastimes", "8e", false, ""),
                            DictWord("tick as appropriate", "поставить галочку, сделав выбор", 8, "Pastimes", "8e", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "8f",
                        words = listOf(
                            DictWord("coach", "тренер", 8, "Pastimes", "8f", false, "/kəʊtʃ/ (n)"),
                            DictWord("insecure", "небезопасный, ненадёжный", 8, "Pastimes", "8f", false, "/ˌɪnsɪˈkjʊə/ (adj)"),
                            DictWord("instructor", "инструктор", 8, "Pastimes", "8f", false, "/ɪnˈstrʌktə/ (n)"),
                            DictWord("junk food", "еда всухомятку, неполноценная пища", 8, "Pastimes", "8f", false, "/ˈdʒʌŋk fuːd/ (n)"),
                            DictWord("league", "лига", 8, "Pastimes", "8f", false, "/liːɡ/ (n)"),
                            DictWord("section", "часть", 8, "Pastimes", "8f", false, "/ˈsekʃən/ (n)"),
                            DictWord("tracksuit", "спортивный костюм", 8, "Pastimes", "8f", false, "/ˈtræksuːt/ (n)"),
                            DictWord("upset", "расстроенный, огорчённый", 8, "Pastimes", "8f", false, "/ʌpˈset/ (adj)"),
                            DictWord("weekday", "будний день", 8, "Pastimes", "8f", false, "/ˈwiːkdeɪ/ (n)"),
                            DictWord("either ... or", "или... или", 8, "Pastimes", "8f", false, ""),
                            DictWord("make no difference", "не иметь никакого значения", 8, "Pastimes", "8f", false, ""),
                            DictWord("neither ... nor", "ни... ни", 8, "Pastimes", "8f", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CC",
                        title = "Culture Corner 8",
                        words = listOf(
                            DictWord("ban", "запрещение, запрет; налагать запрет, запрещать", 8, "Pastimes", "Culture Corner 8", false, "/bæn/ (n, v)"),
                            DictWord("bouncer", "вышибала", 8, "Pastimes", "Culture Corner 8", false, "/ˈbaʊnsə/ (n)"),
                            DictWord("competitor", "участник состязания", 8, "Pastimes", "Culture Corner 8", false, "/kəmˈpetɪtə/ (n)"),
                            DictWord("cowhide", "коровья шкура", 8, "Pastimes", "Culture Corner 8", false, "/ˈkaʊhaɪd/ (n)"),
                            DictWord("create", "создавать, придумывать", 8, "Pastimes", "Culture Corner 8", false, "/kriˈeɪt/ (v)"),
                            DictWord("despite", "несмотря на", 8, "Pastimes", "Culture Corner 8", false, "/dɪˈspaɪt/ (prep)"),
                            DictWord("devote", "посвящать", 8, "Pastimes", "Culture Corner 8", false, "/dɪˈvəʊt/ (v)"),
                            DictWord("drop", "ронять, сбрасывать", 8, "Pastimes", "Culture Corner 8", false, "/drɒp/ (v)"),
                            DictWord("ensure", "гарантировать", 8, "Pastimes", "Culture Corner 8", false, "/ɪnˈʃʊə/ (v)"),
                            DictWord("fear", "страх, боязнь; бояться", 8, "Pastimes", "Culture Corner 8", false, "/fɪə/ (n, v)"),
                            DictWord("fixture", "спортивное мероприятие, игра (особенно в крикет, футбол, теннис и т. д.)", 8, "Pastimes", "Culture Corner 8", false, "/ˈfɪkstʃə/ (n)"),
                            DictWord("glove", "перчатка", 8, "Pastimes", "Culture Corner 8", false, "/ɡlʌv/ (n)"),
                            DictWord("injury", "травма, рана", 8, "Pastimes", "Culture Corner 8", false, "/ˈɪndʒəri/ (n)"),
                            DictWord("mascot", "талисман", 8, "Pastimes", "Culture Corner 8", false, "/ˈmæskɒt/ (n)"),
                            DictWord("no matter", "не важно, не имеет значения", 8, "Pastimes", "Culture Corner 8", false, "/ˌnəʊ ˈmætə/"),
                            DictWord("opponent", "противник", 8, "Pastimes", "Culture Corner 8", false, "/əˈpəʊnənt/ (n)"),
                            DictWord("patch", "участок поля", 8, "Pastimes", "Culture Corner 8", false, "/pætʃ/ (n)"),
                            DictWord("punish", "наказывать", 8, "Pastimes", "Culture Corner 8", false, "/ˈpʌnɪʃ/ (v)"),
                            DictWord("rival", "соперник, конкурент", 8, "Pastimes", "Culture Corner 8", false, "/ˈraɪvəl/ (n)"),
                            DictWord("rule", "правило", 8, "Pastimes", "Culture Corner 8", false, "/ruːl/ (n)"),
                            DictWord("season", "сезон", 8, "Pastimes", "Culture Corner 8", false, "/ˈsiːzən/ (n)"),
                            DictWord("sprinkle", "окроплять", 8, "Pastimes", "Culture Corner 8", false, "/ˈsprɪŋkəl/ (v)"),
                            DictWord("strike", "бить, ударять", 8, "Pastimes", "Culture Corner 8", false, "/straɪk/ (irr v)"),
                            DictWord("surface", "поверхность", 8, "Pastimes", "Culture Corner 8", false, "/ˈsɜːfɪs/ (n)"),
                            DictWord("trophy", "трофей, приз (награда за победу)", 8, "Pastimes", "Culture Corner 8", false, "/ˈtrəʊfi/ (n)"),
                            DictWord("umpire", "судья, арбитр (в крикете, теннисе и т. д.)", 8, "Pastimes", "Culture Corner 8", false, "/ˈʌmpaɪə/ (n)"),
                            DictWord("various", "различный, разный, разнообразный", 8, "Pastimes", "Culture Corner 8", false, "/ˈveəriəs/ (adj)"),
                            DictWord("wicket", "калитка, воротца (в крикете)", 8, "Pastimes", "Culture Corner 8", false, "/ˈwɪkɪt/ (n)"),
                            DictWord("aim at", "направлять, целиться в", 8, "Pastimes", "Culture Corner 8", false, ""),
                            DictWord("at all costs", "любой ценой", 8, "Pastimes", "Culture Corner 8", false, ""),
                            DictWord("catch on", "стать популярным", 8, "Pastimes", "Culture Corner 8", false, ""),
                            DictWord("come alive", "оживать", 8, "Pastimes", "Culture Corner 8", false, ""),
                            DictWord("for instance", "например", 8, "Pastimes", "Culture Corner 8", false, ""),
                            DictWord("get hooked", "увлечься, пристраститься", 8, "Pastimes", "Culture Corner 8", false, ""),
                            DictWord("take a look", "посмотреть", 8, "Pastimes", "Culture Corner 8", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "GG",
                        title = "Going Green 8",
                        words = listOf(
                            DictWord("advantage", "преимущество", 8, "Pastimes", "Going Green 8", false, "/ədˈvɑːntɪdʒ/ (n)"),
                            DictWord("ancient", "древний", 8, "Pastimes", "Going Green 8", false, "/ˈeɪnʃənt/ (adj)"),
                            DictWord("appeal", "притягивать, привлекать, интересовать", 8, "Pastimes", "Going Green 8", false, "/əˈpiːl/ (v)"),
                            DictWord("audience", "зрители", 8, "Pastimes", "Going Green 8", false, "/ˈɔːdiəns/ (n)"),
                            DictWord("attract", "привлекать, притягивать", 8, "Pastimes", "Going Green 8", false, "/əˈtrækt/ (v)"),
                            DictWord("bank", "берег", 8, "Pastimes", "Going Green 8", false, "/bæŋk/ (n)"),
                            DictWord("board", "доска", 8, "Pastimes", "Going Green 8", false, "/bɔːd/ (n)"),
                            DictWord("current", "течение", 8, "Pastimes", "Going Green 8", false, "/ˈkʌrənt/ (n)"),
                            DictWord("damage", "наносить ущерб", 8, "Pastimes", "Going Green 8", false, "/ˈdæmɪdʒ/ (v)"),
                            DictWord("depend", "зависеть", 8, "Pastimes", "Going Green 8", false, "/dɪˈpend/ (v)"),
                            DictWord("display", "выставка, показ", 8, "Pastimes", "Going Green 8", false, "/dɪˈspleɪ/ (n)"),
                            DictWord("distance", "дистанция", 8, "Pastimes", "Going Green 8", false, "/ˈdɪstəns/ (n)"),
                            DictWord("downwards", "вниз", 8, "Pastimes", "Going Green 8", false, "/ˈdaʊnwədz/ (adv)"),
                            DictWord("drown", "утонуть", 8, "Pastimes", "Going Green 8", false, "/draʊn/ (v)"),
                            DictWord("float", "держаться на поверхности", 8, "Pastimes", "Going Green 8", false, "/fləʊt/ (v)"),
                            DictWord("gravity", "гравитация, сила тяжести", 8, "Pastimes", "Going Green 8", false, "/ˈɡrævɪti/ (n)"),
                            DictWord("huge", "огромный", 8, "Pastimes", "Going Green 8", false, "/hjuːdʒ/ (adj)"),
                            DictWord("imagine", "представлять", 8, "Pastimes", "Going Green 8", false, "/ɪˈmædʒɪn/ (v)"),
                            DictWord("invent", "изобретать", 8, "Pastimes", "Going Green 8", false, "/ɪnˈvent/ (v)"),
                            DictWord("mass", "масса", 8, "Pastimes", "Going Green 8", false, "/mæs/ (n)"),
                            DictWord("movement", "движение", 8, "Pastimes", "Going Green 8", false, "/ˈmuːvmənt/ (n)"),
                            DictWord("nature", "природа", 8, "Pastimes", "Going Green 8", false, "/ˈneɪtʃə/ (n)"),
                            DictWord("notice", "замечать", 8, "Pastimes", "Going Green 8", false, "/ˈnəʊtɪs/ (v)"),
                            DictWord("occasion", "повод, событие, случай", 8, "Pastimes", "Going Green 8", false, "/əˈkeɪʒən/ (n)"),
                            DictWord("ocean", "океан", 8, "Pastimes", "Going Green 8", false, "/ˈəʊʃən/ (n)"),
                            DictWord("offer", "предлагать", 8, "Pastimes", "Going Green 8", false, "/ˈɒfə/ (v)"),
                            DictWord("popular", "популярный", 8, "Pastimes", "Going Green 8", false, "/ˈpɒpjʊlə/ (adj)"),
                            DictWord("power", "сила, мощь", 8, "Pastimes", "Going Green 8", false, "/paʊə/ (n)"),
                            DictWord("pull", "тянуть", 8, "Pastimes", "Going Green 8", false, "/pʊl/ (v)"),
                            DictWord("require", "требовать", 8, "Pastimes", "Going Green 8", false, "/rɪˈkwaɪə/ (v)"),
                            DictWord("respect", "уважать", 8, "Pastimes", "Going Green 8", false, "/rɪˈspekt/ (v)"),
                            DictWord("rewarding", "дающий удовлетворение", 8, "Pastimes", "Going Green 8", false, "/rɪˈwɔːdɪŋ/ (adj)"),
                            DictWord("ride", "кататься, ехать верхом", 8, "Pastimes", "Going Green 8", false, "/raɪd/ (irr v)"),
                            DictWord("safety", "безопасность", 8, "Pastimes", "Going Green 8", false, "/ˈseɪfti/ (n)"),
                            DictWord("score", "получать очки", 8, "Pastimes", "Going Green 8", false, "/skɔː/ (v)"),
                            DictWord("sense", "ощущение", 8, "Pastimes", "Going Green 8", false, "/sens/ (n)"),
                            DictWord("shore", "берег", 8, "Pastimes", "Going Green 8", false, "/ʃɔː/ (n)"),
                            DictWord("strength", "сила", 8, "Pastimes", "Going Green 8", false, "/streŋθ/ (n)"),
                            DictWord("surface", "поверхность", 8, "Pastimes", "Going Green 8", false, "/ˈsɜːfɪs/ (n)"),
                            DictWord("surfboard", "доска для серфинга", 8, "Pastimes", "Going Green 8", false, "/ˈsɜːfbɔːd/ (n)"),
                            DictWord("surfer", "серфер", 8, "Pastimes", "Going Green 8", false, "/ˈsɜːfə/ (n)"),
                            DictWord("surfing", "серфинг", 8, "Pastimes", "Going Green 8", false, "/ˈsɜːfɪŋ/ (n)"),
                            DictWord("tide", "прилив и отлив", 8, "Pastimes", "Going Green 8", false, "/taɪd/ (n)"),
                            DictWord("total", "полный", 8, "Pastimes", "Going Green 8", false, "/ˈtəʊtəl/ (adj)"),
                            DictWord("tropical", "тропический", 8, "Pastimes", "Going Green 8", false, "/ˈtrɒpɪkəl/ (adj)"),
                            DictWord("upset", "расстраивать", 8, "Pastimes", "Going Green 8", false, "/ʌpˈset/ (v)"),
                            DictWord("victim", "жертва", 8, "Pastimes", "Going Green 8", false, "/ˈvɪktɪm/ (n)"),
                            DictWord("warn", "предупреждать", 8, "Pastimes", "Going Green 8", false, "/wɔːn/ (v)"),
                            DictWord("wave", "волна", 8, "Pastimes", "Going Green 8", false, "/weɪv/ (n)"),
                            DictWord("wide", "широкий", 8, "Pastimes", "Going Green 8", false, "/waɪd/ (adj)"),
                            DictWord("attract attention", "привлекать внимание", 8, "Pastimes", "Going Green 8", false, ""),
                            DictWord("at the end of", "в конце (чего-либо)", 8, "Pastimes", "Going Green 8", false, ""),
                            DictWord("fall off", "падать с...", 8, "Pastimes", "Going Green 8", false, ""),
                            DictWord("in fact", "фактически", 8, "Pastimes", "Going Green 8", false, ""),
                            DictWord("take a look", "посмотреть", 8, "Pastimes", "Going Green 8", false, ""),
                        )
                    ),
                )
            ),
            DictModule(
                number = 9,
                name = "Appendix 1: Phrasal Verbs",
                sections = listOf(
                    DictSection(
                        sectionCode = "BRING",
                        title = "Phrasal Verb: bring",
                        words = listOf(
                            DictWord("bring about", "осуществлять, вызывать (перемены)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: bring", false, ""),
                            DictWord("bring back", "вспоминать, возвращать в память", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: bring", false, ""),
                            DictWord("bring out", "выпускать в продажу (новую книгу, новый музыкальный альбом)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: bring", false, ""),
                            DictWord("bring round", "1) приводить в сознание 2) убеждать, заставлять изменить своё мнение", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: bring", false, ""),
                            DictWord("bring up", "воспитывать, растить (ребёнка)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: bring", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "CALL",
                        title = "Phrasal Verb: call",
                        words = listOf(
                            DictWord("call for", "звать, требовать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: call", false, ""),
                            DictWord("call in", "заходить, навещать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: call", false, ""),
                            DictWord("call off", "отменять", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: call", false, ""),
                            DictWord("call on", "заходить, навестить кого-либо", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: call", false, ""),
                            DictWord("call out", "вызывать, приглашать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: call", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "COME",
                        title = "Phrasal Verb: come",
                        words = listOf(
                            DictWord("come across", "наталкиваться (на кого-либо/что-либо), случайно встретить", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: come", false, ""),
                            DictWord("come down with", "заболевать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: come", false, ""),
                            DictWord("come out", "выходить в свет (о книгах, альбомах, программах)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: come", false, ""),
                            DictWord("come over", "охватывать (о чувствах)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: come", false, ""),
                            DictWord("come up with", "предлагать (идею)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: come", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "GET",
                        title = "Phrasal Verb: get",
                        words = listOf(
                            DictWord("get across", "доносить (мысль, идею), объяснять", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: get", false, ""),
                            DictWord("get along with", "ладить, иметь хорошие отношения (с кем-либо)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: get", false, ""),
                            DictWord("get down", "расстраивать, огорчать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: get", false, ""),
                            DictWord("get over", "преодолевать (трудности, болезни)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: get", false, ""),
                            DictWord("get over with", "справляться, покончить с чем-либо", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: get", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "GIVE",
                        title = "Phrasal Verb: give",
                        words = listOf(
                            DictWord("give away", "1) выдавать (тайну, секрет) 2) отдавать (бесплатно)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: give", false, ""),
                            DictWord("give back", "возвращать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: give", false, ""),
                            DictWord("give in", "сдаваться, уступать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: give", false, ""),
                            DictWord("give out", "раздавать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: give", false, ""),
                            DictWord("give up", "бросать, отказываться (от чего-либо)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: give", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "GO",
                        title = "Phrasal Verb: go",
                        words = listOf(
                            DictWord("go down with", "слечь (с болезнью), заболеть", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: go", false, ""),
                            DictWord("go off", "1) портиться (о продуктах) 2) звонить (о будильнике) 3) взрываться (о бомбе)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: go", false, ""),
                            DictWord("go on", "продолжать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: go", false, ""),
                            DictWord("go through", "1) переживать (испытания) 2) просматривать, проверять", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: go", false, ""),
                            DictWord("go up", "повышаться (о ценах, температуре)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: go", false, ""),
                            DictWord("go with", "подходить (к одежде), сочетаться", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: go", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "PUT",
                        title = "Phrasal Verb: put",
                        words = listOf(
                            DictWord("put aside", "откладывать (деньги)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                            DictWord("put away", "убирать (на место)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                            DictWord("put off", "откладывать (на более поздний срок)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                            DictWord("put on", "1) надевать 2) набирать (вес)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                            DictWord("put out", "тушить (огонь, сигарету)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                            DictWord("put through", "соединять (по телефону)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                            DictWord("put up with", "мириться с, терпеть (кого-либо/что-либо)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: put", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "SET",
                        title = "Phrasal Verb: set",
                        words = listOf(
                            DictWord("set aside", "откладывать (время, деньги)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: set", false, ""),
                            DictWord("set back", "задерживать (развитие, продвижение)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: set", false, ""),
                            DictWord("set in", "наступать (о погоде, времени года)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: set", false, ""),
                            DictWord("set off", "отправляться (в путешествие, путь)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: set", false, ""),
                            DictWord("set up", "основывать, создавать, организовывать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: set", false, ""),
                        )
                    ),
                    DictSection(
                        sectionCode = "TAKE",
                        title = "Phrasal Verb: take",
                        words = listOf(
                            DictWord("take after", "быть похожим (на старших родственников)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                            DictWord("take away", "уносить, убирать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                            DictWord("take in", "1) ушивать (одежду) 2) обманывать 3) понимать, усваивать", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                            DictWord("take off", "1) снимать (одежду) 2) взлетать (о самолёте)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                            DictWord("take over", "принимать руководство, вступать во владение", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                            DictWord("take to", "привязаться, полюбить", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                            DictWord("take up", "1) начинать заниматься (хобби, спортом) 2) занимать (время, место)", 9, "Appendix 1: Phrasal Verbs", "Phrasal Verb: take", false, ""),
                        )
                    ),
                )
            ),
        )
    }
}

data class GrammarTable(
    val headers: List<String>,
    val rows: List<List<String>>
)

data class GrammarTopic(
    val title: String,
    val points: List<String>,
    val tables: List<GrammarTable> = emptyList()
)

data class GrammarModule(
    val number: Int,
    val title: String,
    val topics: List<GrammarTopic>
)

object SchoolGrammar {
    val modules: List<GrammarModule> by lazy {
        listOf(
            GrammarModule(
                number = 1,
                title = "Модуль 1",
                topics = listOf(
                    GrammarTopic(
                        title = "Present Simple — Настоящее простое время",
                        points = listOf(
                            "• Формообразование: V/Vs в 3-м лице единственного числа. В вопросительных и отрицательных формах — вспомогательный глагол do/does. Where does she live?",
                            "• Правописание формы 3-го лица единственного числа в Present Simple:",
                            "• к большинству глаголов 3-го лица единственного числа добавляется -s: I walk – he walks",
                            "• к глаголам, оканчивающимся на -ss, -sh, -ch, -x или -o, прибавляется -es: I pass – he passes, I push – he pushes, I watch – he watches, I fix – he fixes, I do – he does",
                            "• у глаголов, оканчивающихся на согласную + y, -y опускается и добавляется -ies: I study – he studies",
                            "• НО: к глаголам, оканчивающимся на гласную + y, прибавляется -s: I say – he says",
                            "• Употребление: Present Simple употребляется, когда речь идёт о:",
                            "• повседневных и регулярных действиях: They start work at 9:00 am. He walks his dog every evening.",
                            "• привычках: She likes milk for breakfast.",
                            "• расписаниях/программах (в том числе в значении запланированного будущего): The train leaves at 9. The museums open at 10:00 am.",
                            "• привычных состояниях: He lives in Moscow.",
                            "• последовательных действиях в настоящем: He takes a shower, has breakfast and goes to school.",
                            "• Указатели времени (сигналы), употребляемые с Present Simple: every day/month/hour/summer/morning/evening, etc., usually, often, sometimes, always etc, on Sundays/Tuesdays, etc.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Adverbs of frequency — Наречия частотности",
                        points = listOf(
                            "• Наречия частотности выражают, как часто что-либо происходит: always (100%), usually (75%), often (50%), sometimes (25%), never (0%)",
                            "• Наречия частотности употребляются перед смысловым глаголом, но после глагола to be и после вспомогательных глаголов:",
                            "• They usually travel abroad in summer.",
                            "• Alex is rarely at the office on Saturdays.",
                            "• She has never been to an art gallery.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Present Continuous — Настоящее продолженное время",
                        points = listOf(
                            "• Формообразование: глагол to be в Present Simple (am/is/are) + основная форма глагола + окончание -ing.",
                            "• Правописание:",
                            "• У глаголов, оканчивающихся на -e, -e опускается и добавляется -ing: share – sharing, explore – exploring",
                            "• У глаголов, оканчивающихся на гласную + согласная с ударением на этом слоге, согласная удваивается и прибавляется -ing: put – putting, begin – beginning (НО: open – opening)",
                            "• Употребление: Present Continuous употребляется, когда речь идёт о:",
                            "• действиях, происходящих сейчас, в момент речи: He is talking on the phone right now.",
                            "• временных ситуациях: I'm preparing for my exams this month. They are redecorating their house this week.",
                            "• меняющихся и развивающихся ситуациях: Her Spanish is improving.",
                            "• запланированных действиях в будущем, особенно когда известно время и место действия: He is taking his cat to the vet tomorrow.",
                            "• с такими наречиями, как always, constantly, continually, для выражения эмоционального состояния (часто раздражения) по поводу часто повторяющихся действий: He's always calling us late at night.",
                            "• Примечание: Следующие глаголы не имеют формы Present Continuous: have (= possess), like, love, hate, want, know, remember, forget, understand, think, believe, cost, own. (Do you understand what he's talking about?)",
                            "• Указатели времени (сигналы), употребляемые с Present Continuous: now, at the moment, at present, nowadays, these days, today, tomorrow, next month.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Present Simple & Present Continuous — Настоящее простое время и Настоящее продолженное время",
                        points = listOf(
                            "• Present Simple употребляется, когда речь идёт о привычных состояниях: Maria lives in Milan.",
                            "• НО: для временных ситуаций употребляется Present Continuous: She's working as a waitress this summer.",
                            "• Present Simple употребляется, когда речь идёт о повторяющихся действиях: Tom catches the train to work every morning.",
                            "• НО: для действий, происходящих в настоящий период времени, употребляется Present Continuous: Tom is riding a bike to work these days.",
                            "• Present Continuous употребляется, когда речь идёт о запланированном действии в будущем: We are leaving to St Petersburg on Monday.",
                            "• НО: когда речь идёт о транспорте в значении запланированного будущего, употребляется Present Simple: The train leaves at 9.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Stative Verbs — Глаголы состояния",
                        points = listOf(
                            "В английском языке есть глаголы, которые обозначают состояние, а не действие предмета/лица. Эти глаголы не употребляются в Present Continuous. Среди них:",
                            "• глаголы чувственного восприятия (appear, feel, hear, look, see, smell, sound, taste): He looks upset.",
                            "• глаголы, описывающие мыслительную деятельность (believe, forget, know, realise, remember, understand): He doesn't know the answer to this question.",
                            "• глаголы, выражающие чувства и эмоции (desire, detest, enjoy, hate, like, love, prefer, want): Mr Smith wants to talk to you.",
                            "• некоторые другие глаголы (be, belong, contain, cost, fit, have, include, keep, matter, need, owe, own, weigh, wish): I need to use your phone right now.",
                            "Некоторые из этих глаголов могут употребляться в Present Continuous, но с иным значением:",
                            "• Примечание: Глагол enjoy может употребляться во временах Continuous для выражения особого предпочтения: Sheila really enjoys warm summer days. (общее предпочтение) НО: She's enjoying a glass of refreshing lemonade. (уточняющее предпочтение)",
                            "• Глаголы look (когда речь идёт о чьей-либо внешности), feel (переживание определённых эмоций), hurt и ache могут использоваться во временах Simple и Continuous без изменения значения: He looks very nice today. = He's looking very nice today.",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("PRESENT SIMPLE", "PRESENT CONTINUOUS"),
                                rows = listOf(
                                    listOf("I think he's nice. (= думать, полагать)", "I am thinking of getting a cat. (= обдумывать, обсуждать)"),
                                    listOf("Tom has a motorbike. (= иметь, владеть)", "We're having fun at the party. (= хорошо проводить время) Sue is having some tea now. (= пить чай) He is having a shower. (= принимать душ)"),
                                    listOf("You can see the beach from my house. (= видеть)", "She's seeing her grandparents tonight. (= встречать(ся))"),
                                    listOf("This soup tastes spicy. (= быть ... на вкус)", "Bob is tasting his tea to see if it's sweet enough. (= пробовать на вкус)"),
                                    listOf("This cheese smells strange. (= иметь запах, пахнуть)", "Kendra is smelling the flowers. (= нюхать, вдыхать аромат)"),
                                    listOf("She appears to be having a great time. (= быть очевидным)", "Shakira is appearing in London this week. (= выступать, появляться)"),
                                    listOf("These shoes don't fit me. (= не подходить по размеру)", "They are fitting an air-conditioner in their house. (= устанавливать)"),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Present Perfect vs Past Simple — Настоящее совершенное время и Прошедшее простое время",
                        points = listOf(
                            "• Past Simple употребляется, когда речь идёт о:",
                            "• действии, произошедшем в установленное время в прошлом: Chris went jogging yesterday. (When? Yesterday. Время указано.)",
                            "• действии, которое началось и закончилось в прошлом, и при этом не важен его результат в настоящем времени: Leo finished his homework in an hour. (He's not still doing his homework.)",
                            "• Present Perfect употребляется, когда речь идёт о:",
                            "• действии, которое произошло в неопределённое время в прошлом, и при этом важен его результат в настоящем времени: They have bought a new car. (We don't know when.) They have got a new car now.",
                            "• действии, которое началось в прошлом и всё ещё продолжается в настоящем: She has lived in this village for ten years. (She still lives in this village.)",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Future Simple — Будущее простое время",
                        points = listOf(
                            "• Формообразование: will + V.",
                            "• Употребление: Future Simple употребляется, когда речь идёт о:",
                            "• прогнозах, предсказаниях на будущее (обычно с глаголами: hope, think, believe, expect, imagine; с выражениями I'm sure, I'm afraid; с наречиями probably, perhaps, maybe): I think she'll change her mind. Perhaps Peter will join us.",
                            "• обещаниях: I promise I'll help you tidy the house.",
                            "• сиюминутных решениях: It's cold in here. I'll turn the heat up.",
                            "• Примечание: Shall I/we обычно используется в вопросительной форме, когда делается предложение или высказывается просьба о совете: Shall we go to the museum today?",
                            "• Указатели времени (сигналы), употребляемые с Future Simple: tomorrow, the day after tomorrow, next week/month/year, tonight, soon, in a week/month/year, etc.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Be going to",
                        points = listOf(
                            "• Формообразование: глагол to be + going to + V.",
                            "• Употребление: be going to употребляется, когда речь идёт о:",
                            "• планах на будущее и намерениях: Ivan is going to look for a new job soon. (He's planning to ...) НО: will употребляется для выражения решений, принятых в момент речи: I'm bored. I'll call my friend to chat.",
                            "• прогнозах, основанных на том, что мы видим или знаем: Look out! You're going to step on the dog's tail! НО: will употребляется для прогнозов, предсказаний будущих событий, основанных на наших предположениях: Evelyn hasn't studied much so I don't think she'll pass her maths test.",
                            "• принятых решениях по поводу действий в ближайшем будущем: Dylan is going to invite his friends to dinner. (Он уже решил сделать это.) НО: Present Continuous употребляется для выражения чётко запланированного действия: We're having a meeting on Tuesday.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Past Simple — Прошедшее простое время",
                        points = listOf(
                            "• Формообразование: Past Simple для правильных глаголов образуется путём прибавления -ed. Past Simple неправильных глаголов образуется путём изменения формы этих глаголов (см. список неправильных глаголов). Форма Past Simple не изменяется по числам, за исключением глагола be, was/were.",
                            "• Вопросительные и отрицательные формы образуются с помощью вспомогательного глагола did + основной формы глагола: Did you spend your last holiday at your grandparents? Why did you miss the party yesterday? I didn't go to school last week, I was ill.",
                            "• Правописание (форма Past Simple правильных глаголов):",
                            "• к глаголам, оканчивающимся на -e, добавляется -d: save – saved",
                            "• в глаголах, оканчивающихся на согласную + y, y меняется на i и добавляется -ed: try – tried",
                            "• к глаголам, оканчивающимся на гласную + y, добавляется -ed: stay – stayed",
                            "• в глаголах с ударной гласной между согласными последняя согласная удваивается и добавляется -ed: plan – planned",
                            "• в глаголах, оканчивающихся на -l, l удваивается и добавляется -ed: control – controlled",
                            "• Употребление: Past Simple употребляется, когда речь идёт о:",
                            "• действиях, произошедших в прошлом: Kate left the sports club late yesterday.",
                            "• действиях, произошедших в прошлом, с указанием точного времени: Bob came home at 3:00 pm. (When? At 3:00 pm.)",
                            "• повторяющихся действиях в прошлом: They often went to the theatre when they lived in London.",
                            "• последовательных действиях в прошлом: Chris came home, changed his clothes and went out again.",
                            "• Указатели времени (сигналы), употребляемые с Past Simple: yesterday, yesterday morning/evening, etc., last night/week etc, two weeks/a month ago, in 2005, etc.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Past Continuous — Прошедшее продолженное время",
                        points = listOf(
                            "• Формообразование: форма прошедшего времени глагола to be (was/were) + смысловой глагол + -ing.",
                            "• Употребление: Past Continuous употребляется для описания действия в процессе развития, когда речь идёт о:",
                            "• действии, которое происходило в определённое время в прошлом, неизвестно, когда оно началось и завершилось: The children were walking to school at 8:00 am yesterday.",
                            "• действии, которое происходило в прошлом и которое было прервано другим действием. Past Continuous употребляется для описания действия в развитии/процессе (длительное), а Past Simple — для описания действия, которое прервало его (краткое): She was reading when the lights went out.",
                            "• для описания двух или более одновременных действий в прошлом, выполняемых разными людьми: I was cooking while Nick was washing the car.",
                            "• Указатели времени (сигналы), употребляемые с Past Continuous: while, when, as, all day/night/morning/yesterday etc.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Past Simple и Past Continuous",
                        points = listOf(
                            "• Past Simple употребляется для описания действия, которое произошло в указанное время в прошлом: Patrick went to Bob's house at 5 in the afternoon.",
                            "• Past Continuous употребляется для описания действия в процессе развития, которое происходило в определённый момент в прошлом: His dog was barking loudly at 2 in the morning.",
                            "• Past Simple употребляется для описания последовательных действий в прошлом: She had dinner and then she watched TV.",
                            "• Past Continuous употребляется для описания одного или более одновременных действий в процессе (развития), выполняемых разными людьми в прошлом: I was doing my homework while my brother was playing a computer game.",
                            "• Past Continuous употребляется для описания действия в развитии/процессе, которое было прервано. Past Simple употребляется для описания действия, которое его прервало: As Alex was dancing he slipped and fell down.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Comparatives — Степени сравнения прилагательных и наречий",
                        points = listOf(
                            "• Сравнительная степень употребляется при сравнении объектов. Превосходная степень указывает на высшую степень качества у того или иного объекта в группе подобных. После прилагательного в сравнительной степени обычно используется than (чем): Anne is shorter than Helen.",
                            "• Перед прилагательным в превосходной степени обычно используется определённый артикль the (относящийся к определяемому существительному). После прилагательного в превосходной степени обычно используется in или of: Lena is the youngest of the three sisters. Raul is the funniest person in the class.",
                            "• Образование степеней сравнения прилагательных и наречий:",
                            "• к односложным прилагательным добавляется -(e)r для образования сравнительной степени и -(e)st для образования превосходной: small – smaller – (the) smallest",
                            "• Примечание: у односложных прилагательных, оканчивающихся на гласную + согласную, эта согласная удваивается: hot – hotter – (the) hottest",
                            "• большинство двусложных и многосложных прилагательных образуют сравнительную степень с помощью more (более), а превосходную с помощью most (наиболее)",
                            "• Примечание 1: у прилагательных, оканчивающихся на согласную + y, y заменяется на i и добавляется -er/-est: easy – easier – easiest; sociable – more sociable – most sociable",
                            "• Примечание 2: clever, cruel, friendly, gentle, narrow, quiet, shallow, simple образуют сравнительную и превосходную степени сравнения как с -er/-est, так и при помощи more/most: friendly – friendlier/more friendly – friendliest/most friendly",
                            "• к наречиям, совпадающим по форме с прилагательными (hard, fast, early, late, high, low, deep, long, near, straight), добавляется -er/-est: fast – faster – fastest",
                            "• к наречиям на -ly e.g. quickly, slowly, easily, добавляется more/most: quickly – more quickly – most quickly",
                            "• Исключения: good/well – better – best; much – more – most; far – farther/farthest (о далёком по расстоянию); far – further/furthest (об удалённом по времени); bad/badly – worse – worst; little – less – least (I'm waiting for further information.)",
                            "• Примечание: elder/eldest употребляется для описания людей из одной семьи: Her elder sister is an architect.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Adverbs of Degree — Наречия степени",
                        points = listOf(
                            "Наречия степени употребляются перед прилагательными и наречиями и указывают на большую или меньшую степень качества. Они отвечают на вопросы How much ...? или How little ...?.",
                            "• Для выражения большей степени качества употребляются: really, very, extremely и т. п.: He was really excited about his trip.",
                            "• Для выражения средней степени употребляются: pretty, quite, rather, etc.: It's a pretty good film but I don't think it'll win any awards.",
                            "• Для выражения меньшей степени употребляются: a little, a bit: Don't you find that Paul is a bit rude sometimes?",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Present Participle/Past Participle — причастия на -ing/-ed",
                        points = listOf(
                            "• Причастия на -ing употребляются для описания существительных и соответствуют по значению действительным причастиям в русском языке. Часто переводятся на русский язык прилагательными: a boring film — скучный фильм; a tiring exam — утомительный экзамен.",
                            "• Причастия на -ed часто употребляются для описания чьих-либо чувств и ощущений и соответствуют по значению страдательным причастиям в русском языке. На русский язык также часто переводятся прилагательными: an interested critic — заинтересованный критик; a tired boy — уставший мальчик.",
                            "• Past Participle часто используется со следующими глаголами: to feel/look/seem frustrated (disappointed, etc.)",
                        ),
                        tables = emptyList()
                    ),
                )
            ),
            GrammarModule(
                number = 2,
                title = "Модуль 2",
                topics = listOf(
                    GrammarTopic(
                        title = "Present Perfect — Настоящее совершенное время",
                        points = listOf(
                            "• Формообразование: глагол have + 3-я форма смыслового глагола (Past Participle).",
                            "• Past Participle правильных глаголов образуется путём добавления -ed: explain – explained. Past Participle неправильных глаголов образуется путём изменения формы этих глаголов (см. список неправильных глаголов).",
                            "• Употребление: Present Perfect употребляется, когда речь идёт:",
                            "• о действии, произошедшем в прошлом, но имеющем видимый результат в настоящем: They have had an argument. (When? We don't know; it's not important.) Tina has cut her hair and looks very different now.",
                            "• о недавно завершённых действиях: He has cleaned his room. (The action is complete. The room is now clean.)",
                            "• о личном опыте, переживаниях, изменениях, которые произошли: They have never had so much fun.",
                            "• в предложениях со словами today, this morning/afternoon/week, so far и т.п., когда эти периоды времени не закончены к моменту речи: She has written two essays this week. (It is still the same week.)",
                            "• о действиях, начавшихся в прошлом и продолжающихся по настоящее время (в основном с глаголами состояния): We have known her for three years.",
                            "• Указатели времени (сигналы), употребляемые с Present Perfect: just, already, yet, ever, never, for, since.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Present Perfect Continuous — Настоящее совершенное продолженное время",
                        points = listOf(
                            "• Формообразование: глагол \"have/has\" + been + смысловой глагол + -ing.",
                            "• Употребление: Present Perfect Continuous употребляется, когда:",
                            "• подчёркивается значение длительности действия, которое началось в прошлом и продолжается до настоящего времени: We have been trying to find tickets for the concert for three weeks.",
                            "• обозначается действие, начавшееся в прошлом и продолжающееся некоторое время. Оно может ещё длиться или быть завершено, но обязательно иметь видимый, ощутимый результат: His clothes are dirty because he's been repairing his car.",
                            "• Указатели времени (сигналы), употребляемые с Present Perfect Continuous: since, for, how long (чтобы сделать акцент на длительности действия).",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Have gone to/Have been to/Have been in",
                        points = listOf(
                            "• Nick has gone to the bakery. (He is on his way to the bakery. He hasn't come back yet.)",
                            "• Mika has been to the beach. (He went to the beach, but he isn't there now. He's come back.)",
                            "• We have been in Scotland for five months. (We are in Scotland now.)",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "A/An (неопределённый артикль) / The (определённый артикль)",
                        points = listOf(
                            "• A/an употребляется с исчисляемыми существительными в единственном числе для обозначения неизвестных ранее, неупомянутых предметов, лиц и т. д. или в значении один: I saw a dog chasing cars on the street. Could you give me an apple?",
                            "• The употребляется с существительными в единственном и множественном числе, как с исчисляемыми, так и с неисчисляемыми, если они упомянуты ранее или из контекста ясно, о ком/чём идёт речь: The book that I borrowed from you is interesting. Pete found a kitten in the park. He took the kitten home with him.",
                            "• The никогда не используется перед существительными во множественном числе, представляющими какую-либо группу: Cars did not exist two hundred years ago. (NOT: The cars did not exist two hundred years ago.)",
                            "• A/an может также употребляться вместо per, в значении (for) every, each: George calls me three times a/per day.",
                            "• A/an может употребляться с существительными, обозначающими имена, единицы валюты (a pound), дроби (a third), единицы меры и веса/длины (a mile), частотность (once a week), расстояние/литр (10 miles/a litre), расстояние/скорость (60 km/an hour), с названиями некоторых заболеваний (a cold, a fever, a headache, (a) stomachache, but NOT: flu, pneumonia, tonsillitis, etc.).",
                            "• The употребляется перед:",
                            "• существительными, обозначающими объекты, единственные в своём роде (the moon, the sky, the sun);",
                            "• названиями театров, кинотеатров (the Regent Theatre, the Apollo);",
                            "• названиями гостиниц, ресторанов (the Savoy, the Atrium);",
                            "• названиями музеев и картинных галерей (the Louvre, the Tretyakov Art Gallery);",
                            "• названиями газет и некоторых журналов (the Times of London, the New Yorker);",
                            "• названиями рек, морей и океанов (the Thames, the Mediterranean Sea, the Pacific Ocean);",
                            "• названиями горных цепей (the Himalayas);",
                            "• названиями групп островов (the Bahamas);",
                            "• названиями пустынь (the Kalahari Desert);",
                            "• названиями музыкальных инструментов в таких фразах, как to play the guitar/violin, etc.;",
                            "• фамилиями в значении семья, семейство (the Jacksons);",
                            "• существительными, обозначающими глав государств: the President, the Queen of Spain; НО: the опускается перед этими существительными, если они употребляются с именами собственными (King Henry VIII) или теми же существительными в значении поста, должности (He became president of the company.);",
                            "• прилагательными в значении существительного множественного числа, обозначающими категории людей: (the young, the deaf, the poor, etc.);",
                            "• историческими событиями: the Hundred Years' War, the Chinese Cultural Revolution.",
                            "• Артикли не употребляются перед:",
                            "• личными именами Celia, Nathan, etc;",
                            "• названиями видов спорта, игр, дней недели, названиями месяцев и праздников, цветов (colours), напитков, названиями блюд и языков (если не следует слово language): He's good at basketball. She speaks Italian very well.",
                            "• названиями стран (Russia, Australia), названиями городов (Milan), названиями улиц (Smith Street, НО: the High Street), названиями парков (Hyde Park), названиями отдельных гор (Mount Etna), названиями островов (Tasmania, Malta, но не групп островов: the Channel Islands, the Solomon Islands), названиями континентов (Asia), названиями озёр (Lake Michigan, Lake Baikal, но: the Baikal);",
                            "• названиями, состоящими из двух слов, первое из которых является личным именем или названием места (Victoria Station, Moscow University, НО: the Black Swan Hotel);",
                            "• названиями магазинов, ресторанов, отелей и банков в которых есть имя их основателя и которые оканчиваются на -s или -'s (Barclays Bank, Brown's Hotel, Selfridges и т. п.);",
                            "• словами school, university, college, court, hospital, prison, church, bed, когда речь идёт о цели, для которой они существуют (He's been in hospital for two weeks. НО: They've taken him to the hospital near his house.)",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Выражение значения количества",
                        points = listOf(
                            "A few и few употребляются с исчисляемыми существительными во множественном числе. A little и little употребляются с неисчисляемыми существительными.",
                            "• a few означает несколько: Can you get me a few eggs from the market? Just 4 or 5.",
                            "• few означает мало и может быть использовано с very для усиления: We have (very) few eggs left. We can't make omelettes for dinner.",
                            "• a little означает немного: Just add a little sugar to my tea. Half a teaspoonful will be fine.",
                            "• little означает мало и может быть использовано с very для усиления: There's very little flour to make a cake.",
                            "• a lot of/lots of (много) употребляются как с исчисляемыми существительными во множественном числе, так и с неисчисляемыми. Обычно a lot of/lots of употребляются в утвердительных предложениях: They saw a lot of/lots of interesting sights while on holiday. He needs a lot of/lots of time to recover from his illness.",
                            "• much и many (много) обычно употребляются в отрицательных и вопросительных предложениях. Much употребляется с неисчисляемыми существительными, а many с исчисляемыми существительными во множественном числе: Do you drink much coffee every day? Not many students were interested in the lesson.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Countable — Uncountable Nouns — Исчисляемые и неисчисляемые существительные",
                        points = listOf(
                            "Существительные могут быть исчисляемыми (обозначающими объекты, которые можно сосчитать, 1 child, 2 children, etc.) или неисчисляемыми (sugar, heat, etc.). Неисчисляемые существительные не употребляются с неопределённым артиклем a/an. Неисчисляемые существительные употребляются с глаголом в единственном числе: The news was unexpected. Your equipment is quite modern.",
                            "• К неисчисляемым существительным относятся:",
                            "• существительные, обозначающие вещества (жидкости, тела, газы, частицы): lemonade, blood, butter, oxygen;",
                            "• учебные предметы, науки: maths, chemistry, literature, history;",
                            "• языки: Spanish, English, Russian, Latin, etc;",
                            "• игры: baseball, billiards, dominoes, darts, rugby;",
                            "• болезни: flu, pneumonia, measles, mumps;",
                            "• явления природы: darkness, fog, hail, snow, weather;",
                            "• некоторые существительные: advice, knowledge, progress, information, luck, music, news, work, etc;",
                            "• существительные с собирательным значением: baggage, crockery, cutlery, furniture, jewellery, luggage, machinery, money, rubbish, equipment, etc.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Plural Nouns — Существительные, имеющие только форму множественного числа",
                        points = listOf(
                            "• К существительным, имеющим только форму множественного числа, относятся существительные, обозначающие:",
                            "• предметы одежды: clothes, jeans, trousers, pyjamas, shorts, etc;",
                            "• приборы: binoculars, compasses, etc;",
                            "• инструменты: pliers, scissors, shears, etc;",
                            "• некоторые другие существительные: arms (=weapons), congratulations, people, stairs, surroundings. (The stairs are at the end of the corridor.)",
                            "• Особо выделяются собирательные существительные (collective nouns), обозначающие группы людей: army, audience, family, government, police, staff, team.",
                            "• Эти существительные могут употребляться с формой как множественного, так и единственного числа, в зависимости от того, рассматривается ли группа как одно целое или как состоящая из отдельных членов:",
                            "• The team were not in good shape. (каждый член команды в отдельности)",
                            "• The team was chosen to represent the school in the finals. (вся команда в целом)",
                            "• НО: police всегда употребляется с глаголом во множественном числе.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Order of Adjectives — Порядок имен прилагательных",
                        points = listOf(
                            "Прилагательные, выражающие мнение/отношение (nice, strange), предшествуют в предложении прилагательным, выражающим объективные характеристики (blue, modern, etc). Когда в предложении есть два и более прилагательных, обозначающих объективные характеристики, прилагательные обычно используются в следующем порядке:",
                            "There's a nice small new round black and white striped English cotton cushion on the sofa.",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Характеристика", "Примеры"),
                                rows = listOf(
                                    listOf("мнение", "good, practical, bad, etc."),
                                    listOf("размер", "huge, big, tiny, etc."),
                                    listOf("возраст", "old, modern, new, ancient, etc."),
                                    listOf("форма", "round, square, oval, etc."),
                                    listOf("цвет", "dark, pink, red, grey, etc."),
                                    listOf("узор", "striped, checked, floral, etc."),
                                    listOf("происхождение", "Italian, Russian, Greek, etc."),
                                    listOf("материал", "leather, silver, wooden, etc."),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Negative Pronouns — Отрицательные местоимения",
                        points = listOf(
                            "• nobody – никто",
                            "• no one – никто, ни один",
                            "• no – никакой (обычно употребляется с существительным)",
                            "• none (of) – ни один (из)",
                            "• nothing – ничто",
                            "• основная трудность при изучении Negative Pronouns: в английском предложении (в отличие от русского языка) может быть только одно отрицание: Nobody knows the truth. = Nobody doesn't know the truth.",
                            "• no и none (of) сочетаются со всеми существительными, как одушевлёнными, так и неодушевлёнными: We should hurry up, there is no time left. None of them has tried this new dish. None of the books was to my liking. None of the money on the table is mine.",
                            "• no употребляется в качестве определения как с исчисляемыми, так и с неисчисляемыми существительными: There can be no friendship without understanding.",
                            "• none является абсолютной формой местоимения no, употребляется вместо упомянутого существительного. None соответствует по значению not any: Have you got any newspapers? – No, I have got none (not any).",
                            "• После none могут употребляться личные местоимения в объектном падеже или существительные в общем падеже с предлогом of: None of us could believe our eyes.",
                            "• Когда none of употребляется с существительным во множественном числе, глагол может стоять в единственном или во множественном числе. Употребление глагола в единственном числе носит более формальный оттенок: None of my friends have/has seen this new film.",
                            "• nothing заменяет неодушевлённые существительные: There is nothing unusual in this menu.",
                            "• nobody и no one заменяют одушевлённые существительные: Nobody cares about my plans. I wanted to share my impressions, but no one would listen.",
                        ),
                        tables = emptyList()
                    ),
                )
            ),
            GrammarModule(
                number = 3,
                title = "Модуль 3",
                topics = listOf(
                    GrammarTopic(
                        title = "Past Perfect — Прошедшее совершенное время",
                        points = listOf(
                            "• Формообразование: had + 3-я форма смыслового глагола.",
                            "• Употребление: Past Perfect употребляется, когда речь идёт о:",
                            "• действии, которое произошло перед другим действием в прошлом: Roy had fallen asleep before they returned home.",
                            "• действии, которое завершилось в прошлом, при описании его результата: Jim had shaved his beard and he looked very nice.",
                            "• Указатели времени (сигналы), употребляемые с Past Perfect: before, after, already, just, already, till/until, when, by, by the time, never, for, since.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Past Perfect Continuous — Прошедшее совершенное продолженное время",
                        points = listOf(
                            "• Формообразование: had + been + смысловой глагол + -ing.",
                            "• Употребление: Past Perfect Continuous употребляется, когда:",
                            "• подчёркивается длительность действия, которое началось и закончилось в прошлом перед другим действием в прошлом, обычно с since или for, how long: He had been living in the city for ten years before he moved to the countryside. How long had you been studying English before you first visited England?",
                            "• обозначается действие, которое длилось некоторое время в прошлом, и описывается его результат (в прошлом): The children had been playing in the garden all afternoon so their clothes were dirty. (Дети играли в саду весь день; описывается результат: у них была грязная одежда.)",
                            "• Указатели времени (сигналы), употребляемые с Past Perfect Continuous: before, for, since, till/until, how long.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Complex Object — Сложное дополнение",
                        points = listOf(
                            "Complex object представляет собой конструкцию, состоящую из существительного в общем падеже или личного местоимения в объектном (косвенном) падеже и инфинитива глагола с или без частицы to или Participle I (-ing form).",
                            "• С глаголами want, wish, allow, expect, like (would like), hate, order употребляется инфинитив с частицей to: Tom wanted his son to work out a new computer programme.",
                            "• С глаголами let, make употребляется инфинитив без частицы to: The police made the boy (him) take the old coins to the museum. Однако если эти глаголы употребляются в страдательном залоге, то появляется частица to: The boy was made to take the old coins to the museum.",
                            "• С глаголами see, hear, watch, notice, feel употребляется:",
                            "• либо инфинитив без частицы to для обозначения факта действия: Nick saw his friend repair his computer. Ник видел, что друг ремонтировал компьютер.",
                            "• либо Participle I для обозначения действия в процессе: Nick saw his friend repairing his computer. Ник видел, как друг ремонтировал компьютер.",
                        ),
                        tables = emptyList()
                    ),
                )
            ),
            GrammarModule(
                number = 4,
                title = "Модуль 4",
                topics = listOf(
                    GrammarTopic(
                        title = "too — enough",
                        points = listOf(
                            "• too (в значении слишком) употребляется перед прилагательными и наречиями и используется для выражения чрезмерного количества/качества, имеет отрицательное значение: Mr Smith is too busy to see you right now.",
                            "• enough (достаточно) употребляется после наречий и прилагательных и используется для выражения достаточного количества какого-либо качества, имеет положительное значение: Emma can speak Spanish well enough to have a simple conversation. Tom is not old enough to drive yet.",
                            "• enough/not enough также употребляются перед существительными: We have enough time before the plane leaves so there's no need to hurry. There were not enough chairs for everyone so some people had to stand.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "The Passive Voice — Страдательный залог",
                        points = listOf(
                            "• Формообразование: Страдательный залог образуется при помощи глагола to be (в нужном времени) и 3-й формы смыслового глагола.",
                            "• Страдательный залог употребляется:",
                            "• когда очевидно или, напротив, неважно, кто выполняет действие: The window was broken. (We don't know who broke it.) The parcel will be delivered today. (Who will deliver it is unimportant.) Our tests have been corrected. (It's obvious that the teacher has corrected our tests.)",
                            "• когда само действие важнее, чем субъект, выполняющий его, например, в заголовках новостей, газетных статьях, заметках, рекламе, инструкциях и т. п.: Pets are not allowed into the building. Serious damage was caused to the school building.",
                            "• когда делается акцент на действующее лицо: The deal was signed by the president himself.",
                            "• чтобы сделать высказывание более официальным и вежливым: Has the meeting been cancelled? (More polite than asking Have you cancelled the meeting?)",
                            "• Изменение действительного залога в страдательный:",
                            "• дополнение предложения в действительном залоге становится подлежащим в страдательном залоге.",
                            "• смысловой глагол не изменяется по времени, но форма его изменяется на форму страдательного залога.",
                            "• подлежащее предложения в действительном залоге становится дополнением, указывающим на исполнителя действия, и употребляется с предлогом by или опускается. (ACTIVE: Tom wrote a book -> PASSIVE: The book was written by Tom.)",
                            "• только переходные глаголы (глаголы, имеющие прямое дополнение) могут иметь форму страдательного залога: An accident happened last night. (непереходный глагол; нет формы страдательного залога).",
                            "• Примечание: Некоторые переходные глаголы (have, fit (= be the right size), suit, resemble, etc) не имеют формы страдательного залога: She resembles her mother. (NOT: Her mother is resembled by her.)",
                            "• в разговорной речи при обсуждении событий, произошедших неожиданно или в результате происшествия, вместо глагола to be употребляется глагол to get: The cheque got lost in the mail.",
                            "• by + исполнитель действия употребляется для того, чтобы обозначить, кем было совершено действие: This meal was cooked by a professional chef.",
                            "• with + инструменты употребляется для того, чтобы обозначить, что было использовано при совершении действия: The rope was cut with scissors.",
                            "• from/of + ингредиенты/материалы употребляется для того, чтобы обозначить, из чего что-то сделано: Jam is made from strawberries and sugar. The chair is made of plastic.",
                            "• существительное, обозначающее исполнителя действия, может быть опущено, если подлежащее в предложении в действительном залоге выражено словами: they, he, someone/ somebody, people, one, etc.: Someone has left the door unlocked. (= The door has been left unlocked.)",
                            "• существительное, обозначающее исполнителя действия, не может быть опущено, если исполнитель действия является существенным для значения предложения: The results will be announced by Mr Allen.",
                            "• у глаголов, имеющих два дополнения, таких, как: bring, tell, send, show, teach, promise, sell, read, offer, give, lend, можно образовать две модели страдательного залога: They offered him a job. -> He was offered a job. (часто) / A job was offered to him. (редко)",
                            "• НО: Глаголы to explain, to announce, to dictate, to read, to write образуют одну модель страдательного залога, где роль подлежащего выполняет неодушевлённое существительное: The teacher explained a new rule to the students. -> A new rule was explained to the students.",
                            "• в вопросах страдательного залога с who, whom или which предлог by не опускается: Who will book the tickets? -> Who will the tickets be booked by?",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Время", "ACTIVE", "PASSIVE"),
                                rows = listOf(
                                    listOf("Present Simple", "Pam cooks dinner.", "Dinner is cooked by Pam."),
                                    listOf("Present Continuous", "Pam is cooking dinner.", "Dinner is being cooked by Pam."),
                                    listOf("Past Simple", "Pam cooked dinner.", "Dinner was cooked by Pam."),
                                    listOf("Past Continuous", "Pam was cooking dinner.", "Dinner was being cooked by Pam."),
                                    listOf("Present Perfect Simple", "Pam has cooked dinner.", "Dinner has been cooked by Pam."),
                                    listOf("Past Perfect Simple", "Pam had cooked dinner.", "Dinner had been cooked by Pam."),
                                    listOf("Future Simple", "Pam will cook dinner.", "Dinner will be cooked by Pam."),
                                    listOf("Modal Verbs", "Pam has to cook dinner. Pam can cook dinner.", "Dinner has to be cooked by Pam. Dinner can be cooked by Pam."),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Causative Form — Каузативная форма",
                        points = listOf(
                            "• Формообразование: have + прямое дополнение + 3-я форма глагола",
                            "• Употребление: Данная конструкция используется для обозначения действия, выполняемого кем-либо для лица, обозначенного подлежащим: They are having their computer delivered tomorrow. Им доставят компьютер завтра.",
                            "• Исполнитель действия обычно не упоминается, поскольку это неважно или же понятно из контекста: Tom has had his car repaired. Тому (уже) починили машину. (очевидно, что механик починил автомобиль Тома.)",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Времена", "ACTIVE ACTION", "CAUSATIVE FORM"),
                                rows = listOf(
                                    listOf("Present Simple", "She paints her room.", "She has her room painted."),
                                    listOf("Present Continuous", "She is painting her room.", "She is having her room painted."),
                                    listOf("Past Simple", "She painted her room.", "She had her room painted."),
                                    listOf("Past Continuous", "She was painting her room.", "She was having her room painted."),
                                    listOf("Present Perfect", "She has painted her room.", "She has had her room painted."),
                                    listOf("Past Perfect", "She had painted her room.", "She had had her room painted."),
                                    listOf("Present Perfect Continuous", "She has been painting her room.", "She has been having her room painted."),
                                    listOf("Past Perfect Continuous", "She had been painting her room.", "She had been having her room painted."),
                                    listOf("Future Simple", "She will paint her room.", "She will have her room painted."),
                                    listOf("Infinitive", "She wants to paint her room.", "She wants to have her room painted."),
                                    listOf("-ing form", "She likes painting her room.", "She likes having her room painted."),
                                    listOf("Modal Verbs", "She should paint her room.", "She should have her room painted."),
                                )
                            ),
                        )
                    ),
                )
            ),
            GrammarModule(
                number = 5,
                title = "Модуль 5",
                topics = listOf(
                    GrammarTopic(
                        title = "-ing form — -ing форма глагола",
                        points = listOf(
                            "• -ing форма глагола употребляется:",
                            "• в роли подлежащего: Swimming is a good form of exercise.",
                            "• после глаголов: admit, appreciate, avoid, consider, continue, deny, fancy, go (for activities), imagine, mind, miss, practise, prevent, quit, save, suggest: Would you mind closing the window?",
                            "• после глаголов love, like, enjoy, prefer, dislike, hate для выражения общего предпочтения: Chris prefers eating home-cooked meals. НО: для выражения особого предпочтения используется инфинитив: John would prefer/like to eat at a restaurant tonight.",
                            "• после таких выражений, как: be busy, it's no use, it's no good, it's (not) worth, what's the use of, can't help, there's no point (in), can't stand, have difficulty (in), have trouble: What's the use of buying a car when you don't even have a driver's license?",
                            "• после словосочетаний с глаголами spend, waste, lose: George spent two hours trying to fix the PC.",
                            "• после предлога to с такими глаголами и выражениями, как: look forward to, be/get used to, in addition to, object to: The children look forward to getting a dog.",
                            "• в роли дополнения после других предлогов: John is an expert at fixing computers. Sophie insisted on paying for dinner.",
                            "• в составе конструкций Complex Object с глаголами hear, listen to, notice, see, watch и feel для описания незавершённого действия: She watched her son playing with his toys. НО: Для описания завершённого действия употребляется инфинитив без частицы to: She watched her son play with his teddy bear and then put it away.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Infinitive — Инфинитив",
                        points = listOf(
                            "• Инфинитив с частицей to употребляется:",
                            "• для выражения цели: He uses his car to go to work. Примечание: если два инфинитива с частицей to соединяются союзами and/or, частица to второго инфинитива опускается: She went to the hairdresser's to get a haircut and have her hair dyed.",
                            "• после глаголов, обозначающих действия, относящиеся к будущему (agree, appear, decide, expect, hope, plan, promise, refuse, want): They are planning to move to a bigger house. He has decided to quit his job.",
                            "• после would like, would prefer, would love для выражения особого предпочтения: I would like to do something different for my birthday this year.",
                            "• после прилагательных, обозначающих чувства и эмоции (happy, glad, sad, etc), выражающих желание/нежелание (eager, reluctant, willing, etc), описывающих характер человека (clever, kind, polite, etc) и прилагательных lucky и fortunate: Jane is always glad to offer her help to those who need it.",
                            "• в устойчивых выражениях (вводных конструкциях) to tell you the truth, to be honest, to sum up, to begin with: I don't really like her cooking, to tell you the truth.",
                            "• Инфинитив без частицы to употребляется:",
                            "• после модальных глаголов: Angela can type very fast.",
                            "• после глаголов let, make, see, hear и feel (Complex Object): They won't let Georgia go to the party.",
                            "• после had better и would rather в значении «лучше бы»: Tom would rather take the bus when he goes to the city centre.",
                            "• Инфинитив с частицей to употребляется:",
                            "• с be made, be heard, be seen в страдательном залоге: He was made to clean up the mess in his room.",
                            "• после глагола help может употребляться как инфинитив с частицей to, так и без неё: He helped his brother (to) do his homework.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Differences in meaning between the to-infinitive and the -ing form",
                        points = listOf(
                            "После некоторых глаголов может употребляться как инфинитив с частицей to, так и -ing форма глагола с разницей в значениях:",
                            "• forget + инфинитив с частицей to — забыть/не помнить о предстоящем действии: I forgot to call Mr Jones and he was upset.",
                            "• forget + -ing форма глагола — забыть/не помнить о событии в прошлом: We'll never forget driving in that terrible snowstorm.",
                            "• remember + инфинитив с частицей to — помнить, не забывать (сделать что-либо): Chris always remembers to lock the door when he leaves.",
                            "• remember + -ing форма глагола — помнить о событии в прошлом: He didn't remember lending me his pen and he thought he had lost it!",
                            "• mean + инфинитив с частицей to — намереваться, собираться (делать что-либо): George meant to check your report but he was too busy.",
                            "• mean + -ing форма глагола — подразумевать, предполагать: Growing up means having new responsibilities.",
                            "• regret + инфинитив с частицей to — сожалеть о том, что приходится сообщать что-либо неприятное (обычно употребляется в Present Simple с такими глаголами, как say, tell, inform, announce): We regret to inform you that flight STP-456 has been delayed.",
                            "• regret + -ing форма глагола — сожалеть о чём-либо произошедшем: He has never regretted taking up jet skiing.",
                            "• try + инфинитив с частицей to — стараться, делать всё возможное: She tried to carry her suitcase up the stairs but it was too heavy.",
                            "• try + -ing форма глагола — делать что-то в качестве эксперимента: Try making a list of what you want to buy so you don't forget anything.",
                            "• stop + инфинитив с частицей to — остановиться на время с целью что-либо сделать: As we were driving through the mountains, we stopped to admire the view.",
                            "• stop + -ing форма глагола — прекратить делать что-либо: I think you should stop eating sweets.",
                            "• go on + инфинитив с частицей to — закончить действие и приступить к новому действию: After he finished his speech he went on to answer the reporters' questions.",
                            "• go on + -ing форма глагола — продолжать делать что-либо: The student went on writing even after the teacher had told everyone that their time was up.",
                            "• hate + инфинитив с частицей to — испытывать неудовольствие по поводу предстоящего действия: I hate to tell you this, but you weren't selected for the team.",
                            "• hate + -ing форма глагола — не любить то, что приходится делать: John hates waking up early.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Used to — Be Used to — Get Used to",
                        points = listOf(
                            "• Used to + инфинитив употребляется для обозначения привычек и регулярных действий в прошлом (to — частица инфинитива): We used to be neighbours. Когда-то мы были соседями. Sam used to live in Madrid before he moved here.",
                            "• Be used to + -ing форма глагола употребляется, чтобы показать, что кто-то привык, освоился, адаптировался к каким-либо условиям (to — предлог): Catherine is a kindergarten teacher so she is used to being around very young children. Кэтрин — воспитательница в детском саду, поэтому она привыкла быть рядом с малышами.",
                            "• Get used to + -ing форма глагола употребляется, чтобы показать, что кто-то находится в процессе адаптации к чему-либо (to — предлог), привыкает: He's been living in England for a few months and he hasn't got used to driving on the left yet. Он живёт в Англии несколько месяцев и пока не привык к левостороннему движению/ездить по левой стороне улицы.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Co-ordinate conjunctions",
                        points = listOf(
                            "• Сложный союз both ... and (и... и) используется, чтобы подчеркнуть связь обоих элементов (сильнее, чем просто and): She speaks well both Chinese and Arabic.",
                            "• Сложный союз either ... or (или ... или/либо ... либо) используется, когда речь идёт о выборе одного варианта из двух: Either Mary or Tom will meet you at the zebra crossing.",
                            "• Сложный союз neither ... nor (ни ... ни) используется, когда речь идёт об отрицательном выборе обоих вариантов. В английском предложении, в отличие от русского, не бывает двух отрицаний, поэтому глагол всегда используется в утвердительной форме: He likes neither TV nor radio, he prefers to read.",
                            "• Правила согласования подлежащего (существительного) и сказуемого (глагола):",
                            "• both ... and: глагол-сказуемое всегда во множественном числе: Both my dog and my cat have grown old.",
                            "• either ... or, neither ... nor: если оба подлежащих в единственном числе, глагол тоже в единственном числе (Either the father or the mother has to attend the meeting.); если во множественном — во множественном (Neither the animals nor the birds are out of danger.); если одно в ед. ч., а второе во мн. ч., глагол согласуется в числе с ближайшим к нему существительным (Either Rachel or her sisters were telling a lie. Neither the bikes nor the car is getting sold.).",
                        ),
                        tables = emptyList()
                    ),
                )
            ),
            GrammarModule(
                number = 6,
                title = "Модуль 6",
                topics = listOf(
                    GrammarTopic(
                        title = "Reported Speech — Косвенная речь",
                        points = listOf(
                            "• Прямая речь — это чьи-либо цитируемые, точные слова. Прямая речь заключается в кавычки.",
                            "• Косвенная речь передаёт точное содержание чьего-либо высказывания, но не точные слова. В косвенной речи кавычки не используются. После глаголов (say, tell) используется или может быть опущено that.",
                            "• say – tell:",
                            "• say при отсутствии дополнения: Jack said (that) he felt tired.",
                            "• say + to + дополнение: Jack said to us (that) he felt tired.",
                            "• tell + дополнение (кому): Jack told us (that) he felt tired.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Reported Statements — Утверждения в косвенной речи",
                        points = listOf(
                            "• В косвенной речи личные/притяжательные местоимения изменяются соответственно значению предложения: Pete said, \"I've lost my watch.\" -> Pete said (that) he had lost his watch.",
                            "• Если глагол в главном предложении употребляется в Present Simple, то в придаточном изъяснительном форма грамматического времени не меняется.",
                            "• Если глагол в главном предложении употребляется в Past Simple, то в придаточном изъяснительном времена изменяются следующим образом:",
                            "• Изменение слов и выражений, обозначающих время:",
                            "• now -> then, immediately; today -> that day; yesterday -> the day before, the previous day; tomorrow -> the next/following day; this week -> that week; last week -> the week before, the previous week; next week -> the week after, the following week; ago -> before; here -> there",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("ПРЯМАЯ РЕЧЬ", "КОСВЕННАЯ РЕЧЬ"),
                                rows = listOf(
                                    listOf("Present Simple: \"I like playing tennis.\"", "Past Simple: He said that he liked playing tennis."),
                                    listOf("Present Continuous: \"We are having dinner.\"", "Past Continuous: They said (that) they were having dinner."),
                                    listOf("Present Perfect: \"He has been to Rome.\"", "Past Perfect: She said (that) he had been to Rome."),
                                    listOf("Past Simple: \"We lost our cat\"", "Past Perfect: They said (that) they had lost their cat."),
                                    listOf("Past Continuous: \"I was listening to music.\"", "Past Perfect Continuous or Past Continuous: He said he had been listening/he was listening to music."),
                                    listOf("Future Simple (will): \"I will buy a new pen.\"", "Future-in-the-Past (would): She said she would buy a new pen."),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Reported Questions — Вопросы в косвенной речи",
                        points = listOf(
                            "• Вопросы в косвенной речи обычно образуются при помощи глаголов ask, inquire, wonder или выражения want/would like to know.",
                            "• Когда вопрос в прямой речи начинается с вопросительного слова (who, where, how, when, what, etc), — вопрос в косвенной речи начинается с того же вопросительного слова: \"How do you know this?\" he wondered. -> He wondered how I knew that.",
                            "• Когда в прямой речи задаётся общий вопрос (Yes/No question), вопрос в косвенной речи образуется при помощи if или whether: \"Are you going out?\" she asked. -> She asked me if/whether I was going out.",
                            "• В вопросах в косвенной речи порядок слов прямой: подлежащее, сказуемое и т. д. Вопросительный знак и такие слова, как please, well, oh, опускаются: \"Have you seen Laura today?\" she asked him. -> She asked him if he had seen Laura that day.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Indirect Questions — Косвенные вопросы",
                        points = listOf(
                            "• Косвенные вопросы употребляются, когда необходимо попросить совета или узнать какую-либо информацию. Они образуются при помощи выражений: Could you tell me ...?, Do you know ...?, I wonder ..., I want to know ..., I doubt ... и т. п., а глагол имеет утвердительную форму. Если косвенный вопрос начинается с I want to know ..., I wonder ... или I doubt ..., знак вопроса опускается. Порядок слов прямой.",
                            "• Прямая речь: \"How much is this?\" -> Косвенный вопрос: Could you tell me how much this is?",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Reported Commands/Requests/Suggestions — Указания/Просьбы/Предложения в косвенной речи",
                        points = listOf(
                            "• Образуются с помощью глаголов advise, ask, beg, suggest, tell, после которых следует инфинитив с частицей to, -ing форма глагола или придаточное изъяснительное с that:",
                            "• \"Watch your step,\" she told me. -> She advised me to watch my step. (указание)",
                            "• \"Please, don't tease me,\" she said. -> She begged me not to tease her. (просьба)",
                            "• \"Let's watch a film,\" he said. -> He suggested watching a film. (предложение)",
                            "• \"You'd better see a doctor,\" she told me. -> She suggested that I (should) see a doctor. (совет)",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Reported Orders — Приказы и распоряжения в косвенной речи",
                        points = listOf(
                            "• Вводятся с помощью глаголов order, tell + sb + (not) to-infinitive:",
                            "• \"Close the window!\" he said to them. -> He told them to close the window.",
                            "• \"Don't say anything!\" she said to me. -> She ordered me not to say anything.",
                        ),
                        tables = emptyList()
                    ),
                    GrammarTopic(
                        title = "Модальные глаголы в косвенной речи",
                        points = listOf(
                            "Когда предложение в косвенной речи относится к прошедшему времени, модальные глаголы изменяются следующим образом: can -> could (относится к моменту речи)/would be able to (относится к будущему), may -> might/could, shall -> should (просьба дать совет)/offered (предложение), must -> must/had to (обязательство). Would, could, used to, mustn't, should, might, ought to и had better остаются неизменными.",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Прямая речь", "Косвенная речь"),
                                rows = listOf(
                                    listOf("He said, \"I can't fix this.\"", "He said (that) he couldn't fix that."),
                                    listOf("He said, \"I can come tomorrow.\"", "He said he would be able to come the next/following day."),
                                    listOf("He said, \"I may leave early.\"", "He said (that) he might leave early."),
                                    listOf("He said, \"How long shall we wait?\"", "He asked how long we should wait."),
                                    listOf("He said, \"Shall I help you carry the box?\"", "He offered to help me carry the box."),
                                    listOf("He said, \"You must sign this form.\"", "He said (that) I had to sign that form."),
                                    listOf("He said, \"She must feel relieved.\"", "He said that she must feel relieved."),
                                    listOf("He said, \"The students needn't bring their books tomorrow.\"", "He said (that) the students wouldn't have to bring their books the next/following day."),
                                    listOf("He said, \"You should send me an email.\"", "He said (that) I should send him an email."),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Mind set expressions",
                        points = listOf(
                            "• SAY: hello, good morning/afternoon/etc., something/nothing, so, a prayer, a few words, no more, for certain/sure",
                            "• TELL: the truth, a lie, a story, a secret, a joke, the time, the difference, one from another, somebody one's name, somebody the way, someone's fortune",
                            "• ASK: a question, a favour, the price, the time, around, for something/somebody",
                        ),
                        tables = emptyList()
                    ),
                )
            ),
            GrammarModule(
                number = 7,
                title = "Модуль 7",
                topics = listOf(
                    GrammarTopic(
                        title = "Modals — Модальные глаголы",
                        points = listOf(
                            "Модальные глаголы обозначают не действие, а отношение к действию. К модальным глаголам относятся can/could, may/might, must/have to, ought to, shall/should, will/would. Форма модальных глаголов, кроме have to, не изменяется. После модальных глаголов следует инфинитив без частицы to. НО: have to do; ought to do. Модальные глаголы употребляются перед подлежащим в вопросительных предложениях. В отрицательных после них употребляется частица not.",
                            "• Обязательство/Долг/Необходимость:",
                            "• Must: Выражает долг/строгое обязательство сделать что-либо: If the pain persists I must see a doctor.",
                            "• Have to: Выражает обусловленную обстоятельствами необходимость: The vet says Tom has to give some medicine to his dog.",
                            "• Had to — форма прошедшего времени для must и have to.",
                            "• Should/Ought to выражает обязательство, рекомендацию: You should send her a card for her birthday.",
                            "• Когда за модальным глаголом should следует инфинитив смыслового глагола, он относится к действию в настоящем или будущем: He should wash his car more often. Когда за модальным глаголом следует перфектный инфинитив, он относится к действию в прошлом: He should have washed his car before he left for his trip.",
                            "• Отсутствие необходимости:",
                            "• Don't have to/Don't need to/Needn't: Употребляется, когда нет необходимости делать что-либо в настоящем или будущем: You don't have to buy extra bread. You don't need to tell them if you're leaving earlier. She needn't go on a diet.",
                            "• Didn't have to: Употребляется для обозначения отсутствия необходимости в прошлом. Неизвестно, было это сделано или нет: They didn't have to take them out to dinner. (We don't know if they took them out.)",
                            "• Разрешение/Запрет:",
                            "• Can/May: Употребляются для того, чтобы попросить разрешения/разрешить что-либо. May является более формальным, чем can: Can/May I borrow your pen? Yes, you can/may.",
                            "• Mustn't/Can't: Употребляется, когда запрещено что-либо делать (правилами, законом): You mustn't/can't talk loudly in the library.",
                            "• Возможность:",
                            "• Can + инфинитив: Употребляется для обозначения возможности, вероятности действия: It can get pretty cold up here.",
                            "• Could/May/Might + инфинитив: Употребляется для выражения возможности действия в определённой ситуации: It might be cold today, so bring an extra jumper. Примечание: can/could/might может употребляться в специальных вопросах, may не может: Where could I buy a good coat?",
                            "• Could/Might/Would + перфектный инфинитив: Употребляется, когда речь идёт о действии в прошлом, которое было возможно, но не произошло: I could have helped you with a project, but I was ill.",
                            "• Формы инфинитива: Simple Infinitive: (to) go; Continuous Infinitive: (to) be going; Perfect Infinitive: (to) have gone; Perfect Continuous Infinitive: (to) have been going",
                            "• Способность/Неспособность:",
                            "• Can выражает способность сделать что-либо в настоящем или будущем: He can perform magic tricks.",
                            "• Could выражает способность сделать что-либо в прошлом: She could work longer hours when she was younger.",
                            "• Was(n't) able to выражает (не)способность сделать что-либо в прошлом: He was(n't) able to attend yesterday's meeting.",
                            "• Couldn't выражает неспособность выполнить действие в прошлом: Daniel couldn't swim when he was three. He couldn't/wasn't able to swim yesterday because it was a bit chilly.",
                            "• Логические заключения:",
                            "• Must — употребляется, когда есть полная уверенность в правдивости действия в настоящем или прошлом: He must be very upset, now that he's heard the bad news. Tom looks guilty. He must have done something wrong.",
                            "• May/Might/Could — употребляются, когда есть вероятность, что действие происходило или происходит: There's a lot of traffic today so John might be late. Sue may have returned your book. Check your desk.",
                            "• Can't/Couldn't — употребляется, когда действие невозможно (в прошлом или настоящем): The TV can't/couldn't be broken. It's brand-new. She couldn't have said something so rude. She is an extremely polite person.",
                            "• Критические замечания:",
                            "• Could: You could at least be polite to her. (настоящее время) You could have waited for them to come. (прошедшее время)",
                            "• Should: He should be more patient. She should have apologised to them. (но она не сделала этого)",
                            "• Ought to: She ought to stop wasting her parents' money.",
                            "• Предложения:",
                            "• Can: Can I bring you something else? | Would: What else would you like? | Shall: Shall I pick you up from work? | Can/Could: We can rent a bike. We could go on a picnic.",
                            "• Вероятность:",
                            "• Will: He will ask her to marry him. (100% уверенность) | Should/Ought to: They should/ought to be here soon. (90% уверенность; только будущее время; это вероятно)",
                            "• Совет, рекомендация:",
                            "• Should: She should seek the help of a professional. | Ought to: Everyone ought to recycle. | Shall: Shall I complain to the Principal? (просьба о совете)",
                        ),
                        tables = emptyList()
                    ),
                )
            ),
            GrammarModule(
                number = 8,
                title = "Модуль 8",
                topics = listOf(
                    GrammarTopic(
                        title = "Conditionals: type 0/1 — Придаточные предложения условия (тип 0/1)",
                        points = listOf(
                            "• Conditionals (type 0) используются для выражения общепринятых или научных фактов. В этом типе придаточных предложений условия можно использовать when вместо if.",
                            "• Conditionals (type 1) используются для описания реальной или вероятной ситуации в будущем.",
                            "• Если придаточное условия стоит перед главным предложением, они разделяются запятой. Если главное предложение стоит перед придаточным с if, запятая не ставится.",
                            "• Примечание: С придаточными предложениями условия (тип 1) используется unless (если не) + глагол в утвердительной форме (= if + глагол в отрицательной форме): I won't tell you anything unless you promise to keep it a secret. (I won't tell you anything if you don't promise to keep it a secret.)",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Придаточное с if", "Главное предложение"),
                                rows = listOf(
                                    listOf("If/When + present simple", "Present Simple"),
                                    listOf("If/When yellow is mixed with blue we have green.", ""),
                                )
                            ),
                            GrammarTable(
                                headers = listOf("Придаточное с if", "Главное предложение"),
                                rows = listOf(
                                    listOf("If + Present Simple", "Future Simple, Imperative, can/must/may + infinitive"),
                                    listOf("If Tom comes home early, he will have time for reading. If Tom comes home early, we can go to the cinema.", ""),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Conditionals: type 2 & 3 — Придаточные предложения условия (тип 2 & 3)",
                        points = listOf(
                            "• Conditionals (type 2) используются для описания воображаемой ситуации, которая маловероятна для настоящего и будущего. В придаточном предложении с if в 1-м и 3-м лице единственного числа употребляется как were, так и was. Также используется структура If I were you ... (на твоём/вашем месте) для того, чтобы дать совет.",
                            "• Conditionals (type 3) используются для описания нереальной ситуации в прошлом. Они также используются для выражения сожаления или критики по поводу невыполненного в прошлом действия.",
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Придаточное с if", "Главное предложение"),
                                rows = listOf(
                                    listOf("If + Past Simple/Past Continuous", "would/could/might + infinitive"),
                                    listOf("If Pete lost his job, things would be very difficult for this family. If I were you, I wouldn't buy those shoes. If they weren't making so much noise, I could concentrate on my work.", ""),
                                )
                            ),
                            GrammarTable(
                                headers = listOf("Придаточное с if", "Главное предложение"),
                                rows = listOf(
                                    listOf("If + Past Simple/Past Perfect Continuous (Past Perfect)", "would/could/might + perfect infinitive"),
                                    listOf("If our team hadn't lost the match, it would have won the championship. If they had been driving more carefully, they wouldn't have had an accident.", ""),
                                )
                            ),
                        )
                    ),
                )
            ),
            GrammarModule(
                number = 9,
                title = "Словообразование (Word Formation)",
                topics = listOf(
                    GrammarTopic(
                        title = "Таблица 1: Аффиксация (Word formation)",
                        points = listOf(
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Part of speech", "Formed from", "Prefix", "Suffix", "Example"),
                                rows = listOf(
                                    listOf("nouns", "nouns", "un-", "-ment", "unemployment"),
                                    listOf("", "nouns", "in-/im-", "", "inability, impossibility"),
                                    listOf("", "nouns", "", "-ist", "journalist"),
                                    listOf("", "nouns", "", "-ship", "relationship"),
                                    listOf("", "verbs", "", "-ance/-ence", "appearance, competence"),
                                    listOf("", "verbs", "", "-er/-or", "engineer, sailor"),
                                    listOf("", "verbs", "", "-ing", "hiking"),
                                    listOf("", "verbs", "", "-ment", "government"),
                                    listOf("", "verbs", "", "-sion/-tion", "revision, relation"),
                                    listOf("", "adjectives", "", "-ness", "happiness"),
                                    listOf("adjectives", "nouns", "", "-ian/-an", "Canadian, American"),
                                    listOf("", "nouns", "", "-al", "educational"),
                                    listOf("", "nouns", "", "-ful", "useful"),
                                    listOf("", "nouns", "", "-ic", "optimistic"),
                                    listOf("", "nouns", "", "-ly", "friendly"),
                                    listOf("", "nouns", "", "-al", "functional"),
                                    listOf("", "nouns", "", "-y", "dirty"),
                                    listOf("", "nouns", "", "-ous", "dangerous"),
                                    listOf("", "noun", "", "-less", "helpless"),
                                    listOf("", "verbs", "", "-able/-ible", "enjoyable/sensible"),
                                    listOf("", "verbs", "", "-ing", "entertaining"),
                                    listOf("", "verbs", "", "-ive/-ative", "impressive/informative"),
                                    listOf("", "verbs", "", "-ed", "bored"),
                                    listOf("", "adjectives", "inter-", "", "international"),
                                    listOf("", "adjectives", "un-, in-/im-, il-, ir-", "", "unbelievable, impossible, illogical, irresponsible"),
                                    listOf("", "adjectives", "dis-", "", "disinterested"),
                                    listOf("verbs", "adjectives/nouns", "", "-ise/-ize", "realise, hospitalise"),
                                    listOf("", "verbs", "re-", "", "remind"),
                                    listOf("", "verbs", "dis-", "", "dismiss"),
                                    listOf("", "verbs", "mis-", "", "misunderstand"),
                                    listOf("", "adjectives", "", "-en", "widen"),
                                    listOf("adverbs", "adjectives", "", "-ly", "really"),
                                    listOf("", "adverbs", "in-/im-", "", "incorrectly/impolitely"),
                                    listOf("numerals", "numerals", "", "-teen/-ty", "thirteen/twenty"),
                                    listOf("", "numerals", "", "-th", "eleventh"),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Таблица 2: Словосложение (Compounds)",
                        points = listOf(
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Part of speech", "Type", "Example"),
                                rows = listOf(
                                    listOf("nouns", "noun + preposition + noun", "mother-in-law"),
                                    listOf("nouns", "adjective + noun", "greenhouse"),
                                    listOf("adjectives", "adjective + noun + -ed", "blue-eyed"),
                                    listOf("adjectives", "adjective + present participle/past participle", "good-looking, kind-hearted"),
                                    listOf("adjectives", "adverb + past participle", "well-known"),
                                )
                            ),
                        )
                    ),
                    GrammarTopic(
                        title = "Таблица 3: Конверсия (Conversion)",
                        points = listOf(
                        ),
                        tables = listOf(
                            GrammarTable(
                                headers = listOf("Part of speech", "Formed from", "Example"),
                                rows = listOf(
                                    listOf("nouns", "adjectives", "the poor"),
                                    listOf("verbs", "adjectives", "cool"),
                                    listOf("nouns", "verbs", "walk"),
                                    listOf("verbs", "nouns", "harvest"),
                                )
                            ),
                        )
                    ),
                )
            ),
        )
    }
}

data class IrregularVerb(
    val infinitive: String,
    val past: String,
    val pastParticiple: String,
    val translation: String
)

object SchoolIrregularVerbs {
    val verbs: List<IrregularVerb> by lazy {
        listOf(
            IrregularVerb("be", "was", "been", "быть"),
            IrregularVerb("beat", "beat", "beaten", "бить"),
            IrregularVerb("become", "became", "become", "становиться"),
            IrregularVerb("begin", "began", "begun", "начинать"),
            IrregularVerb("bite", "bit", "bitten", "кусать"),
            IrregularVerb("blow", "blew", "blown", "дуть"),
            IrregularVerb("break", "broke", "broken", "ломать"),
            IrregularVerb("bring", "brought", "brought", "приносить"),
            IrregularVerb("build", "built", "built", "строить"),
            IrregularVerb("burn", "burnt (burned)", "burnt (burned)", "гореть, жечь"),
            IrregularVerb("burst", "burst", "burst", "взрываться, лопаться"),
            IrregularVerb("buy", "bought", "bought", "покупать"),
            IrregularVerb("can", "could", "(been able to)", "мочь, уметь"),
            IrregularVerb("catch", "caught", "caught", "ловить"),
            IrregularVerb("choose", "chose", "chosen", "выбирать"),
            IrregularVerb("come", "came", "come", "приходить"),
            IrregularVerb("cost", "cost", "cost", "стоить"),
            IrregularVerb("cut", "cut", "cut", "резать"),
            IrregularVerb("deal", "dealt", "dealt", "иметь дело"),
            IrregularVerb("dig", "dug", "dug", "копать"),
            IrregularVerb("do", "did", "done", "делать"),
            IrregularVerb("draw", "drew", "drawn", "рисовать, тащить"),
            IrregularVerb("dream", "dreamt (dreamed)", "dreamt (dreamed)", "мечтать, видеть сны"),
            IrregularVerb("drink", "drank", "drunk", "пить"),
            IrregularVerb("drive", "drove", "driven", "водить (машину)"),
            IrregularVerb("eat", "ate", "eaten", "есть, кушать"),
            IrregularVerb("fall", "fell", "fallen", "падать"),
            IrregularVerb("feed", "fed", "fed", "кормить"),
            IrregularVerb("feel", "felt", "felt", "чувствовать"),
            IrregularVerb("fight", "fought", "fought", "драться, сражаться"),
            IrregularVerb("find", "found", "found", "находить"),
            IrregularVerb("fly", "flew", "flown", "летать"),
            IrregularVerb("forbid", "forbade", "forbidden", "запрещать"),
            IrregularVerb("forget", "forgot", "forgotten", "забывать"),
            IrregularVerb("forgive", "forgave", "forgiven", "прощать"),
            IrregularVerb("freeze", "froze", "frozen", "замерзать"),
            IrregularVerb("get", "got", "got", "получать, становиться"),
            IrregularVerb("give", "gave", "given", "давать"),
            IrregularVerb("go", "went", "gone", "идти, ехать"),
            IrregularVerb("grow", "grew", "grown", "расти, выращивать"),
            IrregularVerb("hang", "hung (hanged)", "hung (hanged)", "вешать, висеть"),
            IrregularVerb("have", "had", "had", "иметь"),
            IrregularVerb("hear", "heard", "heard", "слышать"),
            IrregularVerb("hide", "hid", "hidden", "прятать(ся)"),
            IrregularVerb("hit", "hit", "hit", "ударять"),
            IrregularVerb("hold", "held", "held", "держать"),
            IrregularVerb("hurt", "hurt", "hurt", "ранить, причинять боль"),
            IrregularVerb("keep", "kept", "kept", "хранить, держать"),
            IrregularVerb("know", "knew", "known", "знать"),
            IrregularVerb("lay", "laid", "laid", "класть, положить"),
            IrregularVerb("lead", "led", "led", "вести"),
            IrregularVerb("learn", "learnt (learned)", "learnt (learned)", "учить(ся)"),
            IrregularVerb("leave", "left", "left", "покидать, оставлять, уезжать"),
            IrregularVerb("lend", "lent", "lent", "одалживать, давать взаймы"),
            IrregularVerb("let", "let", "let", "позволять, разрешать"),
            IrregularVerb("lie", "lay", "lain", "лежать"),
            IrregularVerb("light", "lit", "lit", "зажигать, освещать"),
            IrregularVerb("lose", "lost", "lost", "терять"),
            IrregularVerb("make", "made", "made", "делать, изготавливать"),
            IrregularVerb("mean", "meant", "meant", "значить, иметь в виду"),
            IrregularVerb("meet", "met", "met", "встречать"),
            IrregularVerb("pay", "paid", "paid", "платить"),
            IrregularVerb("put", "put", "put", "класть, ставить"),
            IrregularVerb("read", "read", "read", "читать"),
            IrregularVerb("ride", "rode", "ridden", "ездить верхом, кататься"),
            IrregularVerb("ring", "rang", "rung", "звонить"),
            IrregularVerb("rise", "rose", "risen", "подниматься"),
            IrregularVerb("run", "ran", "run", "бежать"),
            IrregularVerb("say", "said", "said", "говорить, сказать"),
            IrregularVerb("see", "saw", "seen", "видеть"),
            IrregularVerb("sell", "sold", "sold", "продавать"),
            IrregularVerb("send", "sent", "sent", "посылать"),
            IrregularVerb("set", "set", "set", "устанавливать, ставить"),
            IrregularVerb("sew", "sewed", "sewn", "шить"),
            IrregularVerb("shake", "shook", "shaken", "трясти"),
            IrregularVerb("shine", "shone", "shone", "светить, сиять"),
            IrregularVerb("shoot", "shot", "shot", "стрелять"),
            IrregularVerb("show", "showed", "shown", "показывать"),
            IrregularVerb("shut", "shut", "shut", "закрывать"),
            IrregularVerb("sing", "sang", "sung", "петь"),
            IrregularVerb("sit", "sat", "sat", "сидеть"),
            IrregularVerb("sleep", "slept", "slept", "спать"),
            IrregularVerb("smell", "smelt (smelled)", "smelt (smelled)", "нюхать, пахнуть"),
            IrregularVerb("speak", "spoke", "spoken", "говорить"),
            IrregularVerb("spell", "spelt (spelled)", "spelt (spelled)", "писать или произносить по буквам"),
            IrregularVerb("spend", "spent", "spent", "тратить, проводить (время)"),
            IrregularVerb("stand", "stood", "stood", "стоять"),
            IrregularVerb("steal", "stole", "stolen", "красть"),
            IrregularVerb("stick", "stuck", "stuck", "приклеивать, прилипать"),
            IrregularVerb("sting", "stung", "stung", "жалить"),
            IrregularVerb("swear", "swore", "sworn", "клясться, ругаться"),
            IrregularVerb("sweep", "swept", "swept", "мести, подметать"),
            IrregularVerb("swim", "swam", "swum", "плавать"),
            IrregularVerb("take", "took", "taken", "брать, взять"),
            IrregularVerb("teach", "taught", "taught", "учить, обучать"),
            IrregularVerb("tear", "tore", "torn", "рвать"),
            IrregularVerb("tell", "told", "told", "рассказывать, сказать"),
            IrregularVerb("think", "thought", "thought", "думать"),
            IrregularVerb("throw", "threw", "thrown", "бросать"),
            IrregularVerb("understand", "understood", "understood", "понимать"),
            IrregularVerb("wake", "woke", "woken", "просыпаться, будить"),
            IrregularVerb("wear", "wore", "worn", "носить (одежду)"),
            IrregularVerb("win", "won", "won", "выигрывать, побеждать"),
            IrregularVerb("write", "wrote", "written", "писать"),
        )
    }
}