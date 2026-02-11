package com.spendsense.v2.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object FirestoreTracker {

    private val db = FirebaseFirestore.getInstance()

    private fun getUid(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    // ---------------------------------------
    // APP OPEN TRACK
    // ---------------------------------------

    fun trackAppOpen() {
        val uid = getUid() ?: return

        val ref = db.collection("users")
            .document(uid)
            .collection("metadata")
            .document("stats")

        ref.set(
            mapOf(
                "appOpens" to FieldValue.increment(1),
                "lastAppOpen" to System.currentTimeMillis()
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
    }

    // ---------------------------------------
    // LOGIN TRACK
    // ---------------------------------------

    fun trackLogin() {
        val uid = getUid() ?: return

        val statsRef = db.collection("users")
            .document(uid)
            .collection("metadata")
            .document("stats")

        statsRef.set(
            mapOf(
                "loginCount" to FieldValue.increment(1),
                "lastLogin" to System.currentTimeMillis()
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )

        db.collection("users")
            .document(uid)
            .collection("activity")
            .document("loginLogs")
            .collection("records")
            .add(
                mapOf(
                    "timestamp" to System.currentTimeMillis()
                )
            )
    }

    // ---------------------------------------
    // LOGOUT TRACK
    // ---------------------------------------

    fun trackLogout() {
        val uid = getUid() ?: return

        db.collection("users")
            .document(uid)
            .collection("activity")
            .document("logoutLogs")
            .collection("records")
            .add(
                mapOf(
                    "timestamp" to System.currentTimeMillis()
                )
            )
    }

    // ---------------------------------------
    // AI CHAT TRACK
    // ---------------------------------------

    fun trackAiUsage(message: String) {
        val uid = getUid() ?: return

        val statsRef = db.collection("users")
            .document(uid)
            .collection("metadata")
            .document("stats")

        statsRef.set(
            mapOf(
                "aiUsageCount" to FieldValue.increment(1)
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )

        db.collection("users")
            .document(uid)
            .collection("activity")
            .document("aiLogs")
            .collection("records")
            .add(
                mapOf(
                    "message" to message,
                    "timestamp" to System.currentTimeMillis()
                )
            )
    }

    // ---------------------------------------
    // BANK ADDED TRACK
    // ---------------------------------------

    fun trackBankAdded(bankName: String) {
        val uid = getUid() ?: return

        db.collection("users")
            .document(uid)
            .collection("activity")
            .document("bankLogs")
            .collection("records")
            .add(
                mapOf(
                    "bankName" to bankName,
                    "timestamp" to System.currentTimeMillis()
                )
            )

        db.collection("users")
            .document(uid)
            .collection("metadata")
            .document("stats")
            .set(
                mapOf(
                    "bankCount" to FieldValue.increment(1)
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
    }

    // ---------------------------------------
    // CATEGORY LOG TRACK
    // ---------------------------------------

    fun trackCategoryLog(title: String, planned: Double, paid: Double) {
        val uid = getUid() ?: return

        db.collection("users")
            .document(uid)
            .collection("activity")
            .document("categoryLogs")
            .collection("records")
            .add(
                mapOf(
                    "title" to title,
                    "plannedAmount" to planned,
                    "paidAmount" to paid,
                    "timestamp" to System.currentTimeMillis()
                )
            )

        db.collection("users")
            .document(uid)
            .collection("metadata")
            .document("stats")
            .set(
                mapOf(
                    "categoryLogCount" to FieldValue.increment(1)
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
    }

    // ---------------------------------------
    // GOAL TRACK
    // ---------------------------------------

    fun trackGoalCreated(goalName: String, target: Double) {
        val uid = getUid() ?: return

        db.collection("users")
            .document(uid)
            .collection("activity")
            .document("goalLogs")
            .collection("records")
            .add(
                mapOf(
                    "goalName" to goalName,
                    "targetAmount" to target,
                    "timestamp" to System.currentTimeMillis()
                )
            )

        db.collection("users")
            .document(uid)
            .collection("metadata")
            .document("stats")
            .set(
                mapOf(
                    "goalCount" to FieldValue.increment(1)
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
    }
}
