// Real backend smoke test; no JWT parsing or business data storage in Gateway.
import assert from 'node:assert/strict';
const base=process.env.GATEWAY_URL||'http://127.0.0.1:8080/gatherbuy/api';
async function rpc(service,method,body={},token=''){
 const response=await fetch(`${base}/gatherbuy.${service}.v1.${{auth:'AuthService',users:'UserService',purchases:'PurchaseService',notifications:'NotificationService'}[service]}/${method}`,{method:'POST',headers:{'Content-Type':'application/json','Connect-Protocol-Version':'1',...(token?{Authorization:`Bearer ${token}`}:{})},body:JSON.stringify(body)});
 const result=await response.json();assert.equal(response.status,200,`${service}/${method}: ${JSON.stringify(result)}`);return result;
}
const id=Date.now();const email=`smoke${id}@example.com`;
await rpc('auth','Register',{username:`smoke${id}`,email,password:'test-password-123'});
const {token}=await rpc('auth','Login',{email,password:'test-password-123'});
assert.ok(token);
const profile=await rpc('users','GetCurrentUser',{},token);assert.equal(profile.user.email,email);
const {purchase}=await rpc('purchases','CreatePurchase',{title:`Smoke ${id}`,description:'Real backend integration',productName:'Tea',pricePerParticipant:{currencyCode:'RUB',amount:'100.00'},minParticipants:2,maxParticipants:10,deadline:new Date(Date.now()+86400000).toISOString()},token);
assert.ok(purchase.id);
const saved=await rpc('purchases','GetPurchase',{purchaseId:purchase.id},token);assert.equal(saved.purchase.id,purchase.id);
const list=await rpc('purchases','ListPurchases',{},token);assert.ok(list.purchases.some(item=>item.id===purchase.id));
console.log(`Connect → gRPC → PostgreSQL smoke passed: purchase ${purchase.id}`);

// The REST adapter must forward the same Bearer token exactly once.
const restLogin=await fetch(`${base}/v1/auth/login`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password:'test-password-123'})});
assert.equal(restLogin.status,200);
const restToken=(await restLogin.json()).token;assert.ok(restToken);
const restPurchases=await fetch(`${base}/v1/purchases`,{headers:{Authorization:`Bearer ${restToken}`,'Grpc-Metadata-Authorization':'untrusted'}});
assert.equal(restPurchases.status,200);
assert.ok((await restPurchases.json()).purchases.some(item=>item.id===purchase.id));
console.log('REST login and authenticated purchase listing passed');
