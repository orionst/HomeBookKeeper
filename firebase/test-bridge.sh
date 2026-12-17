#!/bin/bash
# Run from the repository root with one disposable Android emulator attached.
set -eu
work=$(mktemp -d)
export HBK_BRIDGE=$(uuidgen | tr '[:upper:]' '[:lower:]')
export HBK_READY="$work/ready"
cat > "$work/isolated.gradle" <<'GRADLE'
beforeProject { project ->
    project.pluginManager.withPlugin("com.android.application") {
        project.android.buildTypes.debug.applicationIdSuffix = ".kmptest"
    }
}
GRADLE
adb reverse tcp:9099 tcp:9099
adb reverse tcp:8080 tcp:8080
trap 'adb reverse --remove tcp:9099; adb reverse --remove tcp:8080' EXIT
./gradlew :composeApp:desktopTest --tests '*desktopToAndroid*' --no-configuration-cache --rerun-tasks > "$work/desktop.log" 2>&1 &
desktop=$!
echo "Desktop log: $work/desktop.log"
while [ ! -f "$HBK_READY" ]; do
    kill -0 "$desktop" || { tail -30 "$work/desktop.log"; exit 1; }
    sleep 1
done
./gradlew :app:connectedDebugAndroidTest -I "$work/isolated.gradle" \
    -Pandroid.testInstrumentationRunnerArguments.bridge="$HBK_BRIDGE" --no-configuration-cache
wait "$desktop"
tail -4 "$work/desktop.log"
