package com.ktt.tracker.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ktt.tracker.KttApp
import com.ktt.tracker.data.LocationEntry
import com.ktt.tracker.data.User
import com.ktt.tracker.work.LocationRecorder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppState {
    data object Loading : AppState
    data object LoggedOut : AppState
    data class LoggedIn(val user: User, val accounts: List<User>) : AppState
}

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as KttApp).repo

    val addingAccount = MutableStateFlow(false)
    var authError by mutableStateOf<String?>(null)

    init { viewModelScope.launch { repo.seedIfNeeded() } }

    val state: StateFlow<AppState> = combine(repo.users, repo.session) { users, s ->
        val cur = users.find { it.id == s.currentId }
        val out: AppState = if (cur == null) AppState.LoggedOut
        else AppState.LoggedIn(cur, s.accountIds.mapNotNull { id -> users.find { it.id == id } }.reversed())
        out
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AppState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val locations: StateFlow<List<LocationEntry>> = state.flatMapLatest { s ->
        if (s is AppState.LoggedIn) repo.locationsFor(s.user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun login(email: String, pw: String) = viewModelScope.launch {
        repo.login(email, pw).onSuccess { authError = null; addingAccount.value = false }.onFailure { authError = it.message }
    }

    fun signup(name: String, email: String, pw: String) = viewModelScope.launch {
        repo.signup(name, email, pw).onSuccess { authError = null; addingAccount.value = false }.onFailure { authError = it.message }
    }

    fun switchTo(id: String) = viewModelScope.launch { repo.switchTo(id) }
    fun removeAccount(id: String) = viewModelScope.launch { repo.removeAccount(id) }

    fun recordNow(onDone: (Boolean) -> Unit) = viewModelScope.launch {
        onDone(LocationRecorder.record(getApplication(), repo))
    }
}
