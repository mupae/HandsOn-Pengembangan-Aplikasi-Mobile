import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

// Hands-on 1: Unit Test Dasar (pola Arrange-Act-Assert)
// Tugas: Lengkapi ketiga test di bawah mengikuti pola AAA:
//   Arrange -> siapkan data/objek yang dibutuhkan
//   Act     -> panggil method yang diuji
//   Assert  -> verifikasi hasilnya dengan assertEquals(expected, actual)
//
// Setiap test masih memanggil fail(...) supaya kelihatan MERAH (gagal) sampai
// kamu selesaikan TODO-nya -- hapus baris fail(...) setelah assert kamu tulis.

class CalculatorTest {

    private val calculator = Calculator()

    @Test
    @DisplayName("Penjumlahan dua bilangan positif")
    fun testAdd() {
        val a = 2
        val b = 3
        val result = calculator.add(a, b)
        assertEquals(5, result)
    }

    @Test
    @DisplayName("Pengurangan yang menghasilkan angka negatif")
    fun testSubtractNegativeResult() {
        val a = 3
        val b = 5
        val result = calculator.subtract(a, b)
        assertEquals(-2, result)
    }

    @Test
    @DisplayName("Pembagian dua bilangan bulat")
    fun testDivide() {
        val a = 10
        val b = 2
        val result = calculator.divide(a, b)
        assertEquals(5, result)
    }
}
