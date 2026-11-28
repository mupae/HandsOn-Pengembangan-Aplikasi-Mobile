import kotlinx.coroutines.*

// Hands-on 1: Coroutines Dasar
// Tugas: Ambil data dari 2 sumber secara PARALEL menggunakan async/await,
// lalu gabungkan hasilnya. Total waktu eksekusi harus < 2 detik (bukan ~1800ms
// yang akan terjadi jika dijalankan secara sequential).

suspend fun fetchUserProfile(userId: String): String {
    delay(1000) // Simulasi network delay
    return "User: John Doe"
}

suspend fun fetchUserPosts(userId: String): List<String> {
    delay(800) // Simulasi network delay
    return listOf("Post 1", "Post 2", "Post 3")
}

fun main() = runBlocking {
    val startTime = System.currentTimeMillis()

    // TODO 1: Jalankan fetchUserProfile dan fetchUserPosts secara PARALEL dengan async
    // TODO 2: Tunggu kedua hasil dengan await(), lalu tampilkan dengan println
    // TODO 3: Ukur waktu eksekusi (harus mendekati 1000ms, bukan 1800ms)

    val profile = async { fetchUserProfile("u1") }
    val posts = async { fetchUserPosts("u1") }

    println(profile.await())
    println(posts.await())

    val endTime = System.currentTimeMillis()
    println("Waktu: ${endTime - startTime}ms")
}
