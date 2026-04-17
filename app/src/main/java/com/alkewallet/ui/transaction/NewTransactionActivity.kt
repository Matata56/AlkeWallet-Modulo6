package com.alkewallet.ui.transaction

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.remote.RetrofitClient
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.databinding.ActivityNewTransactionBinding
import com.alkewallet.util.Result
import com.alkewallet.viewmodel.TransactionViewModel
import com.alkewallet.viewmodel.TransactionViewModelFactory

class NewTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNewTransactionBinding
    private var userId: Int = 0
    private var recipientEmails: List<String> = emptyList()

    private val viewModel: TransactionViewModel by viewModels {
        val db = AppDatabase.getInstance(this)
        TransactionViewModelFactory(
            WalletRepository(db, RetrofitClient.api, db.userDao(), db.transactionDao()),
            userId
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra("userId", 1)

        viewModel.currentUser.observe(this) { user ->
            user?.let { binding.tvBalance.text = "Saldo disponible: $ %.2f".format(it.balance) }
        }

        viewModel.recipients.observe(this) { users ->
            recipientEmails = users.map { it.email }
            val labels = users.map { "${it.name} (${it.email})" }
            binding.spinnerRecipient.adapter = ArrayAdapter(
                this, android.R.layout.simple_spinner_dropdown_item, labels
            )
        }
        viewModel.loadRecipients()

        binding.btnSave.setOnClickListener {
            val pos = binding.spinnerRecipient.selectedItemPosition
            val email = recipientEmails.getOrNull(pos) ?: ""
            val amount = binding.etAmount.text.toString().toDoubleOrNull() ?: 0.0
            val desc = binding.etDescription.text.toString()
            viewModel.transfer(email, amount, desc)
        }

        viewModel.transferState.observe(this) { state ->
            when (state) {
                is Result.Loading -> binding.btnSave.isEnabled = false
                is Result.Success -> {
                    Toast.makeText(this, "Transferencia exitosa", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Result.Error -> {
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}