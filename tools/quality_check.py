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
assert "versionCode 162" in config and "versionName '4.30.1'" in config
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

# Live Order: a device-local session, existing order handlers, private notification actions.
live = (app / 'src/main/java/com/masterpro/app/MagicLiveOrder499.java').read_text()
assert 'FLAG_IMMUTABLE' in live and 'VISIBILITY_SECRET' in live and 'setUsesChronometer(true)' in live
assert 'setTimeoutAfter(validFor)' in live and 'new NotificationChannel(CHANNEL' in live
assert 'getSharedPreferences("mp_live499_"+account' in live
assert 'uid48.equals(account)||!s.token.equals(token)' in main
assert 'case "close":if(canFinish475(o))quickFinish475(s.id)' in main
assert 'case "work":if(cloudOwner48||right495("editNotes495")||tfRight496("tfEditPrice496"))editOrder(index)' in main
assert 'MagicLiveOrder499.reconcile(c,uid,owner(c),a)' in (app/'src/main/java/com/masterpro/app/MagicSmartReminder.java').read_text()
assert 'livePhotoAccount499' in main and 'livePhotoToken499' in main and '20L*1024*1024' in main
assert 'FirebaseFirestore' not in live and 'startForeground' not in live
print('Live Order structural checks passed: local session, immutable notification intents, access checks, existing edit/close actions.')

# Multi-contact: no schema change, existing owner-only client edit and search paths.
assert '+ Добавить номер телефона' in main and 'MagicMultiContact430.join(numbers)' in main
assert 'if(cloudOwner48){Button addPhone430' in main and 'lockForm496(clientCard)' in main
assert 'contactAppend430=true;openContactPicker(true)' in main
assert 'merged.addAll(picked)' in main and 'copyPhone430(values[w])' in main
assert 'for(String n:displayPhones430)expressRow475' in main
assert 'o.put("phone", collectPhones(phones))' in main
print('Multi-contact structural checks passed: add/delete, ordered phones, owner guard, existing storage and individual copy.')

# Express Pro: both lists share a display-only component, existing action/permission pathways.
assert 'expressList431(parent,index,false);' in main
assert 'expressList431(parent,index,"Заказы".equals(page)&&!warrantyScreen);' in main
express = main.split('private void expressList431(',1)[1].split('private ListView list41;',1)[0]
for snippet in ('MagicExpress431.fault','MagicExpress431.dateLabel','MagicExpress431.showAmount','balanceRight497("reward")','balanceRight497("price")','copyPhone430(current.optString("phone"))','callClient(current.optString("phone"))','quickStatus(i)','startLive499(id)','liveEligible499(current)','addClosure4243(c,o,0,false)','toggle401(orders.optJSONObject(i))','setSingleLine(false)'):
    assert snippet in express, snippet
assert 'save()' not in express and 'FirebaseFirestore' not in express and 'setOnTouchListener' not in express
assert 'current493(account,epoch)' in main and 'key.equals(MagicLiveOrder499.key(current))' in main
print('Express Pro structural checks passed: shared cards, existing actions, account guard, balance permissions, selection, no new database writes.')
