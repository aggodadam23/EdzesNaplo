package hu.android.edzesnaplo

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import hu.android.edzesnaplo.adapter.WorkoutAdapter
import hu.android.edzesnaplo.data.AppDatabase
import hu.android.edzesnaplo.data.WorkoutItem
import hu.android.edzesnaplo.touch.WorkoutTouchHelperCallback

class MainActivity : AppCompatActivity(), WorkoutItemDialog.WorkoutItemHandler {

    companion object {
        const val KEY_ITEM_TO_EDIT = "KEY_ITEM_TO_EDIT"
    }

    private lateinit var adapter: WorkoutAdapter
    private lateinit var recyclerWorkouts: RecyclerView
    private lateinit var tvSummary: TextView
    private lateinit var tvEmptyState: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        recyclerWorkouts = findViewById(R.id.recyclerWorkouts)
        tvSummary = findViewById(R.id.tvSummary)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            WorkoutItemDialog().show(supportFragmentManager, "TAG_WORKOUT_CREATE")
        }

        initRecyclerView()
    }

    private fun initRecyclerView() {
        Thread {
            val items = AppDatabase.getInstance(this).workoutDao().findAllItems()
            runOnUiThread {
                adapter = WorkoutAdapter(this, items) {
                    updateUiState()
                }
                recyclerWorkouts.layoutManager = LinearLayoutManager(this)
                recyclerWorkouts.adapter = adapter

                val callback = WorkoutTouchHelperCallback(adapter)
                val touchHelper = ItemTouchHelper(callback)
                touchHelper.attachToRecyclerView(recyclerWorkouts)

                updateUiState()
            }
        }.start()
    }

    private fun updateUiState() {
        val total = adapter.itemCount
        val completed = adapter.getCompletedCount()
        tvSummary.text = "Összes gyakorlat: $total  |  Teljesítve: $completed"
        tvEmptyState.visibility = if (total == 0) View.VISIBLE else View.GONE
    }

    fun showEditItemDialog(itemToEdit: WorkoutItem) {
        val editDialog = WorkoutItemDialog()
        val bundle = Bundle()
        bundle.putSerializable(KEY_ITEM_TO_EDIT, itemToEdit)
        editDialog.arguments = bundle
        editDialog.show(supportFragmentManager, "TAG_WORKOUT_EDIT")
    }

    override fun workoutItemCreated(item: WorkoutItem) {
        Thread {
            val newId = AppDatabase.getInstance(this).workoutDao().insertItem(item)
            item.id = newId
            runOnUiThread {
                adapter.addItem(item)
            }
        }.start()
    }

    override fun workoutItemUpdated(item: WorkoutItem) {
        Thread {
            AppDatabase.getInstance(this).workoutDao().updateItem(item)
            runOnUiThread {
                adapter.updateItem(item)
            }
        }.start()
    }
}