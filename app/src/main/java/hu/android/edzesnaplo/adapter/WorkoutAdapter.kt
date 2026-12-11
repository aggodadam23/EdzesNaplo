package hu.android.edzesnaplo.adapter

import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import hu.android.edzesnaplo.MainActivity
import hu.android.edzesnaplo.R
import hu.android.edzesnaplo.data.AppDatabase
import hu.android.edzesnaplo.data.WorkoutItem
import hu.android.edzesnaplo.touch.WorkoutTouchHelperAdapter
import java.util.Collections

class WorkoutAdapter(
    private val context: Context,
    initialItems: List<WorkoutItem>,
    private val onDataChanged: () -> Unit
) : RecyclerView.Adapter<WorkoutAdapter.ViewHolder>(), WorkoutTouchHelperAdapter {

    private val items = initialItems.toMutableList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_workout, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    fun getCompletedCount(): Int = items.count { it.completed }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvExerciseName.text = item.exerciseName
        val weightText = if (item.weight % 1.0 == 0.0) {
            item.weight.toInt().toString()
        } else {
            item.weight.toString()
        }
        holder.tvDetails.text = "${item.sets} sorozat × ${item.reps} ismétlés  •  $weightText kg"
        holder.cbCompleted.isChecked = item.completed
        applyStrikeThrough(holder.tvExerciseName, item.completed)

        holder.btnDelete.setOnClickListener {
            deleteItem(holder.bindingAdapterPosition)
        }

        holder.btnEdit.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                (context as MainActivity).showEditItemDialog(items[pos])
            }
        }

        holder.cbCompleted.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                val updatedItem = items[pos]
                updatedItem.completed = holder.cbCompleted.isChecked
                applyStrikeThrough(holder.tvExerciseName, updatedItem.completed)
                onDataChanged()

                Thread {
                    AppDatabase.getInstance(context).workoutDao().updateItem(updatedItem)
                }.start()
            }
        }
    }

    private fun applyStrikeThrough(textView: TextView, completed: Boolean) {
        if (completed) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }

    fun addItem(item: WorkoutItem) {
        items.add(item)
        notifyItemInserted(items.lastIndex)
        onDataChanged()
    }

    fun updateItem(item: WorkoutItem) {
        val idx = items.indexOfFirst { it.id == item.id }
        if (idx != -1) {
            items[idx] = item
            notifyItemChanged(idx)
            onDataChanged()
        }
    }

    fun deleteItem(position: Int) {
        if (position == RecyclerView.NO_POSITION || position >= items.size) return
        val itemToDelete = items[position]

        Thread {
            AppDatabase.getInstance(context).workoutDao().deleteItem(itemToDelete)
            (context as MainActivity).runOnUiThread {
                val currentIdx = items.indexOfFirst { it.id == itemToDelete.id }
                if (currentIdx != -1) {
                    items.removeAt(currentIdx)
                    notifyItemRemoved(currentIdx)
                    onDataChanged()
                }
            }
        }.start()
    }

    override fun onItemDismissed(position: Int) {
        deleteItem(position)
    }

    override fun onItemMoved(fromPosition: Int, toPosition: Int) {
        if (fromPosition in items.indices && toPosition in items.indices) {
            Collections.swap(items, fromPosition, toPosition)
            notifyItemMoved(fromPosition, toPosition)
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        val tvExerciseName: TextView = itemView.findViewById(R.id.tvExerciseName)
        val tvDetails: TextView = itemView.findViewById(R.id.tvDetails)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }
}