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
assert "versionCode 156" in config and "versionName '4.29.5'" in config
assert "minifyEnabled true" in config and "signingConfig signingConfigs.permanent" in config
workflow = (root / ".github/workflows/build.yml").read_text()
assert "assembleRelease" in workflow and "apksigner" in workflow
assert "assembleDebug" not in workflow
assert "upload-artifact" not in (root / ".github/workflows/generate-key.yml").read_text()
print("Static quality checks passed: XML, manifest exposure, release configuration, signing-key exclusion.")
