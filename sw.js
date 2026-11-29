const CACHE_NAME = 'quran-v4';
const assets = ['/', '/index.html', '/styles.css', '/features/layout.html', '/features/app.js', '/features/recitation-guard.js', '/features/whisper-recognizer.js', '/features/tahfiz.html', '/features/tahfiz.css', '/features/tahfiz.js', ...['home','reader','bookmarks','search','athkar','names','athkarReader','counter','download','notes','settings','stats','juz','tafsir','recitation','ruqyah'].map(name => `/features/pages/${name}.html`)];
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
