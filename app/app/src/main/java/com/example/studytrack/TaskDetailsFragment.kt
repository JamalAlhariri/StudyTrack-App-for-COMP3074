package com.example.studytrack

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import java.time.LocalDate

class TaskDetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_task_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity() as MainActivity
        val taskId = arguments?.getInt("taskId") ?: -1
        val task = TaskStore.getTask(taskId)

        if (task == null) {
            Toast.makeText(requireContext(), "Task not found", Toast.LENGTH_SHORT).show()
            activity.showTaskList()
            return
        }

        val title = view.findViewById<TextInputEditText>(R.id.editDetailTitle)
        val course = view.findViewById<TextInputEditText>(R.id.editDetailCourse)
        val dueDate = view.findViewById<TextInputEditText>(R.id.editDetailDueDate)
        val notes = view.findViewById<TextInputEditText>(R.id.editDetailNotes)
        val priority = view.findViewById<Spinner>(R.id.spinnerDetailPriority)
        val completed = view.findViewById<CheckBox>(R.id.checkDetailCompleted)

        val priorities = listOf("Low", "Medium", "High")
        priority.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            priorities
        )

        title.setText(task.title)
        course.setText(task.course)
        dueDate.setText(task.dueDate)
        notes.setText(task.notes)
        priority.setSelection(priorities.indexOf(task.priority).coerceAtLeast(0))
        completed.isChecked = task.completed

        dueDate.setOnClickListener {
            val today = LocalDate.now()
            val selectedDate = try {
                LocalDate.parse(dueDate.text.toString())
            } catch (_: Exception) {
                today
            }
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    dueDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
                },
                selectedDate.year,
                selectedDate.monthValue - 1,
                selectedDate.dayOfMonth
            ).show()
        }

        view.findViewById<View>(R.id.btnUpdate).setOnClickListener {
            val newTitle = title.text.toString().trim()
            val newCourse = course.text.toString().trim()
            val newDate = dueDate.text.toString().trim()

            if (newTitle.isEmpty() || newCourse.isEmpty()) {
                Toast.makeText(requireContext(), "Enter a title and course", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            try {
                LocalDate.parse(newDate)
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Choose a valid due date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            task.title = newTitle
            task.course = newCourse
            task.dueDate = newDate
            task.notes = notes.text.toString().trim()
            task.priority = priority.selectedItem.toString()
            task.completed = completed.isChecked
            TaskStore.updateTask(task)

            Toast.makeText(requireContext(), "Task updated", Toast.LENGTH_SHORT).show()
            activity.showTaskList()
        }

        view.findViewById<View>(R.id.btnDelete).setOnClickListener {
            TaskStore.deleteTask(task.id)
            Toast.makeText(requireContext(), "Task deleted", Toast.LENGTH_SHORT).show()
            activity.showTaskList()
        }

        view.findViewById<View>(R.id.btnBackToTasks).setOnClickListener {
            activity.showTaskList()
        }
    }
}
