package com.somduan.app

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun fmt(t: Long) = SimpleDateFormat("d MMM yyyy HH:mm", Locale("th", "TH")).format(Date(t))

// ======================= ส่วนประกอบที่ใช้ร่วมกัน =======================

@Composable
fun StatusChip(status: Status) {
    Box(
        Modifier.background(status.color, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp)
    ) { Text(status.label, color = androidx.compose.ui.graphics.Color.White, fontSize = 12.sp) }
}

@Composable
fun ProgressSteps(status: Status) {
    val steps = Status.entries
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        steps.forEachIndexed { i, s ->
            val reached = s.ordinal <= status.ordinal
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Box(
                    Modifier.size(28.dp).background(
                        if (reached) s.color else androidx.compose.ui.graphics.Color.LightGray, CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) { Text(if (reached) "✓" else "${i + 1}", color = androidx.compose.ui.graphics.Color.White) }
                Spacer(Modifier.height(4.dp))
                Text(s.label, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun TicketCard(t: Ticket, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(t.category.emoji, fontSize = 32.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${t.id} • ห้อง ${t.room}", fontWeight = FontWeight.Bold)
                Text(t.detail, maxLines = 1, fontSize = 14.sp)
                Text(fmt(t.createdAt), fontSize = 11.sp, color = androidx.compose.ui.graphics.Color.Gray)
            }
            StatusChip(t.status)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Page(title: String, nav: NavController?, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                if (nav != null) TextButton(onClick = { nav.popBackStack() }) { Text("‹ กลับ") }
            }
        )
    }) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

// ======================= หน้า 1: ลงทะเบียน / เข้าสู่ระบบ =======================

@Composable
fun LoginScreen(onLogin: (Role, String) -> Unit) {
    var role by remember { mutableStateOf(Role.RESIDENT) }
    var dorm by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }

    Page("ซ่อมด่วน (SomDuan)", null) {
        Text("เข้าสู่ระบบตามบทบาท", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Role.entries.forEach { r ->
            Row(Modifier.fillMaxWidth().clickable { role = r }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = role == r, onClick = { role = r })
                Text(r.label)
            }
        }
        OutlinedTextField(dorm, { dorm = it }, label = { Text("รหัสหอพัก") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (role == Role.RESIDENT) {
            OutlinedTextField(room, { room = it }, label = { Text("เลขห้อง") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        Button(
            onClick = { onLogin(role, room.trim()) },
            enabled = dorm.isNotBlank() && (role != Role.RESIDENT || room.isNotBlank()),
            modifier = Modifier.fillMaxWidth()
        ) { Text("เข้าสู่ระบบ") }
    }
}

// ======================= หน้า 2: หน้าหลักและติดตามสถานะ =======================

@Composable
fun HomeScreen(vm: AppViewModel, nav: NavController) {
    val room by vm.room.collectAsState()
    val tickets by vm.tickets.collectAsState()
    val mine = tickets.filter { it.room.equals(room, ignoreCase = true) }
    val active = mine.filter { it.status != Status.DONE }

    Page("ห้อง $room", null) {
        Button(
            onClick = { nav.navigate("create") },
            modifier = Modifier.fillMaxWidth().height(72.dp)
        ) { Text("🛠️  แจ้งซ่อมด่วน", fontSize = 20.sp) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { nav.navigate("guide") }, modifier = Modifier.weight(1f)) { Text("📖 คู่มือแก้ปัญหา") }
            OutlinedButton(onClick = { nav.navigate("history") }, modifier = Modifier.weight(1f)) { Text("🕘 ประวัติ") }
        }

        Text("ใบงานที่กำลังดำเนินการ", fontWeight = FontWeight.Bold)
        if (active.isEmpty()) Text("ไม่มีงานค้าง 🎉", color = androidx.compose.ui.graphics.Color.Gray)
        active.forEach { TicketCard(it) { nav.navigate("detail/${it.id}") } }

        TextButton(onClick = {
            vm.logout()
            nav.navigate("login") { popUpTo(0) }
        }) { Text("ออกจากระบบ") }
    }
}

// ======================= หน้า 3: สร้างใบแจ้งซ่อม =======================

@Composable
fun CreateTicketScreen(vm: AppViewModel, nav: NavController) {
    var category by remember { mutableStateOf(Category.ELECTRIC) }
    var room by remember { mutableStateOf(vm.room.value) }
    var detail by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<Bitmap?>(null) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { photo = it ?: photo }

    Page("สร้างใบแจ้งซ่อม", nav) {
        Text("หมวดหมู่", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.entries.forEach { c ->
                val selected = c == category
                Column(
                    Modifier.weight(1f)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { category = c }.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(c.emoji, fontSize = 28.sp)
                    Text(c.label, fontSize = 12.sp)
                }
            }
        }

        // TODO: เพิ่มการสแกน QR Code ประจำห้อง (CameraX + ML Kit Barcode Scanning) เพื่อกรอกเลขห้องอัตโนมัติ
        OutlinedTextField(room, { room = it }, label = { Text("เลขห้อง") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(detail, { detail = it }, label = { Text("รายละเอียดปัญหา") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

        OutlinedButton(onClick = { camera.launch(null) }, modifier = Modifier.fillMaxWidth()) { Text("📷 ถ่ายรูปจุดที่เสียหาย") }
        photo?.let {
            Image(
                it.asImageBitmap(), contentDescription = "รูปความเสียหาย",
                modifier = Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop
            )
        }

        Button(
            onClick = {
                vm.createTicket(category, room.trim(), detail.trim(), photo)
                nav.popBackStack()
            },
            enabled = room.isNotBlank() && detail.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("ยืนยันส่งเรื่อง") }
    }
}

// ======================= รายละเอียดใบงาน + อัปเดตสถานะ + ให้คะแนน =======================

@Composable
fun DetailScreen(vm: AppViewModel, nav: NavController, id: String) {
    val tickets by vm.tickets.collectAsState()
    val role by vm.role.collectAsState()
    val t = tickets.firstOrNull { it.id == id }

    Page("ใบงาน $id", nav) {
        if (t == null) { Text("ไม่พบใบงาน"); return@Page }

        Text("${t.category.emoji} ${t.category.label} • ห้อง ${t.room}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(t.detail)
        Text(fmt(t.createdAt), fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
        ProgressSteps(t.status)

        t.photo?.let { Text("ภาพก่อนซ่อม"); Image(it.asImageBitmap(), null, Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop) }
        t.afterPhoto?.let { Text("ภาพหลังซ่อม"); Image(it.asImageBitmap(), null, Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop) }

        // ฝั่งช่าง / ผู้ดูแล
        if (role != Role.RESIDENT) {
            var after by remember { mutableStateOf<Bitmap?>(null) }
            val cam = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { after = it ?: after }
            when (t.status) {
                Status.PENDING -> Button({ vm.updateStatus(t.id, Status.IN_PROGRESS) }, Modifier.fillMaxWidth()) { Text("รับงาน") }
                Status.IN_PROGRESS -> {
                    OutlinedButton({ cam.launch(null) }, Modifier.fillMaxWidth()) { Text("📷 แนบรูปหลังซ่อม") }
                    Button({ vm.updateStatus(t.id, Status.DONE, after) }, Modifier.fillMaxWidth()) { Text("ซ่อมเสร็จสิ้น") }
                }
                Status.DONE -> Text("งานนี้เสร็จสิ้นแล้ว")
            }
        }

        // ฝั่งผู้แจ้ง: ให้คะแนนหลังงานเสร็จ
        if (t.status == Status.DONE && role == Role.RESIDENT) {
            if (t.rating != null) {
                Text("คะแนนของคุณ: " + "★".repeat(t.rating) + "☆".repeat(5 - t.rating), fontSize = 18.sp)
                t.feedback?.takeIf { it.isNotBlank() }?.let { Text("ข้อเสนอแนะ: $it") }
            } else {
                var stars by remember { mutableIntStateOf(5) }
                var fb by remember { mutableStateOf("") }
                Text("ให้คะแนนความพึงพอใจ", fontWeight = FontWeight.Bold)
                Row {
                    (1..5).forEach { n ->
                        Text(if (n <= stars) "★" else "☆", fontSize = 36.sp, modifier = Modifier.clickable { stars = n })
                    }
                }
                OutlinedTextField(fb, { fb = it }, label = { Text("ข้อเสนอแนะ (ไม่บังคับ)") }, modifier = Modifier.fillMaxWidth())
                Button({ vm.rate(t.id, stars, fb) }, Modifier.fillMaxWidth()) { Text("ส่งคะแนน") }
            }
        }
    }
}

// ======================= ประวัติการแจ้งซ่อม =======================

@Composable
fun HistoryScreen(vm: AppViewModel, nav: NavController) {
    val room by vm.room.collectAsState()
    val tickets by vm.tickets.collectAsState()
    val mine = tickets.filter { it.room.equals(room, ignoreCase = true) }

    Page("ประวัติห้อง $room", nav) {
        if (mine.isEmpty()) Text("ยังไม่มีประวัติการแจ้งซ่อม")
        mine.forEach { TicketCard(it) { nav.navigate("detail/${it.id}") } }
    }
}

// ======================= คู่มือแก้ปัญหาเบื้องต้น (ออฟไลน์) =======================

@Composable
fun GuideScreen(nav: NavController) {
    Page("คู่มือแก้ปัญหาเบื้องต้น", nav) {
        Text("ใช้งานได้แม้ไม่มีอินเทอร์เน็ต", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
        guideArticles.forEach { g ->
            var open by remember { mutableStateOf(false) }
            Card(Modifier.fillMaxWidth().clickable { open = !open }) {
                Column(Modifier.padding(16.dp)) {
                    Text("${g.category.emoji} ${g.title}", fontWeight = FontWeight.Bold)
                    if (open) {
                        Spacer(Modifier.height(8.dp))
                        g.steps.forEachIndexed { i, s -> Text("${i + 1}. $s") }
                    }
                }
            }
        }
    }
}

// ======================= หน้าฝั่งช่าง / ผู้ดูแล =======================

@Composable
fun StaffScreen(vm: AppViewModel, nav: NavController) {
    val role by vm.role.collectAsState()
    val tickets by vm.tickets.collectAsState()
    var filter by remember { mutableStateOf<Status?>(null) }
    val shown = tickets.filter { filter == null || it.status == filter }

    Page(role?.label ?: "ระบบจัดการงาน", null) {
        if (role == Role.ADMIN) {
            // สถิติการซ่อมบำรุงเบื้องต้นสำหรับผู้ดูแล
            val rated = tickets.mapNotNull { it.rating }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("สถิติ", fontWeight = FontWeight.Bold)
                    Status.entries.forEach { s -> Text("${s.label}: ${tickets.count { it.status == s }} งาน") }
                    Text("คะแนนเฉลี่ย: " + if (rated.isEmpty()) "-" else "%.1f / 5".format(rated.average()))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(filter == null, { filter = null }, label = { Text("ทั้งหมด") })
            Status.entries.forEach { s -> FilterChip(filter == s, { filter = s }, label = { Text(s.label, fontSize = 11.sp) }) }
        }

        shown.forEach { TicketCard(it) { nav.navigate("detail/${it.id}") } }
        if (shown.isEmpty()) Text("ไม่มีรายการ")

        TextButton(onClick = {
            vm.logout()
            nav.navigate("login") { popUpTo(0) }
        }) { Text("ออกจากระบบ") }
    }
}
