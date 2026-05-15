package com.sahyadri.samrakshane.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*

// ─── Date / Time ──────────────────────────────────────────────────────────────

fun Long.toFormattedDate(): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))

fun Long.toFormattedDateTime(): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(this))

fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000} min ago"
        diff < 86_400_000L -> "${diff / 3_600_000} hr ago"
        diff < 604_800_000L -> "${diff / 86_400_000} days ago"
        else -> this.toFormattedDate()
    }
}

// ─── Context helpers ──────────────────────────────────────────────────────────

fun Context.showToast(message: String) =
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    )
}

fun Context.openLocationSettings() {
    startActivity(
        Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    )
}

// ─── GPS / Distance ───────────────────────────────────────────────────────────

/**
 * Converts accuracy in metres to a human-readable label.
 */
fun Float.toAccuracyLabel(): String = when {
    this <= 5f -> "Excellent (${this.toInt()} m)"
    this <= 15f -> "Good (${this.toInt()} m)"
    this <= 50f -> "Fair (${this.toInt()} m)"
    else -> "Poor (${this.toInt()} m)"
}

// ─── Validation ───────────────────────────────────────────────────────────────

fun String.isValidEmail(): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(this.trim()).matches()

fun String.isValidPassword(): Boolean = this.length >= 6

// ─── Result helpers ───────────────────────────────────────────────────────────

inline fun <T> Result<T>.onSuccessOrLog(action: (T) -> Unit): Result<T> {
    onSuccess(action)
    onFailure { timber.log.Timber.e(it, "Operation failed") }
    return this
}
