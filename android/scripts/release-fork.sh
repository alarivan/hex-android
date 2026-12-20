#!/usr/bin/env bash
# Builds the fork's signed release and archives it under ~/Releases/hex-android/v<versionName>-<versionCode>/
# (AAB, APK, R8 mapping, SHA256SUMS), signed with the fork key in ~/.config/hex-android-fork/. Refuses to overwrite an
# archived version: bump versionName/versionCode in android/version.properties first. Run it as `mise run android:release`.
set -euo pipefail
cd "$(dirname "$0")/.."

name=$(sed -n 's/^versionName=//p' version.properties)
code=$(sed -n 's/^versionCode=//p' version.properties)
dest=${RELEASES_DIR:-$HOME/Releases/hex-android}/v$name-$code

[ -e "$dest" ] && { echo "v$name-$code is already archived at $dest; bump the version first" >&2; exit 1; }
[ -z "$(git status --porcelain)" ] || { echo "working tree is dirty; commit first so the archive matches a commit" >&2; exit 1; }

export HEX_ANDROID_KEYSTORE_PROPERTIES=${HEX_ANDROID_KEYSTORE_PROPERTIES:-$HOME/.config/hex-android-fork/keystore.properties}
mise exec -- ./gradlew :app:bundleRelease :app:assembleRelease --console=plain -q
out=app/build/outputs
mkdir -p "$dest"
cp "$out/bundle/release/app-release.aab" "$dest/hex-android-v$name-$code.aab"
cp "$out/apk/release/app-release.apk" "$dest/hex-android-v$name-$code.apk"
cp "$out/mapping/release/mapping.txt" "$dest/mapping.txt"
git rev-parse HEAD > "$dest/commit.txt"
(cd "$dest" && sha256sum hex-android-v"$name-$code".* > SHA256SUMS)
git tag "v$name-$code"
echo "archived v$name-$code -> $dest"
