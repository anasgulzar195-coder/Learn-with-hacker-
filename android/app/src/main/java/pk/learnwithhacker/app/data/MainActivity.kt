package pk.learnwithhacker.app

import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.net.Uri
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF07152E)
private val Blue = Color(0xFF087BFA)
private val Gold = Color(0xFFFFD43B)
private val Ink = Color(0xFF102448)
private val subjects = listOf("Mathematics", "Physics", "Chemistry", "Biology", "English")
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF3F7FF))) { LearnApp() } } }
}

@Composable private fun LearnApp() {
    var page by remember { mutableStateOf("home") }
    var subject by remember { mutableStateOf("Mathematics") }
    var question by remember { mutableStateOf("") }
    Scaffold(containerColor = Color(0xFFF3F7FF), bottomBar = {
        NavigationBar(containerColor = Color.White) {
            NavigationBarItem(page == "home", { page = "home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
            NavigationBarItem(page == "books", { page = "books" }, icon = { Icon(Icons.Default.MenuBook, null) }, label = { Text("Books") })
            NavigationBarItem(page == "tutor", { page = "tutor" }, icon = { Icon(Icons.Default.SmartToy, null) }, label = { Text("AI Teacher") })
            NavigationBarItem(page == "practice", { page = "practice" }, icon = { Icon(Icons.Default.Quiz, null) }, label = { Text("Practice") })
            NavigationBarItem(page == "admin", { page = "admin" }, icon = { Icon(Icons.Default.AdminPanelSettings, null) }, label = { Text("Admin") })
        }
    }) { pad ->
        when (page) {
            "home" -> HomeScreen(Modifier.padding(pad), { page = "books" }, { page = "tutor" }, { page = "practice" })
            "books" -> BooksScreen(Modifier.padding(pad)) { subject = it; page = "chapters" }
            "chapters" -> ChaptersScreen(Modifier.padding(pad), subject) { page = "reader" }
            "reader" -> ReaderIntro(Modifier.padding(pad), subject)
            "tutor" -> TutorScreen(Modifier.padding(pad), question) { question = it }
            "admin" -> AdminScreen(Modifier.padding(pad))
            else -> PracticeScreen(Modifier.padding(pad))
        }
    }
}

@Composable private fun HomeScreen(modifier: Modifier, onBooks: () -> Unit, onTutor: () -> Unit, onPractice: () -> Unit) {
    Column(modifier.fillMaxSize().background(Color(0xFFF3F7FF)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.learn_with_hacker_logo), null, Modifier.size(58.dp))
            Spacer(Modifier.width(12.dp)); Column { Text("LEARN WITH HACKER", color = Navy, fontWeight = FontWeight.Black, fontSize = 19.sp); Text("Class 10 • Punjab Board", color = Blue, fontSize = 13.sp) }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Your personal AI teacher", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Learn concepts step by step in Urdu, Roman Urdu or English.", color = Color(0xFFD8E8FF), modifier = Modifier.padding(top = 7.dp))
                Button(onClick = onTutor, modifier = Modifier.padding(top = 14.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold)) { Text("Ask AI Teacher", color = Navy, fontWeight = FontWeight.Bold) }
            }
        }
        Text("Quick learning", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard("Textbook Library", "5 subjects", Icons.Default.MenuBook, Modifier.weight(1f), onBooks)
            QuickCard("Practice & Tests", "Chapter revision", Icons.Default.Quiz, Modifier.weight(1f), onPractice)
        }
        Text("Your subjects", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        subjects.forEach { s -> Card(Modifier.fillMaxWidth().clickable(onClick = onBooks), colors = CardDefaults.cardColors(containerColor = Color.White)) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.School, null, tint = Blue); Spacer(Modifier.width(12.dp)); Text(s, color = Ink, fontWeight = FontWeight.SemiBold); Spacer(Modifier.weight(1f)); Icon(Icons.Default.ChevronRight, null, tint = Blue) } } }
    }
}

@Composable private fun QuickCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, click: () -> Unit) {
    Card(modifier.clickable(onClick = click), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) { Icon(icon, null, tint = Blue, modifier = Modifier.size(28.dp)); Text(title, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 9.dp)); Text(sub, color = Color.Gray, fontSize = 12.sp) } }
}

@Composable private fun BooksScreen(modifier: Modifier, onSelect: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(18.dp)) { Text("Textbook Library", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Punjab Board • Grade 10", color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp)); LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) { items(subjects) { s -> Card(Modifier.fillMaxWidth().clickable { onSelect(s) }, colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.padding(18.dp)) { Icon(Icons.Default.MenuBook, null, tint = Blue, modifier = Modifier.size(34.dp)); Text(s, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)); Text("Open chapters", color = Color.Gray, fontSize = 12.sp) } } } } }
}

@Composable private fun ChaptersScreen(modifier: Modifier, subject: String, onOpen: () -> Unit) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { Text(subject, color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Chapter index", color = Color.Gray); Card(colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.padding(18.dp)) { Icon(Icons.Default.FactCheck, null, tint = Blue, modifier = Modifier.size(32.dp)); Text("Verified chapter index is being prepared", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp)); Text("We will extract the exact chapter titles and page ranges from your original PDF. No guessed chapter names or questions are shown as textbook content.", color = Color.Gray, modifier = Modifier.padding(top = 6.dp)) } } }
}

@Composable private fun ReaderIntro(modifier: Modifier, subject: String) { Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.PictureAsPdf, null, tint = Blue, modifier = Modifier.size(58.dp)); Text("$subject textbook reader", color = Navy, fontWeight = FontWeight.Bold, fontSize = 21.sp); Text("Original PDF reader, zoom, page navigation and bookmarks are scheduled for the next module.", color = Color.Gray, modifier = Modifier.padding(top = 10.dp)) } }

@Composable private fun TutorScreen(modifier: Modifier, question: String, onQuestion: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var pageNumber by remember { mutableIntStateOf(1) }
    var pageCount by remember { mutableIntStateOf(0) }
    var pdfFile by remember { mutableStateOf<File?>(null) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pdfStatus by remember { mutableStateOf("Apni original textbook PDF select karein.") }
    var language by remember { mutableStateOf("Roman Urdu") }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val targetDir = File(context.filesDir, "books").apply { mkdirs() }
                    val target = File(targetDir, "${selectedSubject.lowercase().replace(" ", "_")}.pdf")
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
                    }
                    pdfFile = target
                    val count = withContext(Dispatchers.IO) {
                        val fd = ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY)
                        PdfRenderer(fd).use { it.pageCount }
                    }
                    pageCount = count
                    pageNumber = 1
                    pdfStatus = "Original book loaded • $count pages"
                } catch (e: Exception) {
                    pdfStatus = "PDF open nahi hui. Dobara valid textbook PDF select karein."
                }
            }
        }
    }

    LaunchedEffect(pdfFile, pageNumber) {
        val file = pdfFile ?: return@LaunchedEffect
        pageBitmap = withContext(Dispatchers.IO) {
            try {
                val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                PdfRenderer(fd).use { renderer ->
                    val index = (pageNumber - 1).coerceIn(0, renderer.pageCount - 1)
                    renderer.openPage(index).use { page ->
                        val width = 1000
                        val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bmp ->
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        }
                    }
                }
            } catch (_: Exception) { null }
        }
    }

    Column(modifier.fillMaxSize().background(Color(0xFFF3F7FF)).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("AI Teacher", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Book ka page samne, teacher ki explanation saath", color = Color.Gray, fontSize = 12.sp)
            }
            Surface(color = Color(0xFFE3F2E9), shape = RoundedCornerShape(30.dp)) { Text("PAGE-BASED", color = Color(0xFF167344), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            subjects.forEach { name ->
                FilterChip(selected = selectedSubject == name, onClick = { selectedSubject = name; pdfFile = null; pageBitmap = null; pageCount = 0; pageNumber = 1; pdfStatus = "${name} ki original PDF select karein." }, label = { Text(name, fontSize = 11.sp) })
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, null, tint = Blue)
                    Text("Original textbook • $selectedSubject", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }) { Text("Open PDF") }
                }
                if (pageBitmap != null) {
                    Image(bitmap = pageBitmap!!.asImageBitmap(), contentDescription = "$selectedSubject textbook page $pageNumber", modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp), contentScale = ContentScale.Fit)
                } else {
                    Box(Modifier.fillMaxWidth().height(190.dp).background(Color(0xFFF6F8FC), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.PictureAsPdf, null, tint = Blue, modifier = Modifier.size(38.dp))
                            Text("Yahan asal kitab ka page khulega", color = Ink, fontWeight = FontWeight.SemiBold)
                            Text("Open PDF dabayein aur apni $selectedSubject book select karein.", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (pageNumber > 1) pageNumber-- }, enabled = pageCount > 0 && pageNumber > 1) { Icon(Icons.Default.ChevronLeft, null); Text("Previous") }
                    Spacer(Modifier.weight(1f))
                    Text(if (pageCount > 0) "Page $pageNumber / $pageCount" else "Page —", color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { if (pageNumber < pageCount) pageNumber++ }, enabled = pageCount > 0 && pageNumber < pageCount) { Text("Next"); Icon(Icons.Default.ChevronRight, null) }
                }
                Text(pdfStatus, color = Color.Gray, fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2FF)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, null, tint = Blue)
                    Text("Teacher ka samjhane ka tareeqa", color = Ink, fontWeight = FontWeight.Bold)
                }
                Text("1. Pehle page par likha concept asaan alfaaz mein samjhayega.
2. Mushkil terms ka matlab aur rozmarrah ki misaal dega.
3. Formula ya numerical ko har step ke saath solve karega.
4. Diagram ko parts mein explain karega.
5. Aakhir mein chhota check-question dega taake samajh confirm ho.", color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Explanation language", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    listOf("Roman Urdu", "Urdu", "English").forEach { lang ->
                        FilterChip(selected = language == lang, onClick = { language = lang }, label = { Text(lang, fontSize = 10.sp) })
                    }
                }
            }
        }
        OutlinedTextField(value = question, onValueChange = onQuestion, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Is page ka konsa hissa samajh nahi aya?") }, minLines = 2)
        Button(onClick = { pdfStatus = if (pdfFile == null) "Pehle original PDF open karein. AI jawab ke liye Supabase login aur Gemini backend connect hona bhi zaroori hai." else "Page $pageNumber select hai. AI explanation tab chalegi jab authenticated Gemini backend connect hoga." }, enabled = question.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("Explain this page")
        }
        Text("Note: PDF page viewing is implemented locally. Live AI answers, OCR/page-image transfer, voice and account authentication still require backend integration; this screen does not pretend those are active.", color = Color.Gray, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable private fun PracticeScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp)) { Text("Practice & Tests", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Select how you want to practise.", color = Color.Gray); Spacer(Modifier.height(18.dp)); listOf("Only Exercises" to "Textbook exercise questions only", "Full Chapter Practice" to "All included Smart Syllabus topics", "Friday Tests" to "Weekly revision and timed assessment").forEach { (a,b) -> Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.padding(18.dp)) { Text(a, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(b, color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp)) } } }; Text("No fabricated textbook questions are included. Verified question bank and syllabus mapping are still pending.", color = Color.Gray, fontSize = 12.sp) }
}


@Composable private fun AdminScreen(modifier: Modifier) {
    var authenticated by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var adTitle by remember { mutableStateOf("") }
    var adBody by remember { mutableStateOf("") }
    var adUrl by remember { mutableStateOf("") }
    var announcement by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Admin access is not configured yet. Sign-in must be connected to Supabase Auth and an assigned admin role.") }
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Admin Control Center", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Manage app notices, image/text promotions, settings and student communications.", color = Color.Gray, fontSize = 13.sp)
        if (!authenticated) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Secure administrator sign-in", color = Ink, fontWeight = FontWeight.Bold)
                    OutlinedTextField(email, { email = it }, label = { Text("Admin email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(password, { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { status = "Connect Supabase project and assign this account an admin role before enabling sign-in." }, modifier = Modifier.fillMaxWidth()) { Text("Connect admin account") }
                    Text("No password is hardcoded in the app. Admin authorization is enforced by backend role policies.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        } else {
            Text("Admin tools", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(adTitle, { adTitle = it }, label = { Text("Promotion title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(adBody, { adBody = it }, label = { Text("Text / image caption") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(adUrl, { adUrl = it }, label = { Text("Destination URL (optional)") }, modifier = Modifier.fillMaxWidth())
            Text("Image upload, scheduling, targeting and publish actions activate after Storage/API setup.", color = Color.Gray, fontSize = 12.sp)
            OutlinedTextField(announcement, { announcement = it }, label = { Text("Important announcement") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Button(onClick = { status = "Draft captured in this screen only. Connect the Supabase admin API to publish it to students." }, modifier = Modifier.fillMaxWidth()) { Text("Save announcement draft") }
            OutlinedButton(onClick = { authenticated = false }, modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2FF))) { Text(status, Modifier.padding(12.dp), color = Ink, fontSize = 12.sp) }
        Text("Additional admin modules planned: students, books, syllabus, question bank, tests, Gemini configuration, push campaigns, feature flags, audit logs and backups.", color = Color.Gray, fontSize = 12.sp)
    }
}
