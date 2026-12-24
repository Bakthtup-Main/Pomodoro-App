const CACHE = 'pomodoro-v2';
const FILES = ['./', './index.html', './manifest.webmanifest', './icon-bw-192.png', './icon-bw-512.png', './icon-bw-maskable-512.png'];

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(FILES.map((f) => new Request(f, { cache: 'reload' })))));
  self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(caches.keys().then((ks) => Promise.all(ks.filter((k) => k.startsWith('pomodoro-') && k !== CACHE).map((k) => caches.delete(k)))));
  self.clients.claim();
});

// Online: get the newest version. Offline or slow (3s): use the saved copy.
self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== self.location.origin) return;
  const net = fetch(e.request.url, { cache: 'no-cache' }).then(async (res) => {
    if (res.ok) await (await caches.open(CACHE)).put(e.request.url, res.clone());
    return res;
  });
  e.waitUntil(net.catch(() => {}));
  e.respondWith(caches.match(e.request, { ignoreSearch: true }).then((hit) => {
    if (!hit) return net;
    const slow = new Promise((resolve) => setTimeout(() => resolve(hit), 3000));
    return Promise.race([net.then((res) => (res.ok ? res : hit), () => hit), slow]);
  }));
});
