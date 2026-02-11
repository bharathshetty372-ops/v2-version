package com.spendsense.v2.ui.banks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.data.repository.UserBankRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class BankViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = UserBankRepository(app)

    private val _banks = MutableStateFlow<List<UserBank>>(emptyList())
    val banks: StateFlow<List<UserBank>> = _banks

    suspend fun setPrimarySync(id: Int) {
        repo.setPrimary(id)
    }

    fun loadBanks() = viewModelScope.launch(Dispatchers.IO) {
        _banks.value = repo.getAll()
    }

    fun setPrimary(id: Int) = viewModelScope.launch(Dispatchers.IO) {
        repo.setPrimary(id)
        loadBanks()
    }


    fun removeBank(id: Int) = viewModelScope.launch(Dispatchers.IO) {
        repo.delete(id)
        loadBanks()
    }

    fun syncBanks(selected: List<UserBank>, onLimitReached: () -> Unit) =
        viewModelScope.launch(Dispatchers.IO) {

            for (bank in selected) {
                val ok = repo.insert(bank)
                if (!ok) {
                    withContext(Dispatchers.Main) { onLimitReached() }
                    break
                }
            }

            loadBanks()
        }

}
