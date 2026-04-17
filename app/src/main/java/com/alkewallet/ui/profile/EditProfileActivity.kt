package com.alkewallet.ui.profile

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.remote.RetrofitClient
import com.alkewallet.data.repository.WalletRepository
import com.alkewallet.databinding.ActivityEditProfileBinding
import com.alkewallet.util.Result
import com.alkewallet.viewmodel.TransactionViewModel
import com.alkewallet.viewmodel.TransactionViewModelFactory
import com.squareup.picasso.Picasso

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private var userId: Int = 0

    private val viewModel: TransactionViewModel by viewModels {
        val db = AppDatabase.getInstance(this)
        TransactionViewModelFactory(
            WalletRepository(db, RetrofitClient.api, db.userDao(), db.transactionDao()),
            userId
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra("userId", 1)

        viewModel.currentUser.observe(this) { user ->
            user ?: return@observe
            binding.tvName.text = user.name
            binding.tvEmail.text = user.email
            if (binding.etAvatarUrl.text.isNullOrBlank()) {
                binding.etAvatarUrl.setText(user.avatarUrl)
            }
            Picasso.get().load(user.avatarUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(binding.ivPreview)
        }

        binding.btnPreview.setOnClickListener {
            val url = binding.etAvatarUrl.text.toString().trim()
            if (url.isNotBlank()) {
                Picasso.get().load(url)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(binding.ivPreview)
            }
        }

        binding.btnSave.setOnClickListener {
            viewModel.updateAvatar(binding.etAvatarUrl.text.toString().trim())
        }

        viewModel.avatarState.observe(this) { state ->
            when (state) {
                is Result.Success -> {
                    Toast.makeText(this, "Foto actualizada", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Result.Error -> Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                else -> {}
            }
        }
    }
}