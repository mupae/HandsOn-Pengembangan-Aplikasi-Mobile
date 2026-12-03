package com.itera.pam.p10.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p10.AiRepository
import com.itera.pam.p10.GEMINI_API_KEY
import com.itera.pam.p10.GEMINI_BASE_URL
import com.itera.pam.p10.GEMINI_MODEL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Hands-on 1: Panggil AI API Dasar (Gemini)
// Tugas: lengkapi RealAiRepository.ask() supaya benar-benar memanggil
// Gemini API lewat Ktor, lalu parsing responsnya menjadi teks jawaban.
//
// Bentuk request Gemini (POST, JSON):
//   { "contents": [ { "parts": [ { "text": "<prompt>" } ] } ] }
// Bentuk response (disederhanakan):
//   { "candidates": [ { "content": { "parts": [ { "text": "<jawaban>" } ] } } ] }

@Serializable
data class GeminiPart(val text: String)

@Serializable
data class GeminiContent(val parts: List<GeminiPart>)

// Untuk jawaban chat biasa, responseMimeType = "text/plain" (teks bebas).
// Modul 9 memakai "application/json" + responseSchema untuk keluaran terstruktur.
@Serializable
data class GeminiGenerationConfig(val responseMimeType: String)

@Serializable
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

@Serializable
data class GeminiCandidate(val content: GeminiContent? = null)

@Serializable
data class GeminiResponse(val candidates: List<GeminiCandidate>? = null)

class RealAiRepository(
    private val client: HttpClient = HttpClient {
        // Status 4xx/5xx dilempar sebagai exception, lalu ditangkap di ask() menjadi Result.failure
        expectSuccess = true
        // Model butuh waktu menyusun jawaban, jadi timeout dibuat lebih longgar dari API biasa
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
        }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }
) : AiRepository {

    override suspend fun ask(prompt: String): Result<String> {
        // Kunci belum diisi: gagal lebih awal dengan pesan jelas, tanpa memakai kuota
        if (GEMINI_API_KEY == "YOUR_API_KEY_HERE") {
            return Result.failure(Exception("GEMINI_API_KEY belum diisi di ApiConfig.kt"))
        }

        return try {
            // TODO 1: request body
            val requestBody = GeminiRequest(
                contents = listOf(GeminiContent(listOf(GeminiPart(prompt)))),
                generationConfig = GeminiGenerationConfig(responseMimeType = "text/plain")
            )

            // TODO 2: kirim POST ke generateContent
            val url = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent?key=$GEMINI_API_KEY"
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }

            // TODO 3: badan jawaban -> GeminiResponse
            val geminiResponse = response.body<GeminiResponse>()

            // TODO 4: ambil teks jawaban; null (mis. kena safety filter) dianggap gagal
            val text = geminiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text == null) {
                Result.failure(Exception("Tidak ada jawaban dari Gemini (mungkin kena safety filter)"))
            } else {
                Result.success(text)
            }
        } catch (e: CancellationException) {
            // Pembatalan coroutine harus dilempar ulang, jangan dibungkus jadi Result.failure
            throw e
        } catch (e: ResponseException) {
            // Pesan bawaan Ktor memuat URL (termasuk kunci), jadi cukup tampilkan kode HTTP-nya
            Result.failure(Exception("Gemini menolak permintaan (HTTP ${e.response.status.value})", e))
        } catch (e: Exception) {
            // TODO 5: error lain (jaringan, timeout, JSON rusak) -> Result.failure
            Result.failure(e)
        }
    }
}

@Composable
fun Handson1Screen() {
    var input by remember { mutableStateOf("Apa itu Kotlin Multiplatform? Jawab singkat.") }
    var result by remember { mutableStateOf("(belum ada jawaban)") }
    val scope = rememberCoroutineScope()
    val repository = remember { RealAiRepository() }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 1: Panggil Gemini API")
        Text("Butuh GEMINI_API_KEY asli di ApiConfig.kt — sebelum itu diisi, tombol ini akan gagal (itu wajar, lihat README bagian Troubleshooting).")
        OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("Pertanyaan") })
        Button(onClick = {
            scope.launch {
                result = repository.ask(input).fold(
                    onSuccess = { it },
                    onFailure = { "Error: ${it.message}" }
                )
            }
        }) {
            Text("Tanya AI (Real)")
        }
        Text(result)
    }
}
