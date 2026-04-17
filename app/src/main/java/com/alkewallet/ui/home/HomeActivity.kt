package com.alkewallet.ui.home

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.remote.RetrofitClient
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.databinding.ActivityHomeBinding
import com.alkewallet.ui.profile.EditProfileActivity
import com.alkewallet.ui.transaction.NewTransactionActivity
import com.alkewallet.util.Result
import com.alkewallet.viewmodel.TransactionViewModel
import com.alkewallet.viewmodel.TransactionViewModelFactory
import com.squareup.picasso.Picasso

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private var userId: Int = 0
    private lateinit var adapter: TransactionAdapter

    private val viewModel: TransactionViewModel by viewModels {
        val db = AppDatabase.getInstance(this)
        TransactionViewModelFactory(
            WalletRepository(db, RetrofitClient.api, db.userDao(), db.transactionDao()),
            userId
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra("userId", 1)
        adapter = TransactionAdapter(currentUserId = userId)
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter

        viewModel.currentUser.observe(this) { user ->
            user ?: return@observe
            binding.tvWelcome.text = "Hola, ${user.name}"
            binding.tvBalance.text = "Saldo: $ %.2f".format(user.balance)
            Picasso.get().load(user.avatarUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(binding.ivAvatar)
        }

        viewModel.transactions.observe(this) { adapter.submit(it) }

        viewModel.depositState.observe(this) { state ->
            if (state is Result.Success)
                Toast.makeText(this, "Depósito exitoso", Toast.LENGTH_SHORT).show()
            else if (state is Result.Error)
                Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
        }

        binding.btnNewTx.setOnClickListener {
            startActivity(Intent(this, NewTransactionActivity::class.java)
                .putExtra("userId", userId))
        }
        binding.btnDeposit.setOnClickListener { showDepositDialog() }
        binding.ivAvatar.setOnClickListener { openProfile() }
        binding.tvWelcome.setOnClickListener { openProfile() }
    }

    private fun openProfile() {
        startActivity(Intent(this, EditProfileActivity::class.java).putExtra("userId", userId))
    }

    private fun showDepositDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Monto a depositar"
        }
        AlertDialog.Builder(this)
            .setTitle("Depositar dinero")
            .setView(input)
            .setPositiveButton("Depositar") { _, _ ->
                val amount = input.text.toString().toDoubleOrNull() ?: 0.0
                viewModel.deposit(amount)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}