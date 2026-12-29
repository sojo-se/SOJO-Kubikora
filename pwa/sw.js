// Service worker for Kubikora – av SOJO, hosted at https://sojo.se/pwa/kubikora/.
// The Gradle pwaDistribution task replaces __CACHE_VERSION__ with a hash of the
// built app files and generates precache-manifest.js listing every file in the
// distribution (including content-hashed Wasm bundles).
const CACHE_VERSION = '__CACHE_VERSION__';
const CACHE_NAME = `sojo-kubikora-${CACHE_VERSION}`;
const SCOPE_URL = new URL('./', self.location.href);
const INDEX_URL = new URL('./index.html', SCOPE_URL).href;
const SW_PATH = new URL('./sw.js', SCOPE_URL).pathname;

try {
    importScripts('./precache-manifest.js');
} catch (error) {
    // Development builds may not include the generated precache manifest.
}

const PRECACHE_URLS = Array.from(new Set([
    './',
    './index.html',
    './manifest.webmanifest',
    './styles.css',
    './kubikora.js',
    './icons/favicon.ico',
    './icons/favicon-32.png',
    './icons/apple-touch-icon.png',
    './icons/icon-192.png',
    './icons/icon-512.png',
    './icons/icon-maskable-512.png',
    ...(Array.isArray(self.APP_PRECACHE_URLS) ? self.APP_PRECACHE_URLS : []),
]));

self.addEventListener('install', (event) => {
    event.waitUntil((async () => {
        const cache = await caches.open(CACHE_NAME);
        await Promise.all(PRECACHE_URLS.map(async (url) => {
            try {
                await cache.add(new Request(new URL(url, SCOPE_URL), { cache: 'reload' }));
            } catch (error) {
                // Keep the service worker installable if an optional development file is missing.
            }
        }));
        await self.skipWaiting();
    })());
});

self.addEventListener('activate', (event) => {
    event.waitUntil((async () => {
        const keys = await caches.keys();
        await Promise.all(
            keys
                .filter((key) => key.startsWith('sojo-kubikora-') && key !== CACHE_NAME)
                .map((key) => caches.delete(key)),
        );
        await self.clients.claim();
    })());
});

self.addEventListener('fetch', (event) => {
    const request = event.request;
    if (request.method !== 'GET') return;

    const url = new URL(request.url);
    if (url.origin !== self.location.origin) return;
    if (!url.pathname.startsWith(SCOPE_URL.pathname)) return;
    if (url.pathname === SW_PATH) return;

    if (request.mode === 'navigate') {
        event.respondWith((async () => {
            try {
                const response = await fetch(request);
                if (response && response.ok) {
                    const cache = await caches.open(CACHE_NAME);
                    await cache.put(INDEX_URL, response.clone());
                }
                return response;
            } catch (error) {
                const cached = (await caches.match(INDEX_URL)) || (await caches.match(SCOPE_URL.href));
                if (cached) return cached;
                throw error;
            }
        })());
        return;
    }

    const network = fetch(request).then(async (response) => {
        if (response && response.ok) {
            const cache = await caches.open(CACHE_NAME);
            await cache.put(request, response.clone());
        }
        return response;
    });
    event.waitUntil(network.then(() => undefined, () => undefined));
    event.respondWith((async () => {
        const cached = await caches.match(request);
        if (cached) return cached;
        return network;
    })());
});
