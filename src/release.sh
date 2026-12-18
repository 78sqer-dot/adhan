#!/bin/bash
# نشر نسخة جديدة: رقم إصدار + بناء موقّع + GitHub release + تحديث صفحة التركيب والتحقق من التنزيل
# الاستعمال: ./release.sh 11.1 12 [--dry]
#   المتغيرات: DRY=1 يبني ويتحقق فقط بلا نشر
set -e
V=$1; C=$2; DRY=0; [ "$3" = "--dry" ] && DRY=1; [ "${DRY:-0}" = "1" ] && DRY=1
[ -z "$V" ] || [ -z "$C" ] && { echo "usage: ./release.sh <versionName> <versionCode> [--dry]"; exit 1; }
SRC=$(cd "$(dirname "$0")" && pwd)
REPO=$(cd "$SRC/.." && pwd)
TAG="adhan-v$V"
SDK=${SDK:-/workspace/sdk}
GHF=${GHF:-/home/sandbox/.vault/github-78sqer-dot-personal-access-token-97a763/password}

cd "$SRC"
sed -i "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$C\"/; s/android:versionName=\"[^\"]*\"/android:versionName=\"$V\"/" AndroidManifest.xml
grep -n 'versionCode\|versionName' AndroidManifest.xml | head -2

./build.sh
APK=/workspace/build/adhan.apk
$SDK/android-14/aapt2 dump badging "$APK" 2>/dev/null | head -1 | grep -q "versionCode='$C' versionName='$V'" \
  || { echo "BADGING MISMATCH"; exit 1; }
$SDK/android-14/apksigner verify "$APK" || { echo "SIGNATURE INVALID"; exit 1; }
MD5=$(md5sum "$APK" | cut -d' ' -f1); SZ=$(stat -c%s "$APK")
echo "versionName=$V versionCode=$C size=$SZ md5=$MD5"

if [ "$DRY" = "1" ]; then
  cd "$REPO" && git checkout -- src/AndroidManifest.xml
  echo "DRY RUN OK (لم يُنشر شيء، ورُجِع رقم الإصدار)"
  exit 0
fi

T=$(cat "$GHF")
RID=$(curl -s -X POST -H "Authorization: token $T" -H "Content-Type: application/json" \
  -d "{\"tag_name\":\"$TAG\",\"name\":\"adhan v$V\",\"body\":\"${BODY:-نسخة $V}\",\"draft\":false,\"prerelease\":false}" \
  https://api.github.com/repos/78sqer-dot/adhan/releases | jq -r '.id')
[ "$RID" = "null" ] && { echo "RELEASE CREATE FAILED"; exit 1; }
curl -s -X POST -H "Authorization: token $T" -H "Content-Type: application/vnd.android.package-archive" \
  --data-binary @"$APK" "https://uploads.github.com/repos/78sqer-dot/adhan/releases/$RID/assets?name=adhan.apk" \
  | jq -r '"asset size="+(.size|tostring)+" state="+(.state//"-")'

cd "$REPO"
sed -i "s|releases/download/adhan-v[0-9.]*/adhan.apk|releases/download/$TAG/adhan.apk|g" index.html README.md
cp "$APK" adhan.apk
git add -A && git -c commit.gpgsign=false commit -qm "v$V: نشر النسخة وتحديث روابط التركيب" && echo COMMITTED
git push -q "https://x-access-token:$T@github.com/78sqer-dot/adhan.git" HEAD:main && echo PUSHED
sleep 20
curl -sL -m 90 -o /tmp/verify.apk "https://github.com/78sqer-dot/adhan/releases/download/$TAG/adhan.apk"
echo "downloaded md5=$(md5sum /tmp/verify.apk | cut -d' ' -f1) (expected $MD5)"
$SDK/android-14/apksigner verify /tmp/verify.apk && echo DOWNLOAD_SIGNED_OK
