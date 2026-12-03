package com.itera.pam.p10.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itera.pam.p10.AiRepository
import com.itera.pam.p10.MockAiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Hands-on 3: AI-Powered Chat UI
// UI chat sederhana: TextField input, tombol "Kirim", daftar bubble pesan
// (isUser: Boolean, text: String) yang bisa di-scroll, dan indikator loading
// saat menunggu jawaban dari AiRepository.ask() (MockAiRepository secara default).
//
// Sesuai Modul 9: daftar pesan disimpan di StateFlow milik ViewModel, layar hanya
// membacanya, tombol Kirim nonaktif selama memuat, dan kalau repository
// mengembalikan failure, pesan singkat ditampilkan di daftar (aplikasi tidak berhenti).

data class ChatMessage(val isUser: Boolean, val text: String)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false
)

class ChatViewModel(
    private val repository: AiRepository = MockAiRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    fun kirim(pertanyaan: String) {
        val teks = pertanyaan.trim()
        // Cegah kirim kosong, dan cegah kirim ganda (menghemat kuota) saat masih memuat
        if (teks.isEmpty() || _state.value.isLoading) return

        _state.update {
            it.copy(messages = it.messages + ChatMessage(isUser = true, text = teks), isLoading = true)
        }

        viewModelScope.launch {
            // Prompt yang dikirim memakai instruksi sistem dari Hands-on 2
            val balasan = repository.ask(buildPrompt(teks)).fold(
                onSuccess = { it },
                onFailure = {
                    // Detail error untuk developer ke log, pengguna cukup pesan singkat
                    println("LaporKampus chat gagal: ${it.message}")
                    "Maaf, jawaban AI belum bisa diambil. Coba lagi nanti."
                }
            )
            _state.update {
                it.copy(messages = it.messages + ChatMessage(isUser = false, text = balasan), isLoading = false)
            }
        }
    }
}

@Composable
fun Handson3Screen() {
    val viewModel = remember { ChatViewModel() }
    val state by viewModel.state.collectAsState()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Selalu gulir ke pesan terbaru
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 3: AI-Powered Chat")

        // Tinggi dibatasi karena App.kt membungkus layar ini dengan verticalScroll;
        // LazyColumn butuh tinggi terbatas supaya tidak crash.
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().height(320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.messages) { pesan -> BubblePesan(pesan) }
        }
        if (state.messages.isEmpty()) {
            Text("Belum ada pesan. Tulis pertanyaan lalu tekan Kirim.")
        }

        if (state.isLoading) CircularProgressIndicator()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Pertanyaan") },
                modifier = Modifier.weight(1f)
            )
            Button(
                enabled = input.isNotBlank() && !state.isLoading,
                onClick = {
                    viewModel.kirim(input)
                    input = ""
                }
            ) {
                Text("Kirim")
            }
        }
    }
}

@Composable
private fun BubblePesan(pesan: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (pesan.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (pesan.isUser) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Text(pesan.text, modifier = Modifier.padding(12.dp))
        }
    }
}
