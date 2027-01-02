#!/bin/bash
# Nyalakan emulator Android tanpa layar lalu jalankan uji.py. Untuk GitHub Actions (Ubuntu dengan KVM).
# Kalau HP atau emulator sudah tersambung, langsung saja: python3 uji.py berkas.apk folder-foto
set -euo pipefail
cd "$(dirname "$0")"; SDK="$ANDROID_HOME/cmdline-tools/latest/bin"; GAMBAR="system-images;android-35;default;x86_64"; LOG=/tmp/emulator.log
# avdmanager dan emulator bisa memakai folder bawaan yang berbeda, jadi ditentukan di sini
export ANDROID_AVD_HOME="$HOME/.android/avd" PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"; mkdir -p "$ANDROID_AVD_HOME"
sudo chmod 666 /dev/kvm
(yes || true) | "$SDK/sdkmanager" "platform-tools" "emulator" "$GAMBAR" >/dev/null
echo no | "$SDK/avdmanager" create avd -n fy -k "$GAMBAR" -d pixel_6 --force >/dev/null; emulator -list-avds
emulator -avd fy -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect >"$LOG" 2>&1 & P=$!
trap 'kill $P 2>/dev/null || true' EXIT
for i in $(seq 1 150); do
  kill -0 $P 2>/dev/null || { echo "Emulator berhenti sendiri:"; tail -30 "$LOG"; exit 1; }
  [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && break
  [ "$i" = 150 ] && { echo "Emulator tidak selesai menyala dalam 5 menit:"; tail -30 "$LOG"; exit 1; }
  sleep 2
done
echo "Emulator menyala"; adb shell input keyevent 82; adb shell settings put secure show_ime_with_hard_keyboard 1
python3 -u uji.py build/outputs/apk/release/contoh-android-release.apk build/foto
