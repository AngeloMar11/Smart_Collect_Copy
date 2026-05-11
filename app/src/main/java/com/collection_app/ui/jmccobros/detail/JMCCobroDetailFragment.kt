package com.collection_app.ui.jmccobros.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.R
import com.collection_app.databinding.FragmentJmcCobroDetalleBinding
import com.collection_app.ui.common.UiState
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class JMCCobroDetailFragment : Fragment() {

    private var _binding: FragmentJmcCobroDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JMCCobroDetailViewModel by viewModels()
    private lateinit var adapter: JMCCobroCollectionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJmcCobroDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        adapter = JMCCobroCollectionAdapter { item ->
            if (item.amounts.size == 1) {
                findNavController().navigate(R.id.action_nav_jmc_cobro_detalle_to_nav_cobros)
            } else {
                val bottomSheet = JMCCobroPaymentCurrencyBottomSheet()
                bottomSheet.onCurrencySelected = { _ ->
                    findNavController().navigate(R.id.action_nav_jmc_cobro_detalle_to_nav_cobros)
                }
                bottomSheet.show(parentFragmentManager, "JMCCobroPaymentCurrencyBottomSheet")
            }
        }
        binding.rvCobranza.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCobranza.adapter = adapter
        binding.rvCobranza.isNestedScrollingEnabled = false
    }

    private fun setupListeners() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.llTabFicha.visibility = View.VISIBLE
                        binding.llTabGestion.visibility = View.GONE
                    }
                    1 -> {
                        binding.llTabFicha.visibility = View.GONE
                        binding.llTabGestion.visibility = View.VISIBLE
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    binding.btnParticular.id -> {
                        binding.cvParticular.visibility = View.VISIBLE
                        binding.cvLaboral.visibility = View.GONE
                    }
                    binding.btnLaboral.id -> {
                        binding.cvParticular.visibility = View.GONE
                        binding.cvLaboral.visibility = View.VISIBLE
                    }
                }
            }
        }

        binding.btnGuardarGestion.setOnClickListener {
            val resultado = binding.spinnerResultado.text.toString()
            if (resultado.isNotEmpty()) {
                showToast("Gestión guardada exitosamente ($resultado)")
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(0))
            } else {
                showToast("Por favor, seleccione un resultado")
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.collectionsState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {}
                        is UiState.Success -> {
                            adapter.submitList(state.data)
                        }
                        is UiState.Error -> {
                            showToast(state.message)
                        }
                    }
                }
            }
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
