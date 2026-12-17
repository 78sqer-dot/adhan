#!/bin/bash
set -e
SDK=/workspace/sdk
BT=$SDK/android-14
PLAT=$SDK/android-35/android.jar
cd /workspace/adhan/app
rm -rf ../build && mkdir -p ../build/gen ../build/classes ../build/dex
$BT/aapt2 compile --dir res -o ../build/res.zip
$BT/aapt2 link -o ../build/base.apk -I $PLAT --manifest AndroidManifest.xml \
  -R ../build/res.zip --java ../build/gen --auto-add-overlay \
  --min-sdk-version 24 --target-sdk-version 34 -A assets
# -encoding UTF-8 إلزامي: بدونه يُترجم النص العربي إلى محارف بديلة (؟) وتظهر مربعات بالإشعار
java -Dfile.encoding=UTF-8 -jar $SDK/ecj-3.33.0.jar -1.8 -nowarn -encoding UTF-8 -bootclasspath $PLAT -d ../build/classes \
  $(find java ../build/gen -name '*.java')
$BT/d8 --lib $PLAT --min-api 24 --output ../build/dex $(find ../build/classes -name '*.class')
python3 /workspace/adhan/zipdex.py
python3 /workspace/adhan/checkar.py
$BT/zipalign -p -f 4 ../build/base.apk ../build/aligned.apk
if [ -f /workspace/adhan/keys/adhan.jks ]; then
  $BT/apksigner sign --ks /workspace/adhan/keys/adhan.jks --ks-pass file:/workspace/adhan/keys/pass.txt \
    --out ../build/adhan.apk ../build/aligned.apk
else
  cp ../build/aligned.apk ../build/adhan.apk
fi
ls -la ../build/adhan.apk
