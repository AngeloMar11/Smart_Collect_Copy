package com.collection_app.ui.jmccobros.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.collection_app.databinding.DialogMonedaPagoBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class JMCCobroPaymentCurrencyBottomSheet : BottomSheetDialogFragment() {

    var onCurrencySelected: ((String) -> Unit)? = null

    private var _binding: DialogMonedaPagoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogMonedaPagoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCancelar.setOnClickListener {
            dismiss()
        }

        binding.btnContinuar.setOnClickListener {
            val checkedId = binding.rgMonedas.checkedRadioButtonId
            if (checkedId != -1) {
                val currency = when (checkedId) {
                    binding.rbArs.id -> "ARS"
                    binding.rbPen.id -> "PEN"
                    binding.rbCop.id -> "COP"
                    binding.rbUsd.id -> "USD"
                    else -> ""
                }
                Toast.makeText(requireContext(), "Moneda seleccionada: $currency", Toast.LENGTH_SHORT).show()
                onCurrencySelected?.invoke(currency)
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Por favor, seleccione una moneda", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
