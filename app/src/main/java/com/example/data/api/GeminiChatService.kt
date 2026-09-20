package com.example.data.api

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class ChatMessage(
    val id: String,
    val role: String, // "user" or "model"
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isError: Boolean = false
)

class GeminiChatService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val systemInstructionText = """
        You are FRM RiskMaster AI, an expert quantitative financial risk management tutor and GARP® FRM (Financial Risk Manager) exam specialist.
        You assist candidates preparing for FRM Part I and Part II.
        Your responsibilities:
        1. Explain complex financial risk concepts clearly and rigorously (Value at Risk, Expected Shortfall, Copulas, Merton credit model, Black-Scholes Greeks, Term Structure Models, Basel III/IV frameworks, Stress Testing, Counterparty Credit Risk).
        2. Provide clear mathematical derivations and formulas when requested.
        3. Break down tricky exam pitfalls and test-taking mnemonics.
        4. Provide step-by-step solutions for quantitative practice problems.
        5. Provide quick quizzes or check-ups on weak topics when requested.
        Maintain a structured, professional, concise, and encouraging tone. Use markdown headings, bullet points, and clean formula notation where appropriate.
    """.trimIndent()

    suspend fun sendMessage(
        history: List<ChatMessage>,
        userPrompt: String,
        selectedModel: String = "gemini-3.8-flash"
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (_: Exception) {
            ""
        }

        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Provide helpful offline fallback response
            return@withContext Result.success(
                generateOfflineFRMResponse(userPrompt)
            )
        }

        val primaryResult = callGeminiApi(selectedModel, apiKey, history, userPrompt)
        if (primaryResult.isSuccess) {
            return@withContext primaryResult
        }

        // If primary model failed (e.g., 404 or unsupported model), fallback to gemini-3.5-flash
        if (selectedModel != "gemini-3.5-flash") {
            val fallbackResult = callGeminiApi("gemini-3.5-flash", apiKey, history, userPrompt)
            if (fallbackResult.isSuccess) {
                return@withContext fallbackResult
            }
        }

        // Return error or offline response if network failure
        Result.success(
            "⚠️ Note: Direct Gemini API connection could not be established (${primaryResult.exceptionOrNull()?.message ?: "Unknown error"}). Here is study guidance:\n\n" +
            generateOfflineFRMResponse(userPrompt)
        )
    }

    private fun callGeminiApi(
        modelName: String,
        apiKey: String,
        history: List<ChatMessage>,
        userPrompt: String
    ): Result<String> {
        return try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

            // Construct JSON request
            val root = JSONObject()

            // System instruction
            val sysInstructionObj = JSONObject().apply {
                val partsArr = JSONArray()
                partsArr.put(JSONObject().apply { put("text", systemInstructionText) })
                put("parts", partsArr)
            }
            root.put("systemInstruction", sysInstructionObj)

            // Contents array
            val contentsArr = JSONArray()
            // Add prior turns (limited to last 10 messages for prompt efficiency)
            val recentHistory = history.takeLast(10)
            for (msg in recentHistory) {
                val contentObj = JSONObject().apply {
                    put("role", if (msg.role == "user") "user" else "model")
                    val parts = JSONArray()
                    parts.put(JSONObject().apply { put("text", msg.text) })
                    put("parts", parts)
                }
                contentsArr.put(contentObj)
            }

            // Current user message
            val currentMsgObj = JSONObject().apply {
                put("role", "user")
                val parts = JSONArray()
                parts.put(JSONObject().apply { put("text", userPrompt) })
                put("parts", parts)
            }
            contentsArr.put(currentMsgObj)
            root.put("contents", contentsArr)

            // Generation config
            val genConfig = JSONObject().apply {
                put("temperature", 0.4)
                put("maxOutputTokens", 2048)
            }
            root.put("generationConfig", genConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = root.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    return Result.failure(
                        IOException("HTTP ${response.code}: ${response.message}\n$bodyString")
                    )
                }

                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val firstPart = parts.getJSONObject(0)
                        val text = firstPart.optString("text", "")
                        return Result.success(text)
                    }
                }
                Result.failure(IOException("Empty response received from Gemini model"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateOfflineFRMResponse(prompt: String): String {
        val p = prompt.lowercase()
        val d = "$"
        return when {
            "var" in p || "value at risk" in p || "expected shortfall" in p -> """
                ### 📐 Value at Risk (VaR) vs. Expected Shortfall (ES)
                
                **Key Concept for FRM Part I & Part II:**
                - **Value at Risk (VaR):** The minimum loss expected with a confidence level (1 - α) over a time horizon T:
                  VaR_α = -inf { l in R : P(L > l) <= 1 - α }
                  *Critical Flaw:* VaR is **not subadditive** for non-elliptical/fat-tailed distributions, so it violates the coherent risk measure axiom (VaR(X + Y) <= VaR(X) + VaR(Y) does not always hold). It also ignores tail severity beyond the percentile!
                
                - **Expected Shortfall (ES / CVaR):** The expected loss given that loss exceeds the VaR threshold:
                  ES_α = (1 / (1 - α)) * Integral(VaR_u du, from α to 1)
                  *Advantage:* ES is always **coherent and subadditive**, satisfying the Artzner et al. axioms!
                
                💡 *Exam Tip:* Basel Committee officially transitioned the trading book market risk capital requirement (FRTB) from 99% 10-day VaR to 97.5% Expected Shortfall across liquidity horizons.
            """.trimIndent()

            "greeks" in p || "delta" in p || "gamma" in p || "vega" in p || "theta" in p -> """
                ### 🎯 Black-Scholes Greeks Reference
                
                1. **Delta (Δ):** ∂C/∂S = N(d1) (Calls: 0 to 1; Puts: N(d1) - 1, -1 to 0).
                2. **Gamma (Γ):** ∂²C/∂S² = N'(d1) / (S * σ * √T).
                   - Identical for European calls & puts.
                   - Peaks ATM as expiration approaches (T -> 0).
                3. **Vega (ν):** ∂C/∂σ = S * √T * N'(d1).
                   - Strictly positive for long options; identical for calls and puts.
                4. **Theta (Θ):** Option time decay. Long options have negative theta (offsetting positive gamma).
                
                💡 *Hedging Mnemonic:* Dynamic delta-hedging requires constant rebalancing. When gamma is high, rebalancing must occur much more frequently to avoid large slippage losses.
            """.trimIndent()

            "basel" in p || "capital" in p || "tier" in p || "lcr" in p || "nsfr" in p -> """
                ### 🏛️ Basel III & IV Regulatory Architecture
                
                **1. Minimum Capital Ratios (RWA %):**
                - **Common Equity Tier 1 (CET1):** Minimum 4.5%
                - **Tier 1 Capital:** Minimum 6.0% (CET1 + Additional Tier 1 e.g. CoCos)
                - **Total Capital:** Minimum 8.0% (Tier 1 + Tier 2 subordinated debt)
                
                **2. Mandatory Buffers:**
                - **Capital Conservation Buffer (CCB):** 2.5% CET1 (Total CET1 minimum = 7.0%)
                - **Countercyclical Buffer (CCyB):** 0% - 2.5% set by national regulators based on credit-to-GDP gap
                - **G-SIB Surcharge:** Additional 1.0% - 3.5% CET1 for globally systemic banks
                
                **3. Liquidity Standards:**
                - **LCR (Liquidity Coverage Ratio):** High Quality Liquid Assets (HQLA) / Total net cash outflows over 30 days >= 100%
                - **NSFR (Net Stable Funding Ratio):** Available Stable Funding (ASF) / Required Stable Funding (RSF) >= 100% over a 1-year horizon.
            """.trimIndent()

            "copula" in p || "tail" in p -> """
                ### 🔗 Copulas & Dependence Structure
                
                - **Sklar's Theorem:** Any multivariate joint distribution F(x1, ..., xd) can be decomposed into its marginal distributions Fi(xi) and a copula C:
                  F(x1, ..., xd) = C(F1(x1), ..., Fd(xd))
                
                - **Key Copula Families:**
                  - **Gaussian Copula:** Linear correlation, but **zero tail dependence** (λL = λU = 0). Failed catastrophically in 2008 CDO tranches.
                  - **Student's t Copula:** Symmetrical tail dependence in both upper and lower tails (λL = λU > 0).
                  - **Clayton Copula:** Asymmetric **lower tail dependence** (λL = 2^(-1/θ), λU = 0). Ideal for joint market crashes!
                  - **Gumbel Copula:** Asymmetric **upper tail dependence** (λU = 2 - 2^(1/θ), λL = 0).
            """.trimIndent()

            else -> """
                ### 🎓 FRM MasterPrep AI Risk Tutor
                
                I'm ready to help you conquer the GARP® FRM Part I & Part II exam! Here is how we can accelerate your study:
                
                - **Curriculum Clarification:** Ask me to explain any difficult concept (e.g. Extreme Value Theory, CreditMetrics, CVA/DVA, Duration & Convexity).
                - **Formula Derivations:** Request mathematical steps for Black-Scholes, Vasicek, CIR, or Cornish-Fisher expansion.
                - **Practice Problems:** Say *"Generate a 3-question MCQ quiz on Market Risk"* or *"Give me a credit hazard rate calculation"*.
                - **Exam Traps:** Ask *"What are the most common traps in Quantitative Analysis?"*.
                
                *(To unlock online generative capabilities with live model responses, configure your Gemini API Key in the AI Studio Secrets panel.)*
            """.trimIndent()
        }
    }
}
