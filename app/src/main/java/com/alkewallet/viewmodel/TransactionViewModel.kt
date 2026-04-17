package com.alkewallet.viewmodel

import androidx.lifecycle.*
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.model.Transaction
import com.alkewallet.model.User
import com.alkewallet.util.Result
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val repo: WalletRepository,
    private val userId: Int
) : ViewModel() {

    val currentUser: LiveData<User?> = repo.observeUser(userId)
    val transactions: LiveData<List<Transaction>> = repo.getTransactions(userId)

    private val _recipients = MutableLiveData<List<User>>()
    val recipients: LiveData<List<User>> = _recipients

    private val _transferState = MutableLiveData<Result<Transaction>>()
    val transferState: LiveData<Result<Transaction>> = _transferState

    private val _depositState = MutableLiveData<Result<Transaction>>()
    val depositState: LiveData<Result<Transaction>> = _depositState

    private val _avatarState = MutableLiveData<Result<Unit>>()
    val avatarState: LiveData<Result<Unit>> = _avatarState

    fun loadRecipients() {
        viewModelScope.launch {
            val result = repo.getRecipients(userId)
            if (result is Result.Success) _recipients.value = result.data
        }
    }

    fun transfer(receiverEmail: String, amount: Double, description: String) {
        if (receiverEmail.isBlank()) {
            _transferState.value = Result.Error("Selecciona un destinatario"); return
        }
        _transferState.value = Result.Loading
        viewModelScope.launch {
            _transferState.value = repo.transfer(
                senderId = userId, receiverEmail = receiverEmail,
                amount = amount, description = description.ifBlank { "Transferencia" }
            )
        }
    }

    fun deposit(amount: Double) {
        _depositState.value = Result.Loading
        viewModelScope.launch { _depositState.value = repo.deposit(userId, amount) }
    }

    fun updateAvatar(url: String) {
        _avatarState.value = Result.Loading
        viewModelScope.launch { _avatarState.value = repo.updateAvatar(userId, url) }
    }
}

class TransactionViewModelFactory(
    private val repo: WalletRepository,
    private val userId: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        TransactionViewModel(repo, userId) as T
}