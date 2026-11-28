package net.aucutt.icarus

import android.content.Context
import android.util.Log
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import java.io.InputStream
import java.util.Properties

class ChatGPTRepository(private val context: Context? = null) {

    private val properties: Properties by lazy {
        Properties().apply {
            val inputStream: InputStream? = try {
                context?.assets?.open("apikey.properties")
            } catch (_: Exception) {
                null
            } ?: javaClass.classLoader?.getResourceAsStream("apikey.properties")
              ?: javaClass.getResourceAsStream("/apikey.properties")
              ?: ChatGPTRepository::class.java.classLoader?.getResourceAsStream("apikey.properties")
              ?: Thread.currentThread().contextClassLoader?.getResourceAsStream("apikey.properties")

            if (inputStream != null) {
                inputStream.use { load(it) }
                Log.d("ChatGPT", "Successfully loaded apikey.properties")
            } else {
                Log.e("ChatGPT", "apikey.properties file not found in assets or resources")
            }
        }
    }

    private val apiKey: String by lazy {
        val key = properties.getProperty("API_KEY")?.trim() ?: ""
        if (key.isBlank()) {
            Log.e("ChatGPT", "API_KEY in apikey.properties is blank or missing!")
        } else {
            Log.d("ChatGPT", "Loaded API_KEY of length ${key.length}")
        }
        key
    }

    private val modelId: String by lazy {
        properties.getProperty("MODEL_ID")?.trim() ?: "gpt-4o-mini"
    }

    private val openAI by lazy { OpenAI(apiKey) }

    suspend fun fetchResponse(prompt: String): String {
        if (apiKey.isBlank()) {
            throw IllegalStateException("OpenAI API key is missing. Please check your apikey.properties file.")
        }
        val chatCompletionRequest = ChatCompletionRequest(
            model = ModelId(modelId),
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
