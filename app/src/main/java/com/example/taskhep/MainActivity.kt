package com.example.taskhep

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TaskAdapter
    private lateinit var viewModel: TaskViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        // Cyberpunk style is dark by default
        if (AppCompatDelegate.getDefaultNightMode() != AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[TaskViewModel::class.java]

        val root = findViewById<ConstraintLayout>(R.id.rootMain)
        val rvTasks: RecyclerView = findViewById(R.id.rvTasks)
        val fabAddTask: ExtendedFloatingActionButton = findViewById(R.id.fabAddTask)

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(0, statusBars.top, 0, 0)
            insets
        }

        adapter = TaskAdapter { task ->
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra("task_id", task.id)
            intent.putExtra("task_title", task.title)
            intent.putExtra("task_description", task.description)
            startActivity(intent)
        }

        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = adapter

        viewModel.tasks.observe(this, Observer { tasks ->
            adapter.submitList(tasks)
        })

        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            private val deletePaint = Paint().apply {
                color = Color.parseColor("#FF007F") // Neon Pink
                isAntiAlias = true
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val taskToDelete = adapter.getItemAt(position)

                val builder = AlertDialog.Builder(this@MainActivity, R.style.Theme_TaskAIHelp)
                    .setTitle("Delete task?")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.deleteTask(taskToDelete)
                    }
                    .setNegativeButton("Cancel") { _, _ ->
                        adapter.notifyItemChanged(position)
                    }
                    .setOnCancelListener {
                        adapter.notifyItemChanged(position)
                    }

                val dialog = builder.create()
                dialog.show()
                
                val accent = ContextCompat.getColor(this@MainActivity, R.color.neon_blue)
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(accent)
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.GRAY)
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView

                if (dX < 0) {
                    val density = recyclerView.resources.displayMetrics.density
                    val cornerRadius = 24f * density

                    val left = itemView.right.toFloat() + dX
                    val right = itemView.right.toFloat()
                    val top = itemView.top.toFloat() + 8f * density
                    val bottom = itemView.bottom.toFloat() - 8f * density

                    val background = RectF(left, top, right, bottom)
                    c.drawRoundRect(background, cornerRadius, cornerRadius, deletePaint)

                    val deleteIcon = ContextCompat.getDrawable(
                        this@MainActivity,
                        android.R.drawable.ic_menu_delete
                    )

                    deleteIcon?.let { icon ->
                        icon.setTint(Color.WHITE)
                        val iconMargin = (bottom - top - icon.intrinsicHeight) / 2
                        val iconTop = top + iconMargin
                        val iconBottom = iconTop + icon.intrinsicHeight
                        val iconRight = right - 24f * density
                        val iconLeft = iconRight - icon.intrinsicWidth

                        icon.setBounds(iconLeft.toInt(), iconTop.toInt(), iconRight.toInt(), iconBottom.toInt())
                        icon.draw(c)
                    }
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        })

        itemTouchHelper.attachToRecyclerView(rvTasks)

        fabAddTask.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            startActivity(intent)
        }

        applyAccentColor()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadTasks()
        applyAccentColor()
    }

    private fun applyAccentColor() {
        val accent = ContextCompat.getColor(this, R.color.neon_blue)
        val tvAppTitle: TextView = findViewById(R.id.tvAppTitle)
        val fabAddTask: ExtendedFloatingActionButton = findViewById(R.id.fabAddTask)

        tvAppTitle.setTextColor(accent)
        fabAddTask.backgroundTintList = ColorStateList.valueOf(accent)

        if (::adapter.isInitialized) {
            adapter.notifyDataSetChanged()
        }
    }
}
