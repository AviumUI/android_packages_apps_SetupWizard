#!/bin/bash

adb root
adb wait-for-device
adb shell pm enable org.avium.setupwizard/org.avium.setupwizard.SetupWizardActivity || true
adb shell pm enable org.avium.setupwizard/org.avium.setupwizard.wizardmanager.WizardManager || true
adb shell pm enable org.avium.setupwizard/org.avium.setupwizard.backup.RestoreIntroActivity || true
adb shell pm enable org.avium.setupwizard/org.avium.setupwizard.system.DeviceSpecificActivity || true
adb shell pm enable org.avium.setupwizard/org.avium.setupwizard.user.ScreenLockActivity || true
adb shell settings put global device_provisioned 0
adb shell settings put secure user_setup_complete 0
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME -n org.avium.setupwizard/org.avium.setupwizard.SetupWizardActivity
