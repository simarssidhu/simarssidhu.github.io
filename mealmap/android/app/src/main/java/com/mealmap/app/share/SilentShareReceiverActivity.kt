package com.mealmap.app.share

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.mealmap.app.R
import java.util.concurrent.TimeUnit

/**
 * Translucent no-UI Activity receiving ACTION_SEND (text/plain) from TikTok, Instagram,
 * YouTube, or Chrome. Enqueues IngestRecipeWorker, shows a brief Toast, and finishes immediately.
 */
class SilentShareReceiverActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedText = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else {
            null
        }

        val extractedUrl = extractFirstHttpUrl(sharedText)
        if (extractedUrl != null) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<IngestRecipeWorker>()
                .setInputData(workDataOf(IngestRecipeWorker.KEY_SHARED_URL to extractedUrl))
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(applicationContext).enqueue(workRequest)
            Toast.makeText(
                applicationContext,
                getString(R.string.saved_to_cookbook_toast),
                Toast.LENGTH_SHORT
            ).show()
        }

        finish()
    }

    companion object {
        private val URL_REGEX = Regex("""https?://\S+""")

        fun extractFirstHttpUrl(rawText: String?): String? {
            if (rawText.isNullOrBlank()) return null
            return URL_REGEX.find(rawText)?.value?.trimEnd('.', ',', ')', ']')
        }
    }
}
