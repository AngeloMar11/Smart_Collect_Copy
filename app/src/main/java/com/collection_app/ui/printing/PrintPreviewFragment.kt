package com.collection_app.ui.printing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.collection_app.databinding.FragmentVistaPreviaImpresionBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class PrintPreviewFragment : Fragment() {

    private var _binding: FragmentVistaPreviaImpresionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PrintPreviewViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVistaPreviaImpresionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val dfGs = NumberFormat.getNumberInstance(Locale.GERMANY) // Using Germany to force dot thousands separator
        val dfUsd = NumberFormat.getNumberInstance(Locale.US) // Using US to force dot decimal
        dfUsd.minimumFractionDigits = 2

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvVpFechaEmision.text = state.issueDate
                    binding.tvVpCobrador.text = state.collector
                    binding.tvVpCantidad.text = state.quantity.toString()
                    binding.tvVpEfGs.text = dfGs.format(state.cashGs)
                    binding.tvVpEfUsd.text = dfUsd.format(state.cashUsd)
                    binding.tvVpCantChqs.text = state.checkCount.toString()
                    binding.tvVpAlDia.text = state.upToDate.toString()
                    binding.tvVpDif.text = state.difference.toString()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
