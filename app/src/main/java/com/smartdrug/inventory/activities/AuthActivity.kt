package com.smartdrug.inventory.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.smartdrug.inventory.R
import com.smartdrug.inventory.databinding.ActivityAuthBinding
import com.smartdrug.inventory.models.UserProfile

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private lateinit var googleSignInClient: GoogleSignInClient

    private var isLoginMode = true

    companion object {
        private const val RC_SIGN_IN = 9001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogleSignIn()
        setupClickListeners()
        updateUIMode()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener { handleEmailAuth() }
        binding.tvToggleMode.setOnClickListener { toggleMode() }
        binding.tvForgotPassword.setOnClickListener { handleForgotPassword() }
        binding.btnGoogleSignIn.setOnClickListener { launchGoogleSignIn() }

        binding.ivPasswordToggle.setOnClickListener {
            val type = binding.etPassword.inputType
            if (type == 129) { // hidden
                binding.etPassword.inputType = 1  // visible
                binding.ivPasswordToggle.setImageResource(R.drawable.ic_visibility_off)
            } else {
                binding.etPassword.inputType = 129
                binding.ivPasswordToggle.setImageResource(R.drawable.ic_visibility)
            }
            binding.etPassword.setSelection(binding.etPassword.text?.length ?: 0)
        }
    }

    private fun toggleMode() {
        isLoginMode = !isLoginMode
        updateUIMode()
    }

    private fun updateUIMode() {
        if (isLoginMode) {
            binding.tvAuthTitle.text = "Welcome Back"
            binding.tvAuthSubtitle.text = "Sign in to manage your inventory"
            binding.btnLogin.text = "Login"
            binding.tvToggleMode.text = "Don't have an account? Create Account"
            binding.layoutName.visibility = View.GONE
            binding.layoutClinic.visibility = View.GONE
            binding.tvForgotPassword.visibility = View.VISIBLE
        } else {
            binding.tvAuthTitle.text = "Create Account"
            binding.tvAuthSubtitle.text = "Join Smart Drug Inventory"
            binding.btnLogin.text = "Register"
            binding.tvToggleMode.text = "Already have an account? Login"
            binding.layoutName.visibility = View.VISIBLE
            binding.layoutClinic.visibility = View.VISIBLE
            binding.tvForgotPassword.visibility = View.GONE
        }
    }

    private fun handleEmailAuth() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInputs(email, password)) return

        showLoading(true)

        if (isLoginMode) {
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { goToDashboard() }
                .addOnFailureListener { e ->
                    showLoading(false)
                    showError(e.message ?: "Login failed")
                }
        } else {
            val name = binding.etName.text.toString().trim()
            val clinic = binding.etClinic.text.toString().trim()

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: return@addOnSuccessListener
                    val profile = UserProfile(
                        uid = uid,
                        name = name,
                        email = email,
                        clinicName = clinic
                    )
                    db.collection("users").document(uid).set(profile)
                        .addOnSuccessListener { goToDashboard() }
                        .addOnFailureListener { e ->
                            showLoading(false)
                            showError(e.message ?: "Profile creation failed")
                        }
                }
                .addOnFailureListener { e ->
                    showLoading(false)
                    showError(e.message ?: "Registration failed")
                }
        }
    }

//    private fun handleForgotPassword() {
//        val email = binding.etEmail.text.toString().trim()
//        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//            binding.etEmail.error = "Enter a valid email to reset password"
//            return
//        }
//        auth.sendPasswordResetEmail(email)
//            .addOnSuccessListener {
//                Toast.makeText(this, "Reset link sent to $email", Toast.LENGTH_LONG).show()
//            }
//            .addOnFailureListener { e ->
//                showError(e.message ?: "Failed to send reset email")
//            }
//
//   }

    private fun handleForgotPassword() {
        val email = binding.etEmail.text.toString().trim()

        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            binding.etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email"
            binding.etEmail.requestFocus()
            return
        }

        sendResetLink(email)
    }

    private fun sendResetLink(email: String) {

        showLoading(true)

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->

                showLoading(false)

                if (task.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Password reset link sent to your email",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        task.exception?.message ?: "Something went wrong",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun launchGoogleSignIn() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                showError("Google sign-in failed: ${e.message}")
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        showLoading(true)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user ?: return@addOnSuccessListener
                val isNewUser = result.additionalUserInfo?.isNewUser == true
                if (isNewUser) {
                    val profile = UserProfile(
                        uid = user.uid,
                        name = user.displayName ?: "",
                        email = user.email ?: ""
                    )
                    db.collection("users").document(user.uid).set(profile)
                        .addOnSuccessListener { goToDashboard() }
                } else {
                    goToDashboard()
                }
            }
            .addOnFailureListener { e ->
                showLoading(false)
                showError(e.message ?: "Authentication failed")
            }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email address"
            return false
        }
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return false
        }
        if (password.length < 8) {
            binding.etPassword.error = "Password must be at least 8 characters"
            return false
        }
        if (!isLoginMode) {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etName.error = "Name is required"
                return false
            }
        }
        return true
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
        binding.btnGoogleSignIn.isEnabled = !show
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun goToDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
