(() => {
    'use strict';

    const params = new URLSearchParams(location.search);
    const atParam = params.has('at') ? Date.parse(params.get('at')) : NaN;
    const testMode = params.has('test') || !Number.isNaN(atParam);
    let speed = Number(params.get('speed')) > 0 ? Number(params.get('speed')) : 1;

    const el = (id) => document.getElementById(id);
    const status = el('status');
    const place = el('place');
    const countdownLabel = el('countdown-label');
    const countdown = el('countdown');
    const anchorBox = el('anchor-box');
    const anchorLabel = el('anchor-label');
    const anchorCountdown = el('anchor-countdown');
    const toast = el('toast');
    const recenterButton = el('recenter');
    const videoBox = el('video-box');
    const videoFrame = el('video-frame');
    let videoShown = false;

    /** Vidéo d'attente : l'iframe n'est chargée que lorsqu'elle est visible, et déchargée au décollage. */
    function setVideo(visible) {
        if (visible === videoShown) {
            return;
        }
        videoShown = visible;
        videoBox.hidden = !visible;
        if (visible) {
            videoFrame.src = videoFrame.dataset.src;
        } else {
            videoFrame.removeAttribute('src');
        }
    }
    const pathButton = el('path-button');

    let tour = null;
    let loadError = false;
    let offset = 0;
    let simBase = 0;
    let simStartReal = 0;

    const realNow = () => Date.now() + offset;

    function now() {
        return testMode ? simBase + (realNow() - simStartReal) * speed : realNow();
    }

    function rebase(base) {
        simBase = base;
        simStartReal = realNow();
    }

    async function load() {
        const before = Date.now();
        const response = await fetch('/api/tour', { cache: 'no-store' });
        if (response.status === 404) {
            tour = null;
            loadError = false;
            return;
        }
        if (!response.ok) {
            throw new Error('HTTP ' + response.status);
        }
        const data = await response.json();
        offset = Date.parse(data.serverTime) - (before + Date.now()) / 2;
        tour = {
            preparation: data.preparation,
            stops: data.stops.map((s) => ({ ...s, t: Date.parse(s.arrival) })),
        };
        loadError = false;
    }

    function lerp(a, b, f) {
        return a + (b - a) * f;
    }

    function compute(stops, t) {
        const first = stops[0];
        const last = stops[stops.length - 1];
        if (t < first.t) {
            return { phase: 'PREPARATION', lat: tour.preparation.latitude, lon: tour.preparation.longitude,
                prevIndex: -1, next: first };
        }
        if (t >= last.t) {
            return { phase: 'TERMINE', lat: last.latitude, lon: last.longitude, prevIndex: stops.length - 1, next: null };
        }
        for (let i = 0; i < stops.length - 1; i++) {
            if (t < stops[i + 1].t) {
                const from = stops[i];
                const to = stops[i + 1];
                const f = to.t === from.t ? 1 : (t - from.t) / (to.t - from.t);
                return { phase: 'EN_VOL', lat: lerp(from.latitude, to.latitude, f), lon: lerp(from.longitude, to.longitude, f),
                    prevIndex: i, next: to };
            }
        }
        return { phase: 'TERMINE', lat: last.latitude, lon: last.longitude, prevIndex: stops.length - 1, next: null };
    }

    function formatCountdown(ms) {
        const total = Math.max(0, Math.floor(ms / 1000));
        const days = Math.floor(total / 86400);
        const h = Math.floor((total % 86400) / 3600);
        const m = Math.floor((total % 3600) / 60);
        const s = total % 60;
        const pad = (n) => String(n).padStart(2, '0');
        return (days > 0 ? days + ' j ' : '') + pad(h) + ':' + pad(m) + ':' + pad(s);
    }

    const map = L.map('map', { worldCopyJump: false, zoomSnap: 0.25, zoomDelta: 0.5 }).setView([50, 20], 3);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>', maxZoom: 18,
    }).addTo(map);

    const sleigh = L.marker([0, 0], {
        icon: L.divIcon({ className: 'sleigh', html: '\uD83C\uDF85', iconSize: [40, 40], iconAnchor: [20, 20] }),
        interactive: false,
        zIndexOffset: 1000,
    });
    const trail = L.polyline([], { color: '#ffd700', weight: 2, dashArray: '6 6', opacity: .8 }).addTo(map);
    const visitedLayer = L.layerGroup().addTo(map);
    const anchorsLayer = L.layerGroup().addTo(map);
    let anchorsKey = '';
    let lastFit = 0;
    let follow = true;
    let lastPhase = null;
    let lastPrevIndex = null;
    let drawnVisited = -2;
    let toastTimer = null;
    const remainingLine = L.polyline([], { color: '#7dffb0', weight: 3, dashArray: '4 8', opacity: .95 });
    let remainingPoints = null;
    let pathVisible = false;
    let autoZoom = true;
    let programmatic = false;

    /** Les changements de vue faits par le code ne doivent pas passer pour un zoom de l'utilisateur. */
    function programmatically(action) {
        programmatic = true;
        try {
            action();
        } finally {
            programmatic = false;
        }
    }

    function setPathVisible(visible) {
        pathVisible = visible && remainingPoints !== null;
        pathButton.textContent = pathVisible ? 'Masquer le chemin restant' : 'Afficher le chemin restant';
        pathButton.setAttribute('aria-pressed', String(pathVisible));
        if (pathVisible) {
            remainingLine.setLatLngs(remainingPoints).addTo(map);
            follow = true;
            autoZoom = true;
            recenterButton.hidden = true;
            lastFit = 0;
        } else {
            remainingLine.remove();
        }
    }

    pathButton.addEventListener('click', () => setPathVisible(!pathVisible));

    map.on('dragstart', () => {
        follow = false;
        recenterButton.hidden = false;
    });
    map.on('zoomstart', () => {
        if (!programmatic) {
            autoZoom = false;
            recenterButton.hidden = false;
        }
    });
    recenterButton.addEventListener('click', () => {
        follow = true;
        autoZoom = true;
        recenterButton.hidden = true;
        lastFit = 0;
    });

    function syncAnchors(stops) {
        const anchors = stops.filter((s) => s.type === 'ANCHOR');
        const key = anchors.map((a) => a.name + '|' + a.latitude + '|' + a.longitude).join(';');
        if (key === anchorsKey) {
            return;
        }
        anchorsKey = key;
        anchorsLayer.clearLayers();
        anchors.forEach((anchor) => {
            const label = document.createElement('span');
            label.textContent = anchor.name;
            L.marker([anchor.latitude, anchor.longitude], {
                icon: L.divIcon({ className: 'destination', html: '<span class="house">\uD83C\uDFE0</span>', iconSize: [36, 36], iconAnchor: [18, 18] }),
                interactive: false,
                zIndexOffset: 500,
            }).bindTooltip(label, { permanent: true, direction: 'top', offset: [0, -16], className: 'destination-label' })
                .addTo(anchorsLayer);
        });
    }

    /** Cadre la carte sur le traîneau et la destination visée (ou tout le chemin restant), au plus une fois par seconde. */
    function fitView(pos, target, force) {
        const stamp = Date.now();
        if (!force && stamp - lastFit < 1000) {
            return;
        }
        lastFit = stamp;
        const points = pathVisible && remainingPoints
            ? [[pos.lat, pos.lon], ...remainingPoints]
            : [[pos.lat, pos.lon], [target.latitude, target.longitude]];
        programmatically(() => map.fitBounds(L.latLngBounds(points),
            { paddingTopLeft: [50, 240], paddingBottomRight: [50, 110], maxZoom: 12, animate: false }));
    }

    function showToast(text) {
        toast.textContent = text;
        toast.hidden = false;
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => { toast.hidden = true; }, 10000);
    }

    function redrawVisited(stops, prevIndex) {
        if (drawnVisited === prevIndex) {
            return;
        }
        drawnVisited = prevIndex;
        visitedLayer.clearLayers();
        for (let i = 1; i <= prevIndex; i++) {
            const stop = stops[i];
            const label = document.createElement('span');
            label.textContent = stop.name + ', ' + stop.country;
            L.circleMarker([stop.latitude, stop.longitude], { radius: 4, color: '#ffd700', fillOpacity: 1 })
                .bindTooltip(label).addTo(visitedLayer);
        }
    }

    function renderEmpty(message) {
        status.textContent = message;
        place.textContent = '';
        countdownLabel.textContent = '';
        countdown.textContent = '';
        anchorBox.hidden = true;
        remainingPoints = null;
        pathButton.hidden = true;
        setPathVisible(false);
    }

    function tick() {
        if (!tour) {
            renderEmpty(loadError ? 'Connexion impossible, nouvelle tentative...'
                : "La tournée du Père Noël n'est pas encore annoncée. Revenez bientôt !");
            setVideo(!loadError);
            return;
        }
        const t = now();
        const pos = compute(tour.stops, t);
        setVideo(pos.phase === 'PREPARATION');
        const latlng = [pos.lat, pos.lon];
        const nextAnchor = tour.stops.find((s) => s.type === 'ANCHOR' && s.t > t);
        const target = nextAnchor || (pos.phase === 'EN_VOL' ? pos.next : null);

        remainingPoints = null;
        if (nextAnchor && pos.phase !== 'TERMINE') {
            remainingPoints = pos.phase === 'EN_VOL' ? [latlng] : [];
            for (const stop of tour.stops) {
                if (stop.t > t) {
                    remainingPoints.push([stop.latitude, stop.longitude]);
                    if (stop === nextAnchor) {
                        break;
                    }
                }
            }
        }
        pathButton.hidden = !remainingPoints;
        if (pathVisible) {
            if (remainingPoints) {
                remainingLine.setLatLngs(remainingPoints);
            } else {
                setPathVisible(false);
            }
        }

        sleigh.setLatLng(latlng);
        if (!map.hasLayer(sleigh)) {
            sleigh.addTo(map);
        }
        syncAnchors(tour.stops);
        redrawVisited(tour.stops, pos.prevIndex);
        const points = [];
        for (let i = 0; i <= pos.prevIndex; i++) {
            points.push([tour.stops[i].latitude, tour.stops[i].longitude]);
        }
        if (pos.phase === 'EN_VOL') {
            points.push(latlng);
        }
        trail.setLatLngs(points);

        if (pos.phase !== lastPhase) {
            follow = true;
            recenterButton.hidden = autoZoom;
            lastPhase = pos.phase;
            if (!autoZoom) {
                map.panTo(latlng, { animate: false });
            } else if (target && pos.phase !== 'TERMINE') {
                fitView(pos, target, true);
            } else {
                programmatically(() => map.setView(latlng, 4, { animate: false }));
            }
        } else if (follow && pos.phase !== 'TERMINE') {
            if (autoZoom && target) {
                fitView(pos, target, false);
            } else if (pos.phase === 'EN_VOL') {
                map.panTo(latlng, { animate: false });
            }
        }

        if (lastPrevIndex !== null && pos.prevIndex > lastPrevIndex) {
            const arrived = tour.stops[pos.prevIndex];
            showToast('Le Père Noël vient d\'arriver à ' + arrived.name + ', ' + arrived.country + ' !');
        }
        lastPrevIndex = pos.prevIndex;

        if (pos.phase === 'PREPARATION') {
            status.textContent = 'Le Père Noël prépare son traîneau';
            place.textContent = tour.preparation.name + ', ' + tour.preparation.country;
            countdownLabel.textContent = 'Décollage de ' + pos.next.name + ' dans';
            countdown.textContent = formatCountdown(pos.next.t - t);
        } else if (pos.phase === 'EN_VOL') {
            const prev = tour.stops[pos.prevIndex];
            status.textContent = 'Le Père Noël est en route !';
            place.textContent = 'Dernière escale : ' + prev.name + ', ' + prev.country;
            countdownLabel.textContent = (pos.next.type === 'END' ? 'Arrivée à ' : 'Prochaine escale : ') +
                pos.next.name + ', ' + pos.next.country + ' dans';
            countdown.textContent = formatCountdown(pos.next.t - t);
        } else {
            status.textContent = 'La tournée est terminée. Joyeux Noël !';
            place.textContent = tour.stops[pos.prevIndex].name + ', ' + tour.stops[pos.prevIndex].country;
            countdownLabel.textContent = '';
            countdown.textContent = '';
        }

        if (nextAnchor && pos.next !== nextAnchor && pos.phase !== 'TERMINE') {
            anchorLabel.textContent = 'Arrivée à ' + nextAnchor.name + ' dans';
            anchorCountdown.textContent = formatCountdown(nextAnchor.t - t);
            anchorBox.hidden = false;
        } else {
            anchorBox.hidden = true;
        }

        if (testMode) {
            el('sim-time').textContent = new Intl.DateTimeFormat('fr-FR',
                { dateStyle: 'short', timeStyle: 'medium', timeZone: 'Europe/Paris' }).format(new Date(t)) + ' (Paris)';
        }
    }

    function refresh() {
        load().catch(() => { loadError = true; });
    }

    if (testMode) {
        el('test-bar').hidden = false;
        document.querySelectorAll('#test-bar button[data-speed]').forEach((button) => {
            button.addEventListener('click', () => {
                rebase(now());
                speed = Number(button.dataset.speed);
            });
        });
    }

    load().catch(() => { loadError = true; }).finally(() => {
        rebase(Number.isNaN(atParam) ? realNow() : atParam);
        tick();
        setInterval(tick, 250);
        setInterval(refresh, 60000);
    });

    if ('serviceWorker' in navigator) {
        navigator.serviceWorker.register('/sw.js').catch(() => { });
    }
})();
