#!/bin/bash
# بناء APK بلا Gradle: aapt2 + ecj + d8 + zipalign + apksigner
set -e
SDK=${SDK:-/workspace/sdk}
BT=$SDK/android-14
PLAT=$SDK/android-35/android.jar
SRC=$(cd "$(dirname "$0")" && pwd)
OUT=${OUT:-/workspace/build}
KEY=${KEY:-/workspace/adhan/keys/adhan2.jks}
PASSF=${PASSF:-/workspace/adhan/keys/pass.txt}
cd "$SRC"
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"
rm -rf assets && cp -r web assets
$BT/aapt2 compile --dir res -o "$OUT/res.zip"
$BT/aapt2 link -o "$OUT/base.apk" -I "$PLAT" --manifest AndroidManifest.xml \
  -R "$OUT/res.zip" --java "$OUT/gen" --auto-add-overlay \
  --min-sdk-version 24 --target-sdk-version 34 -A assets
# -encoding UTF-8 إلزامي: بدونه يُترجم النص العربي إلى محارف بديلة
java -Dfile.encoding=UTF-8 -jar "$SDK/ecj-3.33.0.jar" -1.8 -nowarn -encoding UTF-8 -bootclasspath "$PLAT" -d "$OUT/classes" \
  $(find java "$OUT/gen" -name '*.java')
$BT/d8 --lib "$PLAT" --min-api 24 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
python3 tools/zipdex.py "$OUT"
python3 tools/checkar.py "$OUT"
$BT/zipalign -p -f 4 "$OUT/base.apk" "$OUT/aligned.apk"
$BT/apksigner sign --ks "$KEY" --ks-pass file:"$PASSF" --out "$OUT/adhan.apk" "$OUT/aligned.apk"
$BT/apksigner verify --print-certs "$OUT/adhan.apk" | head -3
ls -l "$OUT/adhan.apk"
