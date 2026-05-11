package com.collection_app.ui.collections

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.R
import com.collection_app.databinding.FragmentPagoFacturasBinding
import com.collection_app.utils.toCurrencyWithSpace
import kotlinx.coroutines.launch

class InvoicePaymentFragment : Fragment() {

    private var _binding: FragmentPagoFacturasBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InvoicePaymentViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPagoFacturasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.tvHeaderListado.text = "LISTADO DE FACTURAS DE\nDISTRIBUIDORA CÓNDOR S.A."

        val adapter = InvoiceAdapter(
            onCheckChanged = { id, isChecked ->
                viewModel.toggleCheck(id, isChecked)
            },
            onEditClick = { id ->
                viewModel.setEditing(id, true)
            },
            onCancelEdit = { id ->
                viewModel.setEditing(id, false)
            },
            onSaveEdit = { id, amount, interest, ncPct ->
                viewModel.saveEdits(id, amount, interest, ncPct)
            },
            onCreditNoteClick = { id, currentPct ->
                val dialog = CreditNoteDialog(currentPct) { newPct ->
                    viewModel.setCreditNote(id, newPct)
                }
                dialog.show(parentFragmentManager, "CreditNoteDialog")
            }
        )

        binding.rvFacturas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFacturas.adapter = adapter
        binding.rvFacturas.itemAnimator = null // Evitar parpadeo en actualizaciones

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.invoices.collect { invoices ->
                        adapter.submitList(invoices)
                    }
                }
                launch {
                    viewModel.totalDue.collect { total ->
                        binding.tvBottomTotal.text = total.toCurrencyWithSpace()
                    }
                }
            }
        }

        binding.btnPagar.setOnClickListener {
            findNavController().navigate(R.id.action_nav_cobros_to_nav_pagos)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
