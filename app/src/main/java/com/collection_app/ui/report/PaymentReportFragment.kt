package com.collection_app.ui.report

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
import com.collection_app.R
import com.collection_app.databinding.FragmentReportePagoBinding
import com.collection_app.databinding.ItemReporteFacturaBinding
import com.collection_app.databinding.ItemReportePagoDetalleBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class PaymentReportFragment : Fragment() {

    private var _binding: FragmentReportePagoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentReportViewModel by viewModels()
    // Formatting as PYG based on mockup
    private val format = NumberFormat.getNumberInstance(Locale.US)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportePagoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            // Disabled natively to force using bottom actions
        }
        binding.toolbar.menu.clear() // Remove generic print icon to force the new bottom button

        // Initially disable actions
        binding.btnFinalAtras.isEnabled = false
        binding.btnFinalImprimir.isEnabled = false

        binding.signatureView.onSignatureChanged = { isSigned ->
            binding.btnFinalAtras.isEnabled = isSigned
            binding.btnFinalImprimir.isEnabled = isSigned
        }

        binding.btnLimpiarFirma.setOnClickListener {
            binding.signatureView.clearSignature()
        }

        val navigateToMenu = View.OnClickListener {
            // Returns to Dashboard directly clearing back stack
            findNavController().popBackStack(R.id.nav_tareas, false)
        }

        binding.btnFinalAtras.setOnClickListener(navigateToMenu)
        binding.btnFinalImprimir.setOnClickListener(navigateToMenu)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    viewModel.totalPaid.collect { total ->
                        binding.tvReporteTotal.text = "${format.format(total)} PYG"
                    }
                }

                launch {
                    viewModel.paidInvoices.collect { invoices ->
                        binding.llFacturasContainer.removeAllViews()
                        for (invoice in invoices) {
                            val rowBinding = ItemReporteFacturaBinding.inflate(layoutInflater, binding.llFacturasContainer, true)
                            rowBinding.tvFacturaNro.text = invoice.invoiceNumber
                            rowBinding.tvFacturaCuota.text = invoice.installment
                            rowBinding.tvFacturaVto.text = invoice.dueDate
                            rowBinding.tvFacturaImporte.text = format.format(invoice.amount)
                        }
                    }
                }

                launch {
                    viewModel.paymentDetails.collect { payments ->
                        binding.llPagosContainer.removeAllViews()
                        for (payment in payments) {
                            val rowBinding = ItemReportePagoDetalleBinding.inflate(layoutInflater, binding.llPagosContainer, true)
                            rowBinding.tvFormaPago.text = payment.paymentMethod
                            rowBinding.tvMontoPago.text = "${format.format(payment.amount)} PYG"

                            if (payment.isCheque) {
                                rowBinding.llChequeDetalles.visibility = View.VISIBLE
                                rowBinding.tvNroCheque.text = payment.checkNumber ?: ""
                                rowBinding.tvFechaEmision.text = payment.issueDate ?: ""
                            } else {
                                rowBinding.llChequeDetalles.visibility = View.GONE
                            }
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
