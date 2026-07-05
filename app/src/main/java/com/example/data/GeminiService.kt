package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

// --- Gemini API Moshi Models ---

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Double? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

// --- Smart Scene Detection Result ---
@JsonClass(generateAdapter = true)
data class SmartDetectionResult(
    @Json(name = "foodType") val foodType: String, // e.g. Pizza, Burger, Coffee, Salad
    @Json(name = "confidence") val confidence: String, // e.g. High, Medium
    @Json(name = "suggestedFilter") val suggestedFilter: String, // e.g. Caramel, Warm, Gold, Fresh
    @Json(name = "suggestedLighting") val suggestedLighting: String, // e.g. Studio Light, Bright Food
    @Json(name = "stylingGuide") val stylingGuide: String, // e.g. Rule of Thirds, Plate Center Guide
    @Json(name = "exposure") val exposure: Float, // value -2f to +2f
    @Json(name = "iso") val iso: Int, // value 100 to 1600
    @Json(name = "whiteBalance") val whiteBalance: String, // e.g. Auto, Warm, Cool
    @Json(name = "reasons") val reasons: String // Brief explanation in Bengali or English
)

// --- Retrofit API Service ---

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiServiceClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    // Smart Scene Analysis function
    suspend fun analyzeFoodScene(bitmap: Bitmap): SmartDetectionResult? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackDetectionResult()
        }

        val base64Image = bitmapToBase64(bitmap)
        val systemPrompt = "You are a professional Food Photographer AI. Analyze the food image provided and recommend the best settings for photographing it."
        
        val userPrompt = """
            Return a JSON object with this precise structure:
            {
              "foodType": "Detected food type, e.g. Pizza, Burger, Coffee, Salad, Cake, Sushi, Steak, BBQ, Fruits",
              "confidence": "High" or "Medium" or "Low",
              "suggestedFilter": "Select ONE exact match from: Warm, Honey, Caramel, Golden, Toast, Fresh, Mint, Green, Lemon, Nature, Sweet, Candy, Pink, Vanilla, Restaurant, Romantic, Luxury, Candle Light, Cafe, Film, Kodak, Fuji, Vintage, Retro, Cinema",
              "suggestedLighting": "Select ONE exact match from: Bright Food, Soft Light, Warm Light, Cool Light, Candle Light, Studio Light",
              "stylingGuide": "Select ONE exact match from: Plate Center Guide, Top View Guide, Angle Guide (45°), Table Grid, Rule of Thirds, Golden Ratio",
              "exposure": Suggested exposure level between -2.0 and 2.0 (e.g. 0.3),
              "iso": Suggested ISO level between 100 and 1600 (e.g. 200),
              "whiteBalance": "Select ONE exact match from: Auto, Sunny, Cloudy, Incandescent, Fluorescent",
              "reasons": "Explain in 1-2 short friendly sentences in Bengali why this filter and camera setup makes this specific food look juicy, crisp, and extremely delicious."
            }
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = userPrompt),
                        GeminiPart(inlineData = GeminiInlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.2
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
        )

        try {
            val response = api.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val adapter = moshi.adapter(SmartDetectionResult::class.java)
                adapter.fromJson(jsonText)
            } else {
                getFallbackDetectionResult()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackDetectionResult()
        }
    }

    // Recipe Generation function
    suspend fun generateRecipe(bitmap: Bitmap, foodName: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackRecipe(foodName)
        }

        val base64Image = bitmapToBase64(bitmap)
        val systemPrompt = "You are an award-winning Michelin-star chef and nutritionist. Generate detailed, authentic, and mouth-watering recipes from the food image or query provided."

        val promptText = """
            Identify the food items in the image and write a complete step-by-step cooking recipe.
            Provide the output in structured Bengali, styled beautifully.
            Include:
            1. **উপকরণ তালিকা (Ingredients List)**: complete with quantity.
            2. **ধাপে ধাপে প্রস্তুত প্রণালী (Step by Step Directions)**.
            3. **পুষ্টিগুণ নোট (Nutrition Notes)**: Estimated Calories, Carbs, Protein, Fat manually compiled.
            4. **টিপস (Chef's Tips for perfect presentation)**.
            Make it look extremely clean, structured, and appetizing.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = promptText),
                        GeminiPart(inlineData = GeminiInlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
        )

        try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: getFallbackRecipe(foodName)
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackRecipe(foodName)
        }
    }

    // Local/Offline Fallbacks when API key is missing or request fails

    private fun getFallbackDetectionResult(): SmartDetectionResult {
        return SmartDetectionResult(
            foodType = "Tasty Burger",
            confidence = "High",
            suggestedFilter = "Warm",
            suggestedLighting = "Warm Light",
            stylingGuide = "Rule of Thirds",
            exposure = 0.4f,
            iso = 400,
            whiteBalance = "Auto",
            reasons = "বার্গারটিকে আরও রসালো এবং ক্রিস্পি দেখানোর জন্য ওয়ার্ম লাইট এবং ফিল্টার ব্যবহার করা হয়েছে। রুটির সোনালী ভাব ফুটিয়ে তুলতে এটি দারুণ কাজ করবে।"
        )
    }

    fun getFallbackRecipe(foodName: String): String {
        return """
            # $foodName স্পেশাল রেসিপি 🍔
            
            এটি একটি অত্যন্ত সুস্বাদু এবং সহজ উপায়ে তৈরি করার রেসিপি।
            
            ### 🛒 উপকরণ সমূহ (Ingredients)
            - বান রুটি: ২টি
            - চিকেন বা বিফ কিমা: ২৫০ গ্রাম
            - পেঁয়াজ কুচি: ২ টেবিল চামচ
            - কাঁচামরিচ কুচি: ১ চা চামচ
            - গোলমরিচ গুঁড়ো: আধ চা চামচ
            - টমেটো স্লাইস: ৪টি
            - লেটুস পাতা: ৪টি
            - সস ও মেয়োনিজ: পরিমাণমতো
            - মাখন: ১ টেবিল চামচ
            
            ### 🍳 প্রস্তুত প্রণালী (Directions)
            1. প্রথমে কিমার সাথে পেঁয়াজ, কাঁচামরিচ, গোলমরিচ গুঁড়ো এবং লবণ দিয়ে ভালো করে মেখে প্যাটি তৈরি করে নিন।
            2. প্যানে মাখন দিয়ে প্যাটিগুলো দুই পিঠ ভালো করে ভেজে নিন (৩-৪ মিনিট প্রতিটি পাশ)।
            3. বার্গার বানগুলো মাঝে কেটে প্যানে হালকা সেঁকে নিন।
            4. বানের নিচের অংশে মেয়োনিজ ও সস লাগিয়ে লেটুস পাতা, টমেটো স্লাইস এবং ভাজা প্যাটিটি রাখুন।
            5. ওপরের বানে সস লাগিয়ে ঢেকে দিন। গরম গরম পরিবেশন করুন!
            
            ### 📊 পুষ্টিগুণ নোট (Nutrition Information)
            - ক্যালোরি: ৪৫০ কিলোক্যালরি
            - প্রোটিন: ২৫ গ্রাম
            - কার্বোহাইড্রেট: ৩৫ গ্রাম
            - ফ্যাট: ১৮ গ্রাম
            
            ### 💡 শেফ টিপস
            - প্যাটি ভাজার সময় প্যানে হালকা চাপ দিন যাতে ভেতরের রস বের হয়ে না যায়, এতে বার্গারটি নরম এবং জুসি থাকবে।
        """.trimIndent()
    }
}
