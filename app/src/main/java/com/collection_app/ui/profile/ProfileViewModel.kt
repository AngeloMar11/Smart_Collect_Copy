package com.collection_app.ui.profile

import androidx.lifecycle.ViewModel
import com.collection_app.ui.mock.MockProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String,
    val company: String
)

class ProfileViewModel : ViewModel() {

    private val _userProfile = MutableStateFlow(MockProvider.profileDemo)
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private val _hasChanges = MutableStateFlow(false)
    val hasChanges: StateFlow<Boolean> = _hasChanges.asStateFlow()

    fun toggleEdit() {
        _isEditing.value = !_isEditing.value
    }

    fun checkForChanges(currentName: String, currentEmail: String, currentPhone: String, currentCompany: String) {
        val original = _userProfile.value
        _hasChanges.value = (
            currentName != original.name ||
            currentEmail != original.email ||
            currentPhone != original.phone ||
            currentCompany != original.company
        )
    }

    fun saveChanges(newName: String, newEmail: String, newPhone: String, newCompany: String) {
        _userProfile.value = UserProfile(newName, newEmail, newPhone, newCompany)
        _isEditing.value = false
        _hasChanges.value = false
    }
}
