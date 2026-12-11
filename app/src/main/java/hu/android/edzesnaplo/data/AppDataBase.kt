package hu.android.edzesnaplo.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableSql = """
            CREATE TABLE $TABLE_WORKOUTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_SETS INTEGER NOT NULL,
                $COL_REPS INTEGER NOT NULL,
                $COL_WEIGHT REAL NOT NULL,
                $COL_COMPLETED INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTableSql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORKOUTS")
        onCreate(db)
    }

    fun workoutDao(): WorkoutDAO = WorkoutDAO(this)

    companion object {
        const val DATABASE_NAME = "edzesnaplo.db"
        const val DATABASE_VERSION = 1

        const val TABLE_WORKOUTS = "workouts"
        const val COL_ID = "id"
        const val COL_NAME = "exercise_name"
        const val COL_SETS = "sets"
        const val COL_REPS = "reps"
        const val COL_WEIGHT = "weight"
        const val COL_COMPLETED = "completed"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context).also { INSTANCE = it }
            }
        }
    }
}