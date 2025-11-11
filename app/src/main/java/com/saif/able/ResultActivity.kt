package com.saif.able

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.saif.able.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setFinishOnTouchOutside(true)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val recognizedText = intent.getStringExtra(EXTRA_RECOGNIZED_TEXT).orEmpty()
        binding.recognizedTextEdit.setText(recognizedText)

        binding.copyButton.setOnClickListener {
            copyTextToClipboard(binding.recognizedTextEdit.text.toString())
        }
    }

    private fun copyTextToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.clipboard_label), text))
        Toast.makeText(this, R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_RECOGNIZED_TEXT = "recognized_text"
    }
}
