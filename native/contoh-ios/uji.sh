#!/bin/bash
# Bangun aplikasi contoh dan pakai di simulator iPhone dan iPad. Hanya jalan di Mac dengan Xcode.
# Foto dan hasilnya masuk ke contoh-ios/build/. Jalankan: ./uji.sh
set -euo pipefail
cd "$(dirname "$0")"; mkdir -p build/foto
VERSI=$(sed -n 's/.*"version": "\(.*\)".*/\1/p' ../../package.json | head -1)
ATUR=(-project Contoh.xcodeproj -scheme Contoh -derivedDataPath build/dd "MARKETING_VERSION=$VERSI")
xcodebuild -version; xcrun simctl list devicetypes | grep -E 'iPhone|iPad' | tail -25

# Satu iPhone biasa, satu iPhone terkecil, satu iPad, dan iPhone lipat kalau simulatornya ada
xcrun simctl list devices available -j | python3 -c '
import json, re, sys
d = json.load(sys.stdin)["devices"]
r = max((k for k in d if "iOS" in k and d[k]), key=lambda k: [int(x) for x in re.findall(r"\d+", k)])
def pilih(peran, pola, pakai=set()):
    for p in pola:
        for h in d[r]:
            if re.search(p, h["name"]) and h["udid"] not in pakai: pakai.add(h["udid"]); print(peran, h["udid"], h["name"].replace(" ", "_")); return
pilih("iphone", [r"^iPhone \d+ Pro$", r"^iPhone \d+$", r"^iPhone"])
pilih("kecil", [r"^iPhone SE", r"^iPhone \d+e$", r"mini"])
pilih("lipat", [r"Fold", r"Duo", r"Ultra"])
pilih("ipad", [r"^iPad mini", r"^iPad Air 11", r"^iPad"])
' | tee build/alat.txt

xcodebuild build-for-testing "${ATUR[@]}" -destination 'generic/platform=iOS Simulator' ARCHS=arm64 -quiet
GAGAL=0
while read -r PERAN UDID NAMA; do
  F="$PWD/build/foto/$PERAN"; mkdir -p "$F"; echo "== $PERAN: $NAMA"
  PILIH=(); [ "$PERAN" = iphone ] || PILIH=(-only-testing:Uji/UjiAplikasi/testSemuaLayar -only-testing:Uji/UjiAplikasi/testTanggalDanPilihan -only-testing:Uji/UjiAplikasi/testMendatar -only-testing:Uji/UjiAplikasi/testMengisiFormulir)
  xcrun simctl boot "$UDID" 2>/dev/null || true; xcrun simctl bootstatus "$UDID" -b >/dev/null
  # Papan ketik layar harus tampil, dan tanpa layar perkenalan "geser untuk mengetik"
  xcrun simctl spawn "$UDID" defaults write com.apple.keyboard.preferences DidShowContinuousPathIntroduction -bool true || true
  TEST_RUNNER_FOTO="$F" xcodebuild test-without-building "${ATUR[@]}" -destination "id=$UDID" -resultBundlePath "build/$PERAN.xcresult" ${PILIH[@]+"${PILIH[@]}"} > "build/$PERAN.log" 2>&1 || GAGAL=1
  grep -E "Test Case .*(passed|failed)|error:|^PINDAH" "build/$PERAN.log" | cut -c1-400 || true
  xcrun simctl shutdown "$UDID" || true
done < build/alat.txt
# ULANG=6 ./uji.sh : ulangi sentuhan dan ketikan di semua alat, untuk mencari kegagalan yang hanya kadang muncul
if [ -n "${ULANG:-}" ]; then while read -r PERAN UDID NAMA; do
  echo "== ulang $ULANG kali, $PERAN: $NAMA"; xcrun simctl boot "$UDID" 2>/dev/null || true; xcrun simctl bootstatus "$UDID" -b >/dev/null
  mkdir -p "build/foto/ulang-$PERAN"
  TEST_RUNNER_FOTO="$PWD/build/foto/ulang-$PERAN" xcodebuild test-without-building "${ATUR[@]}" -destination "id=$UDID" -test-iterations "$ULANG" -only-testing:Uji/UjiAplikasi/testMengisiFormulir -only-testing:Uji/UjiAplikasi/testGelap > "build/ulang-$PERAN.log" 2>&1 || GAGAL=1
  grep -E "Test Case .*(passed|failed)|error:|^PINDAH" "build/ulang-$PERAN.log" | cut -c1-400 || true; xcrun simctl shutdown "$UDID" || true
done < build/alat.txt; fi
exit $GAGAL
