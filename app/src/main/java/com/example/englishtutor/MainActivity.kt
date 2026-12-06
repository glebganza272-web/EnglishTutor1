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
    val isCustom: Boolean = false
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
                            if (targetState == "settings" || targetState == "dictionary" || targetState == "minigame" || (initialState == "start" && targetState == "chat")) {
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
                                onDictionaryClick = { currentScreen = "dictionary" },
                                onSettingsClick = { currentScreen = "settings" },
                                onExitClick = { (context as? Activity)?.finish() }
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
                                onBack = { currentScreen = "start" },
                                onOpenMiniGames = { currentScreen = "minigame" }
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
                    text = "Словарь (Модули 1–8)",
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
                            DictWord("benefit", "извлекать выгоду/пользу", 1, "Socialising", "1a"),
                            DictWord("bite one’s lip", "кусать губы", 1, "Socialising", "1a"),
                            DictWord("blush", "краснеть (от смущения)", 1, "Socialising", "1a"),
                            DictWord("break the ice", "растопить лед, разрядить обстановку", 1, "Socialising", "1a"),
                            DictWord("care about", "заботиться о", 1, "Socialising", "1a"),
                            DictWord("caring", "заботливый", 1, "Socialising", "1a"),
                            DictWord("clench one’s fist/teeth", "сжимать кулаки/зубы", 1, "Socialising", "1a"),
                            DictWord("confident", "уверенный в себе", 1, "Socialising", "1a"),
                            DictWord("cross one’s arms", "скрестить руки на груди", 1, "Socialising", "1a"),
                            DictWord("develop interests", "развивать интересы", 1, "Socialising", "1a"),
                            DictWord("develop listening skills", "развивать навыки слушания", 1, "Socialising", "1a"),
                            DictWord("furious", "разъяренный, взбешенный", 1, "Socialising", "1a"),
                            DictWord("generous", "щедрый", 1, "Socialising", "1a"),
                            DictWord("get down", "расстраивать, угнетать", 1, "Socialising", "1a"),
                            DictWord("get involved in", "быть вовлеченным в, участвовать", 1, "Socialising", "1a"),
                            DictWord("get out there", "выходить в свет, общаться с новыми людьми", 1, "Socialising", "1a"),
                            DictWord("get to know", "познакомиться поближе, узнать получше", 1, "Socialising", "1a"),
                            DictWord("get used to", "привыкнуть к", 1, "Socialising", "1a"),
                            DictWord("honest", "честный", 1, "Socialising", "1a"),
                            DictWord("insincere", "неискренний", 1, "Socialising", "1a"),
                            DictWord("irritate", "раздражать", 1, "Socialising", "1a"),
                            DictWord("look away", "отводить взгляд", 1, "Socialising", "1a"),
                            DictWord("look down on", "смотреть свысока", 1, "Socialising", "1a"),
                            DictWord("look on the bright side of life", "смотреть на жизнь с оптимизмом", 1, "Socialising", "1a"),
                            DictWord("make sure", "убедиться", 1, "Socialising", "1a"),
                            DictWord("opportunity", "возможность", 1, "Socialising", "1a"),
                            DictWord("optimistic", "оптимистичный", 1, "Socialising", "1a"),
                            DictWord("patient", "терпеливый", 1, "Socialising", "1a"),
                            DictWord("pessimistic", "пессимистичный", 1, "Socialising", "1a"),
                            DictWord("raise one’s eyebrows", "поднимать брови (от удивления)", 1, "Socialising", "1a"),
                            DictWord("reliable", "надежный", 1, "Socialising", "1a"),
                            DictWord("scratch one’s head", "чесать затылок (в раздумьях)", 1, "Socialising", "1a"),
                            DictWord("selfish", "эгоистичный", 1, "Socialising", "1a"),
                            DictWord("sensitive", "чуткий, чувствительный", 1, "Socialising", "1a"),
                            DictWord("shrug one’s shoulders", "пожимать плечами", 1, "Socialising", "1a"),
                            DictWord("shy", "застенчивый", 1, "Socialising", "1a"),
                            DictWord("sincere", "искренний", 1, "Socialising", "1a"),
                            DictWord("sociable", "общительный", 1, "Socialising", "1a"),
                            DictWord("stubborn", "упрямый", 1, "Socialising", "1a"),
                            DictWord("sweat", "потеть", 1, "Socialising", "1a"),
                            DictWord("take over", "захватить, взять под контроль", 1, "Socialising", "1a"),
                            DictWord("tap one’s foot", "притопывать ногой", 1, "Socialising", "1a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "1b",
                        words = listOf(
                            DictWord("acquaintance", "знакомый", 1, "Socialising", "1b"),
                            DictWord("annoyed", "раздраженный", 1, "Socialising", "1b"),
                            DictWord("approach", "подходить, приближаться", 1, "Socialising", "1b"),
                            DictWord("argue", "спорить", 1, "Socialising", "1b"),
                            DictWord("argument", "спор, ссора", 1, "Socialising", "1b"),
                            DictWord("be an only child", "быть единственным ребенком в семье", 1, "Socialising", "1b"),
                            DictWord("fancy", "нравиться (кто-то)", 1, "Socialising", "1b"),
                            DictWord("frustrated", "разочарованный, расстроенный", 1, "Socialising", "1b"),
                            DictWord("hang out with", "проводить время с", 1, "Socialising", "1b"),
                            DictWord("old-fashioned", "старомодный", 1, "Socialising", "1b"),
                            DictWord("privacy", "уединение, личное пространство", 1, "Socialising", "1b"),
                            DictWord("puzzled", "озадаченный", 1, "Socialising", "1b"),
                            DictWord("suspicious", "подозрительный", 1, "Socialising", "1b"),
                            DictWord("unsure", "неуверенный", 1, "Socialising", "1b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "1c",
                        words = listOf(
                            DictWord("blame", "винить", 1, "Socialising", "1c"),
                            DictWord("by heart", "наизусть", 1, "Socialising", "1c"),
                            DictWord("cute", "милый, прелестный", 1, "Socialising", "1c"),
                            DictWord("give away", "отдавать, раздавать", 1, "Socialising", "1c"),
                            DictWord("messy", "неряшливый, беспорядочный", 1, "Socialising", "1c"),
                            DictWord("naughty", "непослушный, озорной", 1, "Socialising", "1c"),
                            DictWord("stuff", "вещи, хлам", 1, "Socialising", "1c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "1d",
                        words = listOf(
                            DictWord("almond-shaped", "миндалевидные (о глазах)", 1, "Socialising", "1d"),
                            DictWord("average height", "среднего роста", 1, "Socialising", "1d"),
                            DictWord("bald", "лысый", 1, "Socialising", "1d"),
                            DictWord("be a pain in the neck", "быть занозой / невыносимым человеком", 1, "Socialising", "1d"),
                            DictWord("bossy", "любящий командовать", 1, "Socialising", "1d"),
                            DictWord("break the ice", "растопить лед", 1, "Socialising", "1d"),
                            DictWord("drive sb crazy", "сводить кого-либо с ума", 1, "Socialising", "1d"),
                            DictWord("fair hair", "светлые волосы", 1, "Socialising", "1d"),
                            DictWord("ginger hair", "рыжие волосы", 1, "Socialising", "1d"),
                            DictWord("get on sb’s nerves", "действовать кому-то на нервы", 1, "Socialising", "1d"),
                            DictWord("hold one’s tongue", "держать язык за зубами", 1, "Socialising", "1d"),
                            DictWord("medium build", "среднего телосложения", 1, "Socialising", "1d"),
                            DictWord("moody", "человек настроения, угрюмый", 1, "Socialising", "1d"),
                            DictWord("overweight", "с избыточным весом", 1, "Socialising", "1d"),
                            DictWord("plump", "полноватый, пухлый", 1, "Socialising", "1d"),
                            DictWord("sensible", "благоразумный, здравомыслящий", 1, "Socialising", "1d"),
                            DictWord("shoulder-length", "длиной до плеч", 1, "Socialising", "1d"),
                            DictWord("skinny", "тощий", 1, "Socialising", "1d"),
                            DictWord("slim", "стройный", 1, "Socialising", "1d"),
                            DictWord("speak one’s mind", "говорить то, что думаешь", 1, "Socialising", "1d"),
                            DictWord("sporty", "спортивный", 1, "Socialising", "1d"),
                            DictWord("wavy", "волнистый", 1, "Socialising", "1d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "1e",
                        words = listOf(
                            DictWord("congratulate", "поздравлять", 1, "Socialising", "1e"),
                            DictWord("express sympathy", "выражать сочувствие", 1, "Socialising", "1e"),
                            DictWord("in no time", "мгновенно, в кратчайшие сроки", 1, "Socialising", "1e"),
                            DictWord("on one’s feet", "на ногах, выздоровевший", 1, "Socialising", "1e"),
                            DictWord("speedy recovery", "скорейшее выздоровление", 1, "Socialising", "1e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "1f",
                        words = listOf(
                            DictWord("get across", "четко доносить (мысль)", 1, "Socialising", "1f"),
                            DictWord("get along (with)", "ладить с кем-либо", 1, "Socialising", "1f"),
                            DictWord("get down", "расстраивать", 1, "Socialising", "1f"),
                            DictWord("get over", "справиться, пережить, оправиться", 1, "Socialising", "1f"),
                            DictWord("get over with", "покончить с чем-либо (неприятным)", 1, "Socialising", "1f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 1",
                        title = "Culture Corner 1",
                        words = listOf(
                            DictWord("affectionate", "нежный, ласковый", 1, "Socialising", "Culture Corner 1"),
                            DictWord("cheek", "щека", 1, "Socialising", "Culture Corner 1"),
                            DictWord("hug", "объятие; обнимать", 1, "Socialising", "Culture Corner 1"),
                            DictWord("marital status", "семейное положение", 1, "Socialising", "Culture Corner 1"),
                            DictWord("offended", "обиженный", 1, "Socialising", "Culture Corner 1"),
                            DictWord("reserved", "сдержанный, скрытный", 1, "Socialising", "Culture Corner 1"),
                            DictWord("respect", "уважать", 1, "Socialising", "Culture Corner 1"),
                            DictWord("small talk", "светская беседа, разговор ни о чем", 1, "Socialising", "Culture Corner 1"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Across the Curriculum 1 (PSHE)",
                        title = "Across the Curriculum 1 (PSHE)",
                        words = listOf(
                            DictWord("accuse", "обвинять", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("annoyed", "раздосадованный", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("apologise", "извиняться", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("call sb names", "обзывать кого-либо", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("cool off", "остыть, успокоиться", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("count to 10", "сосчитать до 10", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("deal with", "справляться с, иметь дело с", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("disagreement", "разногласие", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("disappointed", "разочарованный", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("forgive", "прощать", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("get back at", "отомстить", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("hit", "ударить", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("move on", "двигаться дальше", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("open-minded", "открытый, без предрассудков", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("practise what you preach", "следовать собственным советам", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("resolve", "разрешать (конфликт)", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("scream", "кричать, визжать", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("shout", "кричать", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
                            DictWord("swear", "ругаться, сквернословить", 1, "Socialising", "Across the Curriculum 1 (PSHE)"),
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
                            DictWord("appealing", "привлекательный, аппетитный", 2, "Food & Shopping", "2a"),
                            DictWord("baked", "запеченный", 2, "Food & Shopping", "2a"),
                            DictWord("boiled", "вареный", 2, "Food & Shopping", "2a"),
                            DictWord("canteen", "столовая", 2, "Food & Shopping", "2a"),
                            DictWord("chopsticks", "палочки для еды", 2, "Food & Shopping", "2a"),
                            DictWord("fussy eater", "привередливый в еде", 2, "Food & Shopping", "2a"),
                            DictWord("grilled", "приготовленный на гриле", 2, "Food & Shopping", "2a"),
                            DictWord("mashed", "размятый, в виде пюре", 2, "Food & Shopping", "2a"),
                            DictWord("nourishing", "питательный, сытный", 2, "Food & Shopping", "2a"),
                            DictWord("obento", "обэнто (японский порционный обед)", 2, "Food & Shopping", "2a"),
                            DictWord("pickled", "маринованный, соленый", 2, "Food & Shopping", "2a"),
                            DictWord("pleasing to the eye", "радующий глаз", 2, "Food & Shopping", "2a"),
                            DictWord("poached", "пашот, сваренный без скорлупы в кипятке", 2, "Food & Shopping", "2a"),
                            DictWord("roast", "жареный, запеченный (в духовке)", 2, "Food & Shopping", "2a"),
                            DictWord("scrambled", "омлет-болтунья, взбитый", 2, "Food & Shopping", "2a"),
                            DictWord("steamed", "приготовленный на пару", 2, "Food & Shopping", "2a"),
                            DictWord("take pride in", "гордиться", 2, "Food & Shopping", "2a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "2b",
                        words = listOf(
                            DictWord("baker’s", "булочная", 2, "Food & Shopping", "2b"),
                            DictWord("bazaar", "базар", 2, "Food & Shopping", "2b"),
                            DictWord("car boot sale", "распродажа вещей из багажника машины", 2, "Food & Shopping", "2b"),
                            DictWord("chemist’s", "аптека", 2, "Food & Shopping", "2b"),
                            DictWord("flea market", "блошиный рынок", 2, "Food & Shopping", "2b"),
                            DictWord("florist’s", "цветочный магазин", 2, "Food & Shopping", "2b"),
                            DictWord("hairdresser’s", "парикмахерская", 2, "Food & Shopping", "2b"),
                            DictWord("jeweller’s", "ювелирный магазин", 2, "Food & Shopping", "2b"),
                            DictWord("newsagent’s", "газетный киоск", 2, "Food & Shopping", "2b"),
                            DictWord("optician’s", "оптика", 2, "Food & Shopping", "2b"),
                            DictWord("shopping mall", "торгово-развлекательный центр", 2, "Food & Shopping", "2b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "2c",
                        words = listOf(
                            DictWord("affect", "влиять на", 2, "Food & Shopping", "2c"),
                            DictWord("coupon", "купон", 2, "Food & Shopping", "2c"),
                            DictWord("decade", "десятилетие", 2, "Food & Shopping", "2c"),
                            DictWord("eco-bazaar", "экологический базар", 2, "Food & Shopping", "2c"),
                            DictWord("natural environment", "окружающая среда", 2, "Food & Shopping", "2c"),
                            DictWord("spending habits", "привычки в расходах", 2, "Food & Shopping", "2c"),
                            DictWord("swap", "обменивать(ся)", 2, "Food & Shopping", "2c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "2d",
                        words = listOf(
                            DictWord("a bar of chocolate", "плитка шоколада", 2, "Food & Shopping", "2d"),
                            DictWord("a pinch of salt", "щепотка соли", 2, "Food & Shopping", "2d"),
                            DictWord("a piece of cake", "пустяковое дело, пара пустяков", 2, "Food & Shopping", "2d"),
                            DictWord("a slice of bread", "ломтик хлеба", 2, "Food & Shopping", "2d"),
                            DictWord("beat", "взбивать", 2, "Food & Shopping", "2d"),
                            DictWord("chop", "мелко нарезать, рубить", 2, "Food & Shopping", "2d"),
                            DictWord("crying over spilt milk", "слезами горю не поможешь", 2, "Food & Shopping", "2d"),
                            DictWord("grate", "натирать на терке", 2, "Food & Shopping", "2d"),
                            DictWord("melt", "растапливать, плавить", 2, "Food & Shopping", "2d"),
                            DictWord("one’s cup of tea", "по вкусу / в моем вкусе", 2, "Food & Shopping", "2d"),
                            DictWord("peel", "чистить кожуру", 2, "Food & Shopping", "2d"),
                            DictWord("pour", "наливать", 2, "Food & Shopping", "2d"),
                            DictWord("spill the beans", "выдать секрет, проболтаться", 2, "Food & Shopping", "2d"),
                            DictWord("take with a pinch of salt", "относиться с недоверием / скептически", 2, "Food & Shopping", "2d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "2e",
                        words = listOf(
                            DictWord("atmosphere", "атмосфера", 2, "Food & Shopping", "2e"),
                            DictWord("bargain", "выгодная покупка", 2, "Food & Shopping", "2e"),
                            DictWord("browse", "просматривать, прицениваться", 2, "Food & Shopping", "2e"),
                            DictWord("craft", "ремесло, ручная работа", 2, "Food & Shopping", "2e"),
                            DictWord("second-hand", "подержанный, бывший в употреблении", 2, "Food & Shopping", "2e"),
                            DictWord("tight budget", "ограниченный бюджет", 2, "Food & Shopping", "2e"),
                            DictWord("vendor", "торговец, продавец", 2, "Food & Shopping", "2e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "2f",
                        words = listOf(
                            DictWord("go after", "преследовать", 2, "Food & Shopping", "2f"),
                            DictWord("go down with", "слечь с болезнью", 2, "Food & Shopping", "2f"),
                            DictWord("go off", "портиться (о еде)", 2, "Food & Shopping", "2f"),
                            DictWord("go through", "переживать, проходить через испытания", 2, "Food & Shopping", "2f"),
                            DictWord("go up", "подниматься, расти (о ценах)", 2, "Food & Shopping", "2f"),
                            DictWord("go with", "подходить, сочетаться", 2, "Food & Shopping", "2f"),
                            DictWord("go without", "обходиться без", 2, "Food & Shopping", "2f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 2",
                        title = "Culture Corner 2",
                        words = listOf(
                            DictWord("accessories", "аксессуары", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("cause", "благое дело, основание", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("charity", "благотворительность", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("donate", "жертвовать", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("fair trade", "честная торговля", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("household items", "товары для дома", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("profitable", "прибыльный", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("thrift store", "комиссионный/благотворительный магазин", 2, "Food & Shopping", "Culture Corner 2"),
                            DictWord("volunteer", "доброволец, волонтер", 2, "Food & Shopping", "Culture Corner 2"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Going Green 2",
                        title = "Going Green 2",
                        words = listOf(
                            DictWord("bleach", "отбеливать", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("decompose", "разлагаться", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("harm", "наносить вред", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("landfill site", "мусорная свалка", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("manufacturing", "производство", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("mistake for", "перепутать с", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("paper pulp", "бумажная масса", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("reusable", "многоразовый", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("verdict", "решение, приговор", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("waste", "отходы; тратить впустую", 2, "Food & Shopping", "Going Green 2"),
                            DictWord("wood chips", "древесная щепа", 2, "Food & Shopping", "Going Green 2"),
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
                            DictWord("capture", "захватывать, улавливать", 3, "Great Minds", "3a"),
                            DictWord("chimney", "дымоход", 3, "Great Minds", "3a"),
                            DictWord("craft", "судно, летательный аппарат", 3, "Great Minds", "3a"),
                            DictWord("curious", "любопытный", 3, "Great Minds", "3a"),
                            DictWord("fireplace", "камин", 3, "Great Minds", "3a"),
                            DictWord("float", "плыть по воздуху/воде, парить", 3, "Great Minds", "3a"),
                            DictWord("hot-air balloon", "воздушный шар (монгольфьер)", 3, "Great Minds", "3a"),
                            DictWord("land", "приземляться", 3, "Great Minds", "3a"),
                            DictWord("laundry", "белье для стирки", 3, "Great Minds", "3a"),
                            DictWord("safe and sound", "жив и невредим, в целости и сохранности", 3, "Great Minds", "3a"),
                            DictWord("straw", "солома", 3, "Great Minds", "3a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "3b",
                        words = listOf(
                            DictWord("accountant", "бухгалтер", 3, "Great Minds", "3b"),
                            DictWord("air traffic controller", "авиадиспетчер", 3, "Great Minds", "3b"),
                            DictWord("architect", "архитектор", 3, "Great Minds", "3b"),
                            DictWord("author", "автор, писатель", 3, "Great Minds", "3b"),
                            DictWord("cashier", "кассир", 3, "Great Minds", "3b"),
                            DictWord("deadline", "крайний срок", 3, "Great Minds", "3b"),
                            DictWord("desk job", "сидячая работа", 3, "Great Minds", "3b"),
                            DictWord("freelancer", "фрилансер, внештатный работник", 3, "Great Minds", "3b"),
                            DictWord("graphic designer", "графический дизайнер", 3, "Great Minds", "3b"),
                            DictWord("overtime", "сверхурочная работа", 3, "Great Minds", "3b"),
                            DictWord("pay rise", "повышение заработной платы", 3, "Great Minds", "3b"),
                            DictWord("salary", "фиксированная заработная плата", 3, "Great Minds", "3b"),
                            DictWord("shift", "смена", 3, "Great Minds", "3b"),
                            DictWord("traffic warden", "инспектор дорожного движения", 3, "Great Minds", "3b"),
                            DictWord("uniform", "форменная одежда", 3, "Great Minds", "3b"),
                            DictWord("vet", "ветеринар", 3, "Great Minds", "3b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "3c",
                        words = listOf(
                            DictWord("cluttered", "загроможденный, захламленный", 3, "Great Minds", "3c"),
                            DictWord("culture plate", "чашка Петри (лабораторная посуда)", 3, "Great Minds", "3c"),
                            DictWord("destroy", "разрушать, уничтожать", 3, "Great Minds", "3c"),
                            DictWord("harmful bacteria", "вредоносные бактерии", 3, "Great Minds", "3c"),
                            DictWord("laboratory", "лаборатория", 3, "Great Minds", "3c"),
                            DictWord("mould", "плесень", 3, "Great Minds", "3c"),
                            DictWord("sample", "образец", 3, "Great Minds", "3c"),
                            DictWord("sloppy", "неряшливый, небрежный", 3, "Great Minds", "3c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "3d",
                        words = listOf(
                            DictWord("again and again", "снова и снова", 3, "Great Minds", "3d"),
                            DictWord("all in all", "в итоге, в конечном счете", 3, "Great Minds", "3d"),
                            DictWord("front lines", "линия фронта", 3, "Great Minds", "3d"),
                            DictWord("isolate", "изолировать, выделять", 3, "Great Minds", "3d"),
                            DictWord("on and on", "непрерывно, без остановки", 3, "Great Minds", "3d"),
                            DictWord("radiation poisoning", "лучевая болезнь / радиационное отравление", 3, "Great Minds", "3d"),
                            DictWord("radium", "радий", 3, "Great Minds", "3d"),
                            DictWord("round and round", "по кругу", 3, "Great Minds", "3d"),
                            DictWord("step by step", "шаг за шагом, постепенно", 3, "Great Minds", "3d"),
                            DictWord("toddler", "ребенок, начинающий ходить (1–3 года)", 3, "Great Minds", "3d"),
                            DictWord("tutor", "репетитор", 3, "Great Minds", "3d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "3e",
                        words = listOf(
                            DictWord("climax event", "кульминация", 3, "Great Minds", "3e"),
                            DictWord("crawl", "ползти", 3, "Great Minds", "3e"),
                            DictWord("gasp", "вздох (от изумления/ужаса)", 3, "Great Minds", "3e"),
                            DictWord("limp", "хромать", 3, "Great Minds", "3e"),
                            DictWord("stroll", "прогуливаться", 3, "Great Minds", "3e"),
                            DictWord("torch", "фонарик", 3, "Great Minds", "3e"),
                            DictWord("treasure", "сокровище", 3, "Great Minds", "3e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "3f",
                        words = listOf(
                            DictWord("bring about", "вызывать, быть причиной", 3, "Great Minds", "3f"),
                            DictWord("bring back", "воскрешать в памяти, возвращать", 3, "Great Minds", "3f"),
                            DictWord("bring in", "приносить доход", 3, "Great Minds", "3f"),
                            DictWord("bring out", "выпускать в свет (книгу, альбом)", 3, "Great Minds", "3f"),
                            DictWord("bring round", "приводить в чувство", 3, "Great Minds", "3f"),
                            DictWord("bring up", "воспитывать (детей)", 3, "Great Minds", "3f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 3",
                        title = "Culture Corner 3",
                        words = listOf(
                            DictWord("banknote", "банкнота, купюра", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("Chief Cashier", "главный кассир", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("counterfeit", "подделывать; фальшивый", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("development", "развитие", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("economist", "экономист", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("nuisance", "досада, помеха, неприятность", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("prison reformer", "тюремный реформатор", 3, "Great Minds", "Culture Corner 3"),
                            DictWord("sterling", "стерлинг", 3, "Great Minds", "Culture Corner 3"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Across the Curriculum 3 (History)",
                        title = "Across the Curriculum 3 (History)",
                        words = listOf(
                            DictWord("capture", "захватывать", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("cross", "пересекать", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("eventually", "в конце концов", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("fortune", "целое состояние, богатство", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("harbour", "гавань, порт", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("knight", "посвящать в рыцари; рыцарь", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("port", "порт", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("route", "маршрут", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("sail", "плыть под парусом", 3, "Great Minds", "Across the Curriculum 3 (History)"),
                            DictWord("violent storm", "яростный, жестокий шторм", 3, "Great Minds", "Across the Curriculum 3 (History)"),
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
                            DictWord("advertising", "реклама", 4, "Be Yourself", "4a"),
                            DictWord("bushy", "густые (о бровях)", 4, "Be Yourself", "4a"),
                            DictWord("confidence", "уверенность", 4, "Be Yourself", "4a"),
                            DictWord("crooked", "искривленный, с горбинкой", 4, "Be Yourself", "4a"),
                            DictWord("frizzy", "вьющиеся, пушащиеся (о волосах)", 4, "Be Yourself", "4a"),
                            DictWord("mature", "взрослеть, созревать", 4, "Be Yourself", "4a"),
                            DictWord("muscular", "мускулистый", 4, "Be Yourself", "4a"),
                            DictWord("obsessed with", "одержимый чем-либо", 4, "Be Yourself", "4a"),
                            DictWord("pimple", "прыщ", 4, "Be Yourself", "4a"),
                            DictWord("pointed", "заостренный", 4, "Be Yourself", "4a"),
                            DictWord("protruding", "торчащий, оттопыренный (об ушах)", 4, "Be Yourself", "4a"),
                            DictWord("self-esteem", "самооценка", 4, "Be Yourself", "4a"),
                            DictWord("skinny", "очень худой, тощий", 4, "Be Yourself", "4a"),
                            DictWord("stare at", "пристально смотреть, пялиться", 4, "Be Yourself", "4a"),
                            DictWord("vanity", "тщеславие", 4, "Be Yourself", "4a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "4b",
                        words = listOf(
                            DictWord("baggy", "мешковатый", 4, "Be Yourself", "4b"),
                            DictWord("checked", "в клетку", 4, "Be Yourself", "4b"),
                            DictWord("cotton", "хлопок", 4, "Be Yourself", "4b"),
                            DictWord("fit", "подходить по размеру", 4, "Be Yourself", "4b"),
                            DictWord("floral", "с цветочным узором", 4, "Be Yourself", "4b"),
                            DictWord("go with", "сочетаться (о вещах)", 4, "Be Yourself", "4b"),
                            DictWord("linen", "лен", 4, "Be Yourself", "4b"),
                            DictWord("loose-fitting", "свободного покроя", 4, "Be Yourself", "4b"),
                            DictWord("match", "подходить под цвет / гармонировать", 4, "Be Yourself", "4b"),
                            DictWord("nylon", "нейлон", 4, "Be Yourself", "4b"),
                            DictWord("patterned", "с рисунком/узором", 4, "Be Yourself", "4b"),
                            DictWord("plain", "однотонный, простой", 4, "Be Yourself", "4b"),
                            DictWord("polka-dot", "в горошек", 4, "Be Yourself", "4b"),
                            DictWord("scruffy", "неряшливый, потертый", 4, "Be Yourself", "4b"),
                            DictWord("silk", "шелк", 4, "Be Yourself", "4b"),
                            DictWord("smart", "элегантный, опрятный", 4, "Be Yourself", "4b"),
                            DictWord("striped", "в полоску", 4, "Be Yourself", "4b"),
                            DictWord("suit", "идти к лицу", 4, "Be Yourself", "4b"),
                            DictWord("tight-fitting", "обтягивающий", 4, "Be Yourself", "4b"),
                            DictWord("velvet", "бархат", 4, "Be Yourself", "4b"),
                            DictWord("wool", "шерсть", 4, "Be Yourself", "4b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "4c",
                        words = listOf(
                            DictWord("ascend", "восходить, подниматься", 4, "Be Yourself", "4c"),
                            DictWord("junkyard", "свалка старых вещей", 4, "Be Yourself", "4c"),
                            DictWord("musical theatre", "музыкальный театр", 4, "Be Yourself", "4c"),
                            DictWord("whiskers", "усы (у животных)", 4, "Be Yourself", "4c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "4d",
                        words = listOf(
                            DictWord("blemish", "дефект кожи, изъян", 4, "Be Yourself", "4d"),
                            DictWord("give a hand", "помочь", 4, "Be Yourself", "4d"),
                            DictWord("keep fingers crossed", "держать кулачки / пальцы скрещенными (на удачу)", 4, "Be Yourself", "4d"),
                            DictWord("lose one’s head", "потерять голову", 4, "Be Yourself", "4d"),
                            DictWord("make sb’s hair stand on end", "волосы дыбом встают", 4, "Be Yourself", "4d"),
                            DictWord("pull sb’s leg", "морочить голову, подшучивать", 4, "Be Yourself", "4d"),
                            DictWord("put one’s foot down", "занять твердую позицию, пресечь", 4, "Be Yourself", "4d"),
                            DictWord("retouch", "ретушировать", 4, "Be Yourself", "4d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "4e",
                        words = listOf(
                            DictWord("accuse", "обвинять", 4, "Be Yourself", "4e"),
                            DictWord("bullying", "травля, буллинг", 4, "Be Yourself", "4e"),
                            DictWord("counsellor", "школьный психолог, советник", 4, "Be Yourself", "4e"),
                            DictWord("discouraged", "обескураженный, подавленный", 4, "Be Yourself", "4e"),
                            DictWord("face", "встречать лицом к лицу", 4, "Be Yourself", "4e"),
                            DictWord("pick on", "придираться, задирать", 4, "Be Yourself", "4e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "4f",
                        words = listOf(
                            DictWord("put away", "убирать на место", 4, "Be Yourself", "4f"),
                            DictWord("put off", "откладывать на потом", 4, "Be Yourself", "4f"),
                            DictWord("put on", "надевать", 4, "Be Yourself", "4f"),
                            DictWord("put out", "тушить (огонь)", 4, "Be Yourself", "4f"),
                            DictWord("put through", "соединять по телефону", 4, "Be Yourself", "4f"),
                            DictWord("put up with", "мириться с, терпеть", 4, "Be Yourself", "4f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 4",
                        title = "Culture Corner 4",
                        words = listOf(
                            DictWord("apron", "передник", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("beaver hat", "бобровая шапка", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("cloak", "плащ, накидка", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("kilt", "килт (шотландская юбка)", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("pleated", "в складку, плиссированный", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("shawl", "шаль", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("sporran", "спорран (поясная сумка к килту)", 4, "Be Yourself", "Culture Corner 4"),
                            DictWord("tartan", "ткань в шотландскую клетку", 4, "Be Yourself", "Culture Corner 4"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Going Green 4",
                        title = "Going Green 4",
                        words = listOf(
                            DictWord("bamboo", "бамбук", 4, "Be Yourself", "Going Green 4"),
                            DictWord("contaminate", "загрязнять, отравлять", 4, "Be Yourself", "Going Green 4"),
                            DictWord("eco-fleece", "эко-флис", 4, "Be Yourself", "Going Green 4"),
                            DictWord("fibre", "волокно", 4, "Be Yourself", "Going Green 4"),
                            DictWord("flax", "лен (растение)", 4, "Be Yourself", "Going Green 4"),
                            DictWord("organic", "экологически чистый, органический", 4, "Be Yourself", "Going Green 4"),
                            DictWord("pesticide", "пестицид", 4, "Be Yourself", "Going Green 4"),
                            DictWord("soil", "почва", 4, "Be Yourself", "Going Green 4"),
                            DictWord("weave", "ткать", 4, "Be Yourself", "Going Green 4"),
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
                            DictWord("avalanche", "снежная лавина", 5, "Global Issues", "5a"),
                            DictWord("bury", "хоронить, заваливать", 5, "Global Issues", "5a"),
                            DictWord("collapse", "рушиться, обваливаться", 5, "Global Issues", "5a"),
                            DictWord("crack", "давать трещину, трескаться", 5, "Global Issues", "5a"),
                            DictWord("cyclone", "циклон", 5, "Global Issues", "5a"),
                            DictWord("disaster", "катастрофа, бедствие", 5, "Global Issues", "5a"),
                            DictWord("drown", "тонуть", 5, "Global Issues", "5a"),
                            DictWord("drought", "засуха", 5, "Global Issues", "5a"),
                            DictWord("earthquake", "землетрясение", 5, "Global Issues", "5a"),
                            DictWord("flood", "наводнение", 5, "Global Issues", "5a"),
                            DictWord("hurricane", "ураган", 5, "Global Issues", "5a"),
                            DictWord("massive waves", "гигантские волны", 5, "Global Issues", "5a"),
                            DictWord("occur", "происходить, случаться", 5, "Global Issues", "5a"),
                            DictWord("survivor", "выживший", 5, "Global Issues", "5a"),
                            DictWord("tornado", "торнадо, смерч", 5, "Global Issues", "5a"),
                            DictWord("tsunami", "цунами", 5, "Global Issues", "5a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "5b",
                        words = listOf(
                            DictWord("child labour", "детский труд", 5, "Global Issues", "5b"),
                            DictWord("crop", "урожай", 5, "Global Issues", "5b"),
                            DictWord("endangered species", "вымирающие виды", 5, "Global Issues", "5b"),
                            DictWord("famine", "голод", 5, "Global Issues", "5b"),
                            DictWord("global warming", "глобальное потепление", 5, "Global Issues", "5b"),
                            DictWord("greenhouse gases", "парниковые газы", 5, "Global Issues", "5b"),
                            DictWord("homelessness", "бездомность", 5, "Global Issues", "5b"),
                            DictWord("melt", "таять", 5, "Global Issues", "5b"),
                            DictWord("poverty", "нищета, бедность", 5, "Global Issues", "5b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "5c",
                        words = listOf(
                            DictWord("capable of", "способный на", 5, "Global Issues", "5c"),
                            DictWord("distance", "расстояние", 5, "Global Issues", "5c"),
                            DictWord("noise", "шум", 5, "Global Issues", "5c"),
                            DictWord("predict", "предсказывать", 5, "Global Issues", "5c"),
                            DictWord("pressure", "давление", 5, "Global Issues", "5c"),
                            DictWord("vibration", "вибрация, колебание", 5, "Global Issues", "5c"),
                            DictWord("warden", "смотритель (парка)", 5, "Global Issues", "5c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "5d",
                        words = listOf(
                            DictWord("be on cloud nine", "быть на седьмом небе от счастья", 5, "Global Issues", "5d"),
                            DictWord("clear up", "проясняться (о погоде)", 5, "Global Issues", "5d"),
                            DictWord("drizzle", "моросить; мелкий дождь", 5, "Global Issues", "5d"),
                            DictWord("feel under the weather", "неважно себя чувствовать", 5, "Global Issues", "5d"),
                            DictWord("heavy rain", "ливень, сильный дождь", 5, "Global Issues", "5d"),
                            DictWord("howl", "завывать (о ветре)", 5, "Global Issues", "5d"),
                            DictWord("meteorologist", "метеоролог", 5, "Global Issues", "5d"),
                            DictWord("nippy", "морозный, колющий (о холоде)", 5, "Global Issues", "5d"),
                            DictWord("pour", "лить как из ведра", 5, "Global Issues", "5d"),
                            DictWord("roar", "греметь, реветь (о грозе)", 5, "Global Issues", "5d"),
                            DictWord("save up for a rainy day", "откладывать на черный день", 5, "Global Issues", "5d"),
                            DictWord("scorching sun", "палящее, обжигающее солнце", 5, "Global Issues", "5d"),
                            DictWord("see which way the wind blows", "держать нос по ветру", 5, "Global Issues", "5d"),
                            DictWord("whistle", "свистеть (о ветре)", 5, "Global Issues", "5d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "5e",
                        words = listOf(
                            DictWord("car-pooling", "совместное использование автомобилей", 5, "Global Issues", "5e"),
                            DictWord("commute", "ездить на работу/учебу", 5, "Global Issues", "5e"),
                            DictWord("consequently", "следовательно", 5, "Global Issues", "5e"),
                            DictWord("decompose", "разлагаться", 5, "Global Issues", "5e"),
                            DictWord("garbage", "мусор", 5, "Global Issues", "5e"),
                            DictWord("solution", "решение", 5, "Global Issues", "5e"),
                            DictWord("traffic jam", "автомобильная пробка", 5, "Global Issues", "5e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "5f",
                        words = listOf(
                            DictWord("call for", "требовать (мер, действий)", 5, "Global Issues", "5f"),
                            DictWord("call in", "вызывать специалиста", 5, "Global Issues", "5f"),
                            DictWord("call off", "отменять", 5, "Global Issues", "5f"),
                            DictWord("call on", "навещать (официально)", 5, "Global Issues", "5f"),
                            DictWord("call out", "звать на помощь", 5, "Global Issues", "5f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 5",
                        title = "Culture Corner 5",
                        words = listOf(
                            DictWord("fringe", "челка", 5, "Global Issues", "Culture Corner 5"),
                            DictWord("grazing ground", "пастбище", 5, "Global Issues", "Culture Corner 5"),
                            DictWord("hairy", "волосатый, лохматый", 5, "Global Issues", "Culture Corner 5"),
                            DictWord("Highland coo", "шотландская высокогорная корова", 5, "Global Issues", "Culture Corner 5"),
                            DictWord("horn", "рог", 5, "Global Issues", "Culture Corner 5"),
                            DictWord("shaggy", "косматый, лохматый", 5, "Global Issues", "Culture Corner 5"),
                            DictWord("withstand", "выдерживать, противостоять", 5, "Global Issues", "Culture Corner 5"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Across the Curriculum 5 (Science)",
                        title = "Across the Curriculum 5 (Science)",
                        words = listOf(
                            DictWord("bounce", "отскакивать, подпрыгивать", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("bathtub", "ванна", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("funnel", "воронка", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("hailstone", "градина", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("plughole", "сливное отверстие", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("rip", "отрывать, сдирать", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("scale", "шкала", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("slippery", "скользкий", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("swirl", "кружиться воронкой, вихрем", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("toss", "подбрасывать", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("tube", "труба", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("twist", "закручиваться", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
                            DictWord("uproot", "вырывать с корнем", 5, "Global Issues", "Across the Curriculum 5 (Science)"),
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
                            DictWord("broaden the mind", "расширять кругозор", 6, "Culture Exchanges", "6a"),
                            DictWord("campfire", "костер", 6, "Culture Exchanges", "6a"),
                            DictWord("centuries", "века, столетия", 6, "Culture Exchanges", "6a"),
                            DictWord("covered wagon", "фургон первых переселенцев", 6, "Culture Exchanges", "6a"),
                            DictWord("explore", "исследовать", 6, "Culture Exchanges", "6a"),
                            DictWord("landscape", "ландшафт, пейзаж", 6, "Culture Exchanges", "6a"),
                            DictWord("nomad", "кочевник", 6, "Culture Exchanges", "6a"),
                            DictWord("reindeer sled", "оленьи санки / нарты", 6, "Culture Exchanges", "6a"),
                            DictWord("snap", "снимок, фотография", 6, "Culture Exchanges", "6a"),
                            DictWord("unspoilt", "нетронутый, первозданный", 6, "Culture Exchanges", "6a"),
                            DictWord("valley", "долина", 6, "Culture Exchanges", "6a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "6b",
                        words = listOf(
                            DictWord("break down", "ломаться (о машине)", 6, "Culture Exchanges", "6b"),
                            DictWord("delighted", "восхищенный, радостный", 6, "Culture Exchanges", "6b"),
                            DictWord("flat tyre", "спущенная шина, прокол колеса", 6, "Culture Exchanges", "6b"),
                            DictWord("frustrated", "раздосадованный", 6, "Culture Exchanges", "6b"),
                            DictWord("get seasick", "укачивать (морская болезнь)", 6, "Culture Exchanges", "6b"),
                            DictWord("get sunstroke", "получить солнечный удар", 6, "Culture Exchanges", "6b"),
                            DictWord("irritated", "раздраженный", 6, "Culture Exchanges", "6b"),
                            DictWord("lose the way", "сбиться с пути, заблудиться", 6, "Culture Exchanges", "6b"),
                            DictWord("relieved", "испытавший облегчение", 6, "Culture Exchanges", "6b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "6c",
                        words = listOf(
                            DictWord("itinerary", "маршрут поездки", 6, "Culture Exchanges", "6c"),
                            DictWord("solo trip", "одиночное путешествие", 6, "Culture Exchanges", "6c"),
                            DictWord("unattended", "оставленный без присмотра", 6, "Culture Exchanges", "6c"),
                            DictWord("valid", "действительный, имеющий силу", 6, "Culture Exchanges", "6c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "6d",
                        words = listOf(
                            DictWord("aisle seat", "место у прохода", 6, "Culture Exchanges", "6d"),
                            DictWord("be in the same boat", "быть в одной лодке (в одинаковом положении)", 6, "Culture Exchanges", "6d"),
                            DictWord("board", "садиться на борт (самолета, корабля)", 6, "Culture Exchanges", "6d"),
                            DictWord("buffet car", "вагон-буфет", 6, "Culture Exchanges", "6d"),
                            DictWord("drive sb up the wall", "доводить до белого каления", 6, "Culture Exchanges", "6d"),
                            DictWord("fare", "плата за проезд", 6, "Culture Exchanges", "6d"),
                            DictWord("hit the road", "отправиться в путь", 6, "Culture Exchanges", "6d"),
                            DictWord("merchandise", "товары", 6, "Culture Exchanges", "6d"),
                            DictWord("off the beaten track", "в глуши, вдалеке от проторенных троп", 6, "Culture Exchanges", "6d"),
                            DictWord("paddlewheel", "гребное колесо", 6, "Culture Exchanges", "6d"),
                            DictWord("propeller", "винт, пропеллер", 6, "Culture Exchanges", "6d"),
                            DictWord("ship sb off", "отправлять кого-то подальше", 6, "Culture Exchanges", "6d"),
                            DictWord("steamboat", "пароход", 6, "Culture Exchanges", "6d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "6e",
                        words = listOf(
                            DictWord("accommodation", "жилье, размещение", 6, "Culture Exchanges", "6e"),
                            DictWord("contribute", "вносить вклад", 6, "Culture Exchanges", "6e"),
                            DictWord("exchange student", "студент по обмену", 6, "Culture Exchanges", "6e"),
                            DictWord("gratitude", "благодарность", 6, "Culture Exchanges", "6e"),
                            DictWord("hospitality", "гостеприимство", 6, "Culture Exchanges", "6e"),
                            DictWord("host family", "принимающая семья", 6, "Culture Exchanges", "6e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "6f",
                        words = listOf(
                            DictWord("set aside", "откладывать (деньги)", 6, "Culture Exchanges", "6f"),
                            DictWord("set back", "задерживать", 6, "Culture Exchanges", "6f"),
                            DictWord("set in", "наступать, устанавливаться (о сезоне/погоде)", 6, "Culture Exchanges", "6f"),
                            DictWord("set off", "отправляться в путешествие", 6, "Culture Exchanges", "6f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 6",
                        title = "Culture Corner 6",
                        words = listOf(
                            DictWord("bank", "берег реки", 6, "Culture Exchanges", "Culture Corner 6"),
                            DictWord("barrier", "барьер, заграждение", 6, "Culture Exchanges", "Culture Corner 6"),
                            DictWord("drown", "тонуть", 6, "Culture Exchanges", "Culture Corner 6"),
                            DictWord("freeze", "замерзать", 6, "Culture Exchanges", "Culture Corner 6"),
                            DictWord("frost fair", "ярмарка на льду реки", 6, "Culture Exchanges", "Culture Corner 6"),
                            DictWord("source", "исток реки", 6, "Culture Exchanges", "Culture Corner 6"),
                            DictWord("trade route", "торговый путь", 6, "Culture Exchanges", "Culture Corner 6"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Going Green 6",
                        title = "Going Green 6",
                        words = listOf(
                            DictWord("acid rain", "кислотный дождь", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("air pollution", "загрязнение воздуха", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("carve", "вырезать, высекать по камню", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("cliff", "утес, скала", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("drain", "осушать; сток", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("monument", "памятник", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("sandstone", "песчаник", 6, "Culture Exchanges", "Going Green 6"),
                            DictWord("threaten", "угрожать", 6, "Culture Exchanges", "Going Green 6"),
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
                            DictWord("broadband", "широкополосный доступ", 7, "Education", "7a"),
                            DictWord("bulletin board", "доска объявлений / форум", 7, "Education", "7a"),
                            DictWord("distract", "отвлекать", 7, "Education", "7a"),
                            DictWord("gadget", "устройство, гаджет", 7, "Education", "7a"),
                            DictWord("generation", "поколение", 7, "Education", "7a"),
                            DictWord("household", "домохозяйство, семья", 7, "Education", "7a"),
                            DictWord("media usage", "использование средств массовой информации", 7, "Education", "7a"),
                            DictWord("multitask", "решать несколько задач одновременно", 7, "Education", "7a"),
                            DictWord("send text messages", "отправлять текстовые сообщения", 7, "Education", "7a"),
                            DictWord("surf the Net", "сидеть в интернете", 7, "Education", "7a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "7b",
                        words = listOf(
                            DictWord("cheat", "списывать, жульничать", 7, "Education", "7b"),
                            DictWord("cram for", "зубрить перед экзаменом", 7, "Education", "7b"),
                            DictWord("fail an exam", "провалить экзамен", 7, "Education", "7b"),
                            DictWord("pass an exam", "сдать экзамен", 7, "Education", "7b"),
                            DictWord("progress", "прогресс, успеваемость", 7, "Education", "7b"),
                            DictWord("report card", "табель успеваемости", 7, "Education", "7b"),
                            DictWord("resit", "пересдавать (экзамен)", 7, "Education", "7b"),
                            DictWord("revise", "повторять пройденный материал", 7, "Education", "7b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "7c",
                        words = listOf(
                            DictWord("attend", "посещать", 7, "Education", "7c"),
                            DictWord("boarding school", "школа-пансион", 7, "Education", "7c"),
                            DictWord("deduction", "логический вывод, дедукция", 7, "Education", "7c"),
                            DictWord("single-sex school", "школа раздельного обучения", 7, "Education", "7c"),
                            DictWord("specialist school", "специализированная школа", 7, "Education", "7c"),
                            DictWord("uniform", "школьная форма", 7, "Education", "7c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "7d",
                        words = listOf(
                            DictWord("bark up the wrong tree", "идти по ложному следу", 7, "Education", "7d"),
                            DictWord("be in the news", "быть в центре внимания СМИ", 7, "Education", "7d"),
                            DictWord("colleague", "коллега", 7, "Education", "7d"),
                            DictWord("foreign correspondent", "иностранный корреспондент", 7, "Education", "7d"),
                            DictWord("front-page news", "новость с первой полосы", 7, "Education", "7d"),
                            DictWord("hit the headlines", "попасть в заголовки", 7, "Education", "7d"),
                            DictWord("make the news", "попасть в новости", 7, "Education", "7d"),
                            DictWord("news presenter", "ведущий новостей", 7, "Education", "7d"),
                            DictWord("producer", "продюсер", 7, "Education", "7d"),
                            DictWord("sub-editor", "выпускающий редактор", 7, "Education", "7d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "7e",
                        words = listOf(
                            DictWord("broaden one’s mind", "расширять кругозор", 7, "Education", "7e"),
                            DictWord("distance learning", "дистанционное обучение", 7, "Education", "7e"),
                            DictWord("for-and-against essay", "эссе «за и против»", 7, "Education", "7e"),
                            DictWord("in conclusion", "в заключение", 7, "Education", "7e"),
                            DictWord("on the other hand", "с другой стороны", 7, "Education", "7e"),
                            DictWord("technology", "технология", 7, "Education", "7e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "7f",
                        words = listOf(
                            DictWord("give away", "отдавать, раздавать; выдавать секрет", 7, "Education", "7f"),
                            DictWord("give back", "возвращать", 7, "Education", "7f"),
                            DictWord("give off", "выделять, испускать (запах, тепло)", 7, "Education", "7f"),
                            DictWord("give out", "распределять, раздавать", 7, "Education", "7f"),
                            DictWord("give up", "бросать привычку, сдаваться", 7, "Education", "7f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 7",
                        title = "Culture Corner 7",
                        words = listOf(
                            DictWord("ancient manuscript", "древняя рукопись", 7, "Education", "Culture Corner 7"),
                            DictWord("alumni", "выпускники", 7, "Education", "Culture Corner 7"),
                            DictWord("graduate", "выпускник; оканчивать вуз", 7, "Education", "Culture Corner 7"),
                            DictWord("library", "библиотека", 7, "Education", "Culture Corner 7"),
                            DictWord("proud history", "славная история", 7, "Education", "Culture Corner 7"),
                            DictWord("undergraduate", "студент бакалавриата", 7, "Education", "Culture Corner 7"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Across the Curriculum 7 (ICT)",
                        title = "Across the Curriculum 7 (ICT)",
                        words = listOf(
                            DictWord("browse", "просматривать страницы в сети", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("click", "кликать мышкой", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("computer network", "компьютерная сеть", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("crash", "давать сбой (о программе, системе)", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("hack into", "взломать", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("icon", "значок, иконка", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("server", "сервер", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("software", "программное обеспечение", 7, "Education", "Across the Curriculum 7 (ICT)"),
                            DictWord("virus", "вирус", 7, "Education", "Across the Curriculum 7 (ICT)"),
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
                            DictWord("adrenaline rush", "прилив адреналина", 8, "Pastimes", "8a"),
                            DictWord("aerobics", "аэробика", 8, "Pastimes", "8a"),
                            DictWord("archery", "стрельба из лука", 8, "Pastimes", "8a"),
                            DictWord("bungee jumping", "прыжки с тарзанки", 8, "Pastimes", "8a"),
                            DictWord("caving", "спелеология", 8, "Pastimes", "8a"),
                            DictWord("extreme sports", "экстремальные виды спорта", 8, "Pastimes", "8a"),
                            DictWord("freediving", "фридайвинг (ныряние с задержкой дыхания)", 8, "Pastimes", "8a"),
                            DictWord("martial arts", "боевые искусства", 8, "Pastimes", "8a"),
                            DictWord("paintball", "пейнтбол", 8, "Pastimes", "8a"),
                            DictWord("paragliding", "парапланеризм", 8, "Pastimes", "8a"),
                            DictWord("pottery", "гончарное дело", 8, "Pastimes", "8a"),
                            DictWord("rock climbing", "скалолазание", 8, "Pastimes", "8a"),
                            DictWord("thrilling", "захватывающий, волнующий", 8, "Pastimes", "8a"),
                            DictWord("white-water rafting", "рафтинг по бурной воде", 8, "Pastimes", "8a"),
                            DictWord("windsurfing", "виндсерфинг", 8, "Pastimes", "8a"),
                        )
                    ),
                    DictSection(
                        sectionCode = "B",
                        title = "8b",
                        words = listOf(
                            DictWord("accept an invitation", "принять приглашение", 8, "Pastimes", "8b"),
                            DictWord("badminton", "бадминтон", 8, "Pastimes", "8b"),
                            DictWord("baseball", "бейсбол", 8, "Pastimes", "8b"),
                            DictWord("cricket", "крикет", 8, "Pastimes", "8b"),
                            DictWord("decline an invitation", "отклонить приглашение", 8, "Pastimes", "8b"),
                            DictWord("hockey", "хоккей", 8, "Pastimes", "8b"),
                            DictWord("pitch", "спортивное поле (для футбола, регби)", 8, "Pastimes", "8b"),
                            DictWord("refuse", "отказываться", 8, "Pastimes", "8b"),
                            DictWord("rugby", "регби", 8, "Pastimes", "8b"),
                            DictWord("squash", "сквош", 8, "Pastimes", "8b"),
                            DictWord("track", "легкоатлетическая дорожка", 8, "Pastimes", "8b"),
                        )
                    ),
                    DictSection(
                        sectionCode = "C",
                        title = "8c",
                        words = listOf(
                            DictWord("compete", "соревноваться", 8, "Pastimes", "8c"),
                            DictWord("defeat", "наносить поражение", 8, "Pastimes", "8c"),
                            DictWord("opponent", "соперник, оппонент", 8, "Pastimes", "8c"),
                            DictWord("score a goal", "забить гол", 8, "Pastimes", "8c"),
                            DictWord("tournament", "турнир, соревнование", 8, "Pastimes", "8c"),
                            DictWord("win a match", "выиграть матч", 8, "Pastimes", "8c"),
                        )
                    ),
                    DictSection(
                        sectionCode = "D",
                        title = "8d",
                        words = listOf(
                            DictWord("be a good sport", "уметь достойно проигрывать", 8, "Pastimes", "8d"),
                            DictWord("goggles", "защитные очки (для плавания/лыж)", 8, "Pastimes", "8d"),
                            DictWord("have a ball", "отлично проводить время", 8, "Pastimes", "8d"),
                            DictWord("learn the ropes", "осваивать азы / входить в курс дела", 8, "Pastimes", "8d"),
                            DictWord("puck", "шайба", 8, "Pastimes", "8d"),
                            DictWord("racket", "ракетка", 8, "Pastimes", "8d"),
                            DictWord("ring", "боксерский ринг", 8, "Pastimes", "8d"),
                            DictWord("rink", "ледовый каток", 8, "Pastimes", "8d"),
                            DictWord("shuttlecock", "воланчик", 8, "Pastimes", "8d"),
                            DictWord("skates", "коньки", 8, "Pastimes", "8d"),
                            DictWord("the ball is in sb’s court", "теперь ход за кем-либо (решение за тобой)", 8, "Pastimes", "8d"),
                            DictWord("weights", "гантели, утяжелители", 8, "Pastimes", "8d"),
                        )
                    ),
                    DictSection(
                        sectionCode = "E",
                        title = "8e",
                        words = listOf(
                            DictWord("annual", "ежегодный", 8, "Pastimes", "8e"),
                            DictWord("fee", "сбор, вступительная плата", 8, "Pastimes", "8e"),
                            DictWord("join a club", "вступить в клуб", 8, "Pastimes", "8e"),
                            DictWord("membership", "членство", 8, "Pastimes", "8e"),
                            DictWord("participate", "участвовать", 8, "Pastimes", "8e"),
                            DictWord("venue", "место проведения мероприятия", 8, "Pastimes", "8e"),
                        )
                    ),
                    DictSection(
                        sectionCode = "F",
                        title = "8f",
                        words = listOf(
                            DictWord("take after", "быть похожим на (родственника)", 8, "Pastimes", "8f"),
                            DictWord("take back", "брать обратно, возвращать в магазин", 8, "Pastimes", "8f"),
                            DictWord("take off", "взлетать (о самолете); снимать (одежду)", 8, "Pastimes", "8f"),
                            DictWord("take up", "начать заниматься (новым хобби, спортом)", 8, "Pastimes", "8f"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Culture Corner 8",
                        title = "Culture Corner 8",
                        words = listOf(
                            DictWord("bring luck", "приносить удачу", 8, "Pastimes", "Culture Corner 8"),
                            DictWord("costume", "костюм (маскарадный/сценический)", 8, "Pastimes", "Culture Corner 8"),
                            DictWord("entertain", "развлекать", 8, "Pastimes", "Culture Corner 8"),
                            DictWord("mascot", "талисман", 8, "Pastimes", "Culture Corner 8"),
                            DictWord("represent", "представлять", 8, "Pastimes", "Culture Corner 8"),
                            DictWord("supporter", "болельщик, сторонник", 8, "Pastimes", "Culture Corner 8"),
                        )
                    ),
                    DictSection(
                        sectionCode = "Going Green 8",
                        title = "Going Green 8",
                        words = listOf(
                            DictWord("adopt", "брать под опеку", 8, "Pastimes", "Going Green 8"),
                            DictWord("clean-up day", "день уборки, субботник", 8, "Pastimes", "Going Green 8"),
                            DictWord("debris", "обломки, плавающий мусор", 8, "Pastimes", "Going Green 8"),
                            DictWord("marine creature", "морское существо", 8, "Pastimes", "Going Green 8"),
                            DictWord("ocean conservation", "сохранение океанов", 8, "Pastimes", "Going Green 8"),
                            DictWord("scuba diver", "аквалангист", 8, "Pastimes", "Going Green 8"),
                            DictWord("threat to life", "угроза для жизни", 8, "Pastimes", "Going Green 8"),
                        )
                    ),
                )
            ),
        )
    }

    val allWords: List<DictWord> by lazy {
        modules.flatMap { mod -> mod.sections.flatMap { sec -> sec.words } }
    }
}