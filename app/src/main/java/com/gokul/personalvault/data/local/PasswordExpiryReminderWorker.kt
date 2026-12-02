package com.gokul.personalvault.data.local

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * Compatibility no-op for expiry reminder work that may already be queued
 * on devices upgrading from older app versions.
 *
 * New password expiry reminders are no longer scheduled. Existing queued
 * reminder work completes silently without posting notifications.
 */
class PasswordExpiryReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {
    override fun doWork(): Result = Result.success()
}
