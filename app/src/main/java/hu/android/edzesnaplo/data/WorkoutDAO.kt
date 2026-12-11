package hu.android.edzesnaplo.data

import android.content.ContentValues

class WorkoutDAO(private val dbHelper: AppDatabase) {

    fun findAllItems(): List<WorkoutItem> {
        val items = mutableListOf<WorkoutItem>()
        val db = dbHelper.readableDatabase
        db.rawQuery(
            "SELECT * FROM ${AppDatabase.TABLE_WORKOUTS} ORDER BY ${AppDatabase.COL_ID} ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val item = WorkoutItem(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabase.COL_ID)),
                    exerciseName = cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_NAME)),
                    sets = cursor.getInt(cursor.getColumnIndexOrThrow(AppDatabase.COL_SETS)),
                    reps = cursor.getInt(cursor.getColumnIndexOrThrow(AppDatabase.COL_REPS)),
                    weight = cursor.getDouble(cursor.getColumnIndexOrThrow(AppDatabase.COL_WEIGHT)),
                    completed = cursor.getInt(cursor.getColumnIndexOrThrow(AppDatabase.COL_COMPLETED)) == 1
                )
                items.add(item)
            }
        }
        return items
    }

    fun insertItem(item: WorkoutItem): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(AppDatabase.COL_NAME, item.exerciseName)
            put(AppDatabase.COL_SETS, item.sets)
            put(AppDatabase.COL_REPS, item.reps)
            put(AppDatabase.COL_WEIGHT, item.weight)
            put(AppDatabase.COL_COMPLETED, if (item.completed) 1 else 0)
        }
        return db.insert(AppDatabase.TABLE_WORKOUTS, null, values)
    }

    fun updateItem(item: WorkoutItem) {
        val id = item.id ?: return
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(AppDatabase.COL_NAME, item.exerciseName)
            put(AppDatabase.COL_SETS, item.sets)
            put(AppDatabase.COL_REPS, item.reps)
            put(AppDatabase.COL_WEIGHT, item.weight)
            put(AppDatabase.COL_COMPLETED, if (item.completed) 1 else 0)
        }
        db.update(
            AppDatabase.TABLE_WORKOUTS,
            values,
            "${AppDatabase.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun deleteItem(item: WorkoutItem) {
        val id = item.id ?: return
        val db = dbHelper.writableDatabase
        db.delete(
            AppDatabase.TABLE_WORKOUTS,
            "${AppDatabase.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }
}