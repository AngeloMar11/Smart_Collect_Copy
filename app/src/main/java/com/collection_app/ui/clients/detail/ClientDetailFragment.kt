package com.collection_app.ui.clients.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.tabs.TabLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.R
import com.collection_app.databinding.FragmentClienteDetalleBinding
import com.collection_app.ui.common.UiState
import kotlinx.coroutines.launch

class ClientDetailFragment : Fragment() {

    private var _binding: FragmentClienteDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClientDetailViewModel by viewModels()
    private lateinit var adapter: CollectionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClienteDetalleBinding.inflate(inflater, container, false)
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
        adapter = CollectionAdapter { item ->
            if (item.amounts.size == 1) {
                // Only one divisa, go straight to Facturas
                findNavController().navigate(R.id.action_nav_cliente_detalle_to_nav_cobros)
            } else {
                // Multiple divisas, ask user first
                val bottomSheet = PaymentCurrencyBottomSheet()
                bottomSheet.onCurrencySelected = { _ ->
                    findNavController().navigate(R.id.action_nav_cliente_detalle_to_nav_cobros)
                }
                bottomSheet.show(parentFragmentManager, "PaymentCurrencyBottomSheet")
            }
        }
        binding.rvCobranza.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCobranza.adapter = adapter
        // Para que el scroll del RecyclerView funcione suavemente dentro del ScrollView
        binding.rvCobranza.isNestedScrollingEnabled = false
    }

    private fun setupListeners() {
        // Tabs Ficha / Gestión
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> { // Ficha
                        binding.llTabFicha.visibility = View.VISIBLE
                        binding.llTabGestion.visibility = View.GONE
                    }
                    1 -> { // Gestión
                        binding.llTabFicha.visibility = View.GONE
                        binding.llTabGestion.visibility = View.VISIBLE
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Toggle Particular / Laboral
        binding.toggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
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

        // Botón Guardar Gestión
        binding.btnGuardarGestion.setOnClickListener {
            val resultado = binding.spinnerResultado.text.toString()

            if (resultado.isNotEmpty()) {
                showToast("Gestión guardada exitosamente ($resultado)")
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(0)) // Volver a Ficha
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
                        is UiState.Loading -> {
                            // Opcional: mostrar un shimmer o loader
                        }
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
