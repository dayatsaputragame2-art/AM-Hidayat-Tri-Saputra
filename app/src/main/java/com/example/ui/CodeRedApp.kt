package com.example.ui

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SimulationHistory
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeRedApp(viewModel: CodeRedViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Code Red",
                            tint = RedPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Code Red J. Leimena",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextDark
                            )
                            Text(
                                text = "Simulasi & Panduan RSUP Ambon",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSub
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CanvasBackground,
                    titleContentColor = TextDark
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = GrayBackground,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Beranda,
                    onClick = { viewModel.navigateTo(AppScreen.Beranda) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        unselectedIconColor = TextSub,
                        unselectedTextColor = TextSub,
                        indicatorColor = SecondaryBlue
                    )
                )
                NavigationBarItem(
                    selected = currentScreen is AppScreen.PanduanHelm,
                    onClick = { viewModel.navigateTo(AppScreen.PanduanHelm) },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Panduan") },
                    label = { Text("Panduan", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        unselectedIconColor = TextSub,
                        unselectedTextColor = TextSub,
                        indicatorColor = SecondaryBlue
                    )
                )
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Simulasi,
                    onClick = { viewModel.navigateTo(AppScreen.Simulasi) },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Simulasi") },
                    label = { Text("Simulasi", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        unselectedIconColor = TextSub,
                        unselectedTextColor = TextSub,
                        indicatorColor = SecondaryBlue
                    )
                )
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Kuis,
                    onClick = { viewModel.navigateTo(AppScreen.Kuis) },
                    icon = { Icon(Icons.Default.QuestionAnswer, contentDescription = "Kuis") },
                    label = { Text("Kuis", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        unselectedIconColor = TextSub,
                        unselectedTextColor = TextSub,
                        indicatorColor = SecondaryBlue
                    )
                )
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Riwayat,
                    onClick = { viewModel.navigateTo(AppScreen.Riwayat) },
                    icon = { Icon(Icons.Default.History, contentDescription = "Riwayat") },
                    label = { Text("Riwayat", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        unselectedIconColor = TextSub,
                        unselectedTextColor = TextSub,
                        indicatorColor = SecondaryBlue
                    )
                )
            }
        },
        containerColor = Slate900
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Slate900)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    is AppScreen.Beranda -> BerandaScreen(viewModel)
                    is AppScreen.PanduanHelm -> PanduanHelmScreen()
                    is AppScreen.Simulasi -> SimulasiScreen(viewModel)
                    is AppScreen.Kuis -> KuisScreen(viewModel)
                    is AppScreen.Riwayat -> RiwayatScreen(viewModel)
                }
            }
        }
    }
}

// ==================== SCREEN 1: BERANDA ====================
@Composable
fun BerandaScreen(viewModel: CodeRedViewModel) {
    val dailyReadiness by viewModel.dailyReadiness.collectAsStateWithLifecycle()
    val simHistory by viewModel.simulationHistory.collectAsStateWithLifecycle()
    val quizScores by viewModel.quizScores.collectAsStateWithLifecycle()

    var inputLeader by remember { mutableStateOf("") }
    var inputRed by remember { mutableStateOf("") }
    var inputYellow by remember { mutableStateOf("") }
    var inputGreen by remember { mutableStateOf("") }

    var checkWhiteboard by remember { mutableStateOf(false) }
    var checkMarker by remember { mutableStateOf(false) }
    var checkRoles by remember { mutableStateOf(false) }

    // Sync input fields with saved state once loaded
    LaunchedEffect(dailyReadiness) {
        dailyReadiness?.let {
            inputLeader = it.teamLeader
            inputRed = it.redHelmet
            inputYellow = it.yellowHelmet
            inputGreen = it.greenHelmet
            checkWhiteboard = it.isWhiteboardUpdated
            checkMarker = it.markerAvailable
            checkRoles = it.rolesClear
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Hero Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Slate800)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Hero banner",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Siaga Kebakaran RSUP dr. J. Leimena Ambon",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sinergi, koordinasi terarah, dan kepatuhan prosedur darurat menyelamatkan nyawa, dokumen penting, serta aset rumah sakit.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate100.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Quick Warning Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RedPrimary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, RedPrimary, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = RedPrimary,
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jalur Cepat Kontak Darurat!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RedPrimary
                    )
                    Text(
                        text = "Segera hubungi Pusat Informasi di Ext. 1015 jika melihat api. Narasi wajib: CODE RED LANTAI [X] RUANG [Y]",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDark
                    )
                }
            }
        }

        // Checklist Kesiapan Harian (Pra-Insiden)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Checklist", tint = HelmHijau)
                        Text(
                            text = "Kesiapan Harian (Pra-Insiden)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Setiap unit kerja wajib memastikan Papan Code Red ter-update setiap hari.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate100.copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Divider(color = Slate700, modifier = Modifier.padding(vertical = 8.dp))

                    // Input fields for Daily roles
                    OutlinedTextField(
                        value = inputLeader,
                        onValueChange = { inputLeader = it },
                        label = { Text("Nama Ketua Tim Bencana (Helm Putih)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RedLight,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("input_leader")
                    )

                    OutlinedTextField(
                        value = inputRed,
                        onValueChange = { inputRed = it },
                        label = { Text("Nama Petugas Pemadam (Helm Merah)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RedLight,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("input_red")
                    )

                    OutlinedTextField(
                        value = inputYellow,
                        onValueChange = { inputYellow = it },
                        label = { Text("Nama Petugas Pasien (Helm Kuning)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RedLight,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("input_yellow")
                    )

                    OutlinedTextField(
                        value = inputGreen,
                        onValueChange = { inputGreen = it },
                        label = { Text("Nama Petugas Aset (Helm Hijau)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RedLight,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("input_green")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Checkboxes for mandatory rules
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checkWhiteboard = !checkWhiteboard }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = checkWhiteboard,
                            onCheckedChange = { checkWhiteboard = it },
                            colors = CheckboxDefaults.colors(checkedColor = HelmHijau)
                        )
                        Text("Papan Code Red Ter-update", color = Color.White)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checkMarker = !checkMarker }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = checkMarker,
                            onCheckedChange = { checkMarker = it },
                            colors = CheckboxDefaults.colors(checkedColor = HelmHijau)
                        )
                        Text("Spidol & Penghapus Tersedia", color = Color.White)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checkRoles = !checkRoles }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = checkRoles,
                            onCheckedChange = { checkRoles = it },
                            colors = CheckboxDefaults.colors(checkedColor = HelmHijau)
                        )
                        Text("Tugas & Tanggung Jawab Jelas", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.updateDailyFields(
                                leader = inputLeader,
                                red = inputRed,
                                yellow = inputYellow,
                                green = inputGreen,
                                whiteboard = checkWhiteboard,
                                marker = checkMarker,
                                clear = checkRoles
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_daily_btn")
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Check, contentDescription = "Simpan")
                            Text("Simpan Status Kesiapan Harian")
                        }
                    }
                }
            }
        }

        // Summary Statistics Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ringkasan Latihan Anda",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Slate700)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = simHistory.size.toString(),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = RedLight
                                )
                                Text(
                                    text = "Simulasi Selesai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate100.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Slate700)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val latestQuizScore = quizScores.firstOrNull()?.score ?: "-"
                                Text(
                                    text = if (latestQuizScore != "-") "$latestQuizScore/5" else "-",
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = HelmKuning
                                )
                                Text(
                                    text = "Skor Kuis Terakhir",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate100.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 2: PANDUAN HELM ====================
@Composable
fun PanduanHelmScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Matriks Tanggung Jawab Tim Bencana",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextDark
            )
            Text(
                text = "Pembagian peran taktis Code Red berdasarkan helm pengaman untuk efisiensi penyelamatan maksimum di RSUP J. Leimena.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate100.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Card 1: Helm Putih
        item {
            HelmetGuideCard(
                color = HelmPutih,
                onColorText = Slate900,
                roleTitle = "HELM PUTIH",
                roleSub = "Penanggung Jawab / Komando & Evakuasi Dokumen",
                duties = listOf(
                    "Mengatur komando evakuasi secara taktis di seluruh unit kerja.",
                    "Bertanggung jawab atas pengamanan dokumen penting, rekam medis pasien, dan data vital.",
                    "Menjadi jembatan komunikasi utama dengan Pusat Informasi dan Direktur.",
                    "Melakukan cross-check akhir (Roll Call) di titik kumpul."
                ),
                icon = Icons.Default.Person
            )
        }

        // Card 2: Helm Merah
        item {
            HelmetGuideCard(
                color = HelmMerah,
                onColorText = Color.White,
                roleTitle = "HELM MERAH",
                roleSub = "Tim Pemadaman Kebakaran Internal",
                duties = listOf(
                    "Segera menuju titik kejadian dengan membawa APAR terdekat.",
                    "Berupaya memadamkan api secepat mungkin dalam batas kritis 5 menit.",
                    "Membantu mengisolasi area bersama petugas teknik.",
                    "Mempersiapkan penggunaan hidran jika api membesar sebelum tim Damkar Kota Ambon tiba."
                ),
                icon = Icons.Default.LocalFireDepartment
            )
        }

        // Card 3: Helm Kuning
        item {
            HelmetGuideCard(
                color = HelmKuning,
                onColorText = Slate900,
                roleTitle = "HELM KUNING",
                roleSub = "Evakuasi Pasien & Penyelamatan Nyawa",
                duties = listOf(
                    "Mengutamakan keselamatan jiwa pasien dan penunggu pasien terdampak.",
                    "Melakukan evakuasi terstruktur menuju Tangga Darurat / Ram.",
                    "Menyediakan dan mendorong kursi roda atau bed darurat untuk pasien non-mandiri.",
                    "Melakukan triase evakuasi mengikuti Piramida Prioritas."
                ),
                icon = Icons.Default.Group
            )
        }

        // Card 4: Helm Hijau
        item {
            HelmetGuideCard(
                color = HelmHijau,
                onColorText = Slate900,
                roleTitle = "HELM HIJAU",
                roleSub = "Tim Penyelamatan Aset Kritis",
                duties = listOf(
                    "Mengamankan alat kesehatan portabel yang krusial (misal: ventilator portabel, inkubator, monitor pasien).",
                    "Memindahkan alat medis esensial ke area aman / titik kumpul.",
                    "Mencegah penjarahan aset berharga di tengah kondisi panik.",
                    "Membantu koordinasi logistik pasca-insiden."
                ),
                icon = Icons.Default.CheckCircle
            )
        }

        // Prioritas Evakuasi Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Piramida Prioritas Evakuasi Pasien",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Evakuasi harus teratur. Prioritaskan keselamatan berdasarkan tingkat kemudahan pemindahan untuk mengamankan jiwa terbanyak terlebih dahulu:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate100.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Pyramid layers
                    PyramidLayer(
                        level = "1",
                        title = "Pasien Mandiri",
                        desc = "Memiliki mobilitas penuh, dapat berjalan sendiri dengan panduan cepat.",
                        color = Color(0xFF0D9488),
                        index = 1
                    )
                    PyramidLayer(
                        level = "2",
                        title = "Minimal Care",
                        desc = "Memerlukan sedikit bantuan/bimbingan ringan untuk berjalan.",
                        color = HelmKuning,
                        index = 2
                    )
                    PyramidLayer(
                        level = "3",
                        title = "Partial Care",
                        desc = "Membutuhkan bantuan penuh atau didorong dengan kursi roda.",
                        color = Color(0xFFEA580C),
                        index = 3
                    )
                    PyramidLayer(
                        level = "4",
                        title = "Total Care",
                        desc = "Pasien kritis/bedridden. Butuh tandu/bed dan pendampingan penuh.",
                        color = HelmMerah,
                        index = 4
                    )
                }
            }
        }
    }
}

@Composable
fun HelmetGuideCard(
    color: Color,
    onColorText: Color,
    roleTitle: String,
    roleSub: String,
    duties: List<String>,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = Slate800)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(onColorText.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = roleTitle, tint = onColorText)
                }
                Column {
                    Text(
                        text = roleTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = onColorText
                    )
                    Text(
                        text = roleSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = onColorText.copy(alpha = 0.8f)
                    )
                }
            }

            // Body
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tugas & Tanggung Jawab:",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                duties.forEach { duty ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("•", color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = duty,
                            color = Slate100.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PyramidLayer(level: String, title: String, desc: String, color: Color, index: Int) {
    // We adjust width based on index to form a pyramid
    val horizontalPadding = (index * 12).dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
            .background(color, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = level,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 14.sp
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 14.sp
            )
            Text(
                text = desc,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
    }
}

// ==================== SCREEN 3: SIMULASI INTERAKTIF ====================
@Composable
fun SimulasiScreen(viewModel: CodeRedViewModel) {
    val activeStep by viewModel.simActiveStep.collectAsStateWithLifecycle()
    val isRunning by viewModel.isSimRunning.collectAsStateWithLifecycle()
    val simSecs by viewModel.simSeconds.collectAsStateWithLifecycle()

    val context = LocalContext.current

    if (!isRunning) {
        // Simulation Landing Screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(RedPrimary.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Code Red",
                    tint = RedLight,
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Simulasi Code Red Interaktif",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextDark,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ujilah kesiapan Anda menghadapi simulasi darurat kebakaran 18 menit di RSUP J. Leimena Ambon. Lakukan peran tim darurat dari deteksi awal hingga laporan akhir ke pimpinan.",
                style = MaterialTheme.typography.bodyLarge,
                color = Slate100.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Skenario Kasus:",
                        fontWeight = FontWeight.Bold,
                        color = RedLight,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Terjadi korsleting listrik di Ruang 405, Lantai 4 yang menyebabkan percikan api merambat ke gorden. Tim bencana harus bertindak cepat agar api padam atau evakuasi terstruktur dilakukan dalam 18 menit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { viewModel.startSimulation() },
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_sim_btn")
            ) {
                Text("Mulai Simulasi Baru", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    } else {
        // ACTIVE SIMULATION VIEW
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Live Header Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate800, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("WAKTU BERJALAN", color = Slate100.copy(alpha = 0.6f), fontSize = 11.sp)
                    val minutes = simSecs / 60
                    val seconds = simSecs % 60
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (simSecs > 300) HelmMerah else HelmKuning
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("LOKASI", color = Slate100.copy(alpha = 0.6f), fontSize = 11.sp)
                    Text(
                        "Lantai 4, Ruang 405",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }

                Button(
                    onClick = { viewModel.resetSimulation() },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate700),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Batal", fontSize = 12.sp)
                }
            }

            // Timeline Horizontal Stepper Indicators
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 0..8) {
                    val stepName = when (i) {
                        0 -> "0s"
                        1 -> "10s"
                        2 -> "1m"
                        3 -> "2m"
                        4 -> "5m"
                        5 -> "6m"
                        6 -> "10m"
                        7 -> "17m"
                        8 -> "18m"
                        else -> ""
                    }
                    val stepActive = activeStep == i
                    val stepPassed = activeStep > i

                    Box(
                        modifier = Modifier
                            .background(
                                if (stepActive) RedPrimary else if (stepPassed) HelmHijau else Slate800,
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (stepActive) RedLight else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stepName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = if (stepActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Divider(color = Slate700, modifier = Modifier.padding(vertical = 12.dp))

            // Step Content Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeStep) {
                    0 -> StepDeteksi(viewModel)
                    1 -> StepRantaiEskalasi(viewModel)
                    2 -> StepIsolasiSistem(viewModel)
                    3 -> StepKonvergensiAPAR(viewModel)
                    4 -> StepJendelaKritis(viewModel)
                    5 -> StepMobilisasiTotal(viewModel)
                    6 -> StepPelaksanaanEvakuasi(viewModel)
                    7 -> StepVerifikasiRollCall(viewModel)
                    8 -> StepLaporanSelesai(viewModel)
                }
            }

            // Navigation buttons bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = { viewModel.regressSimStep() },
                    enabled = activeStep > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate800)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kembali")
                }

                // Next Button logic depending on conditions completed
                val canProceed = when (activeStep) {
                    0 -> true // Can always proceed after shouting
                    1 -> viewModel.simReportedCallSuccess.collectAsStateWithLifecycle().value
                    2 -> viewModel.simElectricityOff.collectAsStateWithLifecycle().value &&
                            viewModel.simMedicalGasOff.collectAsStateWithLifecycle().value &&
                            viewModel.simDamkarNotified.collectAsStateWithLifecycle().value
                    3 -> viewModel.simRedHelmetAssembled.collectAsStateWithLifecycle().value
                    4 -> viewModel.simAparExtinguished.collectAsStateWithLifecycle().value != null
                    5 -> true
                    6 -> viewModel.simPriorityCheckSuccess.collectAsStateWithLifecycle().value
                    7 -> viewModel.simRollCallVerified.collectAsStateWithLifecycle().value
                    8 -> false // Last step, finalized by specific complete action
                    else -> true
                }

                Button(
                    onClick = {
                        // Handle transition logic for decision
                        val isExtinguished = viewModel.simAparExtinguished.value
                        if (activeStep == 4 && isExtinguished == true) {
                            // If extinguished, jump directly to step 7 (Verifikasi Roll Call) or step 8 (Laporan)
                            // Slide 9: "Api Padam -> Proses Selesai. Kondisi Terkendali"
                            // Let's go to Roll Call for verification (step 7) but with extinguished status.
                            viewModel.advanceSimStep()
                            viewModel.advanceSimStep() // skip evacuation steps 5, 6
                        } else {
                            viewModel.advanceSimStep()
                        }
                    },
                    enabled = canProceed,
                    colors = ButtonDefaults.buttonColors(containerColor = RedLight),
                    modifier = Modifier.testTag("next_step_btn")
                ) {
                    Text("Lanjut")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Lanjut")
                }
            }
        }
    }
}

// 1. Detik 0: Deteksi & Teriak
@Composable
fun StepDeteksi(viewModel: CodeRedViewModel) {
    var shouted by remember { mutableStateOf(false) }

    // Soundwaves animation
    val infiniteTransition = rememberInfiniteTransition(label = "Waves")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ScaleWave"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(RedPrimary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                .border(1.dp, RedPrimary, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 1: AKTIVASI (Detik Ke-0)",
                    fontWeight = FontWeight.Bold,
                    color = RedLight,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Ditemukan percikan api akibat korsleting listrik di Ruang 405 Lantai 4. Api merambat cepat!",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (shouted) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .background(RedLight.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Wave 1
                Box(
                    modifier = Modifier
                        .size((160 * scale).dp)
                        .border(2.dp, RedLight.copy(alpha = (1.8f - scale).coerceIn(0f, 1f)), CircleShape)
                )
                // Center mic / speaker
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Alert",
                    tint = RedLight,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "TINDAKAN SANGAT BAGUS!",
                fontWeight = FontWeight.Bold,
                color = HelmHijau,
                fontSize = 18.sp
            )
            Text(
                text = "Teriakan 'CODE RED' didengar oleh rekan sejawat. Sekarang, Penanggung Jawab Ruangan harus melakukan eskalasi komunikasi.",
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            Text(
                text = "TERIAKKAN PERINGATAN DINI!",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp
            )
            Text(
                text = "SOP Mewajibkan penemu api segera berteriak keras untuk memperingatkan sekitar.",
                color = Slate100.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { shouted = true },
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                modifier = Modifier
                    .size(180.dp)
                    .shadow(12.dp, CircleShape)
                    .testTag("shout_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Warning, contentDescription = "Shout", modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "TERIAK:\nCODE RED!",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// 2. Detik 10-20: Rantai Eskalasi Komunikasi
@Composable
fun StepRantaiEskalasi(viewModel: CodeRedViewModel) {
    val floor by viewModel.simSelectedFloor.collectAsStateWithLifecycle()
    val room by viewModel.simSelectedRoom.collectAsStateWithLifecycle()
    val reportText by viewModel.simReportInput.collectAsStateWithLifecycle()
    val reportedSuccess by viewModel.simReportedCallSuccess.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 1: KOMUNIKASI (Detik Ke-10 hingga 20)",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Penanggung Jawab Ruangan wajib menghubungi Pusat Informasi di Ext. 1015 untuk menyiarkan kejadian darurat secara massal.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Text(
            "Latihan Melapor (Sesuai SOP):",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        // Dropdowns for Floor and Room selection
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Pilih Parameter Lokasi:", fontWeight = FontWeight.Bold, color = Slate100.copy(alpha = 0.8f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = floor,
                        onValueChange = { viewModel.simSelectedFloor.value = it },
                        label = { Text("Lantai") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = room,
                        onValueChange = { viewModel.simSelectedRoom.value = it },
                        label = { Text("Ruang") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                Divider(color = Slate700)

                val targetNarrative = "CODE RED LANTAI $floor RUANG $room"
                Text(
                    text = "Narasi Wajib: \"$targetNarrative\"",
                    fontWeight = FontWeight.Bold,
                    color = RedLight,
                    fontSize = 16.sp
                )

                OutlinedTextField(
                    value = reportText,
                    onValueChange = { viewModel.simReportInput.value = it },
                    label = { Text("Ketik Laporan Anda ke Operator:") },
                    placeholder = { Text("Contoh: CODE RED LANTAI 4 RUANG 405") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_text_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Button(
                    onClick = {
                        if (reportText.trim().equals(targetNarrative, ignoreCase = true)) {
                            viewModel.simReportedCallSuccess.value = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_report_btn")
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Phone, contentDescription = "Telepon")
                        Text("Hubungi Ext. 1015")
                    }
                }
            }
        }

        if (reportedSuccess) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, HelmHijau, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Sukses", tint = HelmHijau, modifier = Modifier.size(32.dp))
                    Column {
                        Text("LAPORAN DITERIMA OPERATOR!", fontWeight = FontWeight.Bold, color = HelmHijau)
                        Text(
                            "Operator mengumumkan via pengeras suara RSUP 3 kali: \"CODE RED LANTAI $floor RUANG $room!\"",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else if (reportText.isNotEmpty()) {
            Text(
                "Laporan belum tepat sesuai narasi wajib. Silakan ketik sesuai format: \"CODE RED LANTAI $floor RUANG $room\"",
                color = HelmKuning,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// 3. Menit 1: Pengamanan Sistem Pararel (Isolasi)
@Composable
fun StepIsolasiSistem(viewModel: CodeRedViewModel) {
    val electricityOff by viewModel.simElectricityOff.collectAsStateWithLifecycle()
    val medicalGasOff by viewModel.simMedicalGasOff.collectAsStateWithLifecycle()
    val damkarNotified by viewModel.simDamkarNotified.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 2: ISOLASI (Menit Ke-1)",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Cegah ledakan dan eskalasi! Teknisi IPSRS harus mematikan aliran listrik dan gas medis, serta Security menghubungi pemadam kebakaran (Damkar).",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Text(
            "Tugas Tim Penunjang:",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        // Card 1: IPSRS
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PowerSettingsNew, contentDescription = "IPSRS", tint = HelmKuning)
                    Text("Aktor: Teknisi (IPSRS)", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Text(
                    "Tindakan: Isolasi pasokan bahan bakar api tambahan di Lantai 4.",
                    fontSize = 13.sp,
                    color = Slate100.copy(alpha = 0.8f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.simElectricityOff.value = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (electricityOff) HelmHijau else RedPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("switch_power_btn")
                    ) {
                        Text(if (electricityOff) "Listrik: OFF" else "Matikan Listrik")
                    }

                    Button(
                        onClick = { viewModel.simMedicalGasOff.value = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (medicalGasOff) HelmHijau else RedPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("switch_gas_btn")
                    ) {
                        Text(if (medicalGasOff) "Gas Medis: OFF" else "Matikan Gas Medis")
                    }
                }
            }
        }

        // Card 2: Security
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "Security", tint = HelmKuning)
                    Text("Aktor: Security", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Text(
                    "Tindakan: Hubungi Dinas Pemadam Kebakaran (Damkar) Kota Ambon.",
                    fontSize = 13.sp,
                    color = Slate100.copy(alpha = 0.8f)
                )

                Button(
                    onClick = { viewModel.simDamkarNotified.value = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (damkarNotified) HelmHijau else RedPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("call_damkar_btn")
                ) {
                    Text(if (damkarNotified) "Damkar Terinfomasi" else "Hubungi Damkar Ambon")
                }
            }
        }

        if (electricityOff && medicalGasOff && damkarNotified) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    "Sistem Ter-Isolasi dan Damkar segera meluncur. Lanjutkan ke konvergensi tim pemadam internal.",
                    color = HelmHijau,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// 4. Menit 2: Konvergensi Helm Merah
@Composable
fun StepKonvergensiAPAR(viewModel: CodeRedViewModel) {
    val assembled by viewModel.simRedHelmetAssembled.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 2: RESPONS (Menit Ke-2)",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Petugas Helm Merah dan Security dari seluruh area rumah sakit segera berlari menuju lokasi dengan membawa APAR terdekat.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!assembled) {
            Text(
                "Tim Helm Merah Belum Terkumpul",
                color = RedLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Button(
                onClick = { viewModel.simRedHelmetAssembled.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(64.dp)
                    .width(240.dp)
                    .testTag("assemble_helm_merah_btn")
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Group, contentDescription = "Gather")
                    Text("Kumpulkan Tim Helm Merah")
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, HelmHijau, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Assembled", tint = HelmHijau, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("TIM HELM MERAH BERHASIL BERKUMPUL!", fontWeight = FontWeight.Bold, color = HelmHijau)
                    Text(
                        "Seluruh tim siap di titik kejadian dengan APAR dalam waktu di bawah 2 menit.",
                        color = Color.White,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// 5. Menit 5: Jendela Kritis APAR & Titik Keputusan
@Composable
fun StepJendelaKritis(viewModel: CodeRedViewModel) {
    val decision by viewModel.simAparExtinguished.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 2: PEMADAMAN & PENYELAMATAN LOKAL",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Jendela Kritis 5 Menit: Helm Merah berupaya keras memadamkan api dengan APAR. Helm Kuning mengevakuasi lokal orang yang terjebak.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "TITIK KEPUTUSAN EKSEKUSI:",
                    fontWeight = FontWeight.Bold,
                    color = RedLight,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Apakah api berhasil dipadamkan dengan APAR dalam waktu 5 menit?",
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.simAparExtinguished.value = true },
                        colors = ButtonDefaults.buttonColors(containerColor = HelmHijau),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("decision_yes_btn")
                    ) {
                        Text("YA (Api Padam)")
                    }

                    Button(
                        onClick = { viewModel.simAparExtinguished.value = false },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("decision_no_btn")
                    ) {
                        Text("TIDAK (Api Membesar)")
                    }
                }
            }
        }

        when (decision) {
            true -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("PROSES SELESAI - KONDISI TERKENDALASI", fontWeight = FontWeight.Bold, color = HelmHijau)
                        Text(
                            "Api berhasil dipadamkan oleh Helm Merah. Penyelamatan aset dan penanganan pasca-insiden dilakukan. Klik 'Lanjut' untuk verifikasi akhir.",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            false -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RedPrimary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, RedPrimary, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("API GAGAL DIPADAMKAN - MASUK FASE ESKALASI!", fontWeight = FontWeight.Bold, color = RedLight)
                        Text(
                            "Api merambat ke gorden dan plafon! Wajib segera melakukan evakuasi massal. Lapor ke Direksi/MoD untuk otorisasi.",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            null -> {
                Text(
                    "Silakan tentukan kondisi pemadaman APAR untuk melanjutkan simulasi.",
                    color = HelmKuning,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// 6. Menit 6: Otorisasi & Mobilisasi Total
@Composable
fun StepMobilisasiTotal(viewModel: CodeRedViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 3: ESKALASI & MOBILISASI (Menit Ke-6)",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Direktur memerintahkan evakuasi total di Lantai 4. Operator menyiarkan darurat: \"EVAKUASI LANTAI 4!\". Seluruh tim Code Red berkumpul mengatur taktik.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Text(
            "Pergerakan Pasukan Code Red:",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        // Mobilization details
        PyramidLayer(
            level = "W",
            title = "Helm Putih (Komando)",
            desc = "Memimpin komando utama di area kejadian dan mengamankan dokumen.",
            color = Slate800,
            index = 0
        )

        PyramidLayer(
            level = "Y",
            title = "Helm Kuning (Evakuasi Pasien)",
            desc = "Membawa tandu/kursi roda untuk evakuasi pasien non-mandiri.",
            color = HelmKuning,
            index = 0
        )

        PyramidLayer(
            level = "G",
            title = "Helm Hijau (Penyelamatan Aset)",
            desc = "Mengamankan alat kesehatan portabel yang vital (misal: ventilator).",
            color = HelmHijau,
            index = 0
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                "Tim bersinergi secara serentak. Klik 'Lanjut' untuk memulai proses evakuasi terstruktur.",
                color = HelmHijau,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp
            )
        }
    }
}

// 7. Menit 10: Urutkan Prioritas Evakuasi Pasien (Game)
@Composable
fun StepPelaksanaanEvakuasi(viewModel: CodeRedViewModel) {
    val list = viewModel.simUserPriorityOrder
    val success by viewModel.simPriorityCheckSuccess.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 3: PELAKSANAAN EVAKUASI (Menit Ke-10)",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Evakuasi pasien harus dilakukan berurutan berdasarkan Piramida Prioritas untuk meminimalkan korban jiwa.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Text(
            "Latihan Prioritaskan Urutan Evakuasi Pasien:",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            "Posisikan yang paling prioritas (Langkah Pertama) di paling atas, hingga yang terakhir di bawah. Gunakan tombol panah untuk menyusun urutan.",
            style = MaterialTheme.typography.bodySmall,
            color = Slate100.copy(alpha = 0.7f)
        )

        // List representation with swap buttons
        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                list.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate700, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(RedPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    (index + 1).toString(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(item, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        // Swap controls
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val temp = list[index]
                                        list[index] = list[index - 1]
                                        list[index - 1] = temp
                                    }
                                },
                                enabled = index > 0
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Up", tint = Color.White)
                            }

                            IconButton(
                                onClick = {
                                    if (index < list.size - 1) {
                                        val temp = list[index]
                                        list[index] = list[index + 1]
                                        list[index + 1] = temp
                                    }
                                },
                                enabled = index < list.size - 1
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "Down", tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.checkPriorityOrder() },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("check_priority_btn")
                ) {
                    Text("Periksa Urutan Prioritas")
                }
            }
        }

        if (success) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, HelmHijau, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Benar", tint = HelmHijau, modifier = Modifier.size(32.dp))
                    Column {
                        Text("URUTAN BENAR!", fontWeight = FontWeight.Bold, color = HelmHijau)
                        Text(
                            "Pasien Mandiri didahulukan -> Minimal Care -> Partial Care -> Total Care.",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            Text(
                "Urutan saat ini belum tepat sesuai piramida prioritas. Susun kembali dan tekan Periksa.",
                color = HelmKuning,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// 8. Menit 17: Verifikasi Titik Kumpul (Roll Call)
@Composable
fun StepVerifikasiRollCall(viewModel: CodeRedViewModel) {
    val patients by viewModel.simRollCallPatients.collectAsStateWithLifecycle()
    val staff by viewModel.simRollCallStaff.collectAsStateWithLifecycle()
    val docsChecked by viewModel.simRollCallDocuments.collectAsStateWithLifecycle()
    val alkesChecked by viewModel.simRollCallAlkes.collectAsStateWithLifecycle()
    val verified by viewModel.simRollCallVerified.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 4: AKUNTABILITAS (Mutu Baku: 5 Menit)",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Verifikasi Titik Kumpul: Penanggung Jawab Helm Putih & Kepala Ruangan melakukan perhitungan ulang (Roll Call) untuk memastikan tidak ada yang tertinggal.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Text(
            "Isi Formulir Roll Call (Target Skenario: 15 Pasien, 5 Perawat):",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = patients,
                    onValueChange = { viewModel.simRollCallPatients.value = it },
                    label = { Text("Jumlah Pasien Terselamatkan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("input_rc_patients"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = staff,
                    onValueChange = { viewModel.simRollCallStaff.value = it },
                    label = { Text("Jumlah Staf/Perawat Terselamatkan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("input_rc_staff"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.simRollCallDocuments.value = !docsChecked }
                ) {
                    Checkbox(
                        checked = docsChecked,
                        onCheckedChange = { viewModel.simRollCallDocuments.value = it },
                        colors = CheckboxDefaults.colors(checkedColor = HelmHijau)
                    )
                    Text("Dokumen & Rekam Medis Penting Aman", color = Color.White)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.simRollCallAlkes.value = !alkesChecked }
                ) {
                    Checkbox(
                        checked = alkesChecked,
                        onCheckedChange = { viewModel.simRollCallAlkes.value = it },
                        colors = CheckboxDefaults.colors(checkedColor = HelmHijau)
                    )
                    Text("Alat Kesehatan Portabel Penting Aman", color = Color.White)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (patients == "15" && staff == "5" && docsChecked && alkesChecked) {
                            viewModel.simRollCallVerified.value = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_rollcall_btn")
                ) {
                    Text("Lakukan Verifikasi")
                }
            }
        }

        if (verified) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HelmHijau.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    "Verifikasi Akuntabilitas 100% Selesai & Lengkap. Siap membuat laporan akhir untuk pimpinan.",
                    color = HelmHijau,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(
                "Pastikan jumlah pasien 15, perawat 5, serta dokumen & alkes telah tercentang aman.",
                color = HelmKuning,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// 9. Menit 18: Laporan Akhir & Selesai
@Composable
fun StepLaporanSelesai(viewModel: CodeRedViewModel) {
    val simSecs by viewModel.simSeconds.collectAsStateWithLifecycle()
    val decision by viewModel.simAparExtinguished.collectAsStateWithLifecycle()

    var textCopied by remember { mutableStateOf(false) }

    val reportText = if (decision == true) {
        "Lapor, penanganan Code Red di Lantai 4 Ruang 405 telah selesai dilaksanakan. Api berhasil dipadamkan sepenuhnya dengan APAR dalam waktu di bawah 5 menit. Seluruh pasien, staf, serta dokumen penting dan alkes berhasil diamankan. Kondisi saat ini sepenuhnya terkendali. - Helm Putih Lantai 4"
    } else {
        "Lapor, evakuasi Lantai 4 telah selesai dilaksanakan akibat kegagalan pemadaman APAR. Sebanyak 15 pasien, 5 perawat, serta dokumen penting dan alat kesehatan esensial telah berhasil diselamatkan di titik kumpul dalam keadaan aman 100%. - Helm Putih Lantai 4"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Slate800, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    "Fase 4: RESOLUSI (Menit Ke-18)",
                    fontWeight = FontWeight.Bold,
                    color = HelmHijau,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Laporan Akhir: Penanggung Jawab Helm Putih melaporkan secara resmi kondisi evakuasi kepada Pimpinan/Direktur RSUP dr. J. Leimena Ambon.",
                    color = Slate100.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Narasi Laporan Resmi:",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = reportText,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )

                Button(
                    onClick = { textCopied = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate700),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (textCopied) "Laporan Tersalin!" else "Salin Teks Laporan")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.completeSimulation(
                    finalDecision = if (decision == true) "Api dipadamkan APAR" else "Evakuasi Lantai 4 Selesai",
                    isSuccess = true
                )
                viewModel.navigateTo(AppScreen.Riwayat)
            },
            colors = ButtonDefaults.buttonColors(containerColor = HelmHijau),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("complete_sim_btn")
        ) {
            Text("Selesaikan Misi & Simpan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==================== SCREEN 4: KUIS KESIAPAN CODE RED ====================
@Composable
fun KuisScreen(viewModel: CodeRedViewModel) {
    val currentIndex by viewModel.quizCurrentIndex.collectAsStateWithLifecycle()
    val selectedOption by viewModel.quizSelectedOption.collectAsStateWithLifecycle()
    val isAnswered by viewModel.quizIsAnswered.collectAsStateWithLifecycle()
    val score by viewModel.quizScore.collectAsStateWithLifecycle()
    val finished by viewModel.quizFinished.collectAsStateWithLifecycle()

    val currentQuestion = viewModel.quizQuestions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!finished) {
            // Header Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pertanyaan ${currentIndex + 1} dari ${viewModel.quizQuestions.size}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextDark
                )

                Text(
                    text = "Skor: $score",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Question Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = currentQuestion.text,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                currentQuestion.options.forEachIndexed { index, option ->
                    val isSelected = selectedOption == index
                    val isCorrect = index == currentQuestion.correctAnswerIndex

                    val backgroundColor = when {
                        isAnswered && isCorrect -> HelmHijau.copy(alpha = 0.2f)
                        isAnswered && isSelected && !isCorrect -> RedPrimary.copy(alpha = 0.2f)
                        isSelected -> RedLight.copy(alpha = 0.15f)
                        else -> Slate800
                    }

                    val borderColor = when {
                        isAnswered && isCorrect -> HelmHijau
                        isAnswered && isSelected && !isCorrect -> RedPrimary
                        isSelected -> RedLight
                        else -> Color.Transparent
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(backgroundColor, RoundedCornerShape(12.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable(enabled = !isAnswered) {
                                viewModel.selectQuizOption(index)
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    if (isSelected) RedLight else Slate700,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ('A' + index).toString(),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = option,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )

                        if (isAnswered) {
                            if (isCorrect) {
                                Icon(Icons.Default.Check, contentDescription = "Benar", tint = HelmHijau)
                            } else if (isSelected) {
                                Icon(Icons.Default.Close, contentDescription = "Salah", tint = RedLight)
                            }
                        }
                    }
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (!isAnswered) {
                    Button(
                        onClick = { viewModel.submitQuizAnswer() },
                        enabled = selectedOption != null,
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_quiz_answer_btn")
                    ) {
                        Text("Kirim Jawaban", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        colors = ButtonDefaults.buttonColors(containerColor = RedLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("next_quiz_btn")
                    ) {
                        Text(
                            text = if (currentIndex == viewModel.quizQuestions.size - 1) "Selesaikan Kuis" else "Pertanyaan Selanjutnya",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Explanation box when answered
            if (isAnswered) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    border = BorderStroke(1.dp, Slate700),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Penjelasan:",
                            fontWeight = FontWeight.Bold,
                            color = HelmKuning,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentQuestion.explanation,
                            color = Slate100.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            // QUIZ SCORES AND RESULT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(HelmKuning.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Success",
                        tint = HelmKuning,
                        modifier = Modifier.size(72.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Kuis Selesai!",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Skor Anda: $score dari ${viewModel.quizQuestions.size}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = RedLight
                )

                Spacer(modifier = Modifier.height(12.dp))

                val recommendation = when {
                    score == 5 -> "Sangat Sempurna! Anda memahami 100% SOP Code Red RSUP dr. J. Leimena Ambon. Luar biasa!"
                    score >= 3 -> "Kerja Bagus! Pemahaman Anda tentang SOP Code Red sudah mumpuni untuk menjaga keselamatan."
                    else -> "Silakan baca panduan peran (Helm) kembali untuk memperdalam pemahaman mitigasi kebakaran."
                }

                Text(
                    text = recommendation,
                    color = Slate100.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { viewModel.restartQuiz() },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("restart_quiz_btn")
                ) {
                    Text("Coba Lagi", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== SCREEN 5: RIWAYAT SIMULASI ====================
@Composable
fun RiwayatScreen(viewModel: CodeRedViewModel) {
    val simHistory by viewModel.simulationHistory.collectAsStateWithLifecycle()
    val quizScores by viewModel.quizScores.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Latihan & Kuis",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextDark
                )

                if (simHistory.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearAllSimulationHistory() }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Riwayat", tint = RedLight)
                    }
                }
            }
        }

        if (simHistory.isEmpty() && quizScores.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = "Empty",
                        tint = Slate700,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        "Belum Ada Riwayat Latihan",
                        color = Slate100.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Silakan selesaikan simulasi interaktif atau kuis kesiapan di tab navigasi bawah.",
                        color = Slate100.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }

        // Simulation History List
        if (simHistory.isNotEmpty()) {
            item {
                Text(
                    "Simulasi Pemadaman & Evakuasi:",
                    fontWeight = FontWeight.Bold,
                    color = RedLight,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(simHistory) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate800)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
                            val dateStr = sdf.format(Date(item.timestamp))

                            Text(
                                text = dateStr,
                                color = Slate100.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )

                            Box(
                                modifier = Modifier
                                    .background(
                                        if (item.isSuccess) HelmHijau.copy(alpha = 0.15f) else RedPrimary.copy(alpha = 0.15f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (item.isSuccess) "Sukses" else "Gagal",
                                    color = if (item.isSuccess) HelmHijau else RedLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Lantai ${item.floor}, Ruang ${item.room}",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = "Keputusan: ${item.decision}",
                            color = Slate100.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val minutes = item.durationSeconds / 60
                        val seconds = item.durationSeconds % 60
                        Text(
                            text = String.format("Durasi Selesai: %02d menit %02d detik", minutes, seconds),
                            color = HelmKuning,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quiz scores list
        if (quizScores.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Hasil Uji Pemahaman (Kuis):",
                    fontWeight = FontWeight.Bold,
                    color = HelmKuning,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(quizScores) { scoreItem ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate800)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
                            val dateStr = sdf.format(Date(scoreItem.timestamp))

                            Text(
                                text = dateStr,
                                color = Slate100.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Kuis Kesiapan Mandiri",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Text(
                            text = "${scoreItem.score} / ${scoreItem.totalQuestions}",
                            fontWeight = FontWeight.Bold,
                            color = if (scoreItem.score >= 4) HelmHijau else HelmKuning,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }
    }
}


