package com.spendsense.v2.domain.manager

import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.data.local.master.BankMaster
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BankManager(
    private val db: AppDatabase
) {

    private val dao = db.userBankDao()

    fun syncBank(bank: BankMaster) {
        CoroutineScope(Dispatchers.IO).launch {
            dao.insertIfUnderLimit(bank.bankId, bank.bankName)
        }
    }
}
