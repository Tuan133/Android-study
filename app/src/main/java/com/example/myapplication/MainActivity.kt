package com.example.myapplication

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlin.math.cos
import kotlin.math.sin

// ==========================================
// 1. CẤU HÌNH BIẾN X TỪ MÃ SINH VIÊN
// ==========================================
const val X = 6 // ĐỀ CHẴN

// Thiết lập màu sắc và kích thước chung cho thiết kế "Wow"
val PrimaryWowColor = Color(0xFF6750A4) // Màu xanh tím hiện đại
val SurfaceWowColor = Color(0xFFFBFBFB) // Trắng sạch
val CardBgColor = Color.White
val CardWowShape = RoundedCornerShape(16.dp)
val FormInputShape = RoundedCornerShape(12.dp)
val WowElevation = 4.dp

// Data class cho Môn học
data class Subject(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val credits: Int,
    val isTheory: Boolean
)

// SharedPreferences Helper để lưu dữ liệu khi tắt app
class SharedPrefsHelper(context: Context) {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    fun saveSubjects(subjects: List<Subject>) {
        val dataString = subjects.joinToString(";") { "${it.id}|${it.name}|${it.credits}|${it.isTheory}" }
        prefs.edit().putString("subjects_data", dataString).apply()
    }

    fun loadSubjects(): List<Subject> {
        val dataString = prefs.getString("subjects_data", "") ?: ""
        if (dataString.isEmpty()) return emptyList()
        return try {
            dataString.split(";").map {
                val parts = it.split("|")
                Subject(id = parts[0], name = parts[1], credits = parts[2].toInt(), isTheory = parts[3].toBoolean())
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SurfaceWowColor
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

// ==========================================
// 2. THIẾT LẬP NAVIGATION
// ==========================================
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable(
            route = "invoice/{theoryCredits}/{practiceCredits}",
            arguments = listOf(
                navArgument("theoryCredits") { type = NavType.IntType },
                navArgument("practiceCredits") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val theory = backStackEntry.arguments?.getInt("theoryCredits") ?: 0
            val practice = backStackEntry.arguments?.getInt("practiceCredits") ?: 0
            InvoiceScreen(navController, theory, practice)
        }
    }
}

// ==========================================
// 3. MÀN HÌNH CHÍNH (HOME SCREEN)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val prefsHelper = remember { SharedPrefsHelper(context) }

    var subjects by remember { mutableStateOf(prefsHelper.loadSubjects()) }
    var subjectName by remember { mutableStateOf("") }
    var subjectCredits by remember { mutableStateOf("") }
    var isTheory by remember { mutableStateOf(true) }
    var editingSubjectId by remember { mutableStateOf<String?>(null) }

    val totalTheoryCredits = subjects.filter { it.isTheory }.sumOf { it.credits }
    val totalPracticeCredits = subjects.filter { !it.isTheory }.sumOf { it.credits }

    LaunchedEffect(subjects) {
        prefsHelper.saveSubjects(subjects)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Đăng Ký Học Phần", fontWeight = FontWeight.Bold, color = PrimaryWowColor) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = {
            if (X % 2 == 0) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate("invoice/$totalTheoryCredits/$totalPracticeCredits")
                    },
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.shadow(8.dp, CircleShape)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Thanh toán")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryWowColor),
                shape = CardWowShape,
                elevation = CardDefaults.cardElevation(defaultElevation = WowElevation),
                modifier = Modifier.fillMaxWidth().animateContentSize()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                        Text("LT", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Lê Văn Tuấn", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)
                        Text("Lớp: 23CNTT3", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = CardBgColor),
                shape = CardWowShape,
                elevation = CardDefaults.cardElevation(defaultElevation = WowElevation / 2),
                modifier = Modifier.fillMaxWidth().animateContentSize()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(if (editingSubjectId == null) "Thêm môn học mới" else "Cập nhật môn học", fontWeight = FontWeight.Bold, color = PrimaryWowColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Tên môn học") },
                        shape = FormInputShape,
                        leadingIcon = { Icon(Icons.Default.Create, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = subjectCredits,
                        onValueChange = { subjectCredits = it },
                        label = { Text("Số tín chỉ") },
                        shape = FormInputShape,
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // ĐÃ SỬA: Luôn hiển thị chữ "Lý thuyết"
                        Text("📖 Lý thuyết", fontWeight = FontWeight.Medium)
                        Switch(checked = isTheory, onCheckedChange = { isTheory = it }, colors = SwitchDefaults.colors(checkedThumbColor = PrimaryWowColor, checkedTrackColor = PrimaryWowColor.copy(alpha = 0.5f)))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val creditsNum = subjectCredits.toIntOrNull()
                            if (subjectName.isNotBlank() && creditsNum != null) {
                                if (editingSubjectId == null) {
                                    subjects = subjects + Subject(name = subjectName, credits = creditsNum, isTheory = isTheory)
                                } else {
                                    subjects = subjects.map {
                                        if (it.id == editingSubjectId) it.copy(name = subjectName, credits = creditsNum, isTheory = isTheory) else it
                                    }
                                    editingSubjectId = null
                                }
                                subjectName = "" ; subjectCredits = "" ; isTheory = true
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryWowColor),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(if (editingSubjectId == null) "Thêm Môn Học" else "Lưu Cập Nhật", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Danh sách học phần đã đăng ký", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (subjects.isEmpty()) {
                    item {
                        Text("Chưa có môn học nào được đăng ký.", modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center, color = Color.LightGray)
                    }
                }
                items(subjects) { subject ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBgColor),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(if (subject.isTheory) Color(0xFFE3F2FD) else Color(0xFFE8F5E9)), contentAlignment = Alignment.Center) {
                                Text("${subject.credits}", fontWeight = FontWeight.Bold, color = if (subject.isTheory) Color(0xFF1976D2) else Color(0xFF388E3C))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(subject.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(if (subject.isTheory) "Lý thuyết" else "Thực hành", fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = {
                                editingSubjectId = subject.id ; subjectName = subject.name ; subjectCredits = subject.credits.toString() ; isTheory = subject.isTheory
                            }) { Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = Color.Gray) }
                            IconButton(onClick = { subjects = subjects.filter { it.id != subject.id } }) {
                                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.Red.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

// ==========================================
// 4. MÀN HÌNH HÓA ĐƠN TÍNH PHÍ
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(navController: NavController, theoryCredits: Int, practiceCredits: Int) {
    val theoryPricePerCredit = 500000 + (X * 10000)
    val practicePricePerCredit = theoryPricePerCredit + 50000

    val totalTheoryCost = theoryCredits * theoryPricePerCredit
    val totalPracticeCost = practiceCredits * practicePricePerCredit
    val totalCost = totalTheoryCost + totalPracticeCost

    Scaffold(
        containerColor = SurfaceWowColor,
        topBar = {
            TopAppBar(
                title = { Text("Biên lai Học phí", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBgColor),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("BIÊN LAI HỌC PHÍ", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = PrimaryWowColor)
                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color.LightGray)

                    Text("Sinh viên:", color = Color.Gray, fontSize = 14.sp)
                    Text("Lê Văn Tuấn - Lớp: 23CNTT3", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // ĐÃ SỬA: Bỏ "(X = 6)"
                    Text("Chi tiết học phí:", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Đơn giá LT")
                        Text("%,d VNĐ".format(theoryPricePerCredit), fontWeight = FontWeight.Medium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Đơn giá TH")
                        Text("%,d VNĐ".format(practicePricePerCredit), fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Số tín chỉ Lý thuyết", fontWeight = FontWeight.Medium)
                        Text("$theoryCredits TC", fontWeight = FontWeight.Medium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Số tín chỉ Thực hành", fontWeight = FontWeight.Medium)
                        Text("$practiceCredits TC", fontWeight = FontWeight.Medium)
                    }

                    Canvas(modifier = Modifier.fillMaxWidth().height(32.dp).padding(vertical = 16.dp)) {
                        drawLine(color = Color.LightGray, start = Offset(0f, 0f), end = Offset(size.width, 0f), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                    }

                    Text(
                        text = "TỔNG TIỀN THANH TOÁN",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "%,d VNĐ".format(totalCost),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        color = Color.Red,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                CertificateStamp()
            }
        }
    }
}

// ==========================================
// 5. CUSTOM VIEW - TEM CHỨNG NHẬN
// ==========================================
@Composable
fun CertificateStamp() {
    val textMeasurer = rememberTextMeasurer()

    val radiusOuter = (50 + X).dp
    val radiusInner = (38 + X).dp
    val numTeeth = 10 + X

    Canvas(
        modifier = Modifier
            .size((radiusOuter.value * 2.5).dp)
            .padding(16.dp)
    ) {
        val cx = size.width / 2
        val cy = size.height / 2
        val rOuter = radiusOuter.toPx()
        val rInner = radiusInner.toPx()

        val path = Path()
        val angleStep = Math.PI / numTeeth

        for (i in 0 until numTeeth * 2) {
            val radius = if (i % 2 == 0) rOuter else rInner
            val angle = i * angleStep
            val x = cx + radius * cos(angle).toFloat()
            val y = cy + radius * sin(angle).toFloat()

            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        val radialBrush = Brush.radialGradient(
            colors = listOf(Color.Yellow, Color.Red),
            center = Offset(cx, cy),
            radius = rOuter
        )
        drawPath(path = path, brush = radialBrush)

        drawPath(path = path, color = Color.DarkGray, style = Stroke(width = 3f))

        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
        drawCircle(
            color = Color.DarkGray,
            radius = rInner * 0.85f,
            center = Offset(cx, cy),
            style = Stroke(width = 4f, pathEffect = dashEffect)
        )

        val ribbonWidth = rOuter * 2.2f
        val ribbonHeight = rOuter * 0.4f
        drawRect(
            color = Color(0xFF424242),
            topLeft = Offset(cx - ribbonWidth / 2, cy - ribbonHeight / 2),
            size = Size(ribbonWidth, ribbonHeight)
        )

        val textLayoutResult = textMeasurer.measure(
            text = X.toString(),
            style = TextStyle(
                fontSize = (rOuter * 0.8f).toSp(),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        drawText(
            textLayoutResult = textLayoutResult,
            topLeft = Offset(
                x = cx - textLayoutResult.size.width / 2,
                y = cy - textLayoutResult.size.height / 2
            )
        )
    }
}