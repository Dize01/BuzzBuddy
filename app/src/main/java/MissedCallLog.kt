package com.example.missedcallautoreply

data class MissedCallEntry(
    val number: String,
    val time: String,
    val smsSent: Boolean
)

object MissedCallLog {
    val entries = mutableListOf<MissedCallEntry>()
}
