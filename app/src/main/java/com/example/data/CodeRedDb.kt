package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. Simulation History Entity
@Entity(tableName = "simulation_history")
data class SimulationHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val floor: String,
    val room: String,
    val decision: String,
    val isSuccess: Boolean,
    val durationSeconds: Int
)

// 2. Quiz Score Entity
@Entity(tableName = "quiz_scores")
data class QuizScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val score: Int,
    val totalQuestions: Int
)

// 3. Daily Readiness Entity
@Entity(tableName = "daily_readiness")
data class DailyReadiness(
    @PrimaryKey val id: Int = 1, // Only keep one current daily status
    val dateString: String,
    val teamLeader: String,
    val redHelmet: String,
    val yellowHelmet: String,
    val greenHelmet: String,
    val isWhiteboardUpdated: Boolean,
    val markerAvailable: Boolean,
    val rolesClear: Boolean
)

// 4. DAOs
@Dao
interface CodeRedDao {
    // Simulation History
    @Query("SELECT * FROM simulation_history ORDER BY timestamp DESC")
    fun getAllSimulationHistory(): Flow<List<SimulationHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulationHistory(history: SimulationHistory)

    @Query("DELETE FROM simulation_history")
    suspend fun clearSimulationHistory()

    // Quiz Scores
    @Query("SELECT * FROM quiz_scores ORDER BY timestamp DESC")
    fun getAllQuizScores(): Flow<List<QuizScore>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizScore(score: QuizScore)

    // Daily Readiness (single row)
    @Query("SELECT * FROM daily_readiness WHERE id = 1 LIMIT 1")
    fun getDailyReadinessFlow(): Flow<DailyReadiness?>

    @Query("SELECT * FROM daily_readiness WHERE id = 1 LIMIT 1")
    suspend fun getDailyReadinessDirect(): DailyReadiness?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyReadiness(readiness: DailyReadiness)
}

// 5. Database
@Database(
    entities = [SimulationHistory::class, QuizScore::class, DailyReadiness::class],
    version = 1,
    exportSchema = false
)
abstract class CodeRedDatabase : RoomDatabase() {
    abstract fun codeRedDao(): CodeRedDao

    companion object {
        @Volatile
        private var INSTANCE: CodeRedDatabase? = null

        fun getDatabase(context: Context): CodeRedDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CodeRedDatabase::class.java,
                    "code_red_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// 6. Repository
class CodeRedRepository(private val dao: CodeRedDao) {
    val allHistory: Flow<List<SimulationHistory>> = dao.getAllSimulationHistory()
    val allScores: Flow<List<QuizScore>> = dao.getAllQuizScores()
    val dailyReadiness: Flow<DailyReadiness?> = dao.getDailyReadinessFlow()

    suspend fun insertHistory(history: SimulationHistory) {
        dao.insertSimulationHistory(history)
    }

    suspend fun clearHistory() {
        dao.clearSimulationHistory()
    }

    suspend fun insertScore(score: QuizScore) {
        dao.insertQuizScore(score)
    }

    suspend fun saveDailyReadiness(readiness: DailyReadiness) {
        dao.insertDailyReadiness(readiness)
    }

    suspend fun getDailyReadinessDirect(): DailyReadiness? {
        return dao.getDailyReadinessDirect()
    }
}
