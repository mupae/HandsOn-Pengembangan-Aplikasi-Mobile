package com.itera.pam.p9.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
// TODO 1: import com.itera.pam.p9.hasCameraPermission
import com.itera.pam.p9.hasCameraPermission

// Hands-on 2: Permission Check (Platform-Aware)
// `hasCameraPermission()` sudah diimplementasikan lewat expect/actual: cek
// ASLI di Android (ContextCompat.checkSelfPermission), stub `true` di
// iOS/Desktop karena model permission-nya berbeda dan di luar cakupan
// hands-on ini.
//
// TODO 1: import com.itera.pam.p9.hasCameraPermission
// TODO 2: Tampilkan status izin kamera memakai hasCameraPermission()
// TODO 3: Tampilkan pesan berbeda tergantung true/false-nya

@Composable
fun Handson2Screen() {
    val isGranted = hasCameraPermission()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 2: Permission Check")
        // TODO 2 & 3: Tampilkan status izin kamera memakai hasCameraPermission() dan tampilkan pesan berbeda tergantung true/false-nya
        Text("Status izin kamera: ${if (isGranted) "DIBERIKAN" else "DITOLAK / BELUM DIBERIKAN"}")
        if (isGranted) {
            Text("Izin kamera telah diberikan, aplikasi siap menggunakan kamera.")
        } else {
            Text("Izin kamera belum diberikan, silakan berikan izin di pengaturan sistem.")
        }
        Button(onClick = { /* simulasi tombol minta izin, di luar cakupan hands-on ini */ }) {
            Text("Simulasikan Minta Izin")
        }
    }
}
