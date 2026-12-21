'use strict';

const CACHE = 'santatrackr-v1';
const ASSETS = ['/', '/css/app.css', '/js/tracker.js', '/manifest.webmanifest',
    '/icons/icon-192.png', '/icons/icon-512.png'];

self.addEventListener('install', (event) => {
    event.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(ASSETS)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (event) => {
    event.waitUntil(caches.keys()
        .then((keys) => Promise.all(keys.filter((key) => key !== CACHE).map((key) => caches.delete(key))))
        .then(() => self.clients.claim()));
});

// Réseau d'abord, cache en secours ; l'API et l'admin ne sont jamais mis en cache.
self.addEventListener('fetch', (event) => {
    const request = event.request;
    const url = new URL(request.url);
    if (request.method !== 'GET' || url.origin !== self.location.origin
        || url.pathname.startsWith('/api/') || url.pathname.startsWith('/admin')) {
        return;
    }
    event.respondWith(fetch(request).then((response) => {
        if (response.ok) {
            const copy = response.clone();
            caches.open(CACHE).then((cache) => cache.put(request, copy));
        }
        return response;
    }).catch(() => caches.match(request)));
});
