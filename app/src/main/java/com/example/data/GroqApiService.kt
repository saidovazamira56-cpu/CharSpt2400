package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

const val GROQ_BASE_URL = "https://api.groq.com/openai/v1/"
const val MODEL_GPT_OSS_120B = "openai/gpt-oss-120b"
const val MODEL_QWEN_3_8_27B = "qwen/qwen3.8-27b"

/**
 * Represents a Groq OpenAI-compatible chat message.
 * Uses [GroqMessageJsonAdapter] so text-only messages serialize as plain string content
 * while messages with an attached image serialize as an OpenAI multimodal content array.
 */
data class GroqMessage(
    val role: String,
    val content: String,
    val imageDataUrl: String? = null
)

class GroqMessageJsonAdapter : JsonAdapter<GroqMessage>() {
    override fun fromJson(reader: JsonReader): GroqMessage? {
        if (reader.peek() == JsonReader.Token.NULL) {
            reader.nextNull<Unit>()
            return null
        }
        var role = ""
        val contentBuilder = StringBuilder()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "role" -> {
                    role = if (reader.peek() == JsonReader.Token.STRING) {
                        reader.nextString()
                    } else {
                        reader.skipValue()
                        ""
                    }
                }
                "content" -> {
                    when (reader.peek()) {
                        JsonReader.Token.STRING -> contentBuilder.append(reader.nextString())
                        JsonReader.Token.BEGIN_ARRAY -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                if (reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
                                    reader.beginObject()
                                    var partType = ""
                                    var partText = ""
                                    while (reader.hasNext()) {
                                        when (reader.nextName()) {
                                            "type" -> {
                                                partType = if (reader.peek() == JsonReader.Token.STRING) {
                                                    reader.nextString()
                                                } else {
                                                    reader.skipValue()
                                                    ""
                                                }
                                            }
                                            "text" -> {
                                                partText = if (reader.peek() == JsonReader.Token.STRING) {
                                                    reader.nextString()
                                                } else {
                                                    reader.skipValue()
                                                    ""
                                                }
                                            }
                                            else -> reader.skipValue()
                                        }
                                    }
                                    reader.endObject()
                                    if (partType == "text" && partText.isNotEmpty()) {
                                        if (contentBuilder.isNotEmpty()) contentBuilder.append('\n')
                                        contentBuilder.append(partText)
                                    }
                                } else {
                                    reader.skipValue()
                                }
                            }
                            reader.endArray()
                        }
                        else -> reader.skipValue()
                    }
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return GroqMessage(role = role, content = contentBuilder.toString())
    }

    override fun toJson(writer: JsonWriter, value: GroqMessage?) {
        if (value == null) {
            writer.nullValue()
            return
        }
        writer.beginObject()
        writer.name("role").value(value.role)
        writer.name("content")
        val imageUrl = value.imageDataUrl
        if (imageUrl.isNullOrBlank()) {
            writer.value(value.content)
        } else {
            writer.beginArray()
            writer.beginObject()
            writer.name("type").value("text")
            writer.name("text").value(value.content)
            writer.endObject()

            writer.beginObject()
            writer.name("type").value("image_url")
            writer.name("image_url")
            writer.beginObject()
            writer.name("url").value(imageUrl)
            writer.endObject()
            writer.endObject()
            writer.endArray()
        }
        writer.endObject()
    }
}

@JsonClass(generateAdapter = true)
data class GroqChatRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val temperature: Double = 0.7
)

@JsonClass(generateAdapter = true)
data class GroqChoice(
    val index: Int? = null,
    val message: GroqMessage? = null,
    @Json(name = "finish_reason") val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class GroqChatResponse(
    val id: String? = null,
    val choices: List<GroqChoice>? = null
)

@JsonClass(generateAdapter = true)
data class GroqErrorDetail(
    val message: String? = null,
    val type: String? = null,
    val code: String? = null
)

@JsonClass(generateAdapter = true)
data class GroqErrorResponse(
    val error: GroqErrorDetail? = null
)

interface GroqApiService {
    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: GroqChatRequest
    ): GroqChatResponse
}

object GroqRetrofitClient {
    private val moshi: Moshi = Moshi.Builder()
        .add(GroqMessage::class.java, GroqMessageJsonAdapter())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val service: GroqApiService by lazy {
        Retrofit.Builder()
            .baseUrl(GROQ_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GroqApiService::class.java)
    }

    fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            moshi.adapter(GroqErrorResponse::class.java).fromJson(errorBody)?.error?.message
        } catch (_: Exception) {
            null
        }
    }
}
