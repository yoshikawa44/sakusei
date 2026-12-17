self.addEventListener('install', () => {
    self.skipWaiting();
});

self.addEventListener('activate', (event) => {
    event.waitUntil(self.clients.claim());
});

self.addEventListener('fetch', (event) => {
    event.respondWith(fetch(event.request));
});

self.addEventListener('push', event => {
    event.waitUntil(self.registration.showNotification('HabitStep Quest', {
        body: event.data ? event.data.text() : '今日のクエストを確認しましょう。',
        icon: '/icons/icon-192.png',
        tag: 'habitstep-reminder'
    }));
});
self.addEventListener('notificationclick', event => {
    event.notification.close();
    event.waitUntil(self.clients.openWindow('/tasks'));
});
