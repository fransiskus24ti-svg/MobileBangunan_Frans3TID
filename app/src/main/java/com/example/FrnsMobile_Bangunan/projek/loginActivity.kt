package com.example.FrnsMobile_Bangunan.projek

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.FrnsMobile_Bangunan.R

class loginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView
    private lateinit var tvLupaPassword: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
        setupListener()
    }

    private fun initView() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvDaftarSekarang)
        tvLupaPassword = findViewById(R.id.tvLupaPassword)
    }

    private fun setupListener() {
        btnLogin.setOnClickListener {
            val nama = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            when {
                nama.isEmpty() -> {
                    etEmail.error = "Username tidak boleh kosong"
                    etEmail.requestFocus()
                }
                password.isEmpty() -> {
                    etPassword.error = "Password tidak boleh kosong"
                    etPassword.requestFocus()
                }
                else -> {
                    prosesLogin(nama, password)
                }
            }
        }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                btnLogin.performClick()
                true
            } else {
                false
            }
        }

        tvRegister.setOnClickListener {
            val intent = Intent(this@loginActivity, RegisterActivity::class.java)
            startActivity(intent)
        }

        tvLupaPassword.setOnClickListener {
            Toast.makeText(this, "Silakan hubungi admin proyek atau buat akun baru", Toast.LENGTH_SHORT).show()
        }
    }

    private fun prosesLogin(usernameInput: String, passwordInput: String) {
        btnLogin.isEnabled = false
        btnLogin.text = "Memproses..."

        Supabase.authenticate({ Supabase.login(usernameInput, passwordInput) }) { result ->
            if (isFinishing || isDestroyed) return@authenticate
            btnLogin.isEnabled = true
            btnLogin.text = "MASUK"
            result.onSuccess {
                Supabase.startSession(it)
                getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).edit()
                    .remove("PASSWORD").putString("USERNAME", usernameInput).apply()
                hideKeyboard()
                startActivity(Intent(this, beradaActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                finish()
            }.onFailure { Toast.makeText(this, Supabase.error(it), Toast.LENGTH_LONG).show() }
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
    }
}