package com.ksheerasagara.app.data.remote

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class FirebaseSyncService {
    private val firestore = Firebase.firestore

    val users: CollectionReference get() = firestore.collection("users")
    val cows: CollectionReference get() = firestore.collection("cows")
    val incomeLogs: CollectionReference get() = firestore.collection("income_logs")
    val expenseLogs: CollectionReference get() = firestore.collection("expense_logs")
    val photos: CollectionReference get() = firestore.collection("photos")
    val reviews: CollectionReference get() = firestore.collection("reviews")

    fun userDocument(phoneNumber: String) = users.document(phoneNumber)
}
