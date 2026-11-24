package net.aucutt.icarus

import android.util.Log
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import java.util.Properties

class ChatGPTRepository {

    private val apiKey: String by lazy {
        val properties = Properties()
        val inputStream = javaClass.classLoader?.getResourceAsStream("apikey.properties")
        if (inputStream != null) {
            properties.load(inputStream)
            properties.getProperty("API_KEY") ?: ""
        } else {
            Log.e("ChatGPT", "apikey.properties file not found")
            ""
        }
    }

    private val openAI by lazy { OpenAI(apiKey) }

    suspend fun fetchResponse(prompt: String): String {
        val chatCompletionRequest = ChatCompletionRequest(
            model = ModelId("gpt-4o-mini"),
            messages = listOf(
                ChatMessage(
                    role = ChatRole.User,
                    content = prompt
                )
            )
        )
        chatCompletionRequest.messages.forEach { message ->
            Log.d("ChatGPT", "Being sent $message")
        }

        val completion = openAI.chatCompletion(chatCompletionRequest)
        completion.choices.forEach { chatChoice ->
            Log.d("ChatGPT", "choice $chatChoice")
        }
        Log.d("ChatGPT", completion.toString())
        if (completion.choices.isEmpty()) {
            Log.d("ChatGPT", "Nothing received ")
        }
        return completion.choices.firstOrNull()?.message?.content ?: "No response received."
    }
}
