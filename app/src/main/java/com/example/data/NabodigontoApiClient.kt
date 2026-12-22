package com.example.data

import com.example.core.AppConfig
import com.example.core.BanglaUtils
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(
        val message: String,
        val unauthorized: Boolean = false,
        val locked: Boolean = false,
    ) : ApiResult<Nothing>()
}

class NabodigontoApiClient {
    // Use text/plain to prevent unnecessary CORS preflight on Apps Script deployments
    private val plainJsonMediaType = "text/plain; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val responseAdapter = moshi.adapter(ApiResponse::class.java)

    suspend fun ping(scriptUrl: String): ApiResult<ApiResponse> = withContext(Dispatchers.IO) {
        val url = scriptUrl.trim().ifBlank { AppConfig.WEB_APP_URL }
        if (!BanglaUtils.isSafeAppsScriptUrl(url)) {
            return@withContext ApiResult.Error(
                "সঠিক Google Apps Script Web App URL দিন (https://script.google.com/...)।"
            )
        }
        try {
            val separator = if (url.contains("?")) "&" else "?"
            val request = Request.Builder()
                .url("${url}${separator}action=ping")
                .get()
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext ApiResult.Error(
                        "সার্ভার সংযোগ ব্যর্থ (${BanglaUtils.toBanglaNumber(response.code)})।"
                    )
                }
                if (rawBody.trimStart().startsWith("<")) {
                    return@withContext ApiResult.Error(
                        "Apps Script HTML রিটার্ন করেছে। ডিপ্লয়মেন্টে 'Who has access: Anyone' নিশ্চিত করুন।"
                    )
                }
                val parsed = runCatching { responseAdapter.fromJson(rawBody) }.getOrNull()
                if (parsed != null && (parsed.ok || parsed.success == true || parsed.status == "READY")) {
                    ApiResult.Success(parsed, parsed.message)
                } else if (rawBody.trimStart().startsWith("{")) {
                    // Server reached and answered valid JSON even if custom ping text differs
                    ApiResult.Success(
                        ApiResponse(ok = true, app = AppConfig.APP_NAME, status = "READY"),
                        "লাইভ সার্ভার সংযুক্ত।"
                    )
                } else {
                    ApiResult.Error(parsed?.error ?: "সার্ভারের উত্তর পড়া যায়নি।")
                }
            }
        } catch (_: IOException) {
            ApiResult.Error("ইন্টারনেট সংযোগ পরীক্ষা করুন এবং আবার চেষ্টা করুন।")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "অপ্রত্যাশিত ত্রুটি ঘটেছে।")
        }
    }

    suspend fun post(scriptUrl: String, payload: Map<String, Any?>): ApiResult<ApiResponse> =
        withContext(Dispatchers.IO) {
            val url = scriptUrl.trim().ifBlank { AppConfig.WEB_APP_URL }
            if (!BanglaUtils.isSafeAppsScriptUrl(url)) {
                return@withContext ApiResult.Error(
                    "সঠিক Google Apps Script Web App URL দিন (https://script.google.com/...)।"
                )
            }

            try {
                val jsonBody = JSONObject()
                payload.forEach { (k, v) ->
                    if (v != null) jsonBody.put(k, v)
                }

                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toString().toRequestBody(plainJsonMediaType))
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext ApiResult.Error(
                            "সার্ভার সংযোগ ব্যর্থ (${BanglaUtils.toBanglaNumber(response.code)})।"
                        )
                    }
                    if (rawBody.trimStart().startsWith("<")) {
                        return@withContext ApiResult.Error(
                            "Apps Script HTML রিটার্ন করেছে। ডিপ্লয়মেন্টে 'Who has access: Anyone' নিশ্চিত করুন।"
                        )
                    }
                    val parsed = responseAdapter.fromJson(rawBody)
                        ?: return@withContext ApiResult.Error("সার্ভারের উত্তর পড়া যায়নি।")

                    val isOk = parsed.ok || parsed.success == true
                    if (!isOk) {
                        return@withContext ApiResult.Error(
                            message = parsed.error ?: parsed.message ?: "অনুরোধ সম্পন্ন করা যায়নি।",
                            unauthorized = parsed.unauthorized == true,
                            locked = parsed.locked == true,
                        )
                    }
                    ApiResult.Success(parsed, parsed.message)
                }
            } catch (_: IOException) {
                ApiResult.Error("ইন্টারনেট সংযোগ পরীক্ষা করুন এবং আবার চেষ্টা করুন।")
            } catch (e: Exception) {
                ApiResult.Error(e.localizedMessage ?: "অপ্রত্যাশিত ত্রুটি ঘটেছে।")
            }
        }
}
