const CACHE_NAME = 'mge-express-v2';
const APP_FILES = [
    '/',
    '/index.html',
    '/css/app.css',
    '/manifest.json',
    '/icon.svg'
];

self.addEventListener('install', event => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then(cache => cache.addAll(APP_FILES))
            .then(() => self.skipWaiting())
    );
});

self.addEventListener('activate', event => {
    event.waitUntil(
        caches.keys()
            .then(keys => Promise.all(keys.filter(key => key !== CACHE_NAME).map(key => caches.delete(key))))
            .then(() => self.clients.claim())
    );
});

self.addEventListener('fetch', event => {
    const request = event.request;
    const url = new URL(request.url);

    if (request.method !== 'GET' || url.origin !== self.location.origin) return;

    // APIs e arquivos JavaScript sempre vêm da versão atual do servidor.
    if (url.pathname.startsWith('/api/') || url.pathname.endsWith('.js') || url.pathname.startsWith('/uploads/')) {
        event.respondWith(fetch(request, { cache: 'no-store' }));
        return;
    }

    // Para páginas e estilos, tenta primeiro a versão atual e usa cache como fallback offline.
    event.respondWith(
        fetch(request).then(response => {
            if (response.ok) {
                const copy = response.clone();
                caches.open(CACHE_NAME).then(cache => cache.put(request, copy));
            }
            return response;
        }).catch(() => caches.match(request))
    );
});
