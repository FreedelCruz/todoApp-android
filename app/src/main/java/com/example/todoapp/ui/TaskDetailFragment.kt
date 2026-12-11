package com.example.todoapp.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.todoapp.R
import com.example.todoapp.databinding.FragmentTaskDetailBinding
import com.example.todoapp.model.TaskStatus
import com.example.todoapp.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private var taskId: String? = null

    companion object {
        private const val ARG_TASK_ID = "arg_task_id"

        fun newInstance(taskId: String): TaskDetailFragment {
            val fragment = TaskDetailFragment()
            val args = Bundle()
            args.putString(ARG_TASK_ID, taskId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = arguments?.getString(ARG_TASK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        observeTask()
    }

    private fun observeTask() {
        val currentTaskId = taskId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.tasks.collect { tasks ->
                    val task = tasks.find { it.id == currentTaskId }
                    if (task != null) {
                        binding.tvDetailTitle.text = task.title
                        binding.tvDetailDate.text = task.endDate
                        binding.tvDetailDescription.text = task.description

                        binding.tvDetailStatusBadge.text = task.status.label
                        when (task.status) {
                            TaskStatus.DONE -> {
                                binding.tvDetailStatusBadge.setBackgroundColor(Color.parseColor("#C8E6C9"))
                                binding.tvDetailStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
                            }
                            TaskStatus.IN_PROGRESS -> {
                                binding.tvDetailStatusBadge.setBackgroundColor(Color.parseColor("#FFF9C4"))
                                binding.tvDetailStatusBadge.setTextColor(Color.parseColor("#F57F17"))
                            }
                            TaskStatus.TODO -> {
                                binding.tvDetailStatusBadge.setBackgroundColor(Color.parseColor("#FFCDD2"))
                                binding.tvDetailStatusBadge.setTextColor(Color.parseColor("#C62828"))
                            }
                        }

                        binding.btnDetailDelete.setOnClickListener {
                            viewModel.deleteTask(task.id)
                            parentFragmentManager.popBackStack()
                        }

                        binding.btnToggleStatus.setOnClickListener {
                            val nextStatus = when (task.status) {
                                TaskStatus.TODO -> TaskStatus.IN_PROGRESS
                                TaskStatus.IN_PROGRESS -> TaskStatus.DONE
                                TaskStatus.DONE -> TaskStatus.TODO
                            }
                            viewModel.updateTaskStatus(task.id, nextStatus)
                        }

                        binding.btnEditTask.setOnClickListener {
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, AddTaskFragment.newInstance(task.id))
                                .addToBackStack(null)
                                .commit()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
