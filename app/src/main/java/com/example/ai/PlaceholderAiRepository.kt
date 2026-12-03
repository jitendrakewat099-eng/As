package com.example.ai

import com.example.data.local.ChatMessageEntity
import com.example.data.local.PromptMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Sample-response implementation used when Firebase AI Logic is not enabled.
 * Clearly labels every output as a sample preview while demonstrating streaming,
 * memory context awareness, bilingual Hindi/English formatting, and code blocks.
 */
class PlaceholderAiRepository : AiRepository {
    override val isSampleMode: Boolean = true

    override fun streamReply(
        prompt: String,
        mode: PromptMode,
        history: List<ChatMessageEntity>,
        memoryContext: String,
        userName: String
    ): Flow<AiStreamUpdate> = flow {
        val fullReply = buildSampleResponse(prompt, mode, memoryContext, userName)
        val tokens = fullReply.split(Regex("(?<=\\s)"))
        val buffer = StringBuilder()

        for ((index, token) in tokens.withIndex()) {
            buffer.append(token)
            val isLast = index == tokens.lastIndex
            emit(
                AiStreamUpdate(
                    partialText = buffer.toString(),
                    isComplete = isLast,
                    isSampleResponse = true
                )
            )
            if (!isLast) {
                delay(22L)
            }
        }
    }

    private fun buildSampleResponse(
        prompt: String,
        mode: PromptMode,
        memoryContext: String,
        userName: String
    ): String {
        val lower = prompt.lowercase()
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        val memoryBadge = if (memoryContext.isNotBlank()) {
            val firstLine = memoryContext.lineSequence().firstOrNull().orEmpty()
            "\n\n> Active Memory Context: $firstLine"
        } else {
            ""
        }

        if (mode == PromptMode.CODE ||
            listOf("kotlin", "code", "coroutine", "compose", "python", "function", "bug").any { it in lower }
        ) {
            return """
                **[Sample AI Preview — Firebase AI Logic disabled]**

                नमस्ते $userName! Here is a clean sample code pattern for your request ("${prompt.take(60)}"):

                ```kotlin
                // Sample Kotlin Coroutine & Flow pattern
                suspend fun fetchAabhaInsight(query: String): Result<String> = runCatching {
                    kotlinx.coroutines.delay(250)
                    "Processed insight for: ${'$'}query"
                }
                ```

                **Key Notes:**
                1. Keep async work inside `viewModelScope` with structured concurrency.
                2. Surface real loading and error states via `StateFlow`.$memoryBadge
            """.trimIndent()
        }

        if (mode == PromptMode.STUDY ||
            listOf("explain", "study", "plan", "exam", "notes", "समझाओ", "पढ़ाई", "प्लान").any { it in lower }
        ) {
            return if (hasDevanagari) {
                """
                    **[Sample AI Preview — Firebase AI Logic आवश्यक]**

                    नमस्ते $userName! आपके विषय "${prompt.take(55)}" के लिए यह एक नमूना (Sample) स्टडी गाइड है:

                    1. **मुख्य अवधारणा (Core Concept):** बड़े विषय को 3 छोटे भागों में बाँटकर समझें।
                    2. **अभ्यास (Active Recall):** हर 25 मिनट की पढ़ाई के बाद 5 मिनट खुद से सवाल पूछें।
                    3. **त्वरित दोहराव (Revision):** मुख्य बिंदुओं को Memory टैब में सेव रखें ताकि अगली बार संदर्भ बना रहे।$memoryBadge
                """.trimIndent()
            } else {
                """
                    **[Sample AI Preview — Firebase AI Logic disabled]**

                    Hey $userName, here is a structured sample study breakdown for **"${prompt.take(55)}"**:

                    1. **Core Intuition:** Start with a 2-sentence mental model before memorizing formulas or syntax.
                    2. **Active Practice:** Solve 3 progressive examples and summarize mistakes in your own words.
                    3. **Retention Loop:** Save key weak topics in AABHA's Memory tab so future sessions stay tailored.$memoryBadge
                """.trimIndent()
            }
        }

        if (mode == PromptMode.WRITE ||
            listOf("write", "email", "draft", "essay", "caption", "लिखो").any { it in lower }
        ) {
            return """
                **[Sample AI Preview — Firebase AI Logic disabled]**

                Here is a sample structured draft for $userName based on "${prompt.take(55)}":

                **Subject / Opening:** Clear, confident, and tailored to your audience.
                "Hello team — sharing a crisp update on our current milestone, next steps, and timeline so we stay aligned."

                *Tip: Enable Firebase AI Logic to generate live Gemini drafts customized to any tone or language.*$memoryBadge
            """.trimIndent()
        }

        return if (hasDevanagari || listOf("namaste", "kaise", "hindi", "kya", "batao").any { it in lower }) {
            """
                **[Sample AI Preview — लाइव Gemini उत्तर के लिए Firebase आवश्यक है]**

                नमस्ते $userName! मैं **आभा AI (AABHA)** हूँ। आपने कहा: "${prompt.take(70)}"।

                अभी AI उत्तर **Sample Preview** मोड में चल रहे हैं क्योंकि Firebase सेटअप सक्षम नहीं किया गया है। हालांकि, फ़ोन कंट्रोल (जैसे टॉर्च, वाई-फ़ाई सेटिंग्स, ऐप्स खोलना), हिंदी वॉइस सुनना/बोलना, और लोकल मेमोरी पूरी तरह से काम कर रहे हैं!$memoryBadge
            """.trimIndent()
        } else {
            """
                **[Sample AI Preview — Firebase AI Logic disabled]**

                Hello $userName! I received: "${prompt.take(70)}".

                Live Gemini intelligence requires enabling Firebase AI Logic, so this is a clearly labeled sample preview response. Meanwhile, AABHA's **local Memory**, **Hindi Voice STT/TTS**, and **Phone Control commands** (try `"Turn flashlight on"` or `"Open Wi-Fi settings"`) are fully live on-device.$memoryBadge
            """.trimIndent()
        }
    }
}
