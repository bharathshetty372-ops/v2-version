package com.spendsense.v2.models


data class Goal(
    val id: String,
    val name: String,
    val targetAmount: Float,
    var savedAmount: Float = 0f,
    val createdDate: String,
    var status: GoalStatus = GoalStatus.ONGOING,
    var icon: String = "generic"
)
