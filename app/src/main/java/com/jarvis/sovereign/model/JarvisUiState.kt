package com.jarvis.sovereign.model

enum class ShellTab(val title: String) {
    CHAT("Chat"),
    MODELS("Models"),
    SETTINGS("Settings"),
    MEMORY("Memory")
}

enum class TaskMode(val title: String) {
    CHAT("Chat"),
    VISION("Vision"),
    CODE("Code"),
    GENERATE("Generate")
}

enum class OrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

enum class ModelStatus {
    ACTIVE,
    READY,
    NOT_DOWNLOADED,
    DOWNLOADING
}

data class LocalModelItem(
    val id: String,
    val name: String,
    val ramEstimate: String,
    val sizeGb: Float,
    val sha256Short: String,
    val supportsVision: Boolean = false,
    val status: ModelStatus = ModelStatus.NOT_DOWNLOADED,
    val downloadProgress: Float = 0f,
    val downloadUrl: String = ""
)

data class ChatMessage(
    val id: Long,
    val role: String,
    val text: String,
    val taskMode: TaskMode = TaskMode.CHAT,
    val modelName: String = "Gemma 4B",
    val timestamp: String = "09:41"
)

data class AppSettings(
    val temperature: Float = 0.7f,
    val contextSize: Int = 8192,
    val smartMode: Boolean = true,
    val voiceOutput: Boolean = true,
    val pcHost: String = "192.168.1.10:8765",
    val localLlmUrl: String = "http://127.0.0.1:8080",
    val pcToken: String = "",
    val routeToPc: Boolean = false,
    val confirmDangerous: Boolean = true
)

data class PendingConfirmation(
    val commandText: String,
    val reason: String
)

data class JarvisUiState(
    val activeTab: ShellTab = ShellTab.CHAT,
    val taskMode: TaskMode = TaskMode.CHAT,
    val orbState: OrbState = OrbState.IDLE,
    val messages: List<ChatMessage> = defaultMessages(),
    val models: List<LocalModelItem> = defaultModels(),
    val settings: AppSettings = AppSettings(),
    val memoryQuery: String = "",
    val pendingConfirmation: PendingConfirmation? = null,
    val connectionStatus: String = "Local inference ready"
)

private fun defaultMessages() = listOf(
    ChatMessage(1, "user", "status", TaskMode.CHAT),
    ChatMessage(2, "assistant", "Systems online. Local inference ready.", TaskMode.CHAT),
    ChatMessage(3, "user", "memory check", TaskMode.CHAT),
    ChatMessage(4, "assistant", "Vector index loaded (142 MB).", TaskMode.CHAT)
)

private fun defaultModels() = listOf(
    LocalModelItem(
        id = "gemma-3-4b-q4",
        name = "Gemma 4B",
        ramEstimate = "~2.9 GB RAM (Q4_K_M)",
        sizeGb = 2.9f,
        sha256Short = "a1b2c3d4",
        supportsVision = true,
        status = ModelStatus.ACTIVE
    ),
    LocalModelItem(
        id = "qwen-2.5-3b-q4",
        name = "Qwen 2.5 3B",
        ramEstimate = "~2.1 GB RAM (Q4_K_M)",
        sizeGb = 2.1f,
        sha256Short = "e5f60718",
        supportsVision = false,
        status = ModelStatus.READY
    ),
    LocalModelItem(
        id = "qwen-2.5-coder-1.5b",
        name = "Qwen 2.5 Coder 1.5B",
        ramEstimate = "~1.1 GB RAM (Q4_K_M)",
        sizeGb = 1.1f,
        sha256Short = "99aabbcc",
        supportsVision = false,
        status = ModelStatus.NOT_DOWNLOADED
    )
)