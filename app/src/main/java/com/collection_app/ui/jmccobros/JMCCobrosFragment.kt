package com.collection_app.ui.jmccobros

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.R
import com.collection_app.databinding.FragmentJmcCobrosBinding
import com.collection_app.ui.common.UiState
import com.collection_app.utils.showToast
import kotlinx.coroutines.launch

class JMCCobrosFragment : Fragment() {

    private var _binding: FragmentJmcCobrosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JMCCobrosViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJmcCobrosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = JMCCobroAdapter(
            jmcCobros = emptyList(),
            onViewDetailClick = {
                findNavController().navigate(R.id.action_nav_jmc_cobros_to_nav_jmc_cobro_detalle)
            },
            onCallClick = { item ->
                if (item.phone.isNotBlank()) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}"))
                    startActivity(intent)
                } else {
                    requireContext().showToast("Sin número de teléfono disponible")
                }
            }
        )

        binding.rvJmcCobros.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJmcCobros.adapter = adapter

        setupSearch()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.jmcCobrosState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.tvActiveCount.text = "Cargando…"
                        }
                        is UiState.Success -> {
                            val count = state.data.size
                            val query = viewModel.searchQuery.value
                            binding.tvActiveCount.text = if (query.isBlank()) {
                                "$count Activos"
                            } else {
                                "$count resultado${if (count != 1) "s" else ""}"
                            }
                            adapter.updateItems(state.data)
                        }
                        is UiState.Error -> {
                            requireContext().showToast(state.message)
                        }
                    }
                }
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                viewModel.onSearchQueryChanged(query)
                binding.ivClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
            }
        })

        binding.ivClearSearch.setOnClickListener {
            binding.etSearch.text?.clear()
            viewModel.clearSearch()
            hideKeyboard()
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else false
        }
    }

    private fun hideKeyboard() {
        val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
