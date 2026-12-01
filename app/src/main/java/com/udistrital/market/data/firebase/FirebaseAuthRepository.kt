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

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private var profileListener: ListenerRegistration? = null

    init {
        // Se ejecuta al abrir la app y cada vez que alguien inicia o cierra sesión
        auth.addAuthStateListener { firebaseAuth ->
            profileListener?.remove()
            profileListener = null

            val fbUser = firebaseAuth.currentUser
            if (fbUser == null) {
                _currentUser.value = null
                return@addAuthStateListener
            }
            _currentUser.value = User(fbUser.displayName ?: fbUser.email.orEmpty(), "")

            // Perfil guardado en users/{uid}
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

    override fun logout() {
        auth.signOut()
    }

    companion object {
        const val USERS = "users"
        private const val DOMAIN = "@udistrital.edu.co"

        /** El campo de correo muestra "@udistrital.edu.co" como sufijo: si el usuario no lo escribe, se agrega. */
        fun normalizeEmail(email: String): String {
            val e = email.trim()
            return if ('@' in e) e else e + DOMAIN
        }
    }
}