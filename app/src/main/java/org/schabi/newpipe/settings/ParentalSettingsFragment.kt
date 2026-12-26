/*
 * SPDX-FileCopyrightText: 2026 SafePipe contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.settings

import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.SwitchPreferenceCompat
import org.schabi.newpipe.R

/**
 * SafePipe "Parental controls" settings screen.
 *
 * Once a parental code is set, the whole settings screen requires it (see SettingsActivity);
 * changing the code additionally asks for the current one.
 */
class ParentalSettingsFragment : BasePreferenceFragment() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResourceRegistry()

        val blockSearch =
            requirePreference<SwitchPreferenceCompat>(R.string.parental_block_search_key)
        val changePin = requirePreference<Preference>(R.string.parental_change_pin_key)

        blockSearch.setOnPreferenceChangeListener { _, newValue ->
            val enable = newValue as Boolean
            val context = requireContext()
            val apply = Runnable {
                blockSearch.isChecked = enable
                ParentalControl.lockSearch()
                updateSummaries()
            }

            if (enable && !ParentalControl.hasPin(context)) {
                // A code is needed before search can be blocked
                ParentalControl.showSetPinDialog(context, apply)
            } else {
                // Settings can only be opened with the code, so no need to ask again here
                apply.run()
            }
            false // the value is applied manually above
        }

        changePin.setOnPreferenceClickListener {
            val context = requireContext()
            ParentalControl.askForPin(context, R.string.parental_enter_current_pin_title) {
                ParentalControl.showSetPinDialog(context) { updateSummaries() }
            }
            true
        }

        updateSummaries()
    }

    private fun updateSummaries() {
        val changePin = findPreference<Preference>(getString(R.string.parental_change_pin_key))
            ?: return
        val hasPin = ParentalControl.hasPin(requireContext())
        changePin.setTitle(
            if (hasPin) R.string.parental_change_pin_title else R.string.parental_set_pin_title
        )
        changePin.setSummary(
            if (hasPin) R.string.parental_change_pin_summary else R.string.parental_no_pin_summary
        )
    }
}
