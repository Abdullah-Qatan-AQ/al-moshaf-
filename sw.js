const CACHE_NAME = 'quran-v6';
const assets = ['/', '/index.html', '/assets/css/app.css', '/assets/css/montage.css', '/assets/js/app.js', '/assets/js/about.js', '/assets/js/audio.js', '/assets/js/montage.js'];
self.addEventListener('install', event => {
  event.waitUntil(caches.open(CACHE_NAME).then(cache => cache.addAll(assets)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', event => {
  event.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(key => key !== CACHE_NAME).map(key => caches.delete(key)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', event => {
  if (event.request.method !== 'GET') return;
  const isAppShell = event.request.mode === 'navigate' || new URL(event.request.url).pathname === '/index.html';
  if (isAppShell) {
    event.respondWith(fetch(event.request).then(response => {
      const copy = response.clone();
      caches.open(CACHE_NAME).then(cache => cache.put('/index.html', copy));
      return response;
    }).catch(() => caches.match('/index.html')));
    return;
  }
  event.respondWith(caches.match(event.request).then(res => res || fetch(event.request)));
});
