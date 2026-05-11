package com.collection_app.ui.profile

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import android.content.Context
import com.collection_app.R
import com.collection_app.databinding.FragmentPerfilUsuarioBinding
import com.collection_app.utils.showToast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

private const val PREF_MOSTRAR_JMC_COBROS = "mostrar_jmc_cobros"

class UserProfileFragment : Fragment() {

    private var _binding: FragmentPerfilUsuarioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var prefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilUsuarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        setupToolbar()
        setupListeners()
        setupJmcCobrosSwitch()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupListeners() {
        // Edit toggle
        binding.ivEditProfile.setOnClickListener {
            viewModel.toggleEdit()
        }

        // Text change watchers to enable/disable Save button
        val textWatcher = { _: android.text.Editable? ->
            viewModel.checkForChanges(
                binding.etName.text.toString(),
                binding.etEmail.text.toString(),
                binding.etPhone.text.toString(),
                binding.etCompany.text.toString()
            )
        }

        binding.etName.doAfterTextChanged(textWatcher)
        binding.etEmail.doAfterTextChanged(textWatcher)
        binding.etPhone.doAfterTextChanged(textWatcher)
        binding.etCompany.doAfterTextChanged(textWatcher)

        // Save Button
        binding.btnSave.setOnClickListener {
            viewModel.saveChanges(
                binding.etName.text.toString(),
                binding.etEmail.text.toString(),
                binding.etPhone.text.toString(),
                binding.etCompany.text.toString()
            )
            requireContext().showToast("Perfil actualizado correctamente")
        }

        // Change Password Button (from Card)
        binding.cardChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }
    }

    private fun setupJmcCobrosSwitch() {
        val currentValue = prefs.getBoolean(PREF_MOSTRAR_JMC_COBROS, false)
        binding.switchJmcCobros.isChecked = currentValue

        binding.switchJmcCobros.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_MOSTRAR_JMC_COBROS, isChecked).apply()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.userProfile.collect { profile ->
                        binding.tvHeaderName.text = profile.name
                        binding.tvHeaderEmail.text = profile.email
                        binding.tvAvatarInitial.text = profile.name.firstOrNull()?.uppercase() ?: "U"

                        // Avoid overwriting while user is typing
                        if (!binding.etName.isFocused) binding.etName.setText(profile.name)
                        if (!binding.etEmail.isFocused) binding.etEmail.setText(profile.email)
                        if (!binding.etPhone.isFocused) binding.etPhone.setText(profile.phone)
                        if (!binding.etCompany.isFocused) binding.etCompany.setText(profile.company)
                    }
                }

                launch {
                    viewModel.isEditing.collect { isEditing ->
                        binding.etName.isEnabled = isEditing
                        binding.etEmail.isEnabled = isEditing
                        binding.etPhone.isEnabled = isEditing
                        binding.etCompany.isEnabled = isEditing
                    }
                }

                launch {
                    viewModel.hasChanges.collect { hasChanges ->
                        binding.btnSave.isEnabled = hasChanges
                    }
                }
            }
        }
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cambiar_contrasena, null)
        val etCurrent = dialogView.findViewById<TextInputEditText>(R.id.etPassActual)
        val etNew = dialogView.findViewById<TextInputEditText>(R.id.etPassNueva)
        val etConfirm = dialogView.findViewById<TextInputEditText>(R.id.etPassConfirmar)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Cambiar Contraseña")
            .setView(dialogView)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null) // Overridden below
            .create()
            .apply {
                setOnShowListener {
                    getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val current = etCurrent.text.toString()
                        val new = etNew.text.toString()
                        val confirm = etConfirm.text.toString()

                        if (new.isEmpty() || confirm.isEmpty() || current.isEmpty()) {
                            requireContext().showToast("Todos los campos son obligatorios")
                            return@setOnClickListener
                        }

                        if (new != confirm) {
                            requireContext().showToast("La nueva contraseña no coincide")
                            return@setOnClickListener
                        }

                        // Simular guardado
                        requireContext().showToast("Contraseña actualizada exitosamente")
                        dismiss()
                    }
                }
                show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
