package com.gzk.mypro.presentation.ui.screen.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gzk.mypro.data.local.entity.UserEntity
import com.gzk.mypro.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor (
    private val userRepository: UserRepository
): ViewModel(){

    val allUsers: Flow<List<UserEntity>> = userRepository.allUsers

    fun insert(name: String,age: Int) = viewModelScope.launch {
        val user = UserEntity(name = name,age = age)
        userRepository.insert(user)
    }
    fun update(user: UserEntity) = viewModelScope.launch {
        userRepository.update(user)
    }

    fun delete(user: UserEntity) = viewModelScope.launch {
        userRepository.delete(user)
    }

    suspend fun searchUsers(searchName:String): Flow<List<UserEntity>> {
        return userRepository.searchUsers(searchName)
    }

}