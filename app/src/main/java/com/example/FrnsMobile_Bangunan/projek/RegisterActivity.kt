package com.example.FrnsMobile_Bangunan.projek

import android.accounts.AccountManager
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.FrnsMobile_Bangunan.R

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etNamaDepan = findViewById<EditText>(R.id.etNama)
        val etNamaBelakang = findViewById<EditText>(R.id.etNamaBelakang)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNoHp = findViewById<EditText>(R.id.etNoHp)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etKonfirmasiPassword = findViewById<EditText>(R.id.etKonfirmasiPassword)
        val btnDaftar = findViewById<Button>(R.id.btnDaftar)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        val pilihEmail = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
                if (!email.isNullOrBlank()) {
                    etEmail.setText(email)
                    etNoHp.requestFocus()
                } else {
                    etEmail.requestFocus()
                    etEmail.error = "Masukkan alamat email secara manual"
                }
            }
        }
        findViewById<Button>(R.id.btnGoogle).setOnClickListener {
            val chooser = AccountManager.newChooseAccountIntent(
                null, null, arrayOf("com.google"),
                "Pilih email untuk formulir pendaftaran WestBuild", null, null, null
            )
            try {
                pilihEmail.launch(chooser)
            } catch (e: ActivityNotFoundException) {
                etEmail.requestFocus()
                etEmail.error = "Pemilih akun tidak tersedia. Masukkan email secara manual."
            } catch (e: SecurityException) {
                etEmail.requestFocus()
                etEmail.error = "Akses akun dibatasi. Masukkan email secara manual."
            }
        }

        val status = findViewById<TextView>(R.id.tvDaftarError)
        val label = btnDaftar.text
        fun showError(message: String) {
            status.text = message
            status.visibility = android.view.View.VISIBLE
        }

        btnDaftar.setOnClickListener {
            if (!btnDaftar.isEnabled) return@setOnClickListener
            val nama = (etNamaDepan.text.toString().trim() + " " + etNamaBelakang.text.toString().trim()).trim()
            val email = etEmail.text.toString().trim()
            val hp = etNoHp.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirm = etKonfirmasiPassword.text.toString().trim()
            val invalid = when {
                etNamaDepan.text.isBlank() -> etNamaDepan to "Isi nama depan."
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> etEmail to "Masukkan alamat email yang valid."
                hp.isEmpty() -> etNoHp to "Isi nomor HP."
                password.isEmpty() -> etPassword to "Isi kata sandi."
                password != confirm -> etKonfirmasiPassword to "Konfirmasi kata sandi belum cocok."
                else -> null
            }
            if (invalid != null) {
                showError(invalid.second)
                invalid.first.requestFocus()
                invalid.first.error = invalid.second
                return@setOnClickListener
            }
            val keyboard = getSystemService(android.view.inputmethod.InputMethodManager::class.java)
            keyboard?.hideSoftInputFromWindow(btnDaftar.windowToken, 0)
            status.visibility = android.view.View.GONE
            btnDaftar.text = "Mendaftarkan akun..."
            btnDaftar.isEnabled = false
            Supabase.authenticate({ Supabase.signup(email, password, nama, hp) }) { result ->
                if (isFinishing || isDestroyed) return@authenticate
                btnDaftar.isEnabled = true
                btnDaftar.text = label
                result.onSuccess {
                    Toast.makeText(this, "Cek email untuk konfirmasi sebelum login.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, loginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
                    finish()
                }.onFailure { showError(Supabase.error(it)) }
            }
        }
        etKonfirmasiPassword.setOnEditorActionListener { _, actionId, _ ->
            actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE && btnDaftar.performClick()
        }

        tvLogin.setOnClickListener {
            val intent = Intent(this@RegisterActivity, loginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}