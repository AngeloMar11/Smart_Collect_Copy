package com.collection_app.ui.printing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.collection_app.R
import com.collection_app.databinding.FragmentImpresionesBinding
import kotlinx.coroutines.launch

class PrintingFragment : Fragment() {

    private var _binding: FragmentImpresionesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PrintingViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImpresionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // Dropdown setup
        val documentOptions = listOf(
            getString(R.string.impresiones_opc_resumen),
            getString(R.string.impresiones_opc_reimpresion),
            getString(R.string.impresiones_opc_nota_credito)
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, documentOptions)
        binding.acTipoDocumento.setAdapter(adapter)

        binding.acTipoDocumento.setOnItemClickListener { _, _, position, _ ->
            viewModel.setDocumentType(documentOptions[position])
        }

        // Interactividad del Campo de Fecha
        binding.etFechaGestion.isFocusable = false
        binding.etFechaGestion.isClickable = true
        binding.etFechaGestion.setOnClickListener {
            val datePicker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar fecha")
                .setSelection(com.google.android.material.datepicker.MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val formatter = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                // UTC is required because the picker selection is in UTC
                formatter.timeZone = java.util.TimeZone.getTimeZone("UTC")
                viewModel.setDate(formatter.format(java.util.Date(selection)))
            }
            datePicker.show(childFragmentManager, "DATE_PICKER")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.selectedDate.collect { date ->
                        binding.etFechaGestion.setText(date)
                    }
                }
            }
        }

        // Navigation
        val navigateToPreview = View.OnClickListener {
            findNavController().navigate(R.id.action_nav_impresiones_to_nav_vista_previa)
        }

        binding.btnImprimir.setOnClickListener(navigateToPreview)
        binding.btnImprimirDocumento.setOnClickListener(navigateToPreview)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
