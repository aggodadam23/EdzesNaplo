package hu.android.edzesnaplo

import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import hu.android.edzesnaplo.data.WorkoutItem

class WorkoutItemDialog : DialogFragment() {

    interface WorkoutItemHandler {
        fun workoutItemCreated(item: WorkoutItem)
        fun workoutItemUpdated(item: WorkoutItem)
    }

    private lateinit var workoutItemHandler: WorkoutItemHandler
    private lateinit var etExerciseName: EditText
    private lateinit var etSets: EditText
    private lateinit var etReps: EditText
    private lateinit var etWeight: EditText

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is WorkoutItemHandler) {
            workoutItemHandler = context
        } else {
            throw RuntimeException("A MainActivity nem implementálja a WorkoutItemHandler interfészt.")
        }
    }

    private fun getItemToEdit(): WorkoutItem? {
        val args = arguments ?: return null
        if (!args.containsKey(MainActivity.KEY_ITEM_TO_EDIT)) return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            args.getSerializable(MainActivity.KEY_ITEM_TO_EDIT, WorkoutItem::class.java)
        } else {
            @Suppress("DEPRECATION")
            args.getSerializable(MainActivity.KEY_ITEM_TO_EDIT) as? WorkoutItem
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val rootView = requireActivity().layoutInflater.inflate(R.layout.dialog_workout_item, null)

        etExerciseName = rootView.findViewById(R.id.etExerciseName)
        etSets = rootView.findViewById(R.id.etSets)
        etReps = rootView.findViewById(R.id.etReps)
        etWeight = rootView.findViewById(R.id.etWeight)

        val itemToEdit = getItemToEdit()
        if (itemToEdit != null) {
            builder.setTitle("Gyakorlat szerkesztése")
            etExerciseName.setText(itemToEdit.exerciseName)
            etSets.setText(itemToEdit.sets.toString())
            etReps.setText(itemToEdit.reps.toString())
            val weightText = if (itemToEdit.weight % 1.0 == 0.0) {
                itemToEdit.weight.toInt().toString()
            } else {
                itemToEdit.weight.toString()
            }
            etWeight.setText(weightText)
        } else {
            builder.setTitle("Új gyakorlat felvétele")
        }

        builder.setView(rootView)
        builder.setPositiveButton("Mentés", null)
        builder.setNegativeButton("Mégse") { dialog, _ -> dialog.dismiss() }

        return builder.create()
    }

    override fun onResume() {
        super.onResume()
        val alertDialog = dialog as AlertDialog
        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = etExerciseName.text.toString().trim()
            val sets = etSets.text.toString().trim().toIntOrNull()
            val reps = etReps.text.toString().trim().toIntOrNull()
            val weight = etWeight.text.toString().trim().replace(',', '.').toDoubleOrNull()

            var isValid = true
            if (name.isEmpty()) {
                etExerciseName.error = "Add meg a gyakorlat nevét!"
                isValid = false
            }
            if (sets == null || sets <= 0) {
                etSets.error = "Adj meg pozitív számot!"
                isValid = false
            }
            if (reps == null || reps <= 0) {
                etReps.error = "Adj meg pozitív számot!"
                isValid = false
            }
            if (weight == null || weight < 0.0) {
                etWeight.error = "Adj meg érvényes súlyt (pl. 0 vagy 60)!"
                isValid = false
            }

            if (isValid) {
                val existingItem = getItemToEdit()
                if (existingItem != null) {
                    existingItem.exerciseName = name
                    existingItem.sets = sets!!
                    existingItem.reps = reps!!
                    existingItem.weight = weight!!
                    workoutItemHandler.workoutItemUpdated(existingItem)
                } else {
                    val newItem = WorkoutItem(
                        id = null,
                        exerciseName = name,
                        sets = sets!!,
                        reps = reps!!,
                        weight = weight!!,
                        completed = false
                    )
                    workoutItemHandler.workoutItemCreated(newItem)
                }
                alertDialog.dismiss()
            }
        }
    }
}