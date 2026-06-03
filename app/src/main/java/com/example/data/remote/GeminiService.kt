package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.EventType
import com.example.data.Task
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateEventPlan(
        eventType: EventType,
        date: String,
        guests: Int,
        budget: Double,
        city: String
    ): AiPlanResponse = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured. Falling back to high-fidelity template generator.")
            return@withContext generateLocalTemplatePlan(eventType, date, guests, budget, city)
        }

        val prompt = """
            You are EventFlow AI, the premier traditional celebration planning AI built for Indian families. 
            Create a highly specific, personalized planning layout for the following celebration:
            Event Type: ${eventType.displayName}
            Date: $date
            Guest Count: $guests guests
            Total Budget: INR $budget
            City: $city

            Please provide a structured, complete, and realistic plan. Return a single JSON object.
            The JSON MUST strictly contain:
            1. "tasks": An array of objects. Each object represents an urgent action item with:
               - "title": Clear task description tailored to the event (e.g., "Sample Kochi Sadhya catering menus", "Register for Griha Pravesh pooja priority with local priest")
               - "category": Match one of: "Catering", "Photography", "Decor", "Venue", "Music", "Makeup", "Priest", "Transport", "Clothing", "Jewellery"
               - "daysRemaining": Positive integer representing days in advance this must be completed (e.g. 90, 60, 30, 15)
               - "costEstimate": Reasonable INR estimate of allocation for this item
            2. "budgetAllocation": An array of objects dividing the total budget of $budget:
               - "category": Matches one of the categories above
               - "percentage": Integer percentage
               - "allocatedAmount": Numeric representation
            3. "savingsTips": An array of at least 3 high-impact, contextual tips (incorporating the city, guest count, and event timing to save money).

            Return ONLY valid JSON as described above. Do NOT include markdown codeblocks (no ```json). Keep the response compact and precise.
        """.trimIndent()

        // Create the REST body
        val jsonBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
        }

        val requestBody = jsonBody.toString().toRequestBody("application/json".toMediaType())
        val urlWithKey = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(urlWithKey)
            .post(requestBody)
            .build()

        try {
            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "API call failed with response code: ${response.code}")
                return@withContext generateLocalTemplatePlan(eventType, date, guests, budget, city)
            }

            val bodyString = response.body?.string() ?: ""
            val jsonResponse = JSONObject(bodyString)
            val textContent = jsonResponse
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            // Parse text which can contain JSON wrapped in markdown or raw
            val cleanJson = cleanJsonString(textContent)
            return@withContext parseJsonResponse(cleanJson, eventType, budget)
        } catch (e: Exception) {
            Log.e(TAG, "Exception calling Gemini API: ${e.message}", e)
            return@withContext generateLocalTemplatePlan(eventType, date, guests, budget, city)
        }
    }

    private fun cleanJsonString(rawText: String): String {
        var clean = rawText.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }

    private fun parseJsonResponse(jsonStr: String, eventType: EventType, totalBudget: Double): AiPlanResponse {
        return try {
            val root = JSONObject(jsonStr)
            
            // Map Tasks
            val tasksArray = root.getJSONArray("tasks")
            val tasks = mutableListOf<Task>()
            for (i in 0 until tasksArray.length()) {
                val tObj = tasksArray.getJSONObject(i)
                tasks.add(
                    Task(
                        id = "ai_task_$i",
                        eventId = "temp_event",
                        title = tObj.getString("title"),
                        category = tObj.optString("category", "Venue"),
                        daysRemaining = tObj.optInt("daysRemaining", 45),
                        isCompleted = false,
                        isAiGenerated = true,
                        costEstimate = tObj.optDouble("costEstimate", totalBudget * 0.1)
                    )
                )
            }

            // Map Budget allocations
            val budgetArray = root.getJSONArray("budgetAllocation")
            val allocations = mutableListOf<BudgetItemAllocation>()
            for (i in 0 until budgetArray.length()) {
                val bObj = budgetArray.getJSONObject(i)
                allocations.add(
                    BudgetItemAllocation(
                        category = bObj.getString("category"),
                        percentage = bObj.getInt("percentage"),
                        allocatedAmount = bObj.getDouble("allocatedAmount")
                    )
                )
            }

            // Map Savings Tips
            val tipsArray = root.getJSONArray("savingsTips")
            val tips = mutableListOf<String>()
            for (i in 0 until tipsArray.length()) {
                tips.add(tipsArray.getString(i))
            }

            AiPlanResponse(tasks, allocations, tips)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing JSON from Gemini, using local fallback", e)
            generateLocalTemplatePlan(eventType, "Flexible Date", 150, totalBudget, "Karnataka")
        }
    }

    // High fidelity template mapping for traditional Indian events
    private fun generateLocalTemplatePlan(
        eventType: EventType,
        date: String,
        guests: Int,
        budget: Double,
        city: String
    ): AiPlanResponse {
        val tasks = mutableListOf<Task>()
        val allocations = mutableListOf<BudgetItemAllocation>()
        val tips = mutableListOf<String>()

        when (eventType) {
            EventType.WEDDING -> {
                tasks.add(Task("temp1", "e1", "Finalize the wedding venue in $city with traditional mandap options", "Venue", 120, false, true, budget * 0.35))
                tasks.add(Task("temp2", "e1", "Connect with traditional caterers (Sadhya / North Indian banquet review with guest list of $guests)", "Catering", 90, false, true, budget * 0.25))
                tasks.add(Task("temp3", "e1", "Select professional cinematographers and candid photographers", "Photography", 75, false, true, budget * 0.12))
                tasks.add(Task("temp4", "e1", "Traditional floral decoration planning with gold and marigold combinations", "Decor", 45, false, true, budget * 0.10))
                tasks.add(Task("temp5", "e1", "Schedule custom bridal makeup trial session and mehndi artist calendar booking", "Makeup", 30, false, true, budget * 0.05))
                tasks.add(Task("temp6", "e1", "Book standard wedding priest (Pandit / Poojari) for Muhurtham rituals", "Priest", 60, false, true, budget * 0.03))
                tasks.add(Task("temp7", "e1", "Organize luxury transport (vintage car or family multi-utility vehicle rentals)", "Transport", 15, false, true, budget * 0.05))
                tasks.add(Task("temp8", "e1", "Bridal wear shopping at recommended designer boutiques with loyalty points", "Clothing", 60, false, true, budget * 0.05))

                allocations.add(BudgetItemAllocation("Venue", 35, budget * 0.35))
                allocations.add(BudgetItemAllocation("Catering", 25, budget * 0.25))
                allocations.add(BudgetItemAllocation("Photography", 12, budget * 0.12))
                allocations.add(BudgetItemAllocation("Decor", 10, budget * 0.10))
                allocations.add(BudgetItemAllocation("Makeup", 5, budget * 0.05))
                allocations.add(BudgetItemAllocation("Priest", 3, budget * 0.03))
                allocations.add(BudgetItemAllocation("Transport", 5, budget * 0.05))
                allocations.add(BudgetItemAllocation("Clothing", 5, budget * 0.05))

                tips.add("🎁 Early Booking Benefit: Reserving your photographers 3 months early in $city typically shaves off 15% from package rates.")
                tips.add("🍛 Sustainable Catering Strategy: Opt for regional buffet setups instead of unlimited sit-down service to reduce food wastage with $guests expected.")
                tips.add("🌸 Reusable Floral Accents: Reuse reception entrance pillars as stage backdrops to save nearly ₹25,000 in decor spending.")
            }
            EventType.HOUSEWARMING -> {
                tasks.add(Task("temp1", "e1", "Confirm Griha Pravesh Muhurtham with regional temple head priest in $city", "Priest", 45, false, true, budget * 0.08))
                tasks.add(Task("temp2", "e1", "Order premium vegetarian traditional food (Kochi / Bengaluru style sadhya on plantain leaves)", "Catering", 30, false, true, budget * 0.40))
                tasks.add(Task("temp3", "e1", "Plan minimalistic housewarming warm-light floral strings & entrance rangoli decor", "Decor", 20, false, true, budget * 0.18))
                tasks.add(Task("temp4", "e1", "Book standard candid photographer to capture family pooja & milk-boiling rituals", "Photography", 25, false, true, budget * 0.15))
                tasks.add(Task("temp5", "e1", "Pick elegant regional brass lamps and traditional pooja plate arrangements", "Jewellery", 15, false, true, budget * 0.10))
                tasks.add(Task("temp6", "e1", "Book standard high-capacity helper staff for guest assistance", "Transport", 7, false, true, budget * 0.09))

                allocations.add(BudgetItemAllocation("Priest", 8, budget * 0.08))
                allocations.add(BudgetItemAllocation("Catering", 40, budget * 0.40))
                allocations.add(BudgetItemAllocation("Decor", 18, budget * 0.18))
                allocations.add(BudgetItemAllocation("Photography", 15, budget * 0.15))
                allocations.add(BudgetItemAllocation("Jewellery", 10, budget * 0.10))
                allocations.add(BudgetItemAllocation("Transport", 9, budget * 0.09))

                tips.add("🏡 Local Pandit Coordination: Confirming with nearby temple poojaris minimizes travel costs and setup delays.")
                tips.add("🍊 Seasonal Floral Decor: Marigolds and mango leaves last longer and are highly economical during ritual days.")
                tips.add("🍽️ High-Quality Leaf Catering: Platings on traditional leaves look authentic and save ₹150+ per plate over ceramic setups.")
            }
            else -> {
                // Birthday/Other defaults
                tasks.add(Task("temp1", "e1", "Book themed layout birthday ballroom or lawn venue in $city", "Venue", 30, false, true, budget * 0.30))
                tasks.add(Task("temp2", "e1", "Order custom tiered celebration cake and snack buffet counters", "Catering", 20, false, true, budget * 0.35))
                tasks.add(Task("temp3", "e1", "Set up colorful balloon structures, photo booth, and custom name banner", "Decor", 15, false, true, budget * 0.15))
                tasks.add(Task("temp4", "e1", "Invite specialized entertainer, magician, or professional sound/DJ setup", "Music", 15, false, true, budget * 0.12))
                tasks.add(Task("temp5", "e1", "Hire short-session candid event photographer to capture cake cutting loops", "Photography", 10, false, true, budget * 0.08))

                allocations.add(BudgetItemAllocation("Venue", 30, budget * 0.30))
                allocations.add(BudgetItemAllocation("Catering", 35, budget * 0.35))
                allocations.add(BudgetItemAllocation("Decor", 15, budget * 0.15))
                allocations.add(BudgetItemAllocation("Music", 12, budget * 0.12))
                allocations.add(BudgetItemAllocation("Photography", 8, budget * 0.08))

                tips.add("🎉 Combo Entertainment: Choose planners who bundle balloon decorations with master of ceremonies to save ₹5,000+.")
                tips.add("🎂 Dessert Only Buffet: Host between 3 PM and 6 PM to drastically lower catering prices with a dessert-led menu.")
                tips.add("🎈 Helium Alternative: Use smart glue dots or wall hangers for standard balloons instead of expensive helium tanks.")
            }
        }

        return AiPlanResponse(tasks, allocations, tips)
    }
}

data class AiPlanResponse(
    val tasks: List<Task>,
    val budgetAllocation: List<BudgetItemAllocation>,
    val savingsTips: List<String>
)

data class BudgetItemAllocation(
    val category: String,
    val percentage: Int,
    val allocatedAmount: Double
)
