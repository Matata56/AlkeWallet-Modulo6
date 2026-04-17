package com.alkewallet.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.remote.RetrofitClient
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.databinding.ActivityLoginBinding
import com.alkewallet.ui.home.HomeActivity
import com.alkewallet.ui.register.RegisterActivity
import com.alkewallet.util.Result
import com.alkewallet.viewmodel.AuthViewModel
import com.alkewallet.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    private val repo by lazy {
        val db = AppDatabase.getInstance(this)
        WalletRepository(db, RetrofitClient.api, db.userDao(), db.transactionDao())
    }

    private val viewModel: AuthViewModel by viewModels { AuthViewModelFactory(repo) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch { repo.seedFromApiIfEmpty() }

        binding.btnLogin.setOnClickListener {
            viewModel.login(
                binding.etEmail.text.toString().trim().lowercase(),
                binding.etPassword.text.toString()
            )
        }
        binding.tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        viewModel.loginState.observe(this) { state ->
            when (state) {
                is Result.Loading -> binding.progress.visibility = android.view.View.VISIBLE
                is Result.Success -> {
                    binding.progress.visibility = android.view.View.GONE
                    startActivity(Intent(this, HomeActivity::class.java)
                        .putExtra("userId", state.data.id))
                    finish()
                }
                is Result.Error -> {
                    binding.progress.visibility = android.view.View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}