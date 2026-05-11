package com.collection_app.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.R
import com.collection_app.data.model.Task
import com.collection_app.databinding.FragmentDashboardBinding
import com.collection_app.ui.common.UiState
import com.collection_app.utils.ThemePreferenceManager
import com.collection_app.utils.showToast
import com.collection_app.utils.toCurrency
import kotlinx.coroutines.launch

/**
 * Fragmento principal del dashboard.
 * Muestra el resumen financiero del día y la lista de actividades pendientes.
 */
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeState()
        updateThemeToggleIcon()
    }

    /**
     * Configura el RecyclerView de actividades.
     */
    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter { task ->
            handleTaskClick(task)
        }
        binding.rvActividades.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(false)
        }
    }

    /**
     * Configura listeners de componentes interactivos.
     */
    private fun setupListeners() {
        binding.tvVerHistorial.setOnClickListener {
            requireContext().showToast(getString(R.string.placeholder_proximamente))
        }

        binding.ivAvatar.setOnClickListener {
            // Mostrar Menú Contextual
            val bottomSheet = ProfileMenuBottomSheet()
            bottomSheet.show(childFragmentManager, "ProfileMenu")
        }

        // Theme Toggle
        binding.ivThemeToggle.setOnClickListener {
            toggleTheme()
        }
    }

    /**
     * Alterna entre tema oscuro y claro y persiste la preferencia.
     */
    private fun toggleTheme() {
        val isCurrentlyNight = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        val newMode = if (isCurrentlyNight) AppCompatDelegate.MODE_NIGHT_NO
                      else AppCompatDelegate.MODE_NIGHT_YES
        ThemePreferenceManager.saveNightMode(requireContext(), newMode == AppCompatDelegate.MODE_NIGHT_YES)
        AppCompatDelegate.setDefaultNightMode(newMode)
        updateThemeToggleIcon()
    }

    /**
     * Actualiza el ícono del toggle según el tema actual.
     */
    private fun updateThemeToggleIcon() {
        val currentMode = AppCompatDelegate.getDefaultNightMode()
        if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.ivThemeToggle.setImageResource(R.drawable.ic_sun)
        } else {
            binding.ivThemeToggle.setImageResource(R.drawable.ic_moon)
        }
    }

    /**
     * Observa los estados del ViewModel.
     */
    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observar actividades
                launch {
                    viewModel.tasksState.collect { state ->
                        when (state) {
                            is UiState.Loading -> showLoading()
                            is UiState.Success -> showTasks(state.data)
                            is UiState.Error -> showError(state.message)
                        }
                    }
                }

                // Observar resumen financiero
                launch {
                    viewModel.summaryState.collect { summary ->
                        updateSummary(summary)
                    }
                }
            }
        }
    }

    /**
     * Muestra el indicador de carga.
     */
    private fun showLoading() {
        binding.apply {
            progressBar.visibility = View.VISIBLE
            rvActividades.visibility = View.GONE
            tvEmptyActividades.visibility = View.GONE
        }
    }

    /**
     * Muestra la lista de tareas o estado vacío.
     */
    private fun showTasks(tasks: List<Task>) {
        binding.apply {
            progressBar.visibility = View.GONE

            if (tasks.isEmpty()) {
                rvActividades.visibility = View.GONE
                tvEmptyActividades.visibility = View.VISIBLE
            } else {
                rvActividades.visibility = View.VISIBLE
                tvEmptyActividades.visibility = View.GONE
                taskAdapter.submitList(tasks)
            }
        }
    }

    /**
     * Muestra un error con Toast.
     */
    private fun showError(message: String) {
        binding.apply {
            progressBar.visibility = View.GONE
        }
        requireContext().showToast(message)
    }

    /**
     * Actualiza la card de resumen financiero con los datos del día.
     */
    private fun updateSummary(summary: DaySummary) {
        binding.apply {
            tvMetaValue.text = summary.dayTarget.toCurrency()
            tvRecaudadoValue.text = summary.collected.toCurrency()
            tvCompletado.text = getString(R.string.dashboard_completado_format, summary.percentage)
            tvFaltan.text = getString(R.string.dashboard_faltan_format, summary.remaining.toCurrency())

            // Animar barra de progreso (usando el componente de Material 3)
            viewProgressIndicator.setProgressCompat(summary.percentage, true)
        }
    }

    /**
     * Maneja el click en una tarea.
     */
    private fun handleTaskClick(task: Task) {
        requireContext().showToast("${task.name} - ${task.amount.toCurrency()}")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
