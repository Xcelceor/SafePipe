/*
 * SPDX-FileCopyrightText: 2026 SafePipe contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.settings

import android.content.Context
import android.os.SystemClock
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import java.security.MessageDigest
import java.security.SecureRandom
import org.schabi.newpipe.R

/**
 * SafePipe parental controls.
 *
 * The parental code is never stored in plain text: only a salted SHA-256 hash is kept in the
 * default shared preferences. When search is blocked, entering the code unlocks search for
 * [UNLOCK_DURATION_MS] (or until the app process is killed, whichever comes first).
 */
object ParentalControl {
    /** How long search stays unlocked after the correct code has been entered. */
    private const val UNLOCK_DURATION_MS = 30L * 60L * 1000L

    private const val MIN_PIN_LENGTH = 4
    private const val MAX_PIN_LENGTH = 12

    /** After this many wrong codes in a row, code entry is paused for [LOCKOUT_MS]. */
    private const val MAX_FAILED_ATTEMPTS = 5
    private const val LOCKOUT_MS = 60L * 1000L

    @Volatile
    private var searchUnlockedUntil = 0L

    /** Whether settings were unlocked in the current settings session. */
    @Volatile
    @JvmStatic
    var isSettingsUnlocked = false

    @Volatile
    private var failedAttempts = 0

    @Volatile
    private var lockedOutUntil = 0L

    private fun prefs(context: Context) = PreferenceManager.getDefaultSharedPreferences(context)

    @JvmStatic
    fun hasPin(context: Context): Boolean {
        return !prefs(context)
            .getString(context.getString(R.string.parental_pin_hash_key), null)
            .isNullOrEmpty()
    }

    /** Whether the "block search" parental setting is active (requires a code to be set). */
    @JvmStatic
    fun isSearchBlockEnabled(context: Context): Boolean {
        return hasPin(context) &&
            prefs(context).getBoolean(context.getString(R.string.parental_block_search_key), false)
    }

    /** Whether the user may currently use search. */
    @JvmStatic
    fun isSearchAllowed(context: Context): Boolean {
        return !isSearchBlockEnabled(context) ||
            SystemClock.elapsedRealtime() < searchUnlockedUntil
    }

    /** Immediately re-locks search (if search blocking is enabled). */
    @JvmStatic
    fun lockSearch() {
        searchUnlockedUntil = 0L
    }

    /**
     * Runs [action] right away if search is allowed, otherwise asks for the parental code first
     * and runs [action] only if the code is correct.
     */
    @JvmStatic
    fun runWithSearchAccess(context: Context, action: Runnable) {
        if (isSearchAllowed(context)) {
            action.run()
            return
        }
        askForPin(context, R.string.parental_unlock_search_title) {
            searchUnlockedUntil = SystemClock.elapsedRealtime() + UNLOCK_DURATION_MS
            action.run()
        }
    }

    /**
     * Shows a dialog asking for the current parental code and runs [onSuccess] if it is correct.
     * If no code has been set yet, [onSuccess] runs immediately.
     */
    @JvmStatic
    fun askForPin(context: Context, @StringRes title: Int, onSuccess: Runnable) {
        askForPinOrElse(context, title, onSuccess, null)
    }

    /**
     * Like [askForPin], but runs [onFail] if the dialog is cancelled, the code is wrong,
     * or code entry is temporarily paused after too many wrong attempts.
     */
    @JvmStatic
    fun askForPinOrElse(
        context: Context,
        @StringRes title: Int,
        onSuccess: Runnable,
        onFail: Runnable?
    ) {
        if (!hasPin(context)) {
            onSuccess.run()
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now < lockedOutUntil) {
            val seconds = ((lockedOutUntil - now) / 1000L) + 1
            Toast.makeText(
                context,
                context.getString(R.string.parental_too_many_attempts, seconds),
                Toast.LENGTH_LONG
            ).show()
            onFail?.run()
            return
        }

        val input = pinField(context, R.string.parental_pin_hint)
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setView(wrap(context, input))
            .setPositiveButton(R.string.ok) { _, _ ->
                if (checkPin(context, input.text.toString())) {
                    failedAttempts = 0
                    onSuccess.run()
                } else {
                    failedAttempts++
                    if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                        failedAttempts = 0
                        lockedOutUntil = SystemClock.elapsedRealtime() + LOCKOUT_MS
                    }
                    Toast.makeText(context, R.string.parental_wrong_pin, Toast.LENGTH_SHORT)
                        .show()
                    onFail?.run()
                }
            }
            .setNegativeButton(R.string.cancel) { _, _ -> onFail?.run() }
            .setOnCancelListener { onFail?.run() }
            .create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        dialog.show()
        input.requestFocus()
    }

    /**
     * Shows a dialog to choose a new parental code (entered twice) and runs [onPinSet] once the
     * code has been saved. Callers must verify the old code first if one exists.
     */
    @JvmStatic
    fun showSetPinDialog(context: Context, onPinSet: Runnable?) {
        val first = pinField(context, R.string.parental_new_pin_hint)
        val second = pinField(context, R.string.parental_confirm_pin_hint)
        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.parental_set_pin_title)
            .setMessage(context.getString(R.string.parental_set_pin_message, MIN_PIN_LENGTH))
            .setView(wrap(context, first, second))
            .setPositiveButton(R.string.ok, null) // overridden below to keep dialog open on error
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val pin = first.text.toString()
                when {
                    pin.length < MIN_PIN_LENGTH -> first.error =
                        context.getString(R.string.parental_pin_too_short, MIN_PIN_LENGTH)
                    pin != second.text.toString() -> second.error =
                        context.getString(R.string.parental_pin_mismatch)
                    else -> {
                        setPin(context, pin)
                        lockSearch()
                        Toast.makeText(context, R.string.parental_pin_saved, Toast.LENGTH_SHORT)
                            .show()
                        dialog.dismiss()
                        onPinSet?.run()
                    }
                }
            }
        }
        dialog.show()
        first.requestFocus()
    }

    private fun setPin(context: Context, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        prefs(context).edit {
            putString(context.getString(R.string.parental_pin_salt_key), salt)
            putString(context.getString(R.string.parental_pin_hash_key), hash(salt, pin))
        }
    }

    private fun checkPin(context: Context, pin: String): Boolean {
        val prefs = prefs(context)
        val salt = prefs.getString(context.getString(R.string.parental_pin_salt_key), null)
        val stored = prefs.getString(context.getString(R.string.parental_pin_hash_key), null)
        if (salt == null || stored == null) {
            return false
        }
        return MessageDigest.isEqual(
            hash(salt, pin).toByteArray(),
            stored.toByteArray()
        )
    }

    private fun hash(salt: String, pin: String): String {
        return MessageDigest.getInstance("SHA-256")
            .digest((salt + pin).toByteArray(Charsets.UTF_8))
            .toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun pinField(context: Context, @StringRes hint: Int): EditText {
        return EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(MAX_PIN_LENGTH))
            setHint(hint)
            isSingleLine = true
        }
    }

    private fun wrap(context: Context, vararg views: View): View {
        val padding = (24 * context.resources.displayMetrics.density).toInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding / 2, padding, 0)
            views.forEach { addView(it) }
        }
    }
}
