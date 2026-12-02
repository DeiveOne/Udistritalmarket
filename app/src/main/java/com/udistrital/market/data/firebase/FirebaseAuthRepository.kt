package com.udistrital.market.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.udistrital.market.data.repository.AuthRepository
import com.udistrital.market.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    // Se inicializa con la sesión guardada para saber al instante si hay usuario
    private val _currentUser = MutableStateFlow<User?>(
        auth.currentUser?.let { User(it.displayName ?: it.email.orEmpty(), "") }
    )
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private var profileListener: ListenerRegistration? = null

    init {
        auth.addAuthStateListener { firebaseAuth ->
            profileListener?.remove()
            profileListener = null

            val fbUser = firebaseAuth.currentUser
            if (fbUser == null) {
                _currentUser.value = null
                return@addAuthStateListener
            }
            if (_currentUser.value == null) {
                _currentUser.value = User(fbUser.displayName ?: fbUser.email.orEmpty(), "")
            }

            profileListener = db.collection(USERS).document(fbUser.uid)
                .addSnapshotListener { snap, _ ->
                    if (snap != null && snap.exists()) {
                        _currentUser.value = User(
                            name = snap.getString("name").orEmpty(),
                            faculty = snap.getString("faculty").orEmpty()
                        )
                    }
                }
        }
    }

    override suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(normalizeEmail(email), password).await()
        Unit
    }

    override suspend fun register(
        name: String,
        email: String,
        faculty: String,
        password: String
    ): Result<Unit> = runCatching {
        val fullEmail = normalizeEmail(email)
        val result = auth.createUserWithEmailAndPassword(fullEmail, password).await()
        val uid = result.user?.uid ?: error("No se pudo crear el usuario")
        db.collection(USERS).document(uid).set(
            mapOf(
                "name" to name.trim(),
                "faculty" to faculty,
                "email" to fullEmail,
                "createdAt" to System.currentTimeMillis()
            )
        ).await()
        _currentUser.value = User(name.trim(), faculty)
        Unit
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(normalizeEmail(email)).await()
        Unit
    }

    override suspend fun updateProfile(name: String, faculty: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("No hay usuario autenticado")
        db.collection(USERS).document(uid).update(
            mapOf(
                "name" to name.trim(),
                "faculty" to faculty
            )
        ).await()
        _currentUser.value = User(name.trim(), faculty)
        Unit
    }

    override fun logout() {
        auth.signOut()
    }

    companion object {
        const val USERS = "users"
        private const val DOMAIN = "@udistrital.edu.co"

        fun normalizeEmail(email: String): String {
            val e = email.trim()
            return if ('@' in e) e else e + DOMAIN
        }
    }
}