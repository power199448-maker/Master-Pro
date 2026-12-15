// Privileged, offline-admin-only tool. Not executed by the app or CI.
// Never paste tokens or credentials in chat, source, shell history or logs.
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore, FieldValue, Timestamp } from 'firebase-admin/firestore';
import { OAuth2Client } from 'google-auth-library';
import { randomBytes, createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
const [project, uid, audience, daysText, expectedEmail, mode] = process.argv.slice(2);
const days = Number(daysText);
if (!project || !/^vm_[0-9a-f]{32}$/.test(uid || '') || !audience?.endsWith('.apps.googleusercontent.com') || !Number.isInteger(days) || days<1 || days>3650 || !expectedEmail || !['--plan','--apply'].includes(mode)) {
  console.error('Usage: node tools/link_virtual4312.mjs PROJECT UID GOOGLE_OAUTH_CLIENT_ID DAYS VERIFIED_EMAIL --plan|--apply < PRIVATE_ID_TOKEN_FILE'); process.exit(2);
}
const token=readFileSync(0,'utf8').trim();
if(!token) throw Error('Google ID token required via private stdin');
let ticket;
try{ticket=await new OAuth2Client(audience).verifyIdToken({idToken:token,audience});}
catch{console.error("Google ID token verification failed. Obtain a fresh token securely.");process.exit(2);}
const google=ticket.getPayload();
if(!google?.sub || google.email_verified!==true || google.email?.toLowerCase()!==expectedEmail.toLowerCase()) throw Error('Google identity mismatch');
const app=initializeApp({credential:applicationDefault(),projectId:project});
const auth=getAuth(app),db=getFirestore(app),profile=db.doc(`users/${uid}`);
const owner=(await db.doc('system/owner').get()).data()?.uid;
if(!owner||owner===uid)throw Error('Invalid owner configuration');
const valid=p=>p?.role==='master'&&p?.status==='active'&&p?.virtual4312===true&&!p?.licenseHash;
if(!valid((await profile.get()).data()))throw Error('Expected an active, unlinked virtual profile');
async function absent(fn){try{await fn();throw Error('Auth identity already exists; stop, do not merge or delete accounts');}catch(e){if(e?.code!=='auth/user-not-found')throw e;}}
await absent(()=>auth.getUser(uid));
await absent(()=>auth.getUserByEmail(google.email));
await absent(()=>auth.getUserByProviderUid('google.com',google.sub));
console.log(`Project ${project}; stable UID ${uid}; verified Google identity ${google.email}; license ${days} days.`);
if(mode==='--plan'){console.log('Plan only, no writes.');process.exit(0);}
// Auth disabled until both provider and Firestore license are prepared. No passwords or tokens are issued.
// On any failure after creation, keep disabled; administrator must inspect Auth and Firestore before retry.
await auth.createUser({uid,disabled:true});
try{
  await auth.updateUser(uid,{email:google.email,emailVerified:true,providerToLink:{providerId:'google.com',uid:google.sub,email:google.email}});
  const check=await auth.getUser(uid);
  if(!check.disabled||!check.providerData.some(p=>p.providerId==='google.com'&&p.uid===google.sub))throw Error('Provider verification failed');
  const hash=createHash('sha256').update(randomBytes(32)).digest('hex');
  const license=db.doc(`licenses/${hash}`);
  const permissions=Object.fromEntries(['ordersCreate','ordersEdit','ordersDelete','clientsView','financeView','backupExport','backupImport','editStatus495','editProblem495','editNotes495','tfEarn496','tfViewPrice496','tfViewCost496','tfEditPrice496','tfEditCost496'].map(k=>[k,false]));
  // Least privilege: owner explicitly grants additional rights in the app after linking.
  permissions.ordersEdit=true;permissions.editStatus495=true;permissions.editProblem495=true;permissions.editNotes495=true;
  await db.runTransaction(async tx=>{
    const [p,o,l]=await Promise.all([tx.get(profile),tx.get(db.doc('system/owner')),tx.get(license)]);
    if(!valid(p.data())||o.data()?.uid!==owner||l.exists)throw Error('Profile changed during provisioning');
    tx.create(license,{status:'active',boundUid:uid,createdAt:FieldValue.serverTimestamp(),redeemedAt:FieldValue.serverTimestamp(),createdBy:owner,expiresAt:Timestamp.fromMillis(Date.now()+days*86400000),permissions});
    tx.update(profile,{virtual4312:false,licenseHash:hash,email:google.email,linkedAt4312:FieldValue.serverTimestamp()});
  });
  await auth.updateUser(uid,{disabled:false});
  console.log('Linked. UID, orders and commission ledger unchanged. Check permissions before use.');
}catch(e){
  console.error('Provisioning incomplete. Inspect disabled Auth UID and Firestore profile/license before retry; no orders were moved. Error code:',e?.code||'unknown');process.exitCode=1;
}
