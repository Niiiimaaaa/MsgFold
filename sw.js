/* Generated from the packaged asset bytes. Not a signature or protection against a compromised host. */
const ASSETS = {"LICENSE":"2f109a3bf1b9e230ca17db72374b055259eedd5bf998a808043ab5bd47fcffb9","MODEL-NOTICE.txt":"434302f5ddc29de7d2fafec2034bb30753708b3d79f241e8611265d9f2a1d9cb","MODEL-PROVENANCE.json":"898e9e3fdb0cf87e4ae5382f822d279656ecf5fccaf00f012816a1cba6831414","NOTICE.txt":"434302f5ddc29de7d2fafec2034bb30753708b3d79f241e8611265d9f2a1d9cb","PAKO-LICENSE.txt":"a04665b3b2de56c66730c1f720f528175739e4104f79073614aa611da1e85539","TATOEBA-CONTRIBUTORS.tsv":"791a1a596e6cac1c2f0df7f559d3c33afd1c12f785a062b9383149c117f2214f","TATOEBA-SENTENCE-IDS.tsv":"6418e3bf274f405dabf4030c326ff6d156f47105749276fa7b910762f9209e81","app.mjs":"622de6eae3493477fef9d9b844ea9e6fc65ed1a9b429250b9c8b16cb6d47919d","composer.mjs":"d59032e1b38b51326844f9ec49109c53ed77c4aafe9778ddf59ba533f2e8bea8","decoder.mjs":"d550f32ae081550b76431033b5c775412c9edd491d2e557e7e91c65cfa503d58","encoder.mjs":"edda88d40210958bed86fdd332537c24d8d503ac35b353e1c11788a54ecdd264","engine.js":"85c2261d18785195013a6aab4eedcdb7bbf928a25d48061175f06dea61684c08","icon-192.png":"f82b70ece3e91bd664d84b200c440d4570dcbee7feb34aaf0c981d256ecf47f7","icon.png":"793a08af618c0d519b70cc8783c488b91262003777166726ad8f8ab300d73966","index.html":"197f9f8db80327b1de0067a1b46e0597ac4fa8abb4a81eb9b20fedeb04a40a62","manifest.webmanifest":"6144488a6cd443a973c75d07c014b5a8f76e214f44cff43fda7b40ae168cb187","offline.mjs":"beea80775860af043ac072ba672664e2541d5dc95859f269cbb6acf6d851bacc","pako.mjs":"94d300905740b5f3d1200df0bc79348319d080bce8e6474ed852bda4c22690ee","receive-crypto.mjs":"658faaf7defcc8879ac1b9e2228dd4c6a157d15df9e3c566e08bcecd4d6a1179","style.css":"83ebcefb4d761a0860fd6300b117b84c8c536efa4b37648c03786b8327de4001","webcrypto.mjs":"3a90fee68e6092c48304d4d87ef77894cb1a674f427fd4ef656812e72102add3","worker.mjs":"26684814f58e1aa03bf8cf3d75c455f4629c2f1f88e62d876f3d04eb7b229c98"};
const VERSION = '4884743f80c355f59441616930e9d0fa13bf85e8b18036d75e40e7e92e66fa3e';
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
    const response = await cache.match(key);
    if (await valid(response, URLS.get(key))) return response;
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
      for (const [url, hash] of URLS) if (!await valid(await cache.match(url),hash)) {ok=false;break;}
    } catch {ok=false;}
    event.ports[0].postMessage({ok,version:VERSION});
  })());
});
