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
        assert element.get(ns + "name") in (".MainActivity", ".MagicWidgetSettings", ".MagicDropShare4323", ".MagicClientConnectShare4327") or element.get(ns + "permission") == "android.permission.BIND_JOB_SERVICE" or (element.get(ns + "name") == ".MagicCallScreening4319" and element.get(ns + "permission") == "android.permission.BIND_SCREENING_SERVICE"), element.attrib
for path in root.rglob("*"):
    if path.is_file() and ".git" not in path.parts and "build" not in path.parts:
        assert path.suffix.lower() not in (".p12", ".jks", ".keystore", ".pem", ".key"), path
        if path.suffix == ".json":
            assert not re.search(r'"private_key"\s*:', path.read_text(encoding="utf-8")), path
config = (app / "build.gradle").read_text()
assert "versionCode 261" in config and "versionName '4.40.0'" in config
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
assert "permissionResumeBlocked4391=!permissionGate4391.refresh();" in main
assert "if(!permissionResumeBlocked4391) resumeReady4391();" in main
assert "if(startupPending497)cloudHandler48.post(this::startCloud497);" in main
assert "if(!permissionGate4391.ready()) return;" in startup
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

# Retired local repair session; cleanup keeps historical photos.
assert not (app/'src/main/java/com/masterpro/app/MagicLiveOrder499.java').exists()
assert not (app/'src/main/java/com/masterpro/app/MagicLiveOrderClock499.java').exists()
for retired in ('liveCard499','startLive499','liveSession499','openLive499','Chronometer clock','Остановить таймер'):
    assert retired not in main, retired
assert 'LegacyRepairCleanup432.run(this)' in main
assert 'LegacyRepairCleanup432.run(c)' in (app/'src/main/java/com/masterpro/app/ReminderReceiver.java').read_text()
assert 'MagicLiveOrder499' not in (app/'src/main/java/com/masterpro/app/MagicSmartReminder.java').read_text()
assert 'recordStatus(o,"В работе")' in main and 'saveTeamForm496(id,uid48,rev,owner,"В работе"' in main
assert 'canStartRepair432' in main and 'right495("editStatus495")' in main
print('Simple Repair structural checks passed.')

# Multi-contact: no schema change, existing owner-only client edit and search paths.
assert '+ Добавить номер телефона' in main and 'MagicMultiContact430.join(numbers)' in main
assert 'if(cloudOwner48){Button addPhone430' in main and 'lockForm496(clientCard)' in main
assert 'contactAppend430=true;openContactPicker(true)' in main
assert 'merged.addAll(picked)' in main and 'copyPhone430(values[w])' in main
assert 'for(String n:displayPhones430)workspaceRow4397' in main
assert 'o.put("phone", collectPhones(phones))' in main
print('Multi-contact structural checks passed: add/delete, ordered phones, owner guard, existing storage and individual copy.')

# Express Pro: both lists share a display-only component, existing action/permission pathways.
assert 'expressList431(parent,index,false);' in main
assert 'expressList431(parent,index,"Заказы".equals(page)&&!warrantyScreen);' in main
express = main.split('private void expressList431(',1)[1].split('private ListView list41;',1)[0]
for snippet in ('MagicExpress431.present','MagicExpress431.dateLabel','MagicExpress431.showAmount','balanceRight497("reward")','balanceRight497("cost")','copyPhone430(current.optString("phone"))','callClient(current.optString("phone"))','quickStatus(i)','startRepair432(i,current)','quickFinish475(id)' ,'toggle401(orders.optJSONObject(i))','setSingleLine(false)'):
    assert snippet in express, snippet
assert 'save()' not in express and 'FirebaseFirestore' not in express and 'setOnTouchListener' not in express
assert 'current493(account,epoch)' in main and 'MagicAction433.sameOrder(key,orderKey432(current))' in main
print('Express Pro structural checks passed: shared cards, existing actions, account guard, balance permissions, selection, no new database writes.')

# Action fix: periodic access check must not invalidate row sessions; revocation must.
assert 'final int epoch=expressSession433' in express
assert 'accessEpoch493++;expressSession433++;checking493=false;stopTeam493();' in main
assert 'MagicAction433.allowed(session,expressSession433,current493(account,accessEpoch493)' in main
assert 'chooseType433(account,epoch,id,key,current)' in express and 'chooseMaster493(id,true)' in express
assert 'boolean canMeta=cloudOwner48&&can48("ordersEdit")' in express
assert 'if(!fromList)detailOrder451=i;render();' in main
assert 'int latestIndex=expressIndex431(account,session,id,key)' in main
print('Action Fix structural checks passed.')

# Finish Pro is limited to the quick close dialog; original permissions and save path remain.
finish=main.split('private void quickFinish475(long id)',1)[1].split('private boolean reportAvailable175',1)[0]
assert finish.count('card(panel)') == 2 and 'LinearLayout summary=card(panel)' not in finish
for snippet in ('workEditor.finishNotes435()', 'workEditor.togglePayment435()', 'startVoice43(notes)', 'saveTeamForm496(teamId,account,rev,owner,"Выполнен"', 'recordStatus(changed,"Выполнен")', 'snapshot.equals(latest.toString())', 'rewardRead!=balanceRight497("reward")', 'tfPrepareInput496(price', 'shell.addView(footer)'):
    assert snippet in finish, snippet
assert 'master&&!rewardRead?"Скрыто"' in finish
assert 'if(!multiVisit4355&&!manualPayment435&&!price.getText().toString().equals(result.total))' in main
print('Finish Pro structural checks passed: two cards, manual payment, voice, unchanged permission/save pipeline, fixed footer.')
# Smart Cards: visible phones on all statuses, collapsed works, same access paths.
assert 'phones.get(0)' in express and 'phone.addView(call' in express and 'phone.addView(copy' in express
assert 'if(studioCard4317("works")&&completed458(o))smartWorks436' in express and 'details.setVisibility(View.GONE)' in express
assert 'expressRun431(account,epoch,id,key,selection' in express and 'boolean prices=balanceRight497("price")' in express
assert 'MagicSmartCards436.works(current.optString("notes"))' in express
assert 'info.setBackground' not in express and 'titleRow.addView(deviceIcon' in express
assert 'stripe.setBackground' not in express
print('Smart Cards structural checks passed: visible phone, compact status layout, guarded expansion, finance permissions.')
# Two independent dates; never rewrite the closure using a scheduled date edit.
assert 'if(!active)compactDates437(c,date,o.optLong("completedAt",0))' in express
assert 'if(active){String when=date==null?' in express
assert 'header.addView(chip,chipLp)' in express
assert 'String dateValue = old.optString("date");' in main
assert 'o.put("completedAt",parseDate(chosenDate441).getTime())' not in main
assert 'o.put("date",chosenDate441);' in main
assert 'compactText437(value,size,bold)' in main
print('Smart Compact structural checks passed: separate service and closure dates, compact text, unchanged guarded actions.')
assert 'if("Выполнен".equals(statuses[which])&&isActive(latest.optString("status"))){dialog.dismiss();quickFinish475' in main

# Crystal Design: visual-only grouping, no stripe, status and title separate.
for snippet in ('header.addView(number','titleRow.addView(deviceIcon','cleanAction4318(new NavIcon(7,BLUE)','cleanAction4318(new NavIcon(5,BLUE)','cleanPill4318(','businessMetric4354("Расход"','crystalWorksLabel438(works)','arrow.setText(expand?'):
    assert snippet in express, snippet
assert express.index('if(!active)compactDates437') < express.index('if(studioCard4317("works")&&completed458(o))smartWorks436')
print('Crystal Design structural checks passed.')

# Turbo Build: native settings and the standalone builder must agree.
import json
import sys
sys.dont_write_bytecode = True
import native_build439 as native439
assert f'ndkVersion "{native439.NDK}"' in config
assert f'version "{native439.CMAKE}"' in config
assert f'minSdk {native439.MIN_SDK}' in config
assert all(f"'{abi}'" in config for abi in native439.ABIS)
assert native439.WHISPER in (app/'src/main/cpp/CMakeLists.txt').read_text()
assert "MP_NATIVE_DIR" in config and 'if (!mpNativeDir)' in config and 'jniLibs.srcDir' in config
assert '-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON' in config
assert 'org.gradle.caching=true' in (root/'gradle.properties').read_text()
assert 'org.gradle.parallel=true' in (root/'gradle.properties').read_text()
assert not (app/'src/main/res/drawable/masterpro_brand_splash.xml').exists()
assert not (app/'src/main/res/drawable-nodpi/masterpro_launch_safe438.png').exists()
print('Turbo Build structural checks passed: pinned toolchain, ABI compatibility, native fallback and Gradle cache.')

# Compact client cards: unchanged identity, permission checks, lazy history and existing editor.
client = main.split('private void clientCard4310(',1)[1].split('private void clientStat465(',1)[0]
assert 'new KeyedRow4338("client:"+key,parent->clientCard4310(parent,key,grouped,first,last))' in main
assert 'clientPhones430(clientLive4310(key))' in main and 'expressSessionValid433(account,session)&&can48("clientsView")' in main
assert '!deleted401(o)&&key.equals(clientKey(o))' in main
assert 'if(selection){' in client and 'toggleClient411(key,false)' in client and 'identity.setOnLongClickListener(hold);c.addView(identity,new LinearLayout.LayoutParams(-1,-2));return;' in client
assert 'details.setVisibility(View.GONE)' in client and 'MagicClientExperience4310.PAGE_SIZE' in client
assert 'balanceRight497("price")' in client and 'balanceLabel497(net,"reward")' in client
assert 'expressIndex431(account,session,id,orderKey)' in client and 'key.equals(clientKey(fresh))' in client
assert 'cloudOwner48&&can48("ordersCreate")' in client and 'editOrder(-1,seed)' in main
print('Client Experience structural checks passed: permissions, current order identity, lazy history, contact selection and repeat order.')

# Adaptive Text: both order entry paths use native multiline wrap-content measurement.
adaptive = main.split('private void adaptiveOrderText4311(EditText e){',1)[1].split('private EditText orderField4221',1)[0]
for snippet in ('e.setSingleLine(false)', 'InputType.TYPE_TEXT_FLAG_MULTI_LINE', 'e.setHorizontallyScrolling(false)', 'e.setEllipsize(null)', 'e.setMinLines(2)', 'e.setMaxLines(Integer.MAX_VALUE)', 'e.setVerticalScrollBarEnabled(false)', 'lp.height=ViewGroup.LayoutParams.WRAP_CONTENT', 'row.setGravity(Gravity.TOP)'):
    assert snippet in adaptive, snippet
order_field = main.split('private EditText orderField4221(',1)[1].split('private Spinner orderSpinner4221',1)[0]
assert 'if(multiline)adaptiveOrderText4311(e);' in order_field
assert 'else e.setSingleLine(true);' in order_field and 'setMaxLines(2)' not in order_field
assert 'orderField4221(orderCard,"Неисправность",old.optString("problem"),true)' in main
assert 'orderField4221(extraCard,"Список проделанных работ",old.optString("notes"),true)' in main
assert 'orderField4221(notesCard,"Список проделанных работ",old.optString("notes"),true)' in main
assert 'adaptiveOrderText4311(refusalComment)' in main and 'adaptiveOrderText4311(comment)' in main
assert 'scroll.setClipToPadding(false);scroll.addView(form)' in main
assert 'target.setText(replace||old.isEmpty()?spoken:' in main
print('Adaptive Text structural checks passed: unbounded visual lines, native measurement, top-aligned microphone, both order paths and comments.')

# Virtual profiles are owner-only identities; do not conflate assignability and authentication.
assert 'fields.put("virtual4312",true)' in main and 'fields.put("role","master")' in main
assert 'if(tx.get(ref).exists())throw new IllegalStateException("UID collision")' in main
assert 'if(assignable4312(user,licenses.get(user.getString("licenseHash"))))' in main
assert 'if(!assignable4312(user,lic))continue;' in main
assert 'return !virtual4312(u)&&l!=null' in main
assert '&&active495(u,byId.get(u.getString("licenseHash")))' in main
assert 'notifyMaster&&(!next.equals(prior)' in main and 'pushMaster4312(tx,target)' in main
assert 'if(!virtual){masterInfo424(info,5,"Последнее подключение"' in main
assert 'if(virtual&&!inArchive)' in main and 'commissionCard427(p,u)' in main
assert 'openSettings39("tf496/master/"+u.getId())' in main
assert 'virtual4312(account)' in main
print('Virtual Master structural checks passed: stable IDs, owner creation, assignment, existing finance, archive, licensed-only chat and push gating.')

# Virtual master editor uses the shared design tokens, not a system AlertDialog.
master_ui=main.split('private void addMaster4312(){',1)[1].split('private void linkVirtual4312(',1)[0]
for snippet in ('new HapticDialog4231(this,darkMode?', 'shell.setBackgroundColor(BG)', 'masterTypeCard4313(false)', 'masterTypeCard4313(true)', 'masterTypeSelected4313(virtual,which==1)', 'form.setVisibility(which==1?View.VISIBLE:View.GONE)', 'section455(body,"Данные мастера",0)', 'masterField4313(form,"Имя мастера *"', 'MagicDesign.INPUT_RADIUS', 'MagicDesign.CARD_RADIUS', 'SOFT_INPUT_ADJUST_RESIZE', 'shell.addView(footer)', 'if(choice[0]==0){dlg.dismiss();createLicense48();return;}', 'setMasterFormBusy4313(dlg,controls,submit,true)', 'setMasterFormBusy4313(dlg,controls,submit,false)', 'teamOpen496("master",id)', 'if(!adminAlive495(account)||!route.equals(settings39)||virtualBusy4312||choice[0]<0)return;'):
    assert snippet in master_ui, snippet
assert 'dialog4()' not in master_ui and 'AlertDialog' not in master_ui
assert 'dlg.setCancelable(!busy)' in master_ui and 'submit.setEnabled(!busy)' in master_ui
print('Virtual Master Design structural checks passed: branded selection, labelled fields, scrollable form, fixed footer and guarded save.')

# Relay Express: owner only, exact preview, no finance payload or profile type, safe handoff.
relay=main.split('private boolean relayAllowed4314(',1)[1].split('private void expressList431(',1)[0]
for snippet in ('MagicRelay4314.allowed(cloudOwner48,expressSessionValid433(account,session),deleted401(o)', 'expressIndex431(account,session,id,key)', 'MagicRelay4314.unchanged(assigned,fresh.optString', 'payload,relayText4314(fresh)', 'text(name,17,true)', 'text(payload,15,false)', 'content.setMaxLines(Integer.MAX_VALUE)', 'copyValue499(payload)', 'launchRelay4314(payload,target)', 'Intent.ACTION_SEND', 'Intent.EXTRA_TEXT,payload', 'Intent.createChooser(base', 'new HapticDialog4231', 'MagicDesign.INPUT_RADIUS', 'relayTile4314(tiles,"Telegram"', 'relayTile4314(tiles,"WhatsApp"', 'relayTile4314(tiles,"Другие"'):
    assert snippet in relay, snippet
for forbidden in ('virtual4312(', 'assignedName493', '"notes"', '"price"', '"expense"', 'AlertDialog', 'dialog4()', 'Intent.EXTRA_STREAM'):
    assert forbidden not in relay, forbidden
assert 'openRelay4314(account,epoch,orderId,key)' in main and 'openRelay4314(account,epoch,id,key)' in main
print('Relay Express structural checks passed: fresh owner/assignment, exact preview, explicit text-only sharing and shared style.')

# Compact Relay: use one shared payload and localized service date.
assert "MagicRelay4314.date(date.getTime()" in relay
formatter=(app / "src/main/java/com/masterpro/app/MagicRelay4314.java").read_text()
for emoji in ("⚡", "📅", "📍", "📞", "🚗", "👤", "🖥"):
    assert emoji in formatter
print("Relay Format structural checks passed.")

# Quick Touch: branded menu, local-only metadata, filtered pinning, guarded existing actions.
quick=main.split('// Quick Touch: personal state',1)[1].split('// Magic Relay Express:',1)[0]
for token in ('prefs().getBoolean(quickKey4316("pin",o),false)', 'quickFresh4316(account,session,id,key)', 'main421()', 'MagicDesign.CARD_RADIUS', 'new HapticDialog4231', 'Gravity.BOTTOM', 'MagicSmartReminder.allowed(this,account)', 'ReminderReceiver.set(this,id,time', 'ReminderReceiver.cancel(this,id)', 'Uri.encode(address)', 'can48("clientsView")', 'balanceRight497("price")', 'Double.isFinite(balanceValue497', 'cloudOwner48&&can48("ordersCreate")', 'editOrder(-1,seed)', 'toggle401(o)', 'payload.equals(quickReceiptText4316(fresh))', 'copyValue499(payload)', 'launchRelay4314(payload,2)'):
    assert token in quick, token
assert 'dialog4()' not in quick and 'AlertDialog' not in quick and 'FirebaseFirestore' not in quick and 'Сообщение клиенту' not in quick
assert 'MagicQuickTouch4316.comparePins(pinned4316' in main
assert 'pins&&pinned4316(o)' in main and 'entries=data.pinned' in main and 'homeVisible(6)' in main
assert 'if(selection&&selecting401())' in express and 'quickMenu4316(account,epoch,id,key,selection)' in express
print('Quick Touch structural checks passed: local pin and note, current account/order, no message action, reminder, route, history, receipt, repeat and selection.')

# Design Studio: five real presets and display-only options, preserve existing guards.
assert 'MagicDesignStudio4317.palette(studioTheme423(),darkMode)' in main
for token in ('BG=studioPalette4317.bg;surface=studioPalette4317.surface;DARK=studioPalette4317.text', 'studioPalette4317.input', 'studioPalette4317.border', 'studioPalette4317.primary', 'studioPalette4317.soft', 'studioPalette4317.link', 'MagicDesignStudio4317.radius(studioPalette4317,studioCorners4317)', 'studioPad423(10)', 'MagicDesignStudio4317.gap(studioDensity423)', 'if(studioDark423(studioTheme423())!=darkMode){recreate();return;}', 'studioPattern423=null;', 'studioPreview4317(row,i)', 'studioOptions4317(', 'MagicDesignStudio4317.parseTime', 'studioPrefs423().edit().putBoolean("card."+key,on)', 'pins&&pinned4316(o)', 'studioSwitch4317(blocks,labels[i],homeVisible(id)'):
    assert token in main,token
for token in ('studioCard4317("phone")','studioCard4317("source")','studioCard4317("income")','studioCard4317("actions")&&relayAllowed4314','studioCard4317("works")&&completed458','balanceRight497("reward")','balanceRight497("cost")','canStartRepair432(o)','canFinish475(o)'):
    assert token in express,token
assert 'if(studioCard4317("closed")){' in main and 'dates.addView(businessDate4354(right,closed>0),rp)' in main
appearance=main.split('private void appearance469(){',1)[1].split('private void reminderSetting482(',1)[0]
assert 'FirebaseFirestore' not in appearance and 'dialog4()' not in appearance and 'AlertDialog' not in appearance
assert 'e.remove("density").remove("font")' in appearance
print('Design Studio structural checks passed: five presets, scoped display, branded settings, cache invalidation, preserved order rights.')

# Clean Actions: visual geometry, adaptive width, no loss of independent Relay or guarded callbacks.
clean=main.split('// Magic Clean Actions:',1)[1].split('private void expressList431(',1)[0]
for token in ('dp(compactWork?28:32),dp(compactWork?28:32),Gravity.CENTER','dp(compactWork?16:18),dp(compactWork?16:18),Gravity.CENTER','hit.setContentDescription(label)','hit.setOnClickListener','number.getPaint().measureText','actions.getChildCount()*dp(48)','available<required+actionWidth','a.width=stack?LayoutParams.MATCH_PARENT:0','b.gravity=stack?Gravity.END:Gravity.CENTER_VERTICAL','pill.setMinimumHeight(dp(compactWork?(editable?38:28):(editable?48:34)))','label.setSingleLine(false)','TextView arrow=compactText437("▾"'):
    assert token in clean,token
for token in ('phone.addView(copy,new LinearLayout.LayoutParams(dp(48),dp(48)))','phone.addView(call,new LinearLayout.LayoutParams(dp(48),dp(48)))','phone.addView(share,new LinearLayout.LayoutParams(dp(48),dp(48)))','info.addView(new CleanContacts4344(contactLines,phoneNumber,phone)','if(!studioCard4317("phone")&&canRelay)','meta.addView(share,new LinearLayout.LayoutParams(dp(48),dp(48)))','mp.topMargin=dp(2);mp.bottomMargin=0'):
    assert token in express,token
assert 'boolean canRelay=studioCard4317("actions")&&relayAllowed4314(o,account,epoch)' in express
assert express.index('phone.addView(copy')<express.index('phone.addView(call')<express.index('phone.addView(share')<express.index('LinearLayout meta=horizontal()')
assert 'deviceIcon.setBackground' not in express
print('Clean Actions structural checks passed: 32dp tiles, 48dp touch targets, width-adaptive contacts, separate dropdown arrows, retained Relay visibility and existing guards.')

# Call Intelligence: explicit opt-in, exact local match, never reject or record calls.
call=(app/'src/main/java/com/masterpro/app/MagicCallScreening4319.java').read_text()
assert 'respondToCall(details,new CallResponse.Builder().setDisallowCall(false).setRejectCall(false).setSilenceCall(false)' in call
assert call.index('respondToCall(details')<call.index('MagicCallPolicy4319.number(handle')
assert 'if(client==null){status(uid,' in call and 'setVisibility(Notification.VISIBILITY_SECRET)' in call
assert 'MagicSmartReminder.allowed(c,uid)' in call and 'rights.optBoolean("clientsView",false)' in call
assert 'READ_CALL_LOG' not in (app/'src/main/AndroidManifest.xml').read_text() and 'SYSTEM_ALERT_WINDOW' not in (app/'src/main/AndroidManifest.xml').read_text()
assert 'MagicCallScreening4319.enable(this,uid48,false)' in main and 'if(o==null||deleted401(o))continue;' in main
assert 'private void queueWidgets490(){queueCall4319();' in main
assert 'MagicCallPolicy4319.index(groups).get(hash)' in main
assert 'MagicCallScreening4319.clear(this);MagicLiveWidgets.clear(this)' in main
print('Call Intelligence structural checks passed: guarded role, exact local lookup, fail-open calls, no call log or overlay permission, scoped notification, logout cleanup.')

# Magic Drop: explicit isolated local workspace, no cloud/database access or auto-execution.
drop = (app / 'src/main/java/com/masterpro/app/MagicDrop4320.java').read_text()
drop_ui = (app / 'src/main/java/com/masterpro/app/MagicDropActivity4320.java').read_text()
webjs = (app / 'src/main/assets/magicdrop/app.js').read_text()
assert a.find("activity[@" + ns + "name='.MagicDropActivity4320']").get(ns+'exported') == 'false'
assert 'new InetSocketAddress(address,0)' in drop and 'sameNetwork(address,socket.getInetAddress(),prefix)' in drop
assert 'failures>=5' in drop and 'SameSite=Strict' in drop and 'HttpOnly' in drop
assert 'MAX_FILE=1024L*1024*1024' in drop and 'MAX_TOTAL=2L*1024*1024*1024' in drop
assert 'watchdog.schedule(this::close,duration' in drop and 'Content-Disposition: attachment' in drop
assert 'ACTION_OPEN_DOCUMENT' in drop_ui and 'ACTION_CREATE_DOCUMENT' in drop_ui
assert 'onStop(){handler.removeCallbacks(pulse);super.onStop();}' in drop_ui and 'MagicDropService4323.current(uid)' in drop_ui
assert 'FirebaseFirestore' not in drop+drop_ui and 'Runtime.getRuntime' not in drop+drop_ui
assert 'innerHTML' not in webjs and 'textContent=i.text' in webjs
assert 'if(name.equals("Magic Drop")){openDrop4320();return;}' in main and 'MagicDropActivity4320.class' in main
print('Magic Drop structural checks passed: explicit LAN session, scoped cache, single pairing, bounded transfer, non-exported screen, literal browser text.')

assert "reserveFile(length)" in drop and "getUsableSpace()" in drop and "limit.cancel(false);addFile" in drop
assert "1024*1024*1024" in webjs and "до 1 ГиБ" in drop_ui

# Magic Drop Design: no dashboard entry, direct settings route, conditional controls, same API.
assert 'settingsRow39(g,9,"Magic Drop","Обмен файлами и текстом с ПК")' in main
assert 'studioRow4317(drop,"Magic Drop"' not in main
assert 'startButton.setVisibility(s==null?View.VISIBLE:View.GONE)' in drop_ui
assert 'code.setVisibility(s!=null&&!connected&&!locked?View.VISIBLE:View.GONE)' in drop_ui
assert 'sizeLabel(total)' in drop_ui
print('Magic Drop Design checks passed: settings entry, compact conditional controls and human-readable sizes.')

# Magic Drop Ultra lifecycle / local-only boundaries.
service=(app / 'src/main/java/com/masterpro/app/MagicDropService4323.java').read_text()
share=(app / 'src/main/java/com/masterpro/app/MagicDropShare4323.java').read_text()
assert a.find("service[@"+ns+"name='.MagicDropService4323']").get(ns+'foregroundServiceType')=='connectedDevice'
assert a.find("service[@"+ns+"name='.MagicDropService4323']").get(ns+'exported')=='false'
assert 'START_NOT_STICKY' in service and 'startForeground(NOTIFICATION' in service and 'stopForeground' in service
assert 'PARTIAL_WAKE_LOCK' in service and 'wake.release()' in service and 'wifiLock.release()' in service
assert 'accessOk48' in service and 'MagicDropService4323.terminate(this)' in main
assert 'ACTION_SEND_MULTIPLE' in share and 'checkUriPermission' in share and 'addFile(' not in share
assert 'takePersistableUriPermission' in drop_ui and 'EXTRA_ALLOW_MULTIPLE' in drop_ui and 'ACTION_OPEN_DOCUMENT_TREE' in drop_ui
assert 'sharedUris' in drop_ui and 'Передать на подключённый ПК' in drop_ui
assert '/download-all' in drop and '/progress' in drop and '/cancel/' in drop and 'Accept-Ranges: bytes' in drop
assert 'new Semaphore(2)' in drop and 'new ArrayBlockingQueue<>(4)' in drop and 'MAX_FILE=1024L*1024*1024' in drop
assert 'XMLHttpRequest' in webjs and 'textContent=t.name' in webjs
print('Magic Drop Ultra structural checks passed (service ownership, bounded concurrency, authenticated share confirmation, SAF, progress/range/ZIP).')

# Call Fix: channel migration, owner identity and master lease, no persistence of diagnostics.
assert 'mp_known_client_4324' in call and 'DEFAULT_NOTIFICATION_URI' in call and 'IMPORTANCE_HIGH' in call
assert 'ownerUid48' in call and 'NotificationWorker.active(c,uid)' in call
assert 'private static volatile String diagnosticUid' in call and 'setTimeoutAfter(180000L)' in call
assert 'callDirty4319=true;if(MagicCallScreening4319.enabled(this,uid48))publishCall4319();queueWidgets490();' in main
assert 'Тестовое уведомление' in main and 'Проверить номер' in main and 'number.setSaveEnabled(false)' in main
print('Magic Call Fix structural checks passed.')

# Private local order recorder, not part of order JSON or cloud backup.
rec = (app/'src/main/java/com/masterpro/app/MagicOrderRecorder4325.java').read_text()
store = (app/'src/main/java/com/masterpro/app/MagicOrderAudio4325.java').read_text()
assert 'getNoBackupFilesDir()' in rec and 'MediaRecorder.AudioSource.MIC' in rec
assert 'START_NOT_STICKY' in rec and 'FOREGROUND_SERVICE_TYPE_MICROPHONE' in rec
assert 'Остановить и сохранить' in rec and 'MagicOrderAudio4325.commit(temp,recordingTitle)' in rec
assert 'FirebaseFirestore' not in rec+store and 'FirebaseStorage' not in rec+store and 'java.net' not in rec+store
assert 'android.permission.FOREGROUND_SERVICE_MICROPHONE' in (app/'src/main/AndroidManifest.xml').read_text()
assert 'android:name=".MagicOrderRecorder4325" android:exported="false" android:foregroundServiceType="microphone"' in (app/'src/main/AndroidManifest.xml').read_text()
assert 'cloudOwner48&&cloudAllowed48&&localReady48' in main and 'key.equals(o.optString("cloudId49"))' in main
assert 'Диктофон заказа' in main and 'Диктофон клиента' in main and 'Диктофон · записи заказов' in main
assert 'closeAudio4325();MagicOrderRecorder4325.terminate(this);' in main
assert 'protected void onPause() { if(startupPending497){paused473=true;super.onPause();return;} stopAudioPlayer4325();' in main
assert 'MagicOrderAudio4325.remove' in main and 'SeekBar.OnSeekBarChangeListener' in main
print('Local Order Audio structural checks passed: private files, account/order isolation, foreground service, explicit stop, playback/delete, no cloud writes.')

# Local recorder naming: snapshot on explicit start, no changes to cloud order fields.
assert 'orderNumber(order),order.optString("address")' in main
assert 'recorder.start();since=SystemClock.elapsedRealtime();recordingTitle=MagicOrderAudio4325.title' in rec
assert 'MagicOrderAudio4325.storedTitle(f)' in main and 'Время файла: ' in main
assert 'titleFile(audio)' in store and 'MAX_TITLE_BYTES' in store and 'titleName(f.getName())' in store
print('Local recorder titles: local start snapshot, legacy fallback, private metadata and cleanup.')

# Local client profile links: explicit share, owner guard, no cloud data changes.
assert a.find("activity[@"+ns+"name='.MagicClientConnectShare4327']").get(ns+'exported')=='true'
assert 'connectCard4327(content,key)' in main and 'connectAccess4327(account,epoch,key)' in main
assert 'magic_client_connect4327' in main and 'connectClose4327();closeAudio4325()' in main
assert 'connectPrefs4327().edit().putString' in main and 'connectPrefs4327().edit().remove' in main
assert 'Удалить привязку?' in main and 'Сохранить привязку' in main
connect=(app/'src/main/java/com/masterpro/app/MagicClientConnect4327.java').read_text()
connectshare=(app/'src/main/java/com/masterpro/app/MagicClientConnectShare4327.java').read_text()
assert 'getRawUserInfo()' in connect and 'getPort()' in connect and 'https' in connect
assert 'ACTION_SEND' in connectshare and 'getCharSequenceExtra' in connectshare and 'startActivity(dest)' in connectshare
assert 'Firebase' not in connect+connectshare and 'getSharedPreferences' not in connectshare
print('Magic Client Connect: local links, explicit share/confirmation, account access checks.')

# Android's Pattern rejects UNICODE_CHARACTER_CLASS (flag 256); forbid it in profile parser.
assert 'Pattern.UNICODE_CHARACTER_CLASS' not in connect and '(?U)' not in connect
assert 'getClipData()' in connectshare and 'getText()' in connectshare and 'coerceToText' not in connectshare
print('Client Connect Fix: Android-compatible regex and bounded textual ClipData fallback.')

# Avito-only client profile module. Legacy keys remain for cleanup only.
section=main[main.index('private void connectCard4327('):main.index('private void clientDetails(')]
assert 'SERVICES={"Авито"}' in connect and 'LEGACY_SERVICE_COUNT=3' in connect
assert 't.me' not in connect and 'max.ru' not in connect and 'telegram.me' not in connect
assert 'Профиль Авито' in section and 'connectOpen4327(account,epoch,key,0)' in section
assert 'connectManage4327' not in main and 'Telegram' not in section and 'MAX' not in section.replace('MAX_INPUT','')
assert 'Telegram' not in connectshare and 'MAX' not in connectshare.replace('MAX_INPUT','')
print('Client Connect Avito only: single profile row, explicit share, legacy storage keys preserved.')

# Magic Order Workspace: explicit tabs; preserve every existing permission and action.
detail = main.split('private void renderOrder451(){',1)[1].split('// Dedicated completion dialog.',1)[0]
assert 'String[] captions={"Работа","Финансы",cloudOwner48?"История":"Сведения"}' in detail
assert 'panels[j].setVisibility(j==tab?View.VISIBLE:View.GONE)' in detail
assert 'if(!financeAllowed&&detailWorkspaceTab4397==1)detailWorkspaceTab4397=0' in detail
assert 'expressIndex431(account,epoch,orderId,key)<0' in detail
assert 'detailWorkspaceTab4397=0;detailCompactAccount4330=account;detailCompactOrder4330=key;' in detail
assert 'detailWorkspaceTab4397=0;push466();originPage451=page' in main
assert 'expressCopy475(meeting,"Адрес",address)' in detail and 'inlineTap4358(addressText,"Адрес",addrEdit)' in detail
assert 'workspaceRow4397(contact,5,"Телефон",n,15,true,true,phoneEdit4358)' in detail
assert 'workspaceRow4397(visit,11,"Тип техники",device,16,false,false,inlineAction4358' in detail
assert 'fault.setOnLongClickListener' in detail and 'visit.addView(fault)' in detail
assert 'boolean canMeta=cloudOwner48&&can48("ordersEdit")' in detail and 'chooseType433(account,epoch,orderId,key,current)' in detail
assert 'chooseMaster493(orderId)' in detail and 'relayAllowed4314(o,account,epoch)' in detail
assert 'addClosure4243(visit,o,0,false)' in detail and 'canFinish475(o)' in detail and 'quickFinish475(orderId)' in detail
assert 'screen.addView(finish,new LinearLayout.LayoutParams(-1,-2))' in detail and 'body.addView(finish)' not in detail
assert 'audioEligible4325(o)' in detail and 'openAudio4325(account,epoch,orderId,key)' in detail
assert 'can48("clientsView")&&!clientDeleted411(clientKey(o))' in detail and 'clientGroups().containsKey(client)' in detail
assert 'balanceRight497("reward")||balanceRight497("price")||balanceRight497("cost")' in detail
assert 'commissionApplied4271' in detail and 'tfOrderCard(finance,o)' in detail
assert 'copy35(current)' in detail and 'duplicateOrder(i)' in detail and 'reminder35(current)' in detail
assert 'Проделанные работы' in detail and 'Причина отказа' in detail and 'MagicSmartReminder.manualTime' in detail
assert 'reportAvailable175(o)' in detail and 'showLegacyPhotos432(orderId)' in detail
assert 'loadHistoryWorkspace4397(ref,journalRows,account,null,valid)' in detail and 'if(tab==2)loadHistory[0].run()' in detail
assert 'journalRows.isAttachedToWindow()&&account.equals(uid48)&&cloudOwner48&&cloudAllowed48' in detail
assert 'save()' not in detail and 'orders.put(' not in detail
visits=main.split('private void visitSection4355(',1)[1].split('private void visitEditor4355(',1)[0]
assert 'head.addView(add,new LinearLayout.LayoutParams(-2,dp(48)))' in visits and 'if(rows.length()==0)return;' in visits
assert 'Несколько посещений в одном заказе' not in visits
print("Magic Order Workspace: tabs, role-gated finance and history, guarded actions, fixed completion, compact visits, no order mutation.")
compact_action=main.split('private void compactDetailAction4330(',1)[1].split('private boolean canFinish475(',1)[0]
assert 'setMinimumHeight(dp(48))' in compact_action and 'title.setSingleLine(false)' in compact_action
assert 'new LinearLayout.LayoutParams(0,-2,1)' in compact_action
print('Magic Compact detail: retained 48dp action helper for other screens; Workspace tabs have their own styling.')

# Retired feature: no activity, receiver, storage access, or UI route.
assert not list((app/'src/main/java').rglob('MagicPersonal*.java'))
assert 'MagicPersonal' not in main and 'openPersonal' not in main and 'Личное пространство' not in main
assert not any('MagicPersonal' in e.get(ns+'name','') for e in a)
assert 'personal4331' not in (app/'src/main/res/xml/attachment_paths413.xml').read_text()
assert not (root/'tools/PersonalSpace4331Test.java').exists()
assert 'LegacyRepairCleanup432.retireNotifications4353(this)' in main
print('Retired feature: UI, activity, receiver, provider path and old test removed.')

# Magic Address: stable hierarchy across active/closed cards, no truncation or new writes.
assert express.index('c.addView(header)') < express.index('MagicExpress431.present(o.optString("address")') < express.index('contactLines.addView(identity') < express.index('LinearLayout client=expressInfo431(contactLines') < express.index('info.addView(new CleanContacts4344') < express.index('c.addView(titleRow)') < express.index('c.addView(meta,mp)') < express.index('if(!active)compactDates437')
assert express.count('MagicExpress431.present(o.optString("address")') == 1
assert express.count('MagicExpress431.present(o.optString("name")') == 1
assert 'MagicExpress431.present(problem,"Неисправность не указана")' in express
assert 'problemLabel.setSingleLine(false);problemLabel.setLineSpacing(0f,1f)' in express
assert 'shell.setPadding(dp(studioPad423(8)),dp(studioPad423(4)),dp(studioPad423(8)),dp(studioPad423(4)))' in express
assert 'sep4334.topMargin=dp(1);sep4334.bottomMargin=dp(1)' in express
assert 'titleRow.addView(mic,new LinearLayout.LayoutParams(dp(48),dp(48)))' in express
assert express.index('c.addView(meta,mp)') < express.index('if(active){String when=date==null?')
print('Magic Address structural checks passed: address, phone, name, repair, service, dates; full fault, 48dp actions, compact vertical padding.')

# Daily home net: reuse the exact monthly accounting and reward visibility.
assert main.count('balanceLabel497(todayNet4335(),"reward")') == 2
assert 'todayLabel.setContentDescription("Заработано сегодня")' in main
assert 'return totals42(MagicFinance.dayRange(System.currentTimeMillis(),java.time.ZoneId.systemDefault()),null,Calendar.DAY_OF_YEAR,true).profit();' in main
assert 'dailyProfit444.setText(balanceLabel497(t.profit(),"reward"))' in main
assert 'dailyAverage476=homeAverage4388(mine,t.averageNet174())' in main
assert 'dailyHandler.removeCallbacks(dailyRefresh); dailyRefresh.run();' in main
assert 'if (!formatDate(new Date(), "dd.MM.yyyy").equals(recentDay392)) render();' in main
assert 'dailyAmount=text(balanceLabel497(t.revenue,"price")' not in main
print('Home today net: initial and refresh binding, local day, existing accounting and permissions, monthly and average unchanged.')

# Order Flow: local raw draft rows, explicit restore/discard, no premature deletion.
assert 'rawPhones4336' in main and 'o.remove("rawPhones4336")' in main
assert 'workEditor.rawRows4336()' in finish and 'workEditor.restore4336(' in finish
assert 'draftPrefs.edit().putString(draftKey,value).commit()' in finish
assert 'if(saveTeamForm496(' in finish and 'draftDisabled[0]=true;draftPrefs.edit().remove(draftKey).commit();dialog.dismiss();' in finish
assert 'snapshot.equals(latest.toString())' in finish and 'MagicOrderFlow4336.compatible(' in finish
assert 'if(finishCapture4336!=null)finishCapture4336.run();' in main
assert 'addConfirm4336(c,o,false)' in main and 'addConfirm4336(visit,o,true)' in main
assert 'sendConfirm4336(o,2,true)' in main and 'sendConfirm4336(latest,3,true)' in main
assert 'confirmTeamReady4336=true;confirmReceived4336()' in main
assert 'q.whereEqualTo("masterUid",account)' in main and 'snap.getMetadata().hasPendingWrites()' in main
assert 'pendingCloud491.containsKey("o:"+id)?-1:' in main and 'data.put("updatedAt",FieldValue.serverTimestamp())' in main
assert 'stopConfirm4336();teamEpoch494++' in main and 'stopConfirm4336();stopOwnerTeam494()' in main
print('Order Flow structural checks passed: local drafts, revision/role-bound confirmations, scoped listeners and unchanged save guards.')

# Magic Expense: list-only financial summary, use expense permission, not gross price.
amounts=express.split('double net=balanceRight497("reward")?',1)[1].split('boolean canStart=',1)[0]
assert 'cost=balanceRight497("cost")?balanceValue497(o,"cost"):Double.NaN' in amounts
assert 'MagicExpress431.showCost(cost,showNet,completed458(o))' in amounts
assert 'businessMetric4354("Расход"' in amounts and 'balanceLabel497(cost,"cost")' in amounts
assert 'balanceLabel497(net,"reward")' in amounts and 'studioCard4317("income")' in amounts
for old in ('showGross','gross','Общий доход','balanceRight497("price")'):
    assert old not in amounts,old
assert 'if(kind.equals("cost"))return o.optDouble("expense",0)' in main
assert 'kind.equals("price")?"tfViewPrice496":"tfViewCost496"' in main
print('Magic Expense: list expense display, existing cost permission, no gross display or accounting changes.')

# Navigation / Smart Changes: identity-based restoration, server-only revision comparison, local acknowledgement.
assert 'new KeyedRow4338("order:"+navOrderId466(index)' in main
assert 'new KeyedRow4338("order:"+navOrderId466(i)' in main
assert 'new KeyedRow4338("client:"+key' in main
assert 'restoreAnchor4338(list41,anchor)' in main and 'restoreAnchor4338(target,saved)' in main
assert 'list41.isAttachedToWindow()&&!restoring4338.contains(list41)' in main
assert 'rememberChatList4338();stopChatRoom411()' in main
assert 'orderScroll=0' not in main and 'private int orderScroll;' not in main
assert 'putString(CHANGE_KEY4338,changesEncoded4350)' in main
assert 'addChanges4338(c,o,false)' in main and 'addChanges4338(visit,o,true)' in main
assert 'snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites()' in main
assert 'revision!=current.optLong("teamRevision494",-1)' in main
print('Magic Navigation: stable order/client anchors, tab restoration, server-only change snapshots, local acknowledgement.')

# Live Sync / Turbo Build 2.0: full rendering fallback, unified list adapter, cache retained before signing.
assert 'patchLiveRows4339(originalOrders,null,null,' in main and 'patchLiveRows4339(originalOrders4339,previousChanges,nextChanges,' in main
assert 'MagicLiveSync4339.rowOnly(fields,staleDays(old)==staleDays(now),sameMoney)' in main
assert 'MagicLiveSync4339.sameOrderSequence(oldIds,newIds)' in main
assert 'adapter.current4339(before)' in main and 'adapter.getView(pos,target.getChildAt(child),target)' in main
assert 'adapter.replace4339(rows);adapter.notifyDataSetChanged()' in main
assert 'else target.setAdapter(new SearchRows464(rows))' in main
assert 'originalLedger4339.equals(prefs().getString(TF2,"{}"))' in main and 'originalQueue4339.equals(queueEncoded4350)' in main
for retired in ('schedule473','warmHandler473','warm473','pending473'):
    assert retired not in main
for workflow_path in ('build.yml','magic-auto-build.yml'):
    w=(root/'.github/workflows'/workflow_path).read_text()
    assert 'actions/cache/restore@v4' in w and 'actions/cache/save@v4' in w
    assert w.index('Prepare or reuse native engine') < w.index('Save validated native cache before APK build') < w.index('Restore signing key')
    assert 'steps.native-restore.outputs.cache-primary-key' in w and '--no-watch-fs' in w
    assert 'tools/build_profile4339.py' in w and 'apksigner' in w and 'assembleRelease' in w
print('Live Sync / Turbo Build 2.0 structural checks passed: guarded row update, full-render fallback, exact native cache and signing checks.')

# Performance Ultra: cache keyed by actual text, filter before expensive client metrics, read-only ledger.
assert 'searchCache4340.normalized(searchable).contains(normalized464)' in main
assert 'searchCache4340.matchesWords(searchable,words)' in main
client_fill=main.split('private void fillClients(',1)[1].split('private boolean clientSearchMatch4340',1)[0]
assert client_fill.index('sorted44.removeIf') < client_fill.index('clientLive4310(key)') < client_fill.index('sorted44.sort')
assert 'default: revenues44.put(key,clientRevenue(live))' in client_fill
assert 'JSONObject tfRows=cloudOwner48?netLedger499().optJSONObject("rows"):null;' in main
assert 'credentialsManager4340().getCredentialAsync' in main and 'credentialsManager4340().clearCredentialStateAsync' in main
assert 'db48=FirebaseFirestore.getInstance();credentials48=' not in main
assert 'clearPerformanceCaches4340();clearChatPrefs498()' in main
print('Performance Ultra integration: lazy credential manager, exact-content bounded cache, selective client sorting, read-only ledger and scoped cache release.')

# Recovery: never reset persisted queue or rights to reconnect.
assert 'ownerEpoch4341++;stopConfirm4336()' in main
assert 'ownerSyncBusy491||teamApplyBusy494||resolving435||applyingCloud491||ownerSyncStarting491' in main
assert 'stopOwnerSync491();ownerRecovery4341.beginRetry();startOwnerSync491();' in main
assert 'ownerRecovery4341.reset();ownerSyncReady491=true;' in main
assert 'teamRecovery4341.ready(elapsed493(),true,masterBusy494)' in main
assert 'teamRecovery4341.pending()||deferredTeam493==null' in main
assert 'updateVerified4341=System.currentTimeMillis()' in main
assert 'Продолжить установку загруженного APK' in main
print('Recovery integration: gated retry, owner listener epoch, persisted queue retained, update verification state.')

# Work compact filters: all original filter keys, local controls, scroll restoration guard.
assert 'orderList(workSelector4342,workToggle4342)' in main
assert 'setSingleChoiceItems(labels,selected' in main and 'filter=filters[w]' in main
assert 'panel.setVisibility(value?View.GONE:View.VISIBLE)' not in main
assert 'content.addView(selector,new LinearLayout.LayoutParams(-1,-2))' in main
assert 'if(nativeOrderHeader)' in main and 'list41.addHeaderView(content,null,false)' in main
assert 'list41.setItemsCanFocus(true)' in main
assert 'if(actual instanceof HeaderViewListAdapter)actual=((HeaderViewListAdapter)actual).getWrappedAdapter();' in main
motion=main[main.index('private final class WorkFilters4346'):main.index('private void filterDialog391()')]
assert 'smoothScrollBy(remaining,220)' in motion and 'smoothScrollToPositionFromTop(0,0,240)' in motion
assert all(x not in motion for x in ('ValueAnimator','requestLayout','setVisibility','render()','postOnAnimation','setText('))
assert 'MagicFilterReveal4345' not in main and 'MagicFilterMotion4342' not in main
assert 'positions41.clear()' in main
assert 'filterIcon.setOnClickListener(v->filterDialog391())' in main
assert 'list41.setTag(controls)' in main
assert 'if(cloudOwner48){String name="*".equals(workerFilter495)' in main
print('Compact Work filters: complete status options, role-gated executor, view-specific motion and preserved anchor restoration.')

# 4.34.4: identical compact list geometry on Home and Work; contact actions occupy the group, not a separate tall line.
assert 'expressList431(parent,index,false)' in main and 'expressList431(parent,index,"Заказы".equals(page)&&!warrantyScreen)' in main
assert 'studioPad423(8)' in express and 'studioPad423(4)' in express
assert 'compactWork' not in express
assert 'new CleanContacts4344(contactLines,phoneNumber,phone)' in express
assert 'contactLines.addView(identity' in express and 'else info.addView(contactLines' in express
assert 'phoneNumber!=null&&phone.getChildCount()>0' in express
assert 'actions.getChildCount()*dp(48)' in clean and 'available<required+actionWidth' in clean
assert 'phone.addView(copy,new LinearLayout.LayoutParams(dp(48),dp(48)))' in express
assert 'titleRow.addView(mic,new LinearLayout.LayoutParams(dp(48),dp(48)))' in express
assert 'toggle.setMinimumHeight(dp(32))' in express and 'tp.topMargin=dp(2)' in express
assert 't.setMinimumHeight(dp(44))' in main and 'search.setTextSize(studioText423(13))' in main
assert 'return cleanPill4318(value,editable,false)' in main and 'return cleanAction4318(glyph,label,run,false)' in main
print('Shared compact list: grouped contacts, adaptive narrow-width fallback, 48dp quick actions, independent dates, existing filter and detail styles.')

# Phone transfer: strictly local, owner-only, document picker, existing queues untouched.
transfer=(app/'src/main/java/com/masterpro/app/MagicPhoneTransfer4348.java').read_text()
bridge=(app/'src/main/java/com/masterpro/app/MagicPhoneTransferAndroid4348.java').read_text()
assert 'MagicPhoneTransferAndroid4348.owner(this,uid48)' in main and 'MagicSmartReminder.allowed(c,uid)' in bridge and 'FirebaseAuth.getInstance().getCurrentUser()' in bridge
assert 'Intent.EXTRA_LOCAL_ONLY,true' in main and 'PHONE_EXPORT4348||requestCode==PHONE_IMPORT4348' in main
assert 'baselineReady491||!pendingCloud491.isEmpty()||hasConflict435()' in main
assert 'MagicPersonal' not in transfer+bridge and 'crc.getValue()==e.getCrc()' in transfer and 'size=copy(in,null,' in transfer
assert 'Arrays.equals(account(uid)' in transfer and 'audioPath(n)' in transfer
assert 'noConflicts(m,maps.get(g))' in bridge and 'personalEmpty' not in bridge
assert 'MagicPhoneTransfer4348.emptyTree(a)' in bridge and 'Collections.reverse(touched)' in bridge
assert 'FirebaseFirestore' not in bridge and 'FirebaseStorage' not in bridge and bridge.count('masterpro_cloud48')==1
print('Phone transfer: local SAF, verified owner, scoped archive, no overwrite conflicts, no cloud credentials.')

# Magic Core: preserve account/access guards, server checks, atomic backup, and exact message grouping.
core=(app/'src/main/java/com/masterpro/app/MagicCore4350.java').read_text()
dates=(app/'src/main/java/com/masterpro/app/MagicDates.java').read_text()
push=(app/'src/main/java/com/masterpro/app/ChatPushService413.java').read_text()
assert 'magicDates180.clear4350()' in main and 'Arrays.fill(parsers4350,null)' in dates
assert 'byte[] payload=b.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8); space36(payload.length)' in main
assert 'waveGeneration420++;waveExecutor420.getQueue().clear();wavePending420.clear()' in main
assert 'WeakReference<T>' in core and 'MagicCore4350.sameOrderedState' in main
assert 'registration4350.begin(uid,android.os.SystemClock.elapsedRealtime(),30000L)' in push
assert 'get(com.google.firebase.firestore.Source.SERVER)' in push and 'if(!allowed(c,uid))' in push
assert 'onNewToken(String token)' in push and 'save(this,u.getUid(),token,()->{})' in push
assert 'local_render_requested_ms=' in main
for name in ('build.yml','magic-auto-build.yml'):
    w=(root/'.github/workflows'/name).read_text()
    assert ('SDK manager executable: $manager' in w or '"$manager" --version' in w) and 'test -d "$sdk"' in w
    assert 'sleep 90' in w and 'assembleRelease' in w and 'apksigner' in w
print('Magic Core structural checks passed: strict date cache, grouped chat data, scoped FCM coalescing, atomic daily backup, wave cleanup and release guards.')

# Business Dashboard: same data/permission pathways, theme-aware header and four independent visual tiles.
assert 'statusStripe4390.setBackground(shape(statusColor(status),2))' in express and 'clientTimelineSurface4398(grouped,first,last' in client
assert 'businessMeta4354(service,"Тип услуги"' in express and 'businessMeta4354(executor,"Исполнитель"' in express
assert 'businessMetric4354(active?' in express and 'businessMetric4354("Расход"' in express
assert 'if(studioCard4317("income")&&(showNet||showCost))' in express
assert 'businessDate4354(left,false)' in main and 'if(studioCard4317("closed"))' in main
assert 'if(canMeta){service.setFocusable(true);executor.setFocusable(true)' in express
visual=main.split('private void businessHeader4354(',1)[1].split('private void expressList431(',1)[0]
assert 'setOnClickListener' not in visual and 'prefs()' not in visual and 'db48' not in visual
print('Business Dashboard: shared themed card headers, separate type/executor and finance tiles, existing guarded actions and independent dates.')

# MultiVisit: visits follow the existing account-scoped revision queue; money stays private.
assert 'visitSection4355(body,o,account,epoch,orderId,key)' in main
assert 'visitSummary4355(o)' in main
projection=main.split('private Map<String,Object> projection493(',1)[1].split('private void chooseType433',1)[0]
assert 'visits4355' in projection and 'visitMoney4355' not in projection
assert 'hidden.put("visits4355",encoded)' in main and 'shared.put("visits4355",encoded)' in main
assert 'baseVisits4355' in main and 'MagicMultiVisit4355.adjust' in main
assert 'duplicateDraft.remove("visits4355")' in main
print('Magic MultiVisit: read/write paths, role-gated schedule, private amounts and duplication guard checked.')

# Update Ultra: real byte counts, actual verification and extraction phases; no artificial delay.
update=(app/'src/main/java/com/masterpro/app/MagicUpdate416.java').read_text()
archive=(app/'src/main/java/com/masterpro/app/UpdateArchive4161.java').read_text()
progress=(app/'src/main/java/com/masterpro/app/MagicUpdatePanel4356.java').read_text()
download=update.split('File download(',1)[1].split('// Share only',1)[0]
assert 'progress.stage(0,offset,m.size)' in download and 'out.write(bytes);progress.stage(0,Math.min(m.size,(long)(i+1)*CHUNK),m.size)' in download
assert download.index('progress.stage(1,0,0)')<download.index('!hash(f).equals(m.sha)')<download.index('PackageInfo p=verify(f)')<download.index('progress.stage(2,0,0)')<download.index('!f.renameTo(ready)')<download.index('progress.stage(3,0,0)')
assert 'signers(p).equals(signers(own))' in update and 'verify(f);Uri uri=FileProvider' in update
assert archive.index('stage.accept(2)')>archive.index('if(manifest!=null&&!manifest.isDirectory())')
assert 'if(updateAlive416(account)&&progress.isShowing())panel.stage' in main
assert 'bar.setProgress(p,true)' in progress and 'bar.setIndeterminate(true)' in progress and 'postDelayed' not in progress
assert 'Готово к установке' in progress and 'Не требуется' in progress
print('Magic Update Ultra: byte-based progress, real stage callbacks, optional ZIP extraction, signature guards and UI lifecycle.')

# Magic Workspace: local per-account privacy and continuity, never modify money formatting or persisted order values.
workspace = main.split('private boolean privacy4357;',1)[1].split('private LinearLayout root, content;',1)[0]
assert 'sha48(uid48)' in workspace and 'cloudOwner48?"_owner":"_master"' in workspace
assert 'workspaceAllowed4357()' in workspace and 'elapsed493()<leaseDeadline493' in workspace
assert 'MagicWorkspace4357.mask(raw)' in workspace and 'rememberList41();rememberScroll4();' in workspace
assert 'orderKey432(o).equals(w.optString("orderKey"))' in workspace and 'o.optLong("createdAt")==w.optLong("created")' in workspace
assert 'can48("clientsView")' in workspace and '!clientDeleted411(k)' in workspace
assert 'can48("ordersCreate")' in workspace and 'prefs().contains("draft34")' in workspace
assert 'normalLaunch4357()' in workspace and 'saveWorkspace4357();' in main
assert 'super.setText(privacyText4357(value),type)' in main and 'b.setText(privacyText4357(label))' in main
assert 'Суммы скрыты' in main and 'Magic Personal Space' not in main
assert 'privacy4357' not in main.split('private String money(double n)',1)[1].split('// 4.4.3',1)[0]
assert 'orders.put(' not in workspace and 'FirebaseFirestore' not in workspace
print('Magic Workspace structural checks passed: local account scope, guarded navigation and draft, display-only money masking.')

# Magic Inline Edit: only allowlisted metadata fields, no independent writes by masters.
inline = main.split('private boolean inlineAllowed4358(',1)[1].split('private void renderOrder451(){',1)[0]
assert 'MagicInline4358.allowed(field,cloudOwner48,can48("ordersEdit"),right495("editProblem495"))' in inline
assert 'expressIndex431(account,epoch,id,key)' in inline and 'key.equals(orderKey432(shown))' in inline
assert 'MagicInline4358.sameField(original,live.optString(field),created,live.optLong("createdAt"))' in inline
assert 'revision!=live.optLong("teamRevision494",-1)' in inline and '!queue.equals(inlineQueue4358(live))' in inline
assert 'parseDate(value)==null' in inline and 'MagicMultiContact430.join(ns)' in inline
assert 'if(!owner){if(saveTeamForm496(' in inline and 'new JSONObject(live.toString())' in inline
assert 'changed.put(field,value).put("updatedAt",System.currentTimeMillis())' in inline
assert 'try{save();}catch(Exception e){orders.put(pos,live);throw e;}' in inline
assert 'recordStatus(' not in inline and 'completedAt' not in inline and 'put("price"' not in inline and 'put("expense"' not in inline
for field in ('date','address','phone','device','problem','name','source'):
    assert f'inlineAction4358(o,account,epoch,orderId,key,"{field}")' in detail
print('Magic Inline Edit: current identity, per-field permissions, stale value guard, existing save paths and visible callbacks checked.')

# Magic Custom Form: a local UI preference only, and only for an authorized new-order editor.
custom = main.split('private String customFormKey4359()',1)[1].split('private void editOrder(int index, JSONObject client)',1)[0]
assert 'sha48(uid48)' in custom and 'can48("ordersCreate")' in custom
assert 'removeView(v);target.addView(v' in custom and 'startDragAndDrop' in custom
assert 'extraFields.setVisibility(View.GONE)' in custom and 'scoped.edit().remove(key)' in custom
assert 'if(index<0&&!webForm4369&&customFormAllowed4359()' in main
for field in ('name','phone','address','source','type','date','device','problem','notes','status','assignee'):
    assert 'customFields.put("'+field+'"' in main
print('Magic Custom Form: account-scoped layout, original controls, role guard, hidden fields and reset checked.')

# Inbox-only authorization and retained encrypted key.
assert a.get(ns + "networkSecurityConfig") == "@xml/magic_web_demo_network"
net=ET.parse(app/"src/main/res/xml/magic_web_demo_network.xml").getroot()
assert net.find("base-config").get("cleartextTrafficPermitted")=="false" and not net.findall("domain-config")
vault=(app/'src/main/java/com/masterpro/app/MagicWebKey4365.java').read_text()
assert 'AndroidKeyStore' in vault and 'AES/GCM/NoPadding' in vault and 'getNoBackupFilesDir()' in vault
web=main.split('private void connectWebInbox4383(',1)[1].split('private void settings()',1)[0]
assert 'MagicWebLeads4369.request(token,webQuery4369("health"))' in web
assert web.index('response.optInt("api_version",-1)!=1') < web.index('MagicWebKey4365.save') < web.index('onConnected.run()')
assert 'current493(account,epoch)' in web and 'webInboxAllowed4369(account)' in web and 'FLAG_SECURE' in web
assert 'connectWebInbox4383(account,()->openWebLeads4369(focus,focusTest))' in main
assert 'createConfirmDeviceCredentialIntent' in main and 'requestCode==94365' in main
assert 'Управление сайтом' not in main and 'openControl4363' not in main and 'web-control.php' not in main
assert 'openLive4361' not in main and 'openWebConnect4360' not in main
print('Magic Inbox Only: read-only authentication, encrypted storage, owner scope, resume focused lead, obsolete editor removed.')

# Web inbox: source of truth is the committed owner document, not a local draft.
web_inbox=main.split('// Stage 4: inbox.',1)[1].split('// Website inbox: authenticated owner scope.',1)[0]
assert 'get(Source.SERVER)' in web_inbox and '!snap.getMetadata().hasPendingWrites()' in web_inbox
assert 'MagicWebLeads4369.matches(o,id,test)' in web_inbox and 'webAckKey4369' in web_inbox
assert 'webClaim4369' in main and 'webTest4369?"test_claim":"claim"' in main
assert 'webForm4369?"Ожидает подтверждения"' in main and 'webForm4369?"Сайт"' in main
print('Web inbox structural checks passed.')

# Stage 5: owner-bound, opaque push, exact inbox routing, no new client DB writes.
push = (app/'src/main/java/com/masterpro/app/MagicWebPush43610.java').read_text()
relay = (app/'src/main/java/com/masterpro/app/ChatPushService413.java').read_text()
assert 'ChatPushService413.allowed(c,uid)' in push and 'activeScope48' in push
assert 'FLAG_IMMUTABLE' in push and 'setOnlyAlertOnce(true)' in push and 'mp_web_push_seen_43610' in push
assert 'MagicWebPush43610.receive(this,d)' in relay and 'openWebPush43610(intent)' in main
assert 'openWebLeads4369(id,test)' in main and 'webQuery4369(focusTest?"test_get":"get")' in main
assert 'production_pending' in main and 'openWebIntake4370' in main
assert 'webQuery4369("intake_read")' in main and 'webQuery4369("intake_update")' in main
assert 'Проверочный режим' not in web_inbox and 'push_test_create' not in web_inbox
print('Magic Web Push structural checks passed: owner scope, opaque events, stable notifications, focused inbox and count.')

# Magic Web Center: owner-only journal, independent time fields, no alteration of deterministic order ID.
assert 'webQuery4369("center")' in main and 'webQuery4369("restore")' in main
assert 'webStartedAt4371' in main and 'webSubmittedAt4371' in main and 'webPreferred4371' in main
assert 'MagicWebSheet4371' in main and 'Gravity.BOTTOM' in main
assert 'webOrderDates4371(visit,o,true)' in main
print('Magic Web Center structural checks passed.')

# Magic Web Native Stats: scope and shared finance UI.
stats_ui=main.split('private void webStats4377(',1)[1].split('private void openWebLeads4369(String focus',1)[0]
assert 'dailyMetric479(totals' in stats_ui and 'financeLine451(summary' in stats_ui and 'pearl496(' not in stats_ui
assert 'n=p+a+j' in stats_ui and '100.0*a/n' in stats_ui and 'n==0?"—"' in stats_ui
assert stats_ui.count('dailyMetric479(totals')==2 and 'int[] nums={a,j,p}' in stats_ui
assert 'webStats4377(rows,c,month[0])' in main and 'moveStatsMonth.accept(-1)' in main and 'moveStatsMonth.accept(1)' in main
print('Magic Web Native Stats structural checks passed.')

# Magic Web Native Detail: order UI primitives and preserved state-specific actions.
detail=main.split('private void webShowLead4371(',1)[1].split('private void webInboxCard4375(',1)[0]
for token in ('webStatusChip4379','compactCard4221','compactDetailAction4330','copyPhone430(phone)','callClient(phone)','webDetailLine4378(meta,"Источник"','webDetailLine4378(meta,"Получена"','webAccept4369(account,lead,dialog,refresh,status,busy)','webReject4369(account,lead,dialog,refresh,status,busy)','webQuery4369("restore")','openOrder451(i)','dialog.setOnCancelListener','if(!test&&!phone.trim().isEmpty())'):
    assert token in detail,token
assert 'panel.addView(webSmallAction4371("К списку",refresh))' not in detail
assert 'if(!exists&&lead.optString("claim_order_id","").isEmpty())' in detail
print('Magic Web Native Detail structural checks passed.')

# 4.37.9: real layout changes, not palette-only tweaks.
assert 'body.addView(actions)' in detail and 'panel.addView(actions)' not in detail
assert 'body.addView(meta)' in detail and 'body.removeView(meta)' in detail
assert 'businessMeta4354(service' in detail and 'Желаемый визит' in detail
assert 'financeSegmentRow4379()' in main and 'webTabStyle4384(tv[i],i,selected)' in main
assert 'cloudHandler48.postDelayed(poll,20000)' in main
print('Magic Web Compact: compact finance summary, inline actions and shared tabs checked.')

# 4.38.0: owner-only settings badge; reuse authoritative production pending count.
settings_row=main.split('private void settingsRow39(',1)[1].split('private LinearLayout settingsGroup39(',1)[0]
badge_ui=main.split('private void renderWebSettingsBadge4380(',1)[1].split('private Dialog webInboxDialog43610;',1)[0]
assert 'if("Заявки с сайта".equals(name))' in settings_row
assert settings_row.index('row.addView(badge,badgeParams)') < settings_row.index('row.addView(arrow)')
assert 'badge.addOnAttachStateChangeListener' in settings_row and 'refreshWebCount43610();' in settings_row
assert 'webInboxAllowed4369(uid48)&&uid48.equals(webCountAccount43610)' in badge_ui
assert 'pending>0?View.VISIBLE:View.GONE' in badge_ui and 'pending>0?String.valueOf(pending):""' in badge_ui
assert 'refreshWebSettingsBadge4380();' in badge_ui and 'production_pending' in badge_ui
assert 'webQuery4369("health")' in badge_ui and 'webCountFlight43610!=null' in badge_ui
assert 'webRequest4369(' not in settings_row and 'postDelayed' not in badge_ui
assert 'updateWebCount43610(account,pending)' in main
print('Magic Web Indicator: owner-scoped positive production count, live attached settings row, existing throttled health path, no extra polling.')

# 4.38.1 — required core notification permissions before cloud startup.
gate=(app/'src/main/java/com/masterpro/app/MagicPermissionGate4391.java').read_text()
for snippet in ('Manifest.permission.POST_NOTIFICATIONS','Build.VERSION.SDK_INT >= 33','areNotificationsEnabled()','MagicWebPush43610.CHANNEL','ChatPushService413.CHANNEL','NotificationManager.IMPORTANCE_NONE','setCancelable(false)','setCanceledOnTouchOutside(false)','Settings.ACTION_APP_NOTIFICATION_SETTINGS','Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS','!asked() && !requesting','activity.finish()'):
    assert snippet in gate, snippet
assert 'permissionGate4391.result();' in main and 'permissionGate4391.close();' in main
assert 'if(!permissionGate4391.ready()) return;' in startup
assert 'requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST)' in gate
assert 'RECORD_AUDIO' not in gate and 'READ_CONTACTS' not in gate
print('Magic Permission Guard checks passed: notification permission, channel checks, no bypass, startup guard, settings fallback, no new unrelated requests.')

# 4.38.2 — home card uses existing counter and navigation.
home_web=main.split('private void homeWebCard4382(',1)[1].split('private String webCountAccount43610',1)[0]
assert 'homeWebCard4382(content);refreshWebCount43610();' in main
assert 'panel.setOnClickListener(v->openWebLeads4369())' in home_web
assert 'pending>=0?String.valueOf(pending):"—"' in home_web
assert 'pending>0?shape(studioSecondary423(),10):null' in home_web
assert 'webInboxAllowed4369(uid48)&&uid48.equals(webCountAccount43610)' in home_web
assert 'webRequest4369(' not in home_web and 'postDelayed' not in home_web
assert 'refreshHomeWebCount4382();refreshWebSettingsBadge4380();' in badge_ui
print('Magic Web Home Card: shared counter, owner scope, existing navigation, theme-aware badge.')

assert 'webEmpty4384(rows,"inbox".equals(mode[0]))' in main
assert 'heroCard.addView(hero)' in main
print("Magic Inbox Design: native header, tabs and empty state.")

# Magic Compact: missing values, fixed website defaults, safe existing action route.
compact_web=main.split('private String webValue4385(',1)[1].split('// One compact finance',1)[0]
for token in ('data.isNull(key)','Клиент не указал','"other".equals(v)','webKindLabel4385','Описание проблемы','copyPhone430(phone)','callClient(phone)','!history&&"pending".equals','false,"accept"','false,"reject"','Контактные данные удалены по сроку хранения'):
    assert token in compact_web,token
assert 'webShowLead4371(account,item,quickAction)' in main
assert 'quick[0]!=null&&!test&&dialog.isShowing()&&webInboxAllowed4369(account)' in main
print('Magic Compact: missing fields, archived-data handling, contact actions, fresh lead fetch and existing action guards checked.')

# Magic History Clean: scoped controls and authenticated existing transport.
for token in ('history_delete','selectedHistory','setOnLongClickListener','Очистить всю историю?','new JSONArray(ids)','!"pending".equals(lead.optString("status"))'):
    assert token in main, token
print('Magic History Clean: selection, confirmation and processed-card controls present.')

assert "t.checks4388.add(tfMaster(o).isEmpty(),income,cost)" in main
assert "dailyMasterAverage4388=masterAverage" in main
assert "dailyMasterAverage4388.setText" in main
print("Split home average bindings passed.")

assert "footer4390.addView(actions,actionLp4390)" in express
assert "if(homeVisible(2)){if(schedule==null)flatHomeStats4390(content);else weekHomeStats4391(content,schedule);}" in main
assert "if(!monthOrder468(o,range))continue" in main
print("Magic Flat: status stripe, compact footer and month counters verified.")

# Magic Week Calendar: all data are display-only, from the current visible scope and visit date;
# no new status, database writes, rights or synchronization paths.
week = main.split("private MagicWeekCalendar4391.Snapshot weekSnapshot4391()",1)[1].split("private TextView orderStatusChip4143",1)[0]
assert "o==null||deleted401(o)||!isActive(o.optString(\"status\"))" in week
assert 'String raw=o.optString("date");' in week and "parseDate(raw)" in week
assert all(x not in week for x in ("createdAt","completedAt","FirebaseFirestore","save()","orders.put(","recordStatus("))
assert "data.count(data.today)" in week and "data.count(data.today.plusDays(1))" in week
assert "data.overdue.size()" in week and "data.undated.size()" in week and "entries=data.pinned" in week
assert "MagicWeekCalendar4391.shiftWeek(day,-1)" in week and "MagicWeekCalendar4391.shiftWeek(day,1)" in week
assert "for(int i=0;i<7;i++)" in week and "pickWeek4391(target,WEEK_DAY4391)" in week
assert 'rows.add(new KeyedRow4338("order:"+navOrderId466(index),p->homeOrder457(p,index)))' in week
assert "weekSelected4391=null;weekMode4391=WEEK_DAY4391" in main
assert "Objects.equals(weekSelected,weekSelected4391)&&weekMode==weekMode4391" in main
assert 'weekCard=active&&"Главная".equals(page)&&homeVisible(5)' in express
assert "MagicWeekCalendar4391.overdue" in express and "Просрочен визит" in express
assert "weekJump4391" in main and "target.setSelectionFromTop(0,-panel.getTop())" in main
assert 'openFilter35("Все заказы")' in main and 'openFilter35("Активные")' in week
sync=(app / "src/main/java/com/masterpro/app/MagicLiveSync4339.java").read_text()
row_fields=sync.split("ROW_FIELDS=",1)[1].split(";",1)[0]
assert all(x not in row_fields for x in ('"date"','"status"','"deleted"'))
print("Magic Week Calendar structural checks passed: active scope, date grouping, missing/overdue access, account guard, existing actions and full refresh on structural changes.")

# Safe rollback: package/signature remains mandatory; only the visible label can go back.
rollback=(app/'src/main/java/com/masterpro/app/MagicRollback4394.java').read_text()
assert 'MagicRollback4394.blocked(code(p),code(own))' in update
assert 'code(p)<code(own)' in update and 'signers(p).equals(signers(own))' in update
assert 'MagicRollback4394.blocked(m.code,publishedFloor)' in update
assert 'MagicRollback4394.isRollback(m.version,version434())' in main
assert 'testing.setChecked(rollback)' in main and 'mandatory.setChecked(!rollback)' in main
assert 'Выполнить откат' in main and 'Как откатить версию' in main
assert 'Android не позволяет установить сборку' in rollback
print('Magic Safe Rollback: strict code/signature protection, owner trial defaults and visible rollback path.')

# Home Compact: approved layout, unchanged accounting and permission checks.
home=main.split("private void dashboard()",1)[1].split("private void flatHomeStats4390",1)[0]
assert home.index('LinearLayout hero=card(content)')<home.index('homeWebCard4382(content)')<home.index('weekHomeStats4391(content,schedule)')
assert 'homeVisible(1)&&(cloudOwner48||balanceRight497("reward")||balanceRight497("price")||balanceRight497("cost"))' in home
assert 'balanceLabel497(t.profit(),"reward")' in home and 'balanceLabel497(todayNet4335(),"reward")' in home
assert 't.checks4388.mine()' in home and 't.checks4388.masters()' in home and 't.averageNet174()' in home
assert 'todayEmpty=weekMode4391==WEEK_DAY4391&&day.equals(data.today)&&entries.isEmpty()' in week
assert 'data.nextDayAfter(data.today)' in week and 'data.on(nearest)' in week
assert 'homeEmpty4394(p,todayEmpty?' in week and 'if(!todayEmpty)homeScheduleTitle4394' in week
home_card=main.split('private void homeOrder457(',1)[1].split('private String homeDateText393',1)[0]
assert '!cloudOwner48||weekMode4391!=WEEK_DAY4391' in home_card
assert 'expressRun431(account,epoch,id,key,false,(i,current)->openOrder451(i))' in home_card
assert 'expressRun431(account,epoch,id,key,false,(i,current)->callClient(current.optString("phone")))' in home_card
assert 'studioCard4317("phone")' in home_card and 'quickFresh4316(account,epoch,id,key)' in home_card
assert all(x not in home_card for x in ("orders.put(","FirebaseFirestore","recordStatus(","save()"))
print("Magic Home Compact: one financial summary, nearest actual scheduled day, guarded open/call/quick menu, full cards retained for special groups/masters.")

# Home Clean: keep count permissions and navigation, with denser read-only presentation.
assert 'profileHeader186("Мастер PRO",homeDateText393()+" "+formatDate(new Date(),"yyyy"),false)' in main
assert 'combined4395=web4395&&homeVisible(2)&&schedule!=null' in home
assert 'if(web4395&&!combined4395){homeWebCard4382(content);refreshWebCount43610();}' in home
assert 'if(combined4395)refreshWebCount43610()' in home
assert 'if(webConnectAllowed4360())homeWebStatsTile4395(row)' in week
tile=main.split('private void homeWebStatsTile4395(',1)[1].split('private void homeWebCard4382(',1)[0]
assert 'mp_web_home_count4382' in tile and 'group.addView(count,' in tile and 'tile.addView(group,' in tile
assert 'tile.setOnClickListener(v->openWebLeads4369())' in tile and 'renderHomeWebCount4382(count)' in tile
assert 'compactRangeLabel(day,data.today)' in week and 'weekControl4391("Все","Все заказы",()->openFilter35("Все заказы"))' in week
assert 'count==0?"":count>999' in week
assert 'String nearestLabel=MagicWeekCalendar4391.dayLabel(nearest,data.today)' in week and 'if(rows.isEmpty())rows.add(new KeyedRow4338("calendar:empty"' in week
assert 'fault.setMaxLines(1)' in home_card and 'if(!type.isEmpty()&&!type.equals("Выезд на дом"))' in home_card
assert 'row.addView(call,new LinearLayout.LayoutParams(dp(48),dp(48)))' in home_card
print("Magic Home Clean: one strip with existing website badge/route, compact week header and nearest dates, readable guarded tap targets.")

# Magic Pearl: visual changes only; prior Home Clean checks still apply.
assert 'GradientDrawable pearl4396=new GradientDrawable(GradientDrawable.Orientation.TL_BR' in home
assert 'studioAmoled423?surface:Studio423.blend(surface,studioPalette4317.soft' in home
assert 'new SimpleDateFormat("LLLL yyyy"' in home
assert 'dailyProfit444=compactText437(balanceLabel497(t.profit(),"reward"),34,true)' in home
assert 'dailyProfit444.setTextColor(t.profit()<0?RED:(darkMode?0xff6dd99a:GREEN))' in home
assert 'homeMetricSurface4396(counts[i],i==3)' in week
assert 'calendar4396.addView(nav)' in week and 'calendar4396.addView(days' in week
assert 'count>0?studioSecondary423():surface' in week
assert 'if(count>0)badge.setBackground' in week
assert 'time.setBackground(shape(late?Studio423.blend(surface,attentionColor44(7)' in home_card
assert 'if("homeWebStatsTile4396".equals(tile.getTag()))' in home_web
assert 'tile.setBackground(homeMetricSurface4396(pending,false))' in home_web
print("Magic Pearl: adaptive gradient and large month value, accent counters, unified calendar, time chips. Existing functions and permissions unchanged.")

# Magic Client Timeline: address then phone then non-duplicate name, chronological groups only.
assert 'final boolean grouped=mode44/2==1' in client_fill
assert 'MagicClientExperience4310.timelineDay(dates44.getOrDefault(key,0L),zone)' in client_fill
assert 'new KeyedRow4338("clientday:"+day,parent->clientTimelineHeading4398(parent,day,count))' in client_fill
assert client_fill.index('sorted44.sort') < client_fill.index('visibleClients411.add(key)') < client_fill.index('new KeyedRow4338("client:"+key')
client_card=main.split('private void clientCard4310(',1)[1].split('private void clientHistory4310(',1)[0]
assert client_card.index('MagicClientExperience4310.timelineAddress(address)')<client_card.index('identity.addView(phone)')<client_card.index('identity.addView(clientName)')
assert 'MagicClientExperience4310.timelineName(name,address' in client_card
assert 'clientTimelineSurface4398(grouped,first,last' in client_card
assert 'new ClientTimelineContacts4398(identity,phone,actions)' in client_card
assert 'clientContact4310(account,session,key,true)' in client_card and 'clientContact4310(account,session,key,false)' in client_card
assert 'if(audioOwner4325())' in client_card and 'clientAudio4325(account,session,key)' in client_card
assert '"История · "+count452(live.size())+dateText' in client_card and 'История обслуживания ·' not in client_card
assert 'balanceLabel497(net,"reward")' in client_card and 'balanceRight497("reward")' in client_card
assert 'orders.put(' not in client_card and 'save()' not in client_card
assert 'toggle.setMinimumHeight(dp(44))' in client_card and 'new LinearLayout.LayoutParams(dp(44),dp(44))' in client_card
print("Magic Client Timeline: date groups, address-first, phone-second, name-third, adaptive compact actions and existing role/selection/history guards.")

# Finance Pulse: exclusively finance presentation, same ledger and guarded daily bars.
pulse = main.split('private void financePulseSummary4399(',1)[1].split('private void finance(){',1)[0]
finance = main.split('private void finance(){',1)[1].split('private class Cost443',1)[0]
journal = main.split('private void dailyReports479(FinanceDays4399',1)[1].split('// Split the existing monthly net',1)[0]
days = main.split('private FinanceDays4399 financeDays4399(',1)[1].split('private void financeDivider4399',1)[0]
bar = main.split('private class FinanceBar4399',1)[1].split('private int financeAmountColor4399',1)[0]
assert 'financePulseSummary4399(r,t,snapshot,red)' in finance
assert 'Totals42 t=totals42(r,financeSection173==1?data:null,unit)' in finance
assert 'MagicFinancePulse4399.showToday(r[0],r[1],dayStart)' in pulse
assert 'day==null?0:day.earned' in pulse and 'count452(day==null?0:day.entries.size())' in pulse
assert 'financeDetails173(r)' in pulse and 't.averageNet174()' in pulse
assert 'dailyOwnerMonth479(r)' in pulse and 'money(t.profit()-team)' in pulse
assert 'MagicDailyFinance.included(true,false,at,range[0],range[1])' in days and 'dailyEntry490(o,state,rows)' in days
assert 'if(!journal&&!key.equals(today))continue' in days
assert 'financeJournalDay479(e.getValue())' in journal and 'MagicFinancePulse4399.scale(max,day.earned,privacy4357,balanceRight497("reward"))' in journal
assert 'MagicFinancePulse4399.showBar(d.earned,privacy4357,balanceRight497("reward"))' in journal
assert 'MagicFinancePulse4399.showBar(amount,privacy4357,balanceRight497("reward"))' in bar
assert 'MagicFinancePulse4399.fraction(amount,max,privacy4357,balanceRight497("reward"))' in bar
assert 'dailyDetails479(details,d)' in journal and 'header.setMinimumHeight(dp(52))' in journal
assert 'financeExtraScreen173()' in finance and 'editExpense(-1)' in finance
assert 'financeNarrow4399()' in pulse and 'financeNarrow4399()' in journal
assert 'save()' not in pulse and 'save()' not in journal
print("Magic Finance Pulse: scope and date filters, compact tiles, privacy-gated bars, lazy day details and original accounting/actions.")

# Takeaway custody uses the existing revisioned visits, never financial fields.
takeaway=main.split('// Magic Takeaway: custody metadata',1)[1].split('// MultiVisit: the shared schedule',1)[0]
assert 'put("takeaway4400",t)' in takeaway and 'put("takeawayReturn4400",receipt)' in takeaway
assert 'put("visits4355",encoded)' in takeaway and 'saveTeamForm496(live.optString("cloudId49")' in takeaway
assert 'new JSONObject(),encoded' in takeaway and 'put("price"' not in takeaway and 'put("expense"' not in takeaway
assert 'takeawayReservedChars4400(next)' in takeaway and 'MagicTakeaway4400.MAX' not in takeaway
assert 'takeawayHeld4400(o)' in main and 'takeawayClosing4400(live,s)' in main
assert 'MagicTakeaway4400.blocksClose(takeawayHeldEncoded4400(custodyFinal),before,status)' in main
assert 'if(writable&&!takeawayManaged4400(v))' in main and 'if(takeawayManaged4400(existing))' in main
assert 'takeawaySection4400(body,o,account,epoch,orderId,key)' in main and 'takeawayShortcut4400();' in main
assert 'takeawayWrite4400(live,data)' in takeaway and 'expected.equals(live.toString())' in takeaway
assert 'Intent.ACTION_OPEN_DOCUMENT' in takeaway and 'takeaway_photos4400' in takeaway
assert 'data.put("stage",MagicTakeaway4400.RETURNED)' in takeaway and 'put("returnedAt",now)' in takeaway
assert 'takeawayHeld4400(old)' in main and 'Нельзя удалить заказ, пока техника у мастера' in main
assert 'visitMoney4355' not in takeaway and 'takeaway4400' not in projection
print("Magic Takeaway: same order, shared visit contract, role/revision guards, no financial duplication, linked return and protected custody.")
