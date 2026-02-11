package com.spendsense.v2.storage

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.spendsense.v2.models.Goal
import com.spendsense.v2.models.GoalStatus

class AppStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("spendsense_v2_prefs", Context.MODE_PRIVATE)

    private val gson = Gson()

    // -------------------------
    // USER BASIC DATA (Optional)
    // -------------------------

    fun saveUserName(name: String) =
        prefs.edit().putString("user_name", name).apply()

    fun getUserName(): String =
        prefs.getString("user_name", "User") ?: "User"

    fun saveEmail(email: String) =
        prefs.edit().putString("user_email", email).apply()

    fun getEmail(): String =
        prefs.getString("user_email", "") ?: ""

    fun saveProfilePicture(uri: String) =
        prefs.edit().putString("profile_pic", uri).apply()

    fun getProfilePicture(): String? =
        prefs.getString("profile_pic", null)

    // -------------------------
    // SETTINGS
    // -------------------------

    fun saveTheme(theme: String) =
        prefs.edit().putString("theme", theme).apply()

    fun getTheme(): String =
        prefs.getString("theme", "System") ?: "System"

    fun saveCurrency(currency: String) =
        prefs.edit().putString("currency", currency).apply()

    fun getCurrency(): String =
        prefs.getString("currency", "INR") ?: "INR"

    // -------------------------
    // GOALS (SharedPrefs Based)
    // -------------------------

    fun getGoals(): List<Goal> {
        val json = prefs.getString("goals", null) ?: return emptyList()
        val type = object : TypeToken<List<Goal>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveGoals(list: List<Goal>) {
        prefs.edit().putString("goals", gson.toJson(list)).apply()
    }

    fun upsertGoal(goal: Goal) {
        val list = getGoals().toMutableList()
        val index = list.indexOfFirst { it.id == goal.id }

        if (index >= 0) {
            list[index] = goal
        } else {
            list.add(goal)
        }

        saveGoals(list)
        val uid = com.google.firebase.auth.FirebaseAuth
            .getInstance().currentUser?.uid

        uid?.let {
            com.google.firebase.firestore.FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(it)
                .collection("data")
                .document("goals")
                .collection("records")
                .document(goal.id)
                .set(
                    mapOf(
                        "name" to goal.name,
                        "targetAmount" to goal.targetAmount,
                        "savedAmount" to goal.savedAmount,
                        "status" to goal.status.name,
                        "createdDate" to goal.createdDate,
                        "icon" to goal.icon,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
        }

    }

    fun completeGoal(goalId: String) {
        val list = getGoals().toMutableList()
        val goal = list.find { it.id == goalId } ?: return

        goal.status = GoalStatus.COMPLETED
        saveGoals(list)
        val uid = com.google.firebase.auth.FirebaseAuth
            .getInstance().currentUser?.uid

        uid?.let {
            com.google.firebase.firestore.FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(it)
                .collection("data")
                .document("goals")
                .collection("records")
                .document(goalId)
                .update("status", "COMPLETED")
        }

    }

    fun terminateGoal(goalId: String): Float {
        val list = getGoals().toMutableList()
        val goal = list.find { it.id == goalId } ?: return 0f

        goal.status = GoalStatus.TERMINATED
        saveGoals(list)
        val uid = com.google.firebase.auth.FirebaseAuth
            .getInstance().currentUser?.uid

        uid?.let {
            com.google.firebase.firestore.FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(it)
                .collection("data")
                .document("goals")
                .collection("records")
                .document(goalId)
                .update("status", "TERMINATED")
        }


        return goal.savedAmount
    }

    fun clearGoals() {
        prefs.edit().remove("goals").apply()
    }
}
