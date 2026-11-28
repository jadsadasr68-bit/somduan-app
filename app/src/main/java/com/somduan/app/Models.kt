package com.somduan.app

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

enum class Role(val label: String) {
    RESIDENT("ผู้พักอาศัย"),
    TECHNICIAN("ช่างซ่อม"),
    ADMIN("ผู้ดูแลหอพัก")
}

enum class Category(val label: String, val emoji: String) {
    ELECTRIC("ไฟฟ้า", "💡"),
    PLUMBING("ประปา", "🚰"),
    AIR("แอร์", "❄️"),
    FURNITURE("เฟอร์นิเจอร์", "🪑")
}

// เหลือง = รอรับเรื่อง, ฟ้า = กำลังซ่อม, เขียว = เสร็จสิ้น (ตามแผนธุรกิจ)
enum class Status(val label: String, val color: Color) {
    PENDING("รอรับเรื่อง", Color(0xFFF9A825)),
    IN_PROGRESS("กำลังดำเนินการ", Color(0xFF1E88E5)),
    DONE("ซ่อมเสร็จสิ้น", Color(0xFF43A047))
}

data class Ticket(
    val id: String,
    val category: Category,
    val room: String,
    val detail: String,
    val photo: Bitmap? = null,
    val status: Status = Status.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val afterPhoto: Bitmap? = null,
    val rating: Int? = null,
    val feedback: String? = null
)

data class GuideArticle(
    val category: Category,
    val title: String,
    val steps: List<String>
)

// คู่มือแก้ปัญหาเบื้องต้น เก็บในเครื่อง ใช้ได้แม้ไม่มีอินเทอร์เน็ต
val guideArticles = listOf(
    GuideArticle(Category.AIR, "แอร์ไม่เย็น", listOf(
        "ตรวจสอบว่าตั้งโหมด Cool และอุณหภูมิต่ำกว่าอุณหภูมิห้อง",
        "เปลี่ยนแบตเตอรี่รีโมต",
        "ปิดประตู-หน้าต่างให้สนิท",
        "ถ้ายังไม่เย็น ให้แจ้งซ่อมพร้อมรูปถ่ายเครื่อง"
    )),
    GuideArticle(Category.ELECTRIC, "หลอดไฟขาด / ไฟดับในห้อง", listOf(
        "ตรวจสอบเบรกเกอร์ในห้องว่าตกหรือไม่ ถ้าตกให้ยกขึ้น",
        "ลองเปลี่ยนหลอดไฟ (ปิดสวิตช์ก่อนทุกครั้ง)",
        "ถ้าเบรกเกอร์ตกซ้ำ ห้ามฝืนเปิด ให้แจ้งซ่อมทันที"
    )),
    GuideArticle(Category.PLUMBING, "ท่อน้ำรั่ว / ก๊อกน้ำหยด", listOf(
        "ปิดวาล์วน้ำใกล้จุดที่รั่ว",
        "ใช้ผ้าหรือภาชนะรองน้ำไว้",
        "ถ่ายรูปจุดรั่วแล้วแจ้งซ่อม"
    )),
    GuideArticle(Category.PLUMBING, "ชักโครกไม่ลง / น้ำไม่ไหล", listOf(
        "ตรวจสอบว่าวาล์วน้ำเปิดอยู่",
        "ลองใช้ที่ปั๊มชักโครก",
        "ถ้ายังไม่ดีขึ้น แจ้งซ่อมพร้อมรายละเอียด"
    )),
    GuideArticle(Category.FURNITURE, "ประตู / ตู้ / ลิ้นชักฝืด", listOf(
        "ตรวจสอบว่ามีสิ่งของติดขัด",
        "ขันน็อตหรือบานพับที่หลวม",
        "ถ้าชำรุด ให้แจ้งซ่อมพร้อมรูปถ่าย"
    ))
)
