/*
 * Copyright (C) 2026 The AviumUI Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.avium.setupwizard.settings

import android.os.Bundle
import android.os.SystemProperties
import android.os.UserHandle
import android.provider.Settings
import android.util.Log
import org.avium.setupwizard.R
import org.avium.setupwizard.SetupWizardApp
import org.avium.setupwizard.base.BaseSetupWizardActivity
import org.avium.setupwizard.base.SetupToggle

class AviumFeaturesActivity : BaseSetupWizardActivity() {

    private val dynamicIslandItem by lazy { toggle(R.id.feature_dynamic_island) }
    private val statusBarLyricItem by lazy { toggle(R.id.feature_status_bar_lyric) }
    private val coloredIconsItem by lazy { toggle(R.id.feature_colored_icons) }
    private val launcherBlurItem by lazy { toggle(R.id.feature_launcher_blur) }
    private val pocketMistouchItem by lazy { toggle(R.id.feature_pocket_mistouch) }
    private val smartMistouchItem by lazy { toggle(R.id.feature_smart_mistouch) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setDescriptionText(
            getString(R.string.avium_features_description, getString(R.string.os_name))
        )

        bindToggle(dynamicIslandItem, KEY_FEATURE_DYNAMIC_ISLAND)
        bindToggle(statusBarLyricItem, KEY_FEATURE_STATUS_BAR_LYRIC)
        bindToggle(coloredIconsItem, KEY_FEATURE_COLORED_ICONS)
        bindToggle(launcherBlurItem, KEY_FEATURE_LAUNCHER_BLUR)
        bindToggle(pocketMistouchItem, KEY_FEATURE_POCKET_MISTOUCH)
        bindToggle(smartMistouchItem, KEY_FEATURE_SMART_MISTOUCH)
    }

    override fun onResume() {
        super.onResume()
        syncToggleState(dynamicIslandItem, KEY_FEATURE_DYNAMIC_ISLAND)
        syncToggleState(statusBarLyricItem, KEY_FEATURE_STATUS_BAR_LYRIC)
        syncToggleState(coloredIconsItem, KEY_FEATURE_COLORED_ICONS)
        syncToggleState(launcherBlurItem, KEY_FEATURE_LAUNCHER_BLUR)
        syncToggleState(pocketMistouchItem, KEY_FEATURE_POCKET_MISTOUCH)
        syncToggleState(smartMistouchItem, KEY_FEATURE_SMART_MISTOUCH)
    }

    override fun onNextPressed() {
        applySelections()
        super.onNextPressed()
    }

    private fun bindToggle(toggle: SetupToggle, key: String) {
        toggle.setOnCheckedChangeListener { isChecked ->
            SetupWizardApp.settingsBundle.putBoolean(key, isChecked)
        }
    }

    private fun syncToggleState(toggle: SetupToggle, key: String) {
        val bundle = SetupWizardApp.settingsBundle
        val checked = if (bundle.containsKey(key)) bundle.getBoolean(key, true) else true
        toggle.isChecked = checked
        bundle.putBoolean(key, checked)
    }

    private fun applySelections() {
        val bundle = SetupWizardApp.settingsBundle
        val cr = contentResolver

        val dynamicIsland = bundle.getBoolean(KEY_FEATURE_DYNAMIC_ISLAND, true)
        Settings.Secure.putIntForUser(
            cr,
            SETTING_DYNAMIC_ISLAND_ENABLED,
            if (dynamicIsland) 1 else 0,
            UserHandle.USER_CURRENT,
        )
        Settings.Secure.putIntForUser(
            cr,
            SETTING_DYNAMIC_ISLAND_MUSIC,
            if (dynamicIsland) 1 else 0,
            UserHandle.USER_CURRENT,
        )
        Settings.Secure.putIntForUser(
            cr,
            SETTING_DYNAMIC_ISLAND_LYRIC,
            if (dynamicIsland) 1 else 0,
            UserHandle.USER_CURRENT,
        )

        val statusBarLyric = bundle.getBoolean(KEY_FEATURE_STATUS_BAR_LYRIC, true)
        Settings.Secure.putStringForUser(
            cr,
            SETTING_STATUS_BAR_LYRIC,
            if (statusBarLyric) "1" else "0",
            UserHandle.USER_CURRENT,
        )

        val coloredIcons = bundle.getBoolean(KEY_FEATURE_COLORED_ICONS, true)
        Settings.System.putIntForUser(
            cr,
            SETTING_STATUSBAR_COLORED_ICONS,
            if (coloredIcons) 1 else 0,
            UserHandle.USER_CURRENT,
        )

        val launcherBlur = bundle.getBoolean(KEY_FEATURE_LAUNCHER_BLUR, true)
        runCatching {
            SystemProperties.set(PROP_LAUNCHER_BLUR, launcherBlur.toString())
        }.onFailure { Log.w(TAG, "Failed to set $PROP_LAUNCHER_BLUR", it) }

        val pocketMistouch = bundle.getBoolean(KEY_FEATURE_POCKET_MISTOUCH, true)
        Settings.Secure.putIntForUser(
            cr,
            SETTING_MISTOUCH_PREVENTION,
            if (pocketMistouch) 1 else 0,
            UserHandle.USER_CURRENT,
        )
        Settings.Secure.putIntForUser(
            cr,
            SETTING_MISTOUCH_AUTO_SLEEP,
            if (pocketMistouch) 1 else 0,
            UserHandle.USER_CURRENT,
        )

        val smartMistouch = bundle.getBoolean(KEY_FEATURE_SMART_MISTOUCH, true)
        Settings.Secure.putIntForUser(
            cr,
            SETTING_UNLOCKED_SMART_MISTOUCH,
            if (smartMistouch) 1 else 0,
            UserHandle.USER_CURRENT,
        )
    }

    override val layoutResId = R.layout.setup_avium_features

    override val titleResId = R.string.setup_avium_features

    override val iconResId = R.drawable.ic_avium_features

    override val itemEntriesResId = R.xml.avium_features_items

    companion object {
        private const val TAG = "AviumFeaturesActivity"

        const val KEY_FEATURE_DYNAMIC_ISLAND = "avium_suw_dynamic_island"
        const val KEY_FEATURE_STATUS_BAR_LYRIC = "avium_suw_status_bar_lyric"
        const val KEY_FEATURE_COLORED_ICONS = "avium_suw_colored_icons"
        const val KEY_FEATURE_LAUNCHER_BLUR = "avium_suw_launcher_blur"
        const val KEY_FEATURE_POCKET_MISTOUCH = "avium_suw_pocket_mistouch"
        const val KEY_FEATURE_SMART_MISTOUCH = "avium_suw_smart_mistouch"

        private const val SETTING_DYNAMIC_ISLAND_ENABLED = "avium_dynamic_island_enabled"
        private const val SETTING_DYNAMIC_ISLAND_MUSIC = "avium_dynamic_island_music_enabled"
        private const val SETTING_DYNAMIC_ISLAND_LYRIC = "avium_dynamic_island_lyric_enabled"
        private const val SETTING_STATUS_BAR_LYRIC = "status_bar_show_lyric"
        private const val SETTING_STATUSBAR_COLORED_ICONS = "statusbar_colored_icons"
        private const val PROP_LAUNCHER_BLUR = "persist.avium.launcherblur"
        private const val SETTING_MISTOUCH_PREVENTION = "nt_mistouch_prevention_enable"
        private const val SETTING_MISTOUCH_AUTO_SLEEP = "nt_mistouch_auto_sleep_enable"
        private const val SETTING_UNLOCKED_SMART_MISTOUCH = "avium_unlocked_smart_mistouch"
    }
}
