package com.saif.able

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.saif.able.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Able_ResultDialog)
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        window?.setGravity(Gravity.CENTER)

        val extractedText = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        binding.resultInput.setText(extractedText)
        binding.resultInput.setSelection(binding.resultInput.length())

        binding.copyButton.setOnClickListener {
            copyToClipboard(binding.resultInput.text.toString())
            finish()
        }

        binding.dialogCard.setOnClickListener { /* Consume */ }
        binding.overlay.setOnClickListener { finish() }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.clipboard_label), text))
    }

    companion object {
        const val EXTRA_TEXT = "extra_text"
    }
}
