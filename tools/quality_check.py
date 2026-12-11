from pathlib import Path
import xml.etree.ElementTree as ET
import re
root = Path(__file__).resolve().parents[1]
app = root / "app"
ns = "{http://schemas.android.com/apk/res/android}"
manifest = ET.parse(app / "src/main/AndroidManifest.xml").getroot()
for path in (app / "src/main/res").rglob("*.xml"):
    ET.parse(path)
a = manifest.find("application")
assert a.get(ns + "allowBackup") == "false"
assert a.get(ns + "usesCleartextTraffic") == "false"
assert a.get(ns + "debuggable") != "true"
for element in a:
    if element.tag in ("provider", "receiver", "service", "activity") and element.get(ns + "exported") == "true":
        assert element.get(ns + "name") in (".MainActivity", ".MagicWidgetSettings") or element.get(ns + "permission") == "android.permission.BIND_JOB_SERVICE", element.attrib
for path in root.rglob("*"):
    if path.is_file() and ".git" not in path.parts and "build" not in path.parts:
        assert path.suffix.lower() not in (".p12", ".jks", ".keystore", ".pem", ".key"), path
        if path.suffix == ".json":
            assert not re.search(r'"private_key"\s*:', path.read_text(encoding="utf-8")), path
config = (app / "build.gradle").read_text()
assert "versionCode 159" in config and "versionName '4.29.8'" in config
assert "minifyEnabled true" in config and "signingConfig signingConfigs.permanent" in config
workflow = (root / ".github/workflows/build.yml").read_text()
assert "assembleRelease" in workflow and "apksigner" in workflow
assert "assembleDebug" not in workflow
assert "upload-artifact" not in (root / ".github/workflows/generate-key.yml").read_text()
print("Static quality checks passed: XML, manifest exposure, release configuration, signing-key exclusion.")

# Fast startup: no artificial splash duration or frame-commit dependency.
main = (app / "src/main/java/com/masterpro/app/MainActivity.java").read_text()
startup = main.split("public void onCreate(Bundle state)", 1)[1].split("private boolean identityStarting433;", 1)[0]
assert "welcomeDelay" not in main
assert "postDelayed" not in startup and "registerFrameCommitCallback" not in startup and "addOnDrawListener" not in startup
assert "showIdentity433();" in startup
assert "if(!startupPending497 || paused473 || isFinishing() || isDestroyed()) return;" in startup
assert startup.index("startupPending497=false;") < startup.index("setupCloud48();")
assert main.count("setupCloud48();") == 1
assert "paused473=false;if(startupPending497)cloudHandler48.post(this::startCloud497);" in main
print("Fast startup checks passed: no fixed welcome delay; one guarded initialization on active resume.")

# Performance invariants; no changes to security checks or fixed launch delay.
assert 'MagicPerformance498.hex(bytes)' in main
assert 'Map<String,int[]> stats=teamStats498()' in main
assert 'MagicSearch.intersectsPhones498' in main
assert 'List<DocumentSnapshot> before=old.getDocuments(),after=next.getDocuments()' in main
assert 'cloudHandler48.post(chatListRefresh498)' in main
assert 'ownNameRequest498!=token' in main
assert 'entry.encodedBytes' in main and 'entry.blob.toBytes().length' not in main
assert 'onTrimMemory(int level)' in main and 'thumbnailCache4150.evictAll()' in main
print('Performance checks passed: bounded caches, batched chat list, single-pass team statistics, request guard.')
