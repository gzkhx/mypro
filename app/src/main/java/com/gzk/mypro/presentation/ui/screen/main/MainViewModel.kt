package com.gzk.mypro.presentation.ui.screen.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gzk.mypro.domain.model.User
import com.gzk.mypro.domain.usecase.GetUserByIdUseCase
import com.gzk.mypro.domain.usecase.GetUsersUseCase
import com.gzk.mypro.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
    private val getUserByIdUseCase: GetUserByIdUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = mutableStateOf(MainUiState())
    val uiState: State<MainUiState> = _uiState

    val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
    init {
        loadUsers()
    }

    object PK{
        val k1 = intPreferencesKey("k1")
        val k2 = stringPreferencesKey("k2")
    }


    suspend fun saveK1Data(k1:Int,k2: String){
        context.dataStore.edit {
            p->
            p[PK.k1] = k1
            p[PK.k2] = k2
        }
    }

    fun loadUsers() {
        viewModelScope.launch {

            saveK1Data(18,"好的")


            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = getUsersUseCase()) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        users = result.data,
                        error = null
                    )
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is NetworkResult.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun retryLoading() {
        loadUsers()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class MainUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null
)