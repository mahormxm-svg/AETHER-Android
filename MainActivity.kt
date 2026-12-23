package com.aether.lab

import android.os.Bundle
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Navy = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Blue = Color(0xFF66A6FF)
private val Mint = Color(0xFF4DDBB2)

 data class LabProject(
    val id: String,
    val name: String,
    val field: String,
    val goal: String,
    val status: String = "در حال طراحی",
    val created: String = "",
    val notes: List<String> = emptyList(),
    val parts: List<String> = emptyList(),
    val analysis: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AetherApp(this) }
    }
}

private fun loadProjects(context: Context): List<LabProject> {
    return try {
        val raw = context.getSharedPreferences("aether_store", Context.MODE_PRIVATE).getString("projects", "[]") ?: "[]"
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            fun strings(key: String) = o.optJSONArray(key)?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList()
            LabProject(o.optString("id"), o.optString("name"), o.optString("field"), o.optString("goal"), o.optString("status"), o.optString("created"), strings("notes"), strings("parts"), o.optString("analysis"))
        }
    } catch (_: Exception) { emptyList() }
}

private fun saveProjects(context: Context, projects: List<LabProject>) {
    val arr = JSONArray()
    projects.forEach { p ->
        val o = JSONObject().put("id", p.id).put("name", p.name).put("field", p.field).put("goal", p.goal).put("status", p.status).put("created", p.created)
        o.put("notes", JSONArray(p.notes)); o.put("parts", JSONArray(p.parts)); o.put("analysis", p.analysis); arr.put(o)
    }
    context.getSharedPreferences("aether_store", Context.MODE_PRIVATE).edit().putString("projects", arr.toString()).apply()
}

private data class IdeaAnalysis(val report: String, val parts: List<String>, val phases: List<String>)

private fun analyzeIdea(title: String, field: String, idea: String): IdeaAnalysis {
    val text = (title + " " + field + " " + idea).lowercase(Locale.ROOT)
    val parts = linkedSetOf<String>()
    val systems = linkedSetOf<String>()
    val risks = linkedSetOf<String>()
    if (listOf("ربات", "robot", "انسان نما", "بازو").any { text.contains(it) }) {
        systems.addAll(listOf("سازه و بدنه", "محرک‌ها و انتقال حرکت", "حسگرها و دریافت داده", "کنترل‌گر و نرم‌افزار", "منبع تغذیه"))
        parts.addAll(listOf("میکروکنترلر مناسب", "موتور یا سرووموتور متناسب با بار", "حسگر متناسب با وظیفه", "منبع تغذیه دارای حفاظت", "سازه و اتصالات مکانیکی"))
        risks.add("گیرکردن مکانیکی و نقاط برخورد؛ طراحی توقف اضطراری و محدودیت نیرو ضروری است.")
        risks.add("مصرف انرژی و گرم‌شدن محرک‌ها باید اندازه‌گیری شود.")
    }
    if (listOf("مدار", "الکترون", "سنسور", "چراغ", "برق", "circuit", "electronic").any { text.contains(it) }) {
        systems.addAll(listOf("تغذیه و حفاظت الکتریکی", "مدار کنترل", "ورودی‌ها و خروجی‌ها"))
        parts.addAll(listOf("برد آزمایشی یا PCB", "قطعات حفاظتی و فیوز", "سیم و کانکتور استاندارد", "ابزار اندازه‌گیری مناسب"))
        risks.add("اتصال کوتاه، قطبیت اشتباه و افزایش دما؛ ابتدا فقط با ولتاژ پایین و منبع محدودشونده آزمایش شود.")
    }
    if (listOf("اپلیکیشن", "برنامه", "نرم افزار", "app", "software").any { text.contains(it) }) {
        systems.addAll(listOf("رابط کاربری", "منطق و پردازش داده", "ذخیره‌سازی و پشتیبان‌گیری", "آزمون و امنیت"))
        parts.addAll(listOf("محیط توسعه و ابزار کنترل نسخه", "مدل داده و ساختار ذخیره‌سازی", "مجموعه آزمون و داده نمونه"))
        risks.add("از دست رفتن داده و خطاهای ورودی؛ اعتبارسنجی و نسخه پشتیبان لازم است.")
    }
    if (listOf("وسیله", "دستگاه", "ماشین", "مکانیک", "حرکت", "mechanical").any { text.contains(it) }) {
        systems.addAll(listOf("شاسی و اجزای سازه‌ای", "اتصالات و انتقال نیرو", "نگهداری و تعمیرپذیری"))
        parts.addAll(listOf("مواد اولیه متناسب با بار", "پیچ و اتصالات استاندارد", "ابزار اندازه‌گیری ابعادی"))
        risks.add("شکست سازه‌ای یا حرکت ناخواسته؛ محاسبه بار و آزمون مرحله‌ای ضروری است.")
    }
    if (systems.isEmpty()) systems.addAll(listOf("تعریف مسئله و کاربران", "معماری عملکردی", "نمونه‌سازی", "آزمون و ارزیابی"))
    if (parts.isEmpty()) parts.addAll(listOf("ابزار اندازه‌گیری", "مواد نمونه‌سازی متناسب با طرح", "دفتر ثبت آزمایش و نتایج"))
    if (risks.isEmpty()) risks.add("نیازمندی‌ها هنوز دقیق نیستند؛ پیش از خرید قطعات، ابعاد، محیط کار و معیار موفقیت را مشخص کن.")
    risks.add("این خروجی تحلیل مقدماتی آفلاین است و جایگزین محاسبات، استانداردها یا تأیید مهندس متخصص نیست.")
    val phases = listOf("تعریف مسئله و کاربر هدف", "تعیین معیارهای موفقیت و محدودیت‌ها", "طراحی معماری و انتخاب زیرسیستم‌ها", "ساخت نمونه کم‌هزینه و کم‌خطر", "آزمون، ثبت داده و اصلاح", "بازبینی ایمنی و مستندسازی نسخه نهایی")
    val report = buildString {
        append("گزارش تحلیل مقدماتی AETHER\n")
        append("پروژه: $title\nحوزه اعلام‌شده: $field\n\nشرح ایده:\n$idea\n\n")
        append("زیرسیستم‌های پیشنهادی:\n- ${systems.joinToString("\n- ")}\n\n")
        append("ریسک‌ها و نکات بررسی:\n- ${risks.joinToString("\n- ")}\n\n")
        append("نقشه راه پیشنهادی:\n- ${phases.joinToString("\n- ")}")
    }
    return IdeaAnalysis(report, parts.toList(), phases)
}

@Composable
private fun IdeaAnalyzerScreen(onSave: (String, String, String, IdeaAnalysis) -> Unit) {
    var title by remember { mutableStateOf("") }
    var field by remember { mutableStateOf("رباتیک") }
    var idea by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<IdeaAnalysis?>(null) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Text("AETHER BRAIN", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black); Text("تحلیل‌گر آفلاین ایده و تبدیل آن به نقشه شروع پروژه", color = Blue, fontSize = 12.sp) }
        item { Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(title, { title = it; result = null }, modifier = Modifier.fillMaxWidth(), label = { Text("نام پروژه") }, singleLine = true)
            OutlinedTextField(field, { field = it; result = null }, modifier = Modifier.fillMaxWidth(), label = { Text("حوزه مهندسی") }, singleLine = true)
            OutlinedTextField(idea, { idea = it; result = null }, modifier = Modifier.fillMaxWidth(), label = { Text("ایده را با جزئیات توضیح بده") }, minLines = 4)
            Button(onClick = { result = analyzeIdea(title.trim(), field.trim().ifBlank { "عمومی" }, idea.trim()) }, enabled = title.isNotBlank() && idea.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("تحلیل آفلاین ایده") }
        } } }
        if (result != null) {
            item { SectionTitle("نتیجه تحلیل", "پیشنهاد اولیه بر اساس کلیدواژه‌ها؛ نه تحلیل هوش مصنوعی مولد") }
            item { Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("زیرسیستم‌های پیشنهادی", color = Mint, fontWeight = FontWeight.Bold)
                result!!.report.substringAfter("زیرسیستم‌های پیشنهادی:").substringBefore("ریسک‌ها و نکات بررسی:").trim().lines().filter { it.startsWith("-") }.forEach { Text(it, color = Color.White, fontSize = 12.sp) }
                Divider(color = Color.DarkGray)
                Text("قطعات اولیه برای بررسی", color = Mint, fontWeight = FontWeight.Bold)
                result!!.parts.forEach { Text("• $it", color = Color.White, fontSize = 12.sp) }
                Divider(color = Color.DarkGray)
                Text("مراحل پیشنهادی", color = Mint, fontWeight = FontWeight.Bold)
                result!!.phases.forEachIndexed { index, phase -> Text("${index + 1}. $phase", color = Color.White, fontSize = 12.sp) }
                Text("توجه: خروجی نیازمند بررسی تخصصی و آزمون واقعی است.", color = Color(0xFFFFC66D), fontSize = 11.sp)
            } } }
            item { Button(onClick = { onSave(title.trim(), field.trim().ifBlank { "عمومی" }, idea.trim(), result!!) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("ذخیره تحلیل به‌عنوان پروژه") } }
        }
        item { Text("حریم خصوصی: این تحلیل روی دستگاه و بدون اتصال اینترنت انجام می‌شود.", color = Color.Gray, fontSize = 10.sp) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AetherApp(context: Context) {
    var projects by remember { mutableStateOf(loadProjects(context)) }
    var page by remember { mutableStateOf("home") }
    var selectedId by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    var showAddNote by remember { mutableStateOf(false) }
    var showAddPart by remember { mutableStateOf(false) }
    val selected = projects.firstOrNull { it.id == selectedId }
    fun update(next: List<LabProject>) { projects = next; saveProjects(context, next) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, secondary = Mint, background = Navy, surface = Panel)) {
        Scaffold(containerColor = Navy, bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                NavigationBarItem(selected = page == "home", onClick = { page = "home" }, icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("خانه") })
                NavigationBarItem(selected = page == "projects", onClick = { page = "projects" }, icon = { Icon(Icons.Default.Folder, null) }, label = { Text("پروژه‌ها") })
                NavigationBarItem(selected = page == "brain", onClick = { page = "brain" }, icon = { Icon(Icons.Default.AutoAwesome, null) }, label = { Text("تحلیل ایده") })
                NavigationBarItem(selected = page == "tools", onClick = { page = "tools" }, icon = { Icon(Icons.Default.Build, null) }, label = { Text("آزمایشگاه") })
                NavigationBarItem(selected = page == "library", onClick = { page = "library" }, icon = { Icon(Icons.Default.MenuBook, null) }, label = { Text("دانشنامه") })
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("AETHER", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("ENGINEERING WORKSPACE", color = Blue, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Hub, null, tint = Mint, modifier = Modifier.padding(12.dp)) }
                }
                Spacer(Modifier.height(18.dp))
                when (page) {
                    "home" -> HomeScreen(projects, onCreate = { showCreate = true }, onOpen = { selectedId = it; page = "detail" })
                    "projects" -> ProjectsScreen(projects, onCreate = { showCreate = true }, onOpen = { selectedId = it; page = "detail" })
                    "brain" -> IdeaAnalyzerScreen(onSave = { name, field, goal, analysis ->
                        val date = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date())
                        val project = LabProject(UUID.randomUUID().toString(), name, field, goal, created = date, notes = listOf(analysis.report), parts = analysis.parts, analysis = analysis.report)
                        update(listOf(project) + projects); selectedId = project.id; page = "detail"
                    })
                    "tools" -> ToolsScreen(projects)
                    "library" -> LibraryScreen()
                    "detail" -> if (selected != null) ProjectDetail(selected, onBack = { page = "projects" }, onNote = { showAddNote = true }, onPart = { showAddPart = true }, onStatus = { status -> update(projects.map { if (it.id == selected.id) it.copy(status = status) else it }) }, onDelete = { update(projects.filterNot { it.id == selected.id }); selectedId = ""; page = "projects" }, onShare = {
                        val report = buildString { append("AETHER | ${selected.name}\n\nحوزه: ${selected.field}\nوضعیت: ${selected.status}\n\nایده:\n${selected.goal}\n\nقطعات:\n${selected.parts.joinToString("\n- ", prefix = "- ")}\n\nیادداشت‌ها:\n${selected.notes.joinToString("\n\n")}\n") }
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, "گزارش پروژه ${selected.name}").putExtra(Intent.EXTRA_TEXT, report)
                        context.startActivity(Intent.createChooser(send, "اشتراک‌گذاری گزارش پروژه"))
                    }) else page = "projects"
                }
            }
        }
        if (showCreate) CreateProjectDialog(onDismiss = { showCreate = false }, onCreate = { name, field, goal ->
            val date = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date())
            val p = LabProject(UUID.randomUUID().toString(), name, field, goal, created = date)
            update(listOf(p) + projects); showCreate = false; selectedId = p.id; page = "detail"
        })
        if (showAddNote && selected != null) TextEntryDialog("یادداشت طراحی", "شرح مشاهده، تصمیم یا نتیجه آزمایش", "ثبت یادداشت", { showAddNote = false }) { value -> update(projects.map { if (it.id == selected.id) it.copy(notes = it.notes + value) else it }); showAddNote = false }
        if (showAddPart && selected != null) TextEntryDialog("افزودن قطعه", "نام قطعه یا ابزار", "افزودن", { showAddPart = false }) { value -> update(projects.map { if (it.id == selected.id) it.copy(parts = it.parts + value) else it }); showAddPart = false }
    }
}

@Composable
private fun HomeScreen(projects: List<LabProject>, onCreate: () -> Unit, onOpen: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Surface(shape = RoundedCornerShape(24.dp), color = Panel, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("از ایده تا مهندسی", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("ایده‌هایت را به پروژه‌های منظم، قابل‌بررسی و قابل‌توسعه تبدیل کن.", color = Color(0xFFB7C4DA), fontSize = 13.sp, lineHeight = 21.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onCreate, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("ساخت پروژه جدید") }
                }
            }
        }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { MetricCard("پروژه‌ها", projects.size.toString(), Icons.Default.Folder, Modifier.weight(1f)); MetricCard("یادداشت‌ها", projects.sumOf { it.notes.size }.toString(), Icons.Default.Notes, Modifier.weight(1f)); MetricCard("قطعات", projects.sumOf { it.parts.size }.toString(), Icons.Default.Memory, Modifier.weight(1f)) } }
        item { SectionTitle("پروژه‌های اخیر", "آخرین فضای کاری تو") }
        if (projects.isEmpty()) item { EmptyState("هنوز پروژه‌ای نساخته‌ای", "اولین ایده مهندسی‌ات را ثبت کن.") }
        items(projects.take(4), key = { it.id }) { ProjectCard(it) { onOpen(it.id) } }
        item { Spacer(Modifier.height(8.dp)); Text("نسخه 2.0 · فضای کاری مهندسی", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun ProjectsScreen(projects: List<LabProject>, onCreate: () -> Unit, onOpen: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = projects.filter { query.isBlank() || it.name.contains(query, true) || it.field.contains(query, true) || it.goal.contains(query, true) }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("پروژه‌های من", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("جست‌وجو و مدیریت ایده‌ها و طراحی‌ها", color = Color.Gray, fontSize = 12.sp) }; IconButton(onClick = onCreate) { Icon(Icons.Default.AddCircle, null, tint = Blue, modifier = Modifier.size(30.dp)) } }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("جست‌وجو در نام، حوزه یا شرح پروژه") }, leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) EmptyState(if (projects.isEmpty()) "فضای کاری خالی است" else "نتیجه‌ای پیدا نشد", if (projects.isEmpty()) "با دکمه + اولین پروژه را ایجاد کن." else "عبارت جست‌وجو را تغییر بده.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) { items(filtered, key = { it.id }) { ProjectCard(it) { onOpen(it.id) } } }
    }
}

@Composable
private fun ProjectDetail(project: LabProject, onBack: () -> Unit, onNote: () -> Unit, onPart: () -> Unit, onStatus: (String) -> Unit, onDelete: () -> Unit, onShare: () -> Unit) {
    var showDeleteConfirm by remember(project.id) { mutableStateOf(false) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text("بازگشت به پروژه‌ها") } }
        item {
            Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) {
                Text(project.field.uppercase(), color = Mint, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp)); Text(project.name, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp)); Text(project.goal, color = Color(0xFFBDCADF), fontSize = 13.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(14.dp)); Text("وضعیت پروژه", color = Color.Gray, fontSize = 11.sp)
                var expanded by remember { mutableStateOf(false) }
                Box { OutlinedButton(onClick = { expanded = true }) { Text(project.status); Icon(Icons.Default.ExpandMore, null) }; DropdownMenu(expanded, { expanded = false }) { listOf("ایده اولیه", "در حال طراحی", "در حال ساخت نمونه", "در حال آزمایش", "تکمیل‌شده").forEach { DropdownMenuItem(text = { Text(it) }, onClick = { onStatus(it); expanded = false }) } } }
            } }
        }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { ActionTile("یادداشت طراحی", Icons.Default.EditNote, onNote, Modifier.weight(1f)); ActionTile("افزودن قطعه", Icons.Default.Memory, onPart, Modifier.weight(1f)) } }
        item { OutlinedButton(onClick = onShare, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Share, null); Spacer(Modifier.width(8.dp)); Text("اشتراک‌گذاری گزارش پروژه") } }
        item { TextButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFFF7B7B)); Spacer(Modifier.width(6.dp)); Text("حذف این پروژه", color = Color(0xFFFF7B7B)) } }
        if (project.analysis.isNotBlank()) item { SectionTitle("تحلیل مهندسی اولیه", "تحلیل آفلاین و قاعده‌محور؛ نیازمند بررسی متخصص") ; Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) { Text(project.analysis, color = Color(0xFFCBD5E1), modifier = Modifier.padding(14.dp), fontSize = 12.sp, lineHeight = 19.sp) } }
        item { SectionTitle("فهرست قطعات", "قطعات و ابزارهای موردنیاز") }
        if (project.parts.isEmpty()) item { EmptyState("قطعه‌ای ثبت نشده", "قطعات موردنیاز را اضافه کن.") }
        items(project.parts) { value -> SimpleRow(Icons.Default.Build, value) }
        item { SectionTitle("دفترچه طراحی", "یادداشت‌ها و نتایج ثبت‌شده") }
        if (project.notes.isEmpty()) item { EmptyState("هنوز یادداشتی وجود ندارد", "تصمیم‌ها و نتایج آزمایش را ثبت کن.") }
        items(project.notes.reversed()) { value -> SimpleRow(Icons.Default.Description, value) }
    }
    if (showDeleteConfirm) AlertDialog(onDismissRequest = { showDeleteConfirm = false }, containerColor = Panel, title = { Text("حذف پروژه؟", color = Color.White) }, text = { Text("پروژه، یادداشت‌ها و فهرست قطعات آن از حافظه این برنامه حذف می‌شوند.", color = Color(0xFFCBD5E1)) }, confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDelete() }) { Text("حذف", color = Color(0xFFFF7B7B)) } }, dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("انصراف") } })
}


@Composable
private fun ToolsScreen(projects: List<LabProject>) {
    var tab by remember { mutableStateOf("cad") }
    Column(Modifier.fillMaxSize()) {
        Text("آزمایشگاه مهندسی", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("ابزارهای اولیه طراحی، محاسبه و ارزیابی", color = Color.Gray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("cad" to "مدل مفهومی", "sim" to "محاسبه‌گر", "opt" to "بهینه‌ساز", "parts" to "بانک قطعات").forEach { (key, label) ->
                FilterChip(selected = tab == key, onClick = { tab = key }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(12.dp))
        when (tab) {
            "cad" -> ConceptDesigner()
            "sim" -> EngineeringCalculator()
            "opt" -> DesignOptimizer()
            else -> ComponentCatalog()
        }
    }
}

@Composable
private fun ConceptDesigner() {
    var shape by remember { mutableStateOf("مکعب") }
    var width by remember { mutableStateOf("120") }
    var height by remember { mutableStateOf("80") }
    var depth by remember { mutableStateOf("60") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("طراح مفهومی", color = Mint, fontWeight = FontWeight.Bold)
        Text("ابعاد را تغییر بده و پیش‌نمایش شماتیک را ببین. این ابزار CAD دقیق یا مدل قابل ساخت تولید نمی‌کند.", color = Color.Gray, fontSize = 11.sp)
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("مکعب", "بدنه ربات", "صفحه").forEach { item -> FilterChip(selected = shape == item, onClick = { shape = item }, label = { Text(item) }) }
                }
                Canvas(Modifier.fillMaxWidth().height(220.dp).padding(8.dp)) {
                    val cx = size.width * .5f; val cy = size.height * .53f
                    val sx = (width.toFloatOrNull() ?: 120f).coerceIn(20f, 240f) / 3.2f
                    val sy = (height.toFloatOrNull() ?: 80f).coerceIn(20f, 240f) / 3.2f
                    val sz = (depth.toFloatOrNull() ?: 60f).coerceIn(20f, 240f) / 3.2f
                    val dx = sz * .55f; val dy = sz * .30f
                    val a=Offset(cx-sx/2,cy-sy/2); val b=Offset(cx+sx/2,cy-sy/2); val c=Offset(cx+sx/2,cy+sy/2); val d=Offset(cx-sx/2,cy+sy/2)
                    val e=Offset(a.x+dx,a.y-dy); val f=Offset(b.x+dx,b.y-dy); val g=Offset(c.x+dx,c.y-dy); val h=Offset(d.x+dx,d.y-dy)
                    val pairs=listOf(a to b,b to c,c to d,d to a,e to f,f to g,g to h,h to e,a to e,b to f,c to g,d to h)
                    pairs.forEach { (u,v) -> drawLine(Blue,u,v,strokeWidth=3f) }
                    if(shape=="بدنه ربات") {
                        drawLine(Mint,Offset(cx,cy-sy/2-24),Offset(cx,cy-sy/2),4f)
                        drawCircle(Mint, radius=18f, center=Offset(cx,cy-sy/2-42), style=Stroke(width=3f))
                        drawLine(Mint,Offset(cx-sx/2-12,cy),Offset(cx-sx/2,cy+20),4f)
                        drawLine(Mint,Offset(cx+sx/2,cy+20),Offset(cx+sx/2+12,cy),4f)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(width,{width=it},label={Text("عرض mm")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
            OutlinedTextField(height,{height=it},label={Text("ارتفاع mm")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
            OutlinedTextField(depth,{depth=it},label={Text("عمق mm")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
        }
        val volume = (width.toDoubleOrNull() ?: 0.0) * (height.toDoubleOrNull() ?: 0.0) * (depth.toDoubleOrNull() ?: 0.0)
        InfoLine("حجم هندسی جعبه‌ای", "${"%.0f".format(Locale.US, volume)} mm³")
    }
}

@Composable
private fun EngineeringCalculator() {
    var mode by remember { mutableStateOf("ohm") }
    var a by remember { mutableStateOf("5") }
    var b by remember { mutableStateOf("2") }
    var c by remember { mutableStateOf("10") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("محاسبه‌گر مهندسی مقدماتی", color = Mint, fontWeight = FontWeight.Bold)
        Text("محاسبات آموزشی‌اند و برای طراحی نهایی یا کار با برق شهر مناسب نیستند.", color = Color.Gray, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected=mode=="ohm",onClick={mode="ohm"},label={Text("قانون اهم")})
            FilterChip(selected=mode=="gear",onClick={mode="gear"},label={Text("نسبت دنده")})
            FilterChip(selected=mode=="density",onClick={mode="density"},label={Text("چگالی")})
        }
        OutlinedTextField(a,{a=it},label={Text(if(mode=="ohm") "ولتاژ (V)" else if(mode=="gear") "تعداد دندانه ورودی" else "جرم (g)")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true)
        OutlinedTextField(b,{b=it},label={Text(if(mode=="ohm") "مقاومت (Ω)" else if(mode=="gear") "تعداد دندانه خروجی" else "حجم (cm³)")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true)
        if(mode=="ohm") OutlinedTextField(c,{c=it},label={Text("(اختیاری) جریان دلخواه برای بررسی توان")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true)
        val x=a.toDoubleOrNull(); val y=b.toDoubleOrNull()
        val result = when(mode) {
            "ohm" -> if(x!=null && y!=null && y>0) "جریان: ${"%.3f".format(Locale.US,x/y)} A   |   توان: ${"%.3f".format(Locale.US,x*x/y)} W" else "ولتاژ و مقاومت معتبر وارد کن؛ مقاومت باید بیشتر از صفر باشد."
            "gear" -> if(x!=null && y!=null && x>0) "نسبت انتقال: ${"%.3f".format(Locale.US,y/x)}   |   خروجی/ورودی در حالت ایده‌آل" else "تعداد دندانه‌ها باید عدد مثبت باشند."
            else -> if(x!=null && y!=null && y>0) "چگالی: ${"%.3f".format(Locale.US,x/y)} g/cm³" else "جرم و حجم معتبر وارد کن؛ حجم باید بیشتر از صفر باشد."
        }
        Surface(color=Panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()) { Text(result,color=Color.White,modifier=Modifier.padding(16.dp),fontWeight=FontWeight.SemiBold) }
    }
}

@Composable
private fun DesignOptimizer() {
    var names by remember { mutableStateOf(listOf("طرح A", "طرح B", "طرح C")) }
    var scores by remember { mutableStateOf(listOf("7", "8", "6")) }
    var evaluated by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("مقایسه گزینه‌های طراحی", color = Mint, fontWeight = FontWeight.Bold)
        Text("برای هر گزینه امتیاز ۱ تا ۱۰ بده. این رتبه‌بندی ساده و بر اساس امتیازهای واردشده است، نه بهینه‌سازی خودکار علمی.", color = Color.Gray, fontSize = 11.sp)
        repeat(3) { i ->
            Surface(color=Panel,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(names[i],{v->names=names.toMutableList().also{it[i]=v};evaluated=false},label={Text("نام گزینه ${i+1}")},modifier=Modifier.fillMaxWidth(),singleLine=true)
                OutlinedTextField(scores[i],{v->scores=scores.toMutableList().also{it[i]=v};evaluated=false},label={Text("امتیاز (۱ تا ۱۰)")},modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
            } }
        }
        Button(onClick={evaluated=true},modifier=Modifier.fillMaxWidth()){Text("مقایسه گزینه‌ها")}
        if(evaluated) {
            val ranking=(0..2).map { i -> i to (scores[i].toIntOrNull()?.coerceIn(1,10) ?: 0) }.sortedByDescending{it.second}
            ranking.forEachIndexed { rank, pair -> InfoLine("رتبه ${rank+1}: ${names[pair.first]}","امتیاز ${pair.second} از ۱۰") }
            Text("نتیجه فقط برای غربال اولیه است؛ هزینه، دوام، ایمنی و داده‌های واقعی را نیز جداگانه بررسی کن.",color=Color(0xFFFFC66D),fontSize=11.sp)
        }
    }
}

@Composable
private fun ComponentCatalog() {
    var query by remember { mutableStateOf("") }
    val components=listOf(
        Triple("میکروکنترلر", "کنترل و پردازش ورودی/خروجی", "رباتیک · الکترونیک"),
        Triple("سرووموتور", "حرکت زاویه‌ای کنترل‌شده", "رباتیک · مکانیک"),
        Triple("موتور DC", "تبدیل انرژی الکتریکی به حرکت دورانی", "مکانیک · برق"),
        Triple("حسگر فاصله", "اندازه‌گیری فاصله تا مانع", "حسگرها"),
        Triple("شتاب‌سنج", "اندازه‌گیری شتاب و تغییر حرکت", "حسگرها"),
        Triple("باتری و مدار حفاظت", "تأمین انرژی با نیاز به تطبیق ولتاژ و جریان", "تغذیه"),
        Triple("بلبرینگ", "کاهش اصطکاک در حرکت دورانی", "مکانیک"),
        Triple("فیوز", "حفاظت در برابر اضافه‌جریان", "ایمنی الکتریکی"),
        Triple("درایور موتور", "راه‌اندازی و کنترل موتور سازگار", "الکترونیک قدرت"),
        Triple("انکودر", "بازخورد موقعیت یا سرعت چرخش", "کنترل")
    )
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("جست‌وجوی قطعه")},leadingIcon={Icon(Icons.Default.Search,null)})
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            items(components.filter { it.first.contains(query,true)||it.second.contains(query,true)||it.third.contains(query,true) }) { item ->
                Surface(color=Panel,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()) { Column(Modifier.padding(13.dp)) { Text(item.first,color=Color.White,fontWeight=FontWeight.Bold); Text(item.second,color=Color(0xFFCBD5E1),fontSize=12.sp); Text(item.third,color=Mint,fontSize=10.sp) } }
            }
        }
    }
}

@Composable
private fun LibraryScreen() {
    val topics = listOf(
        "مهندسی مکانیک" to "نیرو، گشتاور، حرکت، سازه، مواد و انتقال قدرت.",
        "الکترونیک" to "ولتاژ، جریان، مقاومت، قطعات، سنسورها و حفاظت مدار.",
        "رباتیک" to "مکانیک ربات، محرک‌ها، حسگرها، کنترل و برنامه‌نویسی.",
        "طراحی محصول" to "شناخت کاربر، نیازمندی، نمونه‌سازی و آزمون.",
        "نرم‌افزار و سیستم‌های تعبیه‌شده" to "الگوریتم، معماری، میکروکنترلر و آزمون نرم‌افزار.",
        "روش آزمایش مهندسی" to "فرضیه، متغیرها، ابزار اندازه‌گیری، ثبت داده و تکرارپذیری."
    )
    LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Text("دانشنامه مهندسی", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("راهنمای شروع و واژگان پایه", color = Color.Gray, fontSize = 12.sp) }
        items(topics) { (title, desc) -> Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.MenuBook, null, tint = Blue); Spacer(Modifier.width(12.dp)); Column { Text(title, color = Color.White, fontWeight = FontWeight.SemiBold); Text(desc, color = Color.Gray, fontSize = 11.sp, lineHeight = 17.sp) } } } }
        item { SectionTitle("درباره نسخه 2.0", "ابزارهای محلی و محدودیت‌ها") }
        item { InfoLine("حریم خصوصی", "پروژه‌ها و محاسبات در حافظه محلی برنامه نگهداری می‌شوند.") }
        item { InfoLine("هوش مصنوعی", "تحلیل‌گر فعلی آفلاین و قاعده‌محور است؛ مدل مولد آنلاین/محلی در این نسخه وجود ندارد.") }
        item { InfoLine("CAD و شبیه‌سازی", "پیش‌نمایش سه‌بعدی شماتیک و محاسبه‌گرهای آموزشی هستند، نه CAD صنعتی یا شبیه‌ساز فیزیکی معتبر.") }
        item { InfoLine("اعتبار مهندسی", "خروجی‌ها برای یادگیری و برنامه‌ریزی اولیه‌اند و باید با محاسبات، استانداردها و آزمون متخصص تأیید شوند.") }
    }
}

@Composable
private fun AboutScreen() { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { Text("درباره AETHER", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("AETHER یک فضای کاری مهندسی برای ثبت ایده، سازمان‌دهی طراحی، مدیریت قطعات و مستندسازی آزمایش‌هاست.", color = Color(0xFFCBD5E1), lineHeight = 23.sp); InfoLine("نسخه", "1.1.0 · تحلیل‌گر آفلاین و مدیریت پروژه"); InfoLine("حریم خصوصی", "اطلاعات پروژه‌ها در همین دستگاه ذخیره می‌شوند."); InfoLine("اتصال اینترنت", "نسخه فعلی برای مدیریت پروژه به اینترنت نیاز ندارد."); InfoLine("وضعیت", "نمونه اولیه قابل توسعه؛ هنوز برای انتشار نهایی آزمون دستگاه و کنترل کیفیت لازم است.") } }

@Composable
private fun MetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) { Surface(modifier, color = Panel, shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(12.dp)) { Icon(icon, null, tint = Blue); Spacer(Modifier.height(8.dp)); Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(label, color = Color.Gray, fontSize = 10.sp) } } }
@Composable
private fun SectionTitle(title: String, subtitle: String) { Column { Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Color.Gray, fontSize = 11.sp) } }
@Composable
private fun ProjectCard(project: LabProject, onClick: () -> Unit) { Surface(onClick = onClick, color = Panel, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Surface(color = Color(0xFF20365B), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.Science, null, tint = Blue, modifier = Modifier.padding(12.dp)) }; Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(project.name, color = Color.White, fontWeight = FontWeight.SemiBold); Text(project.field, color = Color.Gray, fontSize = 11.sp); Text(project.status, color = Mint, fontSize = 10.sp) }; Icon(Icons.Default.ChevronRight, null, tint = Color.Gray) } } }
@Composable
private fun EmptyState(title: String, desc: String) { Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Inbox, null, tint = Blue, modifier = Modifier.size(30.dp)); Spacer(Modifier.height(8.dp)); Text(title, color = Color.White, fontWeight = FontWeight.SemiBold); Text(desc, color = Color.Gray, fontSize = 11.sp) } } }
@Composable
private fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier) { Surface(onClick = onClick, color = Panel, shape = RoundedCornerShape(15.dp), modifier = modifier) { Column(Modifier.padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = Blue); Spacer(Modifier.height(6.dp)); Text(title, color = Color.White, fontSize = 12.sp) } } }
@Composable
private fun SimpleRow(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String) { Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = Mint); Spacer(Modifier.width(10.dp)); Text(value, color = Color.White, fontSize = 13.sp) } } }
@Composable
private fun InfoLine(label: String, value: String) { Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) { Text(label, color = Blue, fontSize = 11.sp); Text(value, color = Color.White, fontSize = 13.sp) } } }

@Composable
private fun CreateProjectDialog(onDismiss: () -> Unit, onCreate: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var field by remember { mutableStateOf("رباتیک") }; var goal by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel, title = { Text("پروژه جدید", color = Color.White) }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text("نام پروژه") }, singleLine = true)
        OutlinedTextField(field, { field = it }, label = { Text("حوزه مهندسی") }, singleLine = true)
        OutlinedTextField(goal, { goal = it }, label = { Text("ایده و هدف پروژه") }, minLines = 3)
    } }, confirmButton = { Button(onClick = { if (name.isNotBlank() && goal.isNotBlank()) onCreate(name.trim(), field.trim().ifBlank { "عمومی" }, goal.trim()) }, enabled = name.isNotBlank() && goal.isNotBlank()) { Text("ایجاد") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("لغو") } })
}

@Composable
private fun TextEntryDialog(title: String, hint: String, action: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel, title = { Text(title, color = Color.White) }, text = { OutlinedTextField(value, { value = it }, placeholder = { Text(hint) }, minLines = 2) }, confirmButton = { Button(onClick = { if (value.isNotBlank()) onSave(value.trim()) }, enabled = value.isNotBlank()) { Text(action) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("لغو") } })
}
