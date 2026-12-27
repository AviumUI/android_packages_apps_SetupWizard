#!/bin/bash

adb root
adb wait-for-device
adb shell pm disable org.avium.setupwizard/org.avium.setupwizard.SetupWizardActivity || true
adb shell settings put global device_provisioned 1
adb shell settings put secure user_setup_complete 1
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
