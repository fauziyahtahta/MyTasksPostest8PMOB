package com.fauziyah.postest8pmobile

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.fauziyah.postest8pmobile.databinding.ActivityMainBinding
import com.fauziyah.postest8pmobile.databinding.DialogAddTaskBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseReference
    private lateinit var taskList: ArrayList<Task>
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("tasks")
        taskList = arrayListOf()

        setupRecyclerView()
        fetchData()

        binding.fabAdd.setOnClickListener {
            showTaskDialog(null)
        }
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(taskList,
            onEdit = { task -> showTaskDialog(task) },
            onDelete = { task -> deleteTask(task) },
            onCheck = { task -> updateTask(task, false) }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun showTaskDialog(task: Task?) {
        val dialogBinding = DialogAddTaskBinding.inflate(LayoutInflater.from(this))
        val builder = AlertDialog.Builder(this).setView(dialogBinding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        if (task != null) {
            dialogBinding.tvDialogTitle.text = "Edit Tugas"
            dialogBinding.etTitle.setText(task.title)
            dialogBinding.etDesc.setText(task.description)
            dialogBinding.etDate.setText(task.date)
        }


        dialogBinding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(this, { _, year, month, day ->
                val selectedDate = "$day/${month + 1}/$year"
                dialogBinding.etDate.setText(selectedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
            datePicker.show()
        }

        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.etTitle.text.toString()
            val desc = dialogBinding.etDesc.text.toString()
            val date = dialogBinding.etDate.text.toString()

            if (title.isNotEmpty() && date.isNotEmpty()) {
                if (task == null) {
                    val newId = database.push().key
                    val newTask = Task(newId, title, desc, date, false)
                    database.child(newId!!).setValue(newTask)
                    Toast.makeText(this, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                } else {
                    val updatedTask = Task(task.id, title, desc, date, task.isCompleted)
                    updateTask(updatedTask, true)
                }
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Judul & Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
            }
        }
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun fetchData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskList.clear()
                if (snapshot.exists()) {
                    for (taskSnap in snapshot.children) {
                        val task = taskSnap.getValue(Task::class.java)
                        task?.let { taskList.add(it) }
                    }
                    binding.rvTasks.visibility = View.VISIBLE
                    binding.layoutEmpty.visibility = View.GONE
                } else {
                    binding.rvTasks.visibility = View.GONE
                    binding.layoutEmpty.visibility = View.VISIBLE
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Gagal ambil data", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateTask(task: Task, showToast: Boolean) {
        if (task.id != null) {
            database.child(task.id).setValue(task).addOnSuccessListener {
                if (showToast) Toast.makeText(this, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteTask(task: Task) {
        if (task.id != null) {
            database.child(task.id).removeValue().addOnSuccessListener {
                Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
            }
        }
    }
}