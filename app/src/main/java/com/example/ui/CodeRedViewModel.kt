package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface AppScreen {
    object Beranda : AppScreen
    object PanduanHelm : AppScreen
    object Simulasi : AppScreen
    object Kuis : AppScreen
    object Riwayat : AppScreen
}

// Custom data class to hold quiz question
data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

class CodeRedViewModel(application: Application) : AndroidViewModel(application) {
    private val database = CodeRedDatabase.getDatabase(application)
    private val repository = CodeRedRepository(database.codeRedDao())

    // UI Screen Navigation
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Beranda)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // Room DB Flow integrations
    val simulationHistory: StateFlow<List<SimulationHistory>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizScores: StateFlow<List<QuizScore>> = repository.allScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyReadiness: StateFlow<DailyReadiness?> = repository.dailyReadiness
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Daily Readiness Fields
    private val _teamLeader = MutableStateFlow("")
    val teamLeader = _teamLeader.asStateFlow()

    private val _redHelmet = MutableStateFlow("")
    val redHelmet = _redHelmet.asStateFlow()

    private val _yellowHelmet = MutableStateFlow("")
    val yellowHelmet = _yellowHelmet.asStateFlow()

    private val _greenHelmet = MutableStateFlow("")
    val greenHelmet = _greenHelmet.asStateFlow()

    private val _isWhiteboardUpdated = MutableStateFlow(false)
    val isWhiteboardUpdated = _isWhiteboardUpdated.asStateFlow()

    private val _markerAvailable = MutableStateFlow(false)
    val markerAvailable = _markerAvailable.asStateFlow()

    private val _rolesClear = MutableStateFlow(false)
    val rolesClear = _rolesClear.asStateFlow()

    init {
        // Load initial daily readiness if exists
        viewModelScope.launch {
            repository.dailyReadiness.first()?.let {
                _teamLeader.value = it.teamLeader
                _redHelmet.value = it.redHelmet
                _yellowHelmet.value = it.yellowHelmet
                _greenHelmet.value = it.greenHelmet
                _isWhiteboardUpdated.value = it.isWhiteboardUpdated
                _markerAvailable.value = it.markerAvailable
                _rolesClear.value = it.rolesClear
            }
        }
    }

    fun updateDailyFields(
        leader: String,
        red: String,
        yellow: String,
        green: String,
        whiteboard: Boolean,
        marker: Boolean,
        clear: Boolean
    ) {
        _teamLeader.value = leader
        _redHelmet.value = red
        _yellowHelmet.value = yellow
        _greenHelmet.value = green
        _isWhiteboardUpdated.value = whiteboard
        _markerAvailable.value = marker
        _rolesClear.value = clear

        viewModelScope.launch {
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            val todayStr = sdf.format(Date())
            repository.saveDailyReadiness(
                DailyReadiness(
                    dateString = todayStr,
                    teamLeader = leader,
                    redHelmet = red,
                    yellowHelmet = yellow,
                    greenHelmet = green,
                    isWhiteboardUpdated = whiteboard,
                    markerAvailable = marker,
                    rolesClear = clear
                )
            )
        }
    }

    // SIMULATION STATE VARIABLES
    private val _simActiveStep = MutableStateFlow(0) // indices for timeline markers
    val simActiveStep = _simActiveStep.asStateFlow()

    private val _simSeconds = MutableStateFlow(0)
    val simSeconds = _simSeconds.asStateFlow()

    private val _isSimRunning = MutableStateFlow(false)
    val isSimRunning = _isSimRunning.asStateFlow()

    // Interactive Call Center Fields
    val simSelectedFloor = MutableStateFlow("4")
    val simSelectedRoom = MutableStateFlow("405")
    val simReportInput = MutableStateFlow("")
    val simReportedCallSuccess = MutableStateFlow(false)

    // Parallel isolation fields
    val simElectricityOff = MutableStateFlow(false)
    val simMedicalGasOff = MutableStateFlow(false)
    val simDamkarNotified = MutableStateFlow(false)

    // Red Helmet convergence state
    val simRedHelmetAssembled = MutableStateFlow(false)

    // APAR decision state
    val simAparExtinguished = MutableStateFlow<Boolean?>(null) // null = not decided, true = extinguished, false = escalation

    // Priority Sort state
    val simUserPriorityOrder = mutableStateListOf(
        "Partial Care",
        "Total Care (Kritis / Bedridden)",
        "Pasien Mandiri",
        "Minimal Care"
    )
    val simPriorityCheckSuccess = MutableStateFlow(false)

    // Roll call / Verification state
    val simRollCallPatients = MutableStateFlow("0")
    val simRollCallStaff = MutableStateFlow("0")
    val simRollCallDocuments = MutableStateFlow(false)
    val simRollCallAlkes = MutableStateFlow(false)
    val simRollCallVerified = MutableStateFlow(false)

    // Final Report state
    val simFinalReportGenerated = MutableStateFlow("")

    private var simTimerJob: Job? = null

    fun startSimulation() {
        resetSimulation()
        _isSimRunning.value = true
        simTimerJob = viewModelScope.launch {
            while (_isSimRunning.value) {
                delay(1000)
                _simSeconds.value += 1
                // Auto-advance some ambient timestamps if helpful or manage it step-by-step
            }
        }
    }

    fun stopSimulation() {
        _isSimRunning.value = false
        simTimerJob?.cancel()
    }

    fun resetSimulation() {
        stopSimulation()
        _simActiveStep.value = 0
        _simSeconds.value = 0
        simReportInput.value = ""
        simReportedCallSuccess.value = false
        simElectricityOff.value = false
        simMedicalGasOff.value = false
        simDamkarNotified.value = false
        simRedHelmetAssembled.value = false
        simAparExtinguished.value = null
        simPriorityCheckSuccess.value = false
        simRollCallPatients.value = "0"
        simRollCallStaff.value = "0"
        simRollCallDocuments.value = false
        simRollCallAlkes.value = false
        simRollCallVerified.value = false
        simFinalReportGenerated.value = ""

        // Reset priority sort to an incorrect default to make user sort
        simUserPriorityOrder.clear()
        simUserPriorityOrder.addAll(
            listOf(
                "Partial Care",
                "Total Care (Kritis / Bedridden)",
                "Pasien Mandiri",
                "Minimal Care"
            )
        )
    }

    fun advanceSimStep() {
        if (_simActiveStep.value < 10) {
            _simActiveStep.value += 1
        }
    }

    fun regressSimStep() {
        if (_simActiveStep.value > 0) {
            _simActiveStep.value -= 1
        }
    }

    fun checkPriorityOrder() {
        val correct = listOf(
            "Pasien Mandiri",
            "Minimal Care",
            "Partial Care",
            "Total Care (Kritis / Bedridden)"
        )
        if (simUserPriorityOrder.toList() == correct) {
            simPriorityCheckSuccess.value = true
        }
    }

    fun completeSimulation(finalDecision: String, isSuccess: Boolean) {
        stopSimulation()
        viewModelScope.launch {
            val history = SimulationHistory(
                floor = simSelectedFloor.value,
                room = simSelectedRoom.value,
                decision = finalDecision,
                isSuccess = isSuccess,
                durationSeconds = _simSeconds.value
            )
            repository.insertHistory(history)
        }
    }

    fun clearAllSimulationHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // QUIZ STATE VARIABLES
    val quizQuestions = listOf(
        Question(
            id = 1,
            text = "Apa peran utama dari petugas tanggap darurat yang mengenakan HELM KUNING?",
            options = listOf(
                "Koordinator utama bencana & evakuasi dokumen",
                "Memadamkan api menggunakan APAR",
                "Melakukan evakuasi pasien dan penyelamatan nyawa",
                "Mengamankan aset dan alat kesehatan portabel"
            ),
            correctAnswerIndex = 2,
            explanation = "Helm Kuning berperan penting dalam mengevakuasi pasien dan menyelamatkan nyawa menggunakan alat bantu seperti kursi roda atau bed."
        ),
        Question(
            id = 2,
            text = "Berapa lama batas jendela kritis (Golden Time) untuk penanganan pemadaman awal menggunakan APAR oleh Helm Merah?",
            options = listOf(
                "2 Menit",
                "5 Menit",
                "10 Menit",
                "15 Menit"
            ),
            correctAnswerIndex = 1,
            explanation = "Jendela Kritis pemadaman awal dengan APAR adalah 5 menit. Jika api gagal dipadamkan dalam waktu tersebut, situasi harus segera dieskalasikan ke evakuasi massal."
        ),
        Question(
            id = 3,
            text = "Narasi wajib apa yang harus segera diteriakkan atau dilaporkan saat mendeteksi adanya percikan api pertama kali?",
            options = listOf(
                "\"Kebakaran! Kebakaran! Tolong ada api!\"",
                "\"CODE RED LANTAI [XX] RUANG [XX]\"",
                "\"Segera matikan semua aliran listrik!\"",
                "\"Evakuasi seluruh pasien ke titik kumpul!\""
            ),
            correctAnswerIndex = 1,
            explanation = "SOP Komunikasi RSUP dr. J. Leimena mewajibkan pelaporan dengan narasi spesifik: \"CODE RED LANTAI [XX] RUANG [XX]\" agar tim respons langsung tahu lokasi pasti kejadian."
        ),
        Question(
            id = 4,
            text = "Urutan prioritas evakuasi pasien yang benar menurut Piramida Prioritas Evakuasi RSUP J. Leimena (slide 12) adalah...",
            options = listOf(
                "Total Care -> Partial Care -> Minimal Care -> Pasien Mandiri",
                "Pasien Mandiri -> Minimal Care -> Partial Care -> Total Care",
                "Pasien Mandiri -> Total Care -> Minimal Care -> Partial Care",
                "Minimal Care -> Pasien Mandiri -> Partial Care -> Total Care"
            ),
            correctAnswerIndex = 1,
            explanation = "Urutan prioritas evakuasi dimulai dari yang paling mudah dipindahkan agar menyelamatkan jumlah orang terbanyak terlebih dahulu: Pasien Mandiri (1), Minimal Care (2), Partial Care (3), lalu Total Care (4)."
        ),
        Question(
            id = 5,
            text = "Siapa yang memegang tanggung jawab penuh atas verifikasi akuntabilitas akhir (Roll Call) di Titik Kumpul?",
            options = listOf(
                "Petugas Helm Hijau",
                "Teknisi IPSRS",
                "Penanggung Jawab Tim Bencana (HELM PUTIH) & Karu/Katimker",
                "Dinas Pemadam Kebakaran (Damkar) Kota Ambon"
            ),
            correctAnswerIndex = 2,
            explanation = "SOP Fase 4 menetapkan bahwa Penanggung Jawab Helm Putih & Kepala Ruangan (Karu) bertanggung jawab memverifikasi jumlah pasien, staf, dokumen, dan alkes sebelum dilaporkan ke Direktur."
        )
    )

    private val _quizCurrentIndex = MutableStateFlow(0)
    val quizCurrentIndex = _quizCurrentIndex.asStateFlow()

    private val _quizSelectedOption = MutableStateFlow<Int?>(null)
    val quizSelectedOption = _quizSelectedOption.asStateFlow()

    private val _quizIsAnswered = MutableStateFlow(false)
    val quizIsAnswered = _quizIsAnswered.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore = _quizScore.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished = _quizFinished.asStateFlow()

    fun selectQuizOption(index: Int) {
        if (!_quizIsAnswered.value) {
            _quizSelectedOption.value = index
        }
    }

    fun submitQuizAnswer() {
        if (_quizSelectedOption.value != null && !_quizIsAnswered.value) {
            _quizIsAnswered.value = true
            if (_quizSelectedOption.value == quizQuestions[_quizCurrentIndex.value].correctAnswerIndex) {
                _quizScore.value += 1
            }
        }
    }

    fun nextQuizQuestion() {
        if (_quizCurrentIndex.value < quizQuestions.size - 1) {
            _quizCurrentIndex.value += 1
            _quizSelectedOption.value = null
            _quizIsAnswered.value = false
        } else {
            _quizFinished.value = true
            // Save score to database
            viewModelScope.launch {
                repository.insertScore(
                    QuizScore(
                        score = _quizScore.value,
                        totalQuestions = quizQuestions.size
                    )
                )
            }
        }
    }

    fun restartQuiz() {
        _quizCurrentIndex.value = 0
        _quizSelectedOption.value = null
        _quizIsAnswered.value = false
        _quizScore.value = 0
        _quizFinished.value = false
    }
}

class CodeRedViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CodeRedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CodeRedViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
