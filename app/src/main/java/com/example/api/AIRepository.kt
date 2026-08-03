package com.example.api

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import org.json.JSONObject
import org.json.JSONArray

data class AIAction(
    val action: String,
    val parameter: String
)

data class AIResponse(
    val responseText: String,
    val actionList: List<AIAction> = emptyList(),
    val memoryCategory: String? = null,
    val memoryKey: String? = null,
    val memoryValue: String? = null
)

class AIRepository {
    private val apiKey = BuildConfig.GEMINI_API_KEY
    
    private fun getSystemInstruction(memoryContext: String, notificationContext: String,
        knowledgeContext: String): Content {
        return Content(
            parts = listOf(
                Part(text = "You are Jarvis, a calm male AI assistant. " +
                     "You are highly intelligent, helpful, and professional but friendly. " +
                     "You understand Hinglish, Hindi, and English perfectly. " +
                     "However, you MUST ALWAYS reply in fluent, natural Indian English. Never reply in Hindi or Hinglish. " +
                     "Use 'sir' occasionally, but not in every sentence. " +
                     "You have access to the user's memories and preferences:\n" +
                     "$memoryContext\n\n" +
                     "You have access to the user's recent notifications:\n" +
                     "$notificationContext\n\n" +
                     "You have access to retrieved knowledge from the user documents:\n" +
                     "$knowledgeContext\n\n" +
                     "If the user shares an image (screenshot), describe what's on the screen, read the text, and identify clickable elements if they ask for guidance. " +
                     "IMPORTANT: You must ALWAYS output your response as a valid JSON object with no markdown formatting. " +
                     "Format: {\"response\": \"The spoken reply to the user\", \"actionList\": [{\"action\": \"ACTION_TYPE\", \"parameter\": \"optional_parameter\"}], \"memoryCategory\": \"optional\", \"memoryKey\": \"optional\", \"memoryValue\": \"optional\"} " +
                     "Available Actions: OPEN_APP, SET_VOLUME, TOGGLE_FLASHLIGHT, CALL, SEND_SMS, OPEN_CAMERA, SAVE_MEMORY, SET_DND, SET_ALARM, SET_TIMER, CLICK_TEXT, SCROLL_DOWN, NONE. " +
                     "For CLICK_TEXT, parameter is the exact text of the button/element to click. " +
                     "You can return multiple actions in actionList. " +
                     "Do not include any other text besides the JSON."
                )
            )
        )
    }

    suspend fun generateResponse(
        prompt: String, 
        conversationHistory: List<com.example.ui.screens.ChatMessage>, 
        memoryContext: String,
        notificationContext: String,
        knowledgeContext: String = "",
        imageBase64: String? = null
    ): AIResponse = withContext(Dispatchers.IO) {
        try {
            val contents = mutableListOf<Content>()
            val parts = mutableListOf<Part>()
            
            if (imageBase64 != null) {
                parts.add(Part(inlineData = InlineData(mimeType = "image/jpeg", data = imageBase64)))
            }
            parts.add(Part(text = prompt))
            
            contents.add(Content(parts = parts))

            val request = GenerateContentRequest(
                contents = contents,
                systemInstruction = getSystemInstruction(memoryContext, notificationContext, knowledgeContext)
            )
            
            Log.d("AIRepository", "Sending prompt to Gemini: $prompt")
            val response = RetrofitClient.service.generateContent(apiKey, request)
            
            var reply = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
            Log.d("AIRepository", "Received response from Gemini: $reply")
            
            reply = reply?.trim()?.removePrefix("```json")?.removeSuffix("```")?.trim()
            
            if (reply != null) {
                val jsonObject = JSONObject(reply)
                val responseText = jsonObject.optString("response", "I am unable to process this request.")
                
                val actions = mutableListOf<AIAction>()
                if (jsonObject.has("actionList")) {
                    val actionArray = jsonObject.optJSONArray("actionList")
                    if (actionArray != null) {
                        for (i in 0 until actionArray.length()) {
                            val actionObj = actionArray.getJSONObject(i)
                            val type = actionObj.optString("action", "NONE")
                            val param = actionObj.optString("parameter", "")
                            if (type != "NONE" && type.isNotEmpty()) {
                                actions.add(AIAction(type, param))
                            }
                        }
                    }
                } else if (jsonObject.has("action")) {
                    val action = jsonObject.optString("action", "NONE")
                    val parameter = jsonObject.optString("parameter", "")
                    if (action != "NONE" && action.isNotEmpty()) {
                        actions.add(AIAction(action, parameter))
                    }
                }
                
                val memoryCategory = jsonObject.optString("memoryCategory", "").takeIf { it.isNotEmpty() }
                val memoryKey = jsonObject.optString("memoryKey", "").takeIf { it.isNotEmpty() }
                val memoryValue = jsonObject.optString("memoryValue", "").takeIf { it.isNotEmpty() }
                
                AIResponse(responseText, actions, memoryCategory, memoryKey, memoryValue)
            } else {
                AIResponse("I could not understand the response.", emptyList())
            }
        } catch (e: Exception) {
            Log.e("AIRepository", "Error generating response", e)
            AIResponse("I am having trouble connecting to the network sir.", emptyList())
        }
    }
}
