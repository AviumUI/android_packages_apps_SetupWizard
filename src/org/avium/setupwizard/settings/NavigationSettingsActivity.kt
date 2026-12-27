/*
 * Copyright (C) 2026 The AviumUI Project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.avium.setupwizard.settings

import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import android.view.View
import android.view.WindowManagerPolicyConstants.NAV_BAR_MODE_3BUTTON_OVERLAY
import android.view.WindowManagerPolicyConstants.NAV_BAR_MODE_GESTURAL_OVERLAY
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.materialswitch.MaterialSwitch
import org.avium.setupwizard.NAVIGATION_OPTION_KEY
import org.avium.setupwizard.R
import org.avium.setupwizard.SetupWizardApp
import org.avium.setupwizard.base.BaseSetupWizardActivity
import org.avium.setupwizard.util.SetupWizardUtils
import org.avium.setupwizard.util.updateCheckedIcons

class NavigationSettingsActivity : BaseSetupWizardActivity() {

    private var selection: String = NAV_BAR_MODE_GESTURAL_OVERLAY

    private lateinit var hideGesturalHint: MaterialSwitch
    private lateinit var hideGesturalHintCard: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setDescriptionText(getString(R.string.navigation_summary))

        val modeGroup = findViewById<MaterialButtonToggleGroup>(R.id.navigation_mode_group)
        val gestureButton = findViewById<MaterialButton>(R.id.mode_gesture)
        val swKeysButton = findViewById<MaterialButton>(R.id.mode_sw_keys)
        val navigationIllustration = findViewById<LottieAnimationView>(R.id.navigation_illustration)
        hideGesturalHint = findViewById(R.id.hide_navigation_hint)
        hideGesturalHintCard = findViewById(R.id.hide_navigation_hint_card)

        hideGesturalHint.isChecked =
            Settings.Secure.getIntForUser(
                contentResolver,
                NAVIGATION_BAR_HINT_KEY,
                1,
                UserHandle.USER_CURRENT,
            ) == 0
        hideGesturalHintCard.setOnClickListener { hideGesturalHint.toggle() }

        modeGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) {
                return@addOnButtonCheckedListener
            }
            when (checkedId) {
                R.id.mode_gesture -> {
                    selection = NAV_BAR_MODE_GESTURAL_OVERLAY
                    navigationIllustration.setAnimation(R.raw.lottie_system_nav_fully_gestural)
                    setHintRevealed(revealed = true)
                }

                R.id.mode_sw_keys -> {
                    selection = NAV_BAR_MODE_3BUTTON_OVERLAY
                    navigationIllustration.setAnimation(R.raw.lottie_system_nav_3_button)
                    setHintRevealed(revealed = false)
                }
            }
            modeGroup.updateCheckedIcons(R.drawable.ic_check)
            navigationIllustration.playAnimation()
        }

        val hasGestural = SetupWizardUtils.isPackageInstalled(this, NAV_BAR_MODE_GESTURAL_OVERLAY)
        val has3Button = SetupWizardUtils.isPackageInstalled(this, NAV_BAR_MODE_3BUTTON_OVERLAY)
        var available = 0

        if (hasGestural) {
            available++
        } else {
            gestureButton.visibility = View.GONE
            selection = NAV_BAR_MODE_3BUTTON_OVERLAY
            modeGroup.check(R.id.mode_sw_keys)
        }

        if (has3Button) {
            available++
        } else {
            swKeysButton.visibility = View.GONE
        }

        if (!SetupWizardUtils.hasNavigationBar() || available <= 1) {
            if (available == 1) {
                SetupWizardApp.settingsBundle.putString(NAVIGATION_OPTION_KEY, selection)
            }
            finishAction(RESULT_OK)
            return
        }

        modeGroup.updateCheckedIcons(R.drawable.ic_check)
        setHintRevealed(selection == NAV_BAR_MODE_GESTURAL_OVERLAY)
    }

    private fun setHintRevealed(revealed: Boolean) {
        hideGesturalHintCard.visibility = if (revealed) View.VISIBLE else View.GONE
    }

    override fun onNextPressed() {
        SetupWizardApp.settingsBundle.putString(NAVIGATION_OPTION_KEY, selection)
        val hideHint = hideGesturalHint.isChecked
        Settings.Secure.putIntForUser(
            contentResolver,
            NAVIGATION_BAR_HINT_KEY,
            if (hideHint) 0 else 1,
            UserHandle.USER_CURRENT,
        )
        super.onNextPressed()
    }

    override val layoutResId = R.layout.setup_navigation

    override val titleResId = R.string.setup_navigation

    override val iconResId = R.drawable.ic_navigation

    companion object {
        private const val NAVIGATION_BAR_HINT_KEY = "navigation_bar_hint"
    }
}
