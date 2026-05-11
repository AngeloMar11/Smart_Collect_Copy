package com.collection_app.ui.collections

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.collection_app.R
import com.collection_app.databinding.DialogNotaCreditoBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CreditNoteDialog(
    private val currentPct: Int?,
    private val onSelected: (Int?) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: DialogNotaCreditoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogNotaCreditoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Match standard bottom sheet background style
        view.background = requireContext().getDrawable(R.drawable.bg_bottom_sheet)

        // Set initial selection
        when (currentPct) {
            5 -> binding.rb5.isChecked = true
            10 -> binding.rb10.isChecked = true
            15 -> binding.rb15.isChecked = true
        }

        binding.btnCancelarNC.setOnClickListener {
            dismiss()
        }

        binding.btnAceptarNC.setOnClickListener {
            val selectedPct = when {
                binding.rb5.isChecked -> 5
                binding.rb10.isChecked -> 10
                binding.rb15.isChecked -> 15
                else -> null
            }
            onSelected(selectedPct)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
