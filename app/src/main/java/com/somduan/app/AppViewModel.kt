package com.somduan.app

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * เก็บข้อมูลใบแจ้งซ่อมไว้ในหน่วยความจำ (ข้อมูลตัวอย่าง)
 * TODO: เปลี่ยนส่วน tickets เป็น Firebase Firestore / REST API ตามแผนธุรกิจ
 *       และใช้ Firebase Cloud Messaging สำหรับ Push Notification
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("somduan", Application.MODE_PRIVATE)

    // ---------- ข้อมูลผู้ใช้ (Local Storage) ----------
    private val _role = MutableStateFlow(
        prefs.getString("role", null)?.let { runCatching { Role.valueOf(it) }.getOrNull() }
    )
    val role: StateFlow<Role?> = _role.asStateFlow()

    private val _room = MutableStateFlow(prefs.getString("room", "") ?: "")
    val room: StateFlow<String> = _room.asStateFlow()

    fun login(role: Role, room: String) {
        prefs.edit().putString("role", role.name).putString("room", room).apply()
        _role.value = role
        _room.value = room
    }

    fun logout() {
        prefs.edit().clear().apply()
        _role.value = null
        _room.value = ""
    }

    // ---------- ใบแจ้งซ่อม ----------
    private var counter = 2
    private val _tickets = MutableStateFlow(
        listOf(
            Ticket("SD-0001", Category.AIR, "A101", "แอร์ไม่เย็น มีน้ำหยด", status = Status.IN_PROGRESS,
                createdAt = System.currentTimeMillis() - 3_600_000),
            Ticket("SD-0002", Category.ELECTRIC, "A102", "หลอดไฟห้องน้ำขาด", status = Status.DONE,
                createdAt = System.currentTimeMillis() - 86_400_000)
        )
    )
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()

    fun createTicket(category: Category, room: String, detail: String, photo: Bitmap?): String {
        counter++
        val id = "SD-%04d".format(counter)
        _tickets.update { listOf(Ticket(id, category, room, detail, photo)) + it }
        return id
    }

    fun updateStatus(id: String, status: Status, afterPhoto: Bitmap? = null) {
        _tickets.update { list ->
            list.map {
                if (it.id == id) it.copy(status = status, afterPhoto = afterPhoto ?: it.afterPhoto) else it
            }
        }
    }

    fun rate(id: String, stars: Int, feedback: String) {
        _tickets.update { list ->
            list.map { if (it.id == id) it.copy(rating = stars, feedback = feedback) else it }
        }
    }
}
