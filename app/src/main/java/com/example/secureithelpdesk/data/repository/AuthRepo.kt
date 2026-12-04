package com.example.secureithelpdesk.data.repository

import com.example.secureithelpdesk.data.AppUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userRepository: UserRepository = UserRepository()
) {


    suspend fun register(
        username: String,
        email: String,
        password: String
    ) {
        val result = auth.createUserWithEmailAndPassword(
            email,
            password
        ).await()

        val firebaseUser = result.user
            ?: throw Exception("Account creation failed.")

        val appUser = AppUser(
            uid = firebaseUser.uid,
            email = firebaseUser.email ?: email,
            username = username.trim().lowercase(),
            role = "USER"
        )

        try {
            userRepository.createUser(appUser)
        } catch (e: Exception) {

            // Remove the newly created Firebase account
            // if Firestore profile creation fails.
            try {
                firebaseUser.delete().await()
            } catch (_: Exception) {
                throw Exception(
                    "Registration failed, and account cleanup was unsuccessful. " +
                            "Please contact support.",
                    e
                )
            }
            saveDeviceToken(firebaseUser.uid)
            throw e
        }
    }


    suspend fun login(
        email: String,
        password: String
    ) {
        val result = auth.signInWithEmailAndPassword(
            email,
            password
        ).await()

        val uid = result.user?.uid
            ?: throw Exception("Login failed.")

        saveDeviceToken(uid)
    }

    private suspend fun saveDeviceToken(uid: String) {
        try {
            val token = FirebaseMessaging.getInstance()
                .token
                .await()

            userRepository.saveFcmToken(uid, token)

        } catch (e: Exception) {
            android.util.Log.e(
                "FCM_TOKEN",
                "Could not save device token.",
                e
            )
        }
    }

    suspend fun getCurrentUserProfile(): AppUser? {
        val uid = auth.currentUser?.uid ?: return null

        return userRepository.getUser(uid)
    }

    suspend fun getTechnicians(): List<AppUser> {
        return userRepository.getTechnicians()
    }

    fun logout() {
        auth.signOut()
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}
