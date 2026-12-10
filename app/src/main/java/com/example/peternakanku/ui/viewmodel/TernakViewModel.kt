package com.example.peternakanku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.peternakanku.data.local.SessionManager
import com.example.peternakanku.data.local.UserSession
import com.example.peternakanku.data.model.HewanDto
import com.example.peternakanku.data.model.HewanRequest
import com.example.peternakanku.data.repository.TernakRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class TernakViewModel(
    private val repository: TernakRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val userSession: StateFlow<UserSession> = sessionManager.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSession())

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _rawHewanList = MutableStateFlow<List<HewanDto>>(emptyList())

    private val _selectedJenis = MutableStateFlow("Semua")
    val selectedJenis: StateFlow<String> = _selectedJenis.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filter lokal & server agar pencarian selalu responsif
    val filteredHewanList: StateFlow<List<HewanDto>> = combine(
        _rawHewanList,
        _selectedJenis,
        _searchQuery
    ) { list, jenis, query ->
        list.filter { item ->
            val matchJenis = jenis == "Semua" || item.jenis.equals(jenis, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                item.nama.contains(query, ignoreCase = true) ||
                item.jenis.contains(query, ignoreCase = true)
            matchJenis && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCount: StateFlow<Int> = _rawHewanList.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val tersediaCount: StateFlow<Int> = _rawHewanList.map { list ->
        list.count { it.status.equals("tersedia", ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val terjualCount: StateFlow<Int> = _rawHewanList.map { list ->
        list.count { it.status.equals("terjual", ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = UiState(isLoading = true)
            repository.login(email, password)
                .onSuccess {
                    _uiState.value = UiState(isLoading = false)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = UiState(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = UiState(isLoading = true)
            repository.register(username, email, password)
                .onSuccess { msg ->
                    _uiState.value = UiState(isLoading = false, successMessage = msg)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = UiState(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            onLoggedOut()
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun updateJenisFilter(jenis: String) {
        _selectedJenis.value = jenis
    }

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllHewan()
                .onSuccess { list ->
                    _rawHewanList.value = list
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun saveHewan(id: Int?, request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null || id == 0) {
                repository.createHewan(request)
            } else {
                repository.updateHewan(id, request)
            }
            result
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    loadHewan()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteHewan(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    loadHewan()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }
}

class TernakViewModelFactory(
    private val repository: TernakRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TernakViewModel(repository, sessionManager) as T
    }
}
