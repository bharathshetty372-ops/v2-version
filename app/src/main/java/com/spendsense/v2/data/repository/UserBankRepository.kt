package com.spendsense.v2.data.repository

import android.content.Context
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.local.db.entity.UserBank

class UserBankRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).userBankDao()

    suspend fun insert(bank: UserBank): Boolean {

        val inserted = dao.insertIfUnderLimit(bank.bankId, bank.bankName) != -1L

        if (inserted) {

            val uid = com.google.firebase.auth.FirebaseAuth
                .getInstance().currentUser?.uid

            uid?.let {

                com.google.firebase.firestore.FirebaseFirestore
                    .getInstance()
                    .collection("users")
                    .document(it)
                    .collection("data")
                    .document("banks")
                    .collection("records")
                    .document(bank.bankId.toString())
                    .set(
                        mapOf(
                            "bankId" to bank.bankId,
                            "bankName" to bank.bankName,
                            "budget" to bank.budget,
                            "isPrimary" to bank.isPrimary,
                            "createdAt" to System.currentTimeMillis()
                        )
                    )
            }
        }

        return inserted
    }


    suspend fun getAll(): List<UserBank> = dao.getAll()

    suspend fun delete(id: Int) = dao.delete(id)

    suspend fun setPrimary(id: Int) {

        dao.clearPrimary()
        dao.setPrimary(id)

        val uid = com.google.firebase.auth.FirebaseAuth
            .getInstance().currentUser?.uid

        if (uid != null) {

            val banks = dao.getAll()

            banks.forEach { bank ->

                com.google.firebase.firestore.FirebaseFirestore
                    .getInstance()
                    .collection("users")
                    .document(uid)
                    .collection("data")
                    .document("banks")
                    .collection("records")
                    .document(bank.bankId.toString())
                    .update("isPrimary", bank.isPrimary)
            }
        }
    }

}
