package com.example.rosokin.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object Validators {

    private val NAME_REGEX = Regex("^[a-zA-Z\\s.'-]+$")
    private val RT_REGEX = Regex("^(?:[Rr][Tt]\\s*)?0*([1-9]\\d?)$")
    private val PASSWORD_COMPLEXITY_REGEX = Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")
    private val UNIT_REGEX = Regex("^[a-zA-Z]{1,15}$")
    private val DATE_REGEX = Regex("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$")
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun validateFullName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi"
            trimmed.any { it.isDigit() } -> "Nama lengkap tidak boleh mengandung angka"
            !NAME_REGEX.matches(trimmed) -> "Nama hanya boleh berisi huruf, spasi, titik, atau petik"
            trimmed.count { it.isLetter() } < 3 -> "Nama lengkap minimal 3 huruf"
            trimmed.length > 60 -> "Nama lengkap maksimal 60 karakter"
            else -> null
        }
    }

    /** Merapikan spasi ganda dan mengubah ke Title Case (misal: "budi santoso" -> "Budi Santoso") */
    fun normalizeFullName(name: String): String {
        return name.trim()
            .replace(Regex("\\s+"), " ")
            .split(" ")
            .joinToString(" ") { word ->
                word.lowercase(Locale.getDefault())
                    .replaceFirstChar { ch -> ch.titlecase(Locale.getDefault()) }
            }
    }

    fun validatePhone(phone: String): String? {
        val trimmed = phone.trim()
        return when {
            trimmed.isEmpty() -> "Nomor HP wajib diisi"
            !trimmed.all { it.isDigit() } -> "Nomor HP hanya boleh berisi angka"
            !trimmed.startsWith("08") -> "Nomor HP Indonesia harus diawali 08"
            trimmed.length !in 10..14 -> "Nomor HP harus 10–14 digit"
            trimmed.drop(2).toSet().size == 1 -> "Nomor HP tidak valid"
            else -> null
        }
    }

    /** Validasi sandi kuat saat registrasi akun baru */
    fun validateNewPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi"
            password.any { it.isWhitespace() } -> "Kata sandi tidak boleh mengandung spasi"
            password.length < 8 -> "Kata sandi minimal 8 karakter"
            !PASSWORD_COMPLEXITY_REGEX.matches(password) -> "Gunakan kombinasi huruf dan angka"
            else -> null
        }
    }

    /** Validasi sandi saat login */
    fun validateLoginPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi"
            password.length < 6 -> "Kata sandi minimal 6 karakter"
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirm: String): String? {
        return when {
            confirm.isEmpty() -> "Konfirmasi kata sandi wajib diisi"
            confirm != password -> "Konfirmasi kata sandi tidak cocok"
            else -> null
        }
    }

    fun validateAddress(address: String): String? {
        val trimmed = address.trim().replace(Regex("\\s+"), " ")
        val wordCount = trimmed.split(" ").count { it.any { ch -> ch.isLetterOrDigit() } }
        return when {
            trimmed.isEmpty() -> "Alamat lengkap wajib diisi"
            trimmed.length < 10 -> "Alamat minimal 10 karakter (cantumkan jalan/dusun)"
            trimmed.length > 200 -> "Alamat maksimal 200 karakter"
            !trimmed.any { it.isLetter() } -> "Alamat harus memuat nama jalan atau wilayah"
            wordCount < 2 -> "Masukkan alamat lebih lengkap (minimal 2 kata)"
            else -> null
        }
    }

    fun validateRt(rt: String): String? {
        val trimmed = rt.trim()
        return when {
            trimmed.isEmpty() -> "Wilayah RT wajib diisi (contoh: RT 01)"
            !RT_REGEX.matches(trimmed) -> "Format RT tidak valid (gunakan angka 01–99, contoh: RT 01)"
            else -> null
        }
    }

    /** Menyeragamkan input seperti "rt 1", "01", atau "RT 5" menjadi "RT 01" / "RT 05" */
    fun normalizeRt(rt: String): String {
        val match = RT_REGEX.matchEntire(rt.trim()) ?: return rt.trim().uppercase(Locale.US)
        val number = match.groupValues[1].toInt()
        return String.format(Locale.US, "RT %02d", number)
    }

    fun validateCategoryName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Nama kategori wajib diisi"
            trimmed.length < 2 -> "Nama kategori minimal 2 karakter"
            trimmed.length > 50 -> "Nama kategori maksimal 50 karakter"
            !trimmed.any { it.isLetter() } -> "Nama kategori harus mengandung huruf"
            else -> null
        }
    }

    fun validateCategoryUnit(unit: String): String? {
        val trimmed = unit.trim()
        return when {
            trimmed.isEmpty() -> "Satuan wajib diisi (contoh: kg)"
            !UNIT_REGEX.matches(trimmed) -> "Satuan hanya boleh huruf (contoh: kg, karung, pcs)"
            else -> null
        }
    }

    fun validateDate(date: String, allowPastDate: Boolean = false): String? {
        val trimmed = date.trim()
        if (trimmed.isEmpty()) return "Tanggal pelaksanaan wajib diisi"
        if (!DATE_REGEX.matches(trimmed)) return "Gunakan format YYYY-MM-DD (contoh: 2026-12-30)"

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val parsedDate = try {
            sdf.parse(trimmed)
        } catch (_: Exception) {
            return "Tanggal kalender tidak valid"
        } ?: return "Tanggal kalender tidak valid"

        if (!allowPastDate) {
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.time
            if (parsedDate.before(today)) {
                return "Tanggal jadwal tidak boleh di masa lalu"
            }
        }
        return null
    }

    fun validateTime(time: String, label: String): String? {
        val trimmed = time.trim()
        return when {
            trimmed.isEmpty() -> "$label wajib diisi"
            !TIME_REGEX.matches(trimmed) -> "Gunakan format HH:MM (contoh: 08:00)"
            else -> null
        }
    }

    fun validateTimeOrder(startTime: String, endTime: String): String? {
        val startErr = validateTime(startTime, "Jam mulai")
        val endErr = validateTime(endTime, "Jam selesai")
        if (startErr != null || endErr != null) return endErr

        val startParts = startTime.trim().split(":").map { it.toInt() }
        val endParts = endTime.trim().split(":").map { it.toInt() }
        val startMinutes = startParts[0] * 60 + startParts[1]
        val endMinutes = endParts[0] * 60 + endParts[1]

        return when {
            endMinutes <= startMinutes -> "Jam selesai harus lebih akhir dari jam mulai"
            endMinutes - startMinutes < 30 -> "Durasi jadwal minimal 30 menit"
            else -> null
        }
    }

    fun validateCategorySelection(categoryId: String): String? {
        return if (categoryId.isBlank()) "Pilih kategori barang rosok terlebih dahulu" else null
    }

    fun validateCoordinates(latitude: Double?, longitude: Double?): String? {
        return when {
            latitude == null || longitude == null -> "Koordinat GPS wajib dikunci sebelum mengirim laporan"
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0 -> "Koordinat GPS tidak valid"
            latitude == 0.0 && longitude == 0.0 -> "Koordinat GPS belum valid, silakan kunci ulang lokasi"
            else -> null
        }
    }

    fun validatePickupNotes(notes: String): String? {
        val trimmed = notes.trim()
        return when {
            trimmed.length > 300 -> "Catatan maksimal 300 karakter"
            else -> null
        }
    }

    fun validateWeightKg(weightText: String): String? {
        val value = weightText.trim().replace(",", ".").toDoubleOrNull()
        return when {
            weightText.isBlank() -> "Berat barang wajib diisi"
            value == null -> "Masukkan angka berat yang valid (contoh: 4.5)"
            value <= 0.0 -> "Berat barang harus lebih dari 0 kg"
            value > 10000.0 -> "Berat melebihi batas wajar per pengambilan"
            else -> null
        }
    }

    fun validateSackCount(sackText: String): String? {
        val value = sackText.trim().toIntOrNull()
        return when {
            sackText.isBlank() -> "Jumlah karung wajib diisi"
            value == null -> "Jumlah karung harus berupa bilangan bulat"
            value < 1 -> "Jumlah karung minimal 1"
            value > 500 -> "Jumlah karung melebihi batas wajar"
            else -> null
        }
    }
}