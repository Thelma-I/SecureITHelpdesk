
package com.example.secureithelpdesk.data.repository

import com.example.secureithelpdesk.data.AppUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    private val usersCollection = firestore.collection("users")
    private val usernamesCollection = firestore.collection("usernames")

    // Creates a user profile and reserves their username.
    suspend fun createUser(user: AppUser) {
        val normalizedUsername = user.username.trim().lowercase()

        // Validate username format.
        if (!normalizedUsername.matches(Regex("^[a-z0-9_]{3,20}$"))) {
            throw Exception(
                "Username must contain 3–20 letters, numbers or underscores."
            )
        }

        val userDocument = usersCollection.document(user.uid)
        val usernameDocument =
            usernamesCollection.document(normalizedUsername)

        firestore.runTransaction { transaction ->

            val existingUsername = transaction.get(usernameDocument)

            if (existingUsername.exists()) {
                throw Exception("Username is already taken.")
            }

            transaction.set(
                userDocument,
                user.copy(username = normalizedUsername)
            )

            transaction.set(
                usernameDocument,
                mapOf(
                    "uid" to user.uid,
                    "username" to normalizedUsername
                )
            )

            null
        }.await()
    }

    suspend fun saveFcmToken(
        uid: String,
        token: String
    ) {
        if (uid.isBlank() || token.isBlank()) {
            throw Exception("User ID and FCM token are required.")
        }

        usersCollection
            .document(uid)
            .collection("fcmTokens")
            .document(token)
            .set(
                mapOf(
                    "token" to token,
                    "platform" to "ANDROID",
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    suspend fun getUser(uid: String): AppUser? {
        return usersCollection
            .document(uid)
            .get()
            .await()
            .toObject(AppUser::class.java)
    }

    suspend fun getAdmins(): List<AppUser> {
        return firestore.collection("adminDirectory")
            .get()
            .await()
            .documents
            .mapNotNull { document ->
                val uid = document.getString("uid") ?: return@mapNotNull null
                val username = document.getString("username") ?: return@mapNotNull null

                AppUser(
                    uid = uid,
                    username = username,
                    role = "ADMIN"
                )
            }
    }

    suspend fun getTechnicians(): List<AppUser> {
        return usersCollection
            .whereEqualTo("role", "TECHNICIAN")
            .get()
            .await()
            .toObjects(AppUser::class.java)
    }
}
