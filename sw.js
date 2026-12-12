/* Generated from the packaged asset bytes. Not a signature or protection against a compromised host. */
const ASSETS = {"LICENSE":"2f109a3bf1b9e230ca17db72374b055259eedd5bf998a808043ab5bd47fcffb9","MODEL-NOTICE.txt":"434302f5ddc29de7d2fafec2034bb30753708b3d79f241e8611265d9f2a1d9cb","MODEL-PROVENANCE.json":"898e9e3fdb0cf87e4ae5382f822d279656ecf5fccaf00f012816a1cba6831414","NOTICE.txt":"434302f5ddc29de7d2fafec2034bb30753708b3d79f241e8611265d9f2a1d9cb","PAKO-LICENSE.txt":"a04665b3b2de56c66730c1f720f528175739e4104f79073614aa611da1e85539","TATOEBA-CONTRIBUTORS.tsv":"791a1a596e6cac1c2f0df7f559d3c33afd1c12f785a062b9383149c117f2214f","TATOEBA-SENTENCE-IDS.tsv":"6418e3bf274f405dabf4030c326ff6d156f47105749276fa7b910762f9209e81","app.mjs":"37e6d7e85331f7f1acd63809ff20d397c79bafbfdbebe65956c524f9ad9a57c4","composer.mjs":"1c42c46e6fe23785079b089e7f88e0af5f687e77202cc38ccf1e465c8d243f29","decoder.mjs":"d550f32ae081550b76431033b5c775412c9edd491d2e557e7e91c65cfa503d58","encoder.mjs":"edda88d40210958bed86fdd332537c24d8d503ac35b353e1c11788a54ecdd264","engine.js":"85c2261d18785195013a6aab4eedcdb7bbf928a25d48061175f06dea61684c08","icon-any-v3c-192.png":"21580498c67da59a33d962b624a929d7f6ae7b4a8098b46a35966fd2d5e241af","icon-any-v3c-512.png":"60a4d9721a6f0f45c831b07fb8b6df20de998a3e2945698163e739216c301b58","icon-clean.png":"1f59e2975432f668f3204a758328d1690ea4d78bbddb1676aca6e9b5ba50e155","icon-maskable-v3c-192.png":"7feda0be61f5c4da3725c92118de3ff20dc6d222df8201b7e1ae71551278fce2","icon-maskable-v3c-512.png":"0a725de7b6fec7488d26cdb5f643072e3aca311fdb34c1a4d0a100e883aff283","index.html":"4f1ee73d0963d01d16bc443900d8e8c52d598f18a41195289ba4ba6a11196fa8","manifest.webmanifest":"97704f083644871288c752eb948547a430da4528cc58db11abe042d742b9e35e","offline.mjs":"be8925ce361c42b1238418342c981c59b3bd2f58b07a6410a2838d746e976482","pako.mjs":"94d300905740b5f3d1200df0bc79348319d080bce8e6474ed852bda4c22690ee","receive-crypto.mjs":"658faaf7defcc8879ac1b9e2228dd4c6a157d15df9e3c566e08bcecd4d6a1179","style.css":"46c5023f1619d5a492f88ba582aa4ce8c265e9cd5582678f7d799671d0023d17","webcrypto.mjs":"3a90fee68e6092c48304d4d87ef77894cb1a674f427fd4ef656812e72102add3","worker.mjs":"0f1c916fc40b2d716a2590ae6ad2878c83164c3a08c2f25bbe51aa0c8e7185cc"};
const VERSION = '64039d40deed0dc4a3e6c08470ed475ea9008ca9fe973e3af04eb811e7e6b141';
const SCOPE = self.registration.scope;
const PREFIX = 'msgfold-offline:' + SCOPE + ':';
const CACHE = PREFIX + VERSION;
const URLS = new Map(Object.entries(ASSETS).map(([name, hash]) => [new URL(name, SCOPE).href, hash]));
const HOME = new URL('index.html', SCOPE).href;
async function valid(response, hash) {
  if (!response || !response.ok || response.type === 'opaque') return false;
  const bytes = await response.clone().arrayBuffer();
  const digest = new Uint8Array(await crypto.subtle.digest('SHA-256', bytes));
  return Array.from(digest, b => b.toString(16).padStart(2, '0')).join('') === hash;
}
self.addEventListener('install', event => {
  event.waitUntil((async () => {
    const cache = await caches.open(CACHE);
    try {
      for (const [url, hash] of URLS) {
        const response = await fetch(url, {cache:'no-store', credentials:'same-origin', redirect:'error'});
        if (!await valid(response, hash)) throw Error('Asset integrity check failed');
        await cache.put(url, response);
      }
    } catch (e) { await caches.delete(CACHE); throw e; }
    // Do not skipWaiting: an existing page must keep its matching engine/assets.
  })());
});
self.addEventListener('activate', event => {
  event.waitUntil((async () => {
    for (const key of await caches.keys()) if (key.startsWith(PREFIX) && key !== CACHE) await caches.delete(key);
    await self.clients.claim();
  })());
});
async function verifiedAsset(cache, url, hash) {
  try { const cached = await cache.match(url); if (await valid(cached, hash)) return cached; } catch {}
  try {
    const response = await fetch(url, {cache:'no-store', credentials:'same-origin', redirect:'error'});
    if (!await valid(response, hash)) return null;
    await cache.put(url, response.clone());
    return response;
  } catch { return null; }
}
self.addEventListener('fetch', event => {
  const request = event.request;
  const url = new URL(request.url);
  // Only serve the packaged, same-scope assets. Never cache arbitrary URLs or user data.
  let key = url.href;
  if (request.mode === 'navigate' && (url.origin + url.pathname === SCOPE || url.origin + url.pathname === HOME)) key = HOME;
  if (request.method !== 'GET' || !URLS.has(key)) {
    event.respondWith(new Response('Not a packaged MsgFold resource', {status:403})); return;
  }
  event.respondWith((async () => {
    const cache = await caches.open(CACHE);
    const response = await verifiedAsset(cache, key, URLS.get(key));
    if (response) return response;
    return new Response('Offline assets missing or invalid. Reinstall while online.', {status:503,headers:{'Content-Type':'text/plain; charset=utf-8'}});
  })());
});
self.addEventListener('message', event => {
  if (event.data?.type !== 'CHECK_OFFLINE' || !event.ports[0]) return;
  event.waitUntil((async () => {
    let ok = false;
    try {
      const cache = await caches.open(CACHE);
      ok = true;
      for (const [url, hash] of URLS) {
        const good = event.data.repair === true ? !!await verifiedAsset(cache,url,hash) : await valid(await cache.match(url),hash);
        if (!good) {ok=false;break;}
      }
    } catch {ok=false;}
    event.ports[0].postMessage({ok,version:VERSION});
  })());
});
