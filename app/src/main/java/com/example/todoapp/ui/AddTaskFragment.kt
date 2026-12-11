package com.example.todoapp.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.todoapp.databinding.FragmentAddTaskBinding
import com.example.todoapp.model.Task
import com.example.todoapp.model.TaskStatus
import com.example.todoapp.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskFragment : Fragment() {

    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private var taskIdToEdit: String? = null
    private val calendar: Calendar = Calendar.getInstance()

    companion object {
        private const val ARG_TASK_ID = "arg_task_id_edit"

        fun newInstance(taskId: String?): AddTaskFragment {
            val fragment = AddTaskFragment()
            val args = Bundle()
            args.putString(ARG_TASK_ID, taskId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskIdToEdit = arguments?.getString(ARG_TASK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinner()
        setupDatePicker()
        setupListeners()
        loadTaskIfEditing()
    }

    private fun setupSpinner() {
        val statuses = TaskStatus.entries.map { it.label }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatus.adapter = adapter
    }

    private fun setupDatePicker() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            TimePickerDialog(requireContext(), { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                updateDateInLabel()
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }

        val openPicker = {
            DatePickerDialog(
                requireContext(),
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etEndDate.setOnClickListener { openPicker() }
        binding.ivDatePicker.setOnClickListener { openPicker() }
    }

    private fun updateDateInLabel() {
        val sdf = SimpleDateFormat("dd MMM 'à' HH'h'mm", Locale.FRENCH)
        binding.etEndDate.setText(sdf.format(calendar.time))
    }

    private fun setupListeners() {
        binding.btnBackAdd.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSaveTask.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val endDate = binding.etEndDate.text.toString().trim()
            val selectedStatusLabel = binding.spStatus.selectedItem as String
            val status = TaskStatus.fromLabel(selectedStatusLabel)

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Veuillez saisir un titre", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (endDate.isEmpty()) {
                Toast.makeText(requireContext(), "Veuillez sélectionner une date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentTaskId = taskIdToEdit
            if (currentTaskId != null) {
                val updatedTask = Task(
                    id = currentTaskId,
                    title = title,
                    description = description,
                    endDate = endDate,
                    status = status
                )
                viewModel.updateTask(updatedTask)
            } else {
                viewModel.addTask(title, description, endDate, status)
            }

            parentFragmentManager.popBackStack()
        }
    }

    private fun loadTaskIfEditing() {
        val id = taskIdToEdit ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val task = viewModel.getTaskById(id) ?: return@launch
            binding.etTitle.setText(task.title)
            binding.etDescription.setText(task.description)
            binding.etEndDate.setText(task.endDate)

            val statusIndex = TaskStatus.entries.indexOf(task.status)
            if (statusIndex >= 0) {
                binding.spStatus.setSelection(statusIndex)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
