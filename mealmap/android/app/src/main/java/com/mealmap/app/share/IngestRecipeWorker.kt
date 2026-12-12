package com.mealmap.app.share

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mealmap.app.data.repository.MealMapRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException

@HiltWorker
class IngestRecipeWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MealMapRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val url = inputData.getString(KEY_SHARED_URL)
            ?.takeIf { it.isNotBlank() }
            ?: return Result.failure()

        return try {
            repository.ingestRecipeUrl(url)
            Result.success()
        } catch (e: IOException) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        } catch (_: Exception) {
            Result.failure()
        }
    }

    companion object {
        const val KEY_SHARED_URL = "shared_url"
    }
}
