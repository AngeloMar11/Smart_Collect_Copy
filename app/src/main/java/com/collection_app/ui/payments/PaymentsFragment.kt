package com.collection_app.ui.payments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.R
import com.collection_app.databinding.FragmentPagosBinding
import com.collection_app.databinding.LayoutPagoChequeBinding
import com.collection_app.databinding.LayoutPagoEfectivoBinding
import com.collection_app.utils.toCurrency
import com.collection_app.utils.toCurrencyWithSpace
import kotlinx.coroutines.launch

class PaymentsFragment : Fragment() {

    private var _binding: FragmentPagosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPagosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // The safe args would pass the total from the previous screen. Currently mocked to 4125.00
        viewModel.initTotal(4125.00)

        // Top Bar
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // Dropdown AutoComplete Setup
        val methods = arrayOf(
            getString(R.string.pagos_medio_efectivo),
            getString(R.string.pagos_medio_cheque),
            getString(R.string.pagos_medio_transferencia)
        )
        val dropdownAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, methods)
        binding.acMedioPago.setAdapter(dropdownAdapter)

        binding.acMedioPago.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> viewModel.selectPaymentMethod(PaymentMethodType.Efectivo)
                1 -> viewModel.selectPaymentMethod(PaymentMethodType.Cheque)
                2 -> viewModel.selectPaymentMethod(PaymentMethodType.Transferencia)
            }
            binding.acMedioPago.setText(getString(R.string.pagos_seleccione_placeholder), false)
        }

        // Recycler View Setup
        val adapter = AddedPaymentAdapter(
            onEditClick = { payment ->
                Toast.makeText(requireContext(), "Editando pago...", Toast.LENGTH_SHORT).show()
                viewModel.deletePayment(payment.id)
                viewModel.selectPaymentMethod(payment.type)
            },
            onDeleteClick = { id ->
                viewModel.deletePayment(id)
            }
        )
        binding.rvPagosAgregados.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPagosAgregados.adapter = adapter

        // Observers
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    viewModel.totalDue.collect { total ->
                        binding.tvTotalGranDolares.text = total.toCurrencyWithSpace()
                    }
                }

                launch {
                    viewModel.remainingBalance.collect { balance ->
                        if (balance > 0) {
                            binding.llSaldoRestante.visibility = View.VISIBLE
                            binding.btnConfirmarPago.visibility = View.GONE
                            binding.tvSaldoRestanteValue.text = "${balance.toCurrency()} USD"
                        } else {
                            binding.llSaldoRestante.visibility = View.GONE
                            binding.btnConfirmarPago.visibility = View.VISIBLE
                        }
                    }
                }

                launch {
                    viewModel.addedPayments.collect { list ->
                        adapter.submitList(list)
                        if (list.isEmpty()) {
                            binding.tvEmptyState.visibility = View.VISIBLE
                            binding.rvPagosAgregados.visibility = View.GONE
                        } else {
                            binding.tvEmptyState.visibility = View.GONE
                            binding.rvPagosAgregados.visibility = View.VISIBLE
                        }
                    }
                }

                launch {
                    viewModel.selectedPaymentMethod.collect { type ->
                        inflateFormLayout(type)
                    }
                }
            }
        }

        binding.btnConfirmarPago.setOnClickListener {
            findNavController().navigate(R.id.action_nav_pagos_to_nav_reporte)
        }
    }

    private fun inflateFormLayout(type: PaymentMethodType?) {
        binding.flFormContainer.removeAllViews()
        when (type) {
            is PaymentMethodType.Efectivo -> {
                val formBinding = LayoutPagoEfectivoBinding.inflate(layoutInflater, binding.flFormContainer, true)
                formBinding.etEfectivoMonto.setText(viewModel.remainingBalance.value.toString())

                formBinding.btnTrash.setOnClickListener { viewModel.selectPaymentMethod(null) }
                formBinding.btnAgregarEfectivo.setOnClickListener {
                    val m = formBinding.etEfectivoMonto.text.toString().toDoubleOrNull() ?: 0.0
                    if (m > 0) {
                        viewModel.addPayment(AddedPayment(type = PaymentMethodType.Efectivo, amount = m))
                    } else formBinding.etEfectivoMonto.error = "Monto inválido"
                }
            }
            is PaymentMethodType.Cheque -> {
                val formBinding = LayoutPagoChequeBinding.inflate(layoutInflater, binding.flFormContainer, true)
                formBinding.etChequeMonto.setText(viewModel.remainingBalance.value.toString())

                formBinding.btnTrashCheque.setOnClickListener { viewModel.selectPaymentMethod(null) }
                formBinding.btnAgregarCheque.setOnClickListener {
                    val m = formBinding.etChequeMonto.text.toString().toDoubleOrNull() ?: 0.0
                    if (m > 0) {
                        viewModel.addPayment(
                            AddedPayment(
                                type = PaymentMethodType.Cheque,
                                amount = m,
                                bank = formBinding.etChequeBanco.text.toString(),
                                checkNumber = formBinding.etChequeNumero.text.toString()
                            )
                        )
                    } else formBinding.etChequeMonto.error = "Monto inválido"
                }
            }
            is PaymentMethodType.Transferencia -> {
                // PENDIENTE: Formulario de transferencia bancaria no implementado.
                // Decisión intencional: se avisa al usuario y se limpia la selección.
                Toast.makeText(requireContext(), "Formulario de transferencia en desarrollo.", Toast.LENGTH_SHORT).show()
                viewModel.selectPaymentMethod(null)
            }
            else -> {
                // null means no selection
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
