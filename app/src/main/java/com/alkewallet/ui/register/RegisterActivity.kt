package com.alkewallet.ui.register

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.remote.RetrofitClient
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.databinding.ActivityRegisterBinding
import com.alkewallet.util.Result
import com.alkewallet.viewmodel.AuthViewModel
import com.alkewallet.viewmodel.AuthViewModelFactory

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    private val viewModel: AuthViewModel by viewModels {
        val db = AppDatabase.getInstance(this)
        AuthViewModelFactory(WalletRepository(db, RetrofitClient.api, db.userDao(), db.transactionDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            viewModel.register(
                binding.etName.text.toString().trim(),
                binding.etEmail.text.toString().trim(),
                binding.etPassword.text.toString()
            )
        }

        viewModel.registerState.observe(this) { state ->
            when (state) {
                is Result.Loading -> {}
                is Result.Success -> {
                    Toast.makeText(this, "Registro exitoso. Inicia sesión.", Toast.LENGTH_LONG).show()
                    finish()
                }
                is Result.Error -> Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}