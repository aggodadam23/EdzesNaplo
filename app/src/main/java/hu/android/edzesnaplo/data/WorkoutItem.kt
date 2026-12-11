package hu.android.edzesnaplo.data

import java.io.Serializable

data class WorkoutItem(
    var id: Long? = null,
    var exerciseName: String,
    var sets: Int,
    var reps: Int,
    var weight: Double,
    var completed: Boolean = false
) : Serializable