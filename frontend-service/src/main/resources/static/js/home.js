/* =========================================================================
   HOME (Frontend)
   -------------------------------------------------------------------------
   Orquestra a pagina principal: mapa Leaflet, GPS e alternancia entre os
   modos Sharing (vehicle-service) e Pooling (trip-service).
   ========================================================================= */

async function initHome() {
    currentUser = requireLogin();
    if (!currentUser) return;

    // Atualiza info no Header (Nome e Saldo)
    updateHeaderInfo();

    // Atualiza dados frescos do servidor
    try {
        const r = await fetch(`${API_URL}/api/users/${currentUser.id}`);
        if (r.ok) {
            currentUser = await r.json();
            sessionStorage.setItem('usuario', JSON.stringify(currentUser));
            updateHeaderInfo();
        }
    } catch (e) {}

    // So inicia Leaflet se a livraria existir (Estamos na Home)
    if (typeof L !== 'undefined') {
        iconUser = L.divIcon({
            html: '<div style="width:15px; height:15px; background:#3b82f6; border:2px solid white; border-radius:50%; box-shadow:0 0 10px #3b82f6;"></div>',
            className: 'marker-user',
            iconSize: [15, 15]
        });

        // Configuracao do Mapa
        map = L.map('map', { zoomControl: false }).setView([39.5, -8], 7);
        L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
            attribution: '&copy; OpenStreetMap'
        }).addTo(map);

        sharingMarkers = L.layerGroup().addTo(map);
        poolingMarkers = L.layerGroup().addTo(map);

        iniciarMapaComGPS();

        // Event Listener: Clique no Mapa (para escolher origem/destino)
        map.on('click', async function (e) {
            if (!selectingType) return;
            const lat = e.latlng.lat;
            const lon = e.latlng.lng;
            let nome = `${lat.toFixed(3)}, ${lon.toFixed(3)}`;

            try {
                const r = await fetch(`https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lon}`);
                const d = await r.json();
                nome = d.address.city || d.address.town || d.address.village || d.display_name.split(',')[0];
            } catch (e) {}

            if (selectingType === 'origem') {
                document.getElementById('trip-origin').value = nome;
                document.getElementById('origin-lat').value = lat;
                document.getElementById('origin-lon').value = lon;
                if (originMarker) map.removeLayer(originMarker);
                originMarker = L.marker([lat, lon], { icon: L.divIcon({ html: '🚩', className: 'marker-custom' }) }).addTo(map);
            } else {
                document.getElementById('trip-dest').value = nome;
                document.getElementById('dest-lat').value = lat;
                document.getElementById('dest-lon').value = lon;
                if (destMarker) map.removeLayer(destMarker);
                destMarker = L.marker([lat, lon], { icon: L.divIcon({ html: '🏁', className: 'marker-custom' }) }).addTo(map);
            }
            desenharRotaPreview();
            selectingType = null;
            document.getElementById('map').classList.remove('selecting-mode');
        });
    }
}

function iniciarMapaComGPS() {
    if (!navigator.geolocation) { usarFallback(); return; }
    navigator.geolocation.getCurrentPosition(
        (pos) => {
            userLat = pos.coords.latitude; userLon = pos.coords.longitude;
            if (map) {
                map.setView([userLat, userLon], 16);
                if (userMarker) map.removeLayer(userMarker);
                userMarker = L.marker([userLat, userLon], { icon: iconUser }).addTo(map);
            }
            if (!activeRentalId) carregarListaCarros();
        },
        () => usarFallback(),
        { enableHighAccuracy: true, timeout: 5000 }
    );
}

function usarFallback() {
    userLat = 38.7223; userLon = -9.1393;
    if (map) map.setView([userLat, userLon], 14);
    if (!activeRentalId) carregarListaCarros();
}

function switchMode(mode) {
    document.getElementById('btn-sharing').className = mode === 'sharing' ? 'switch-btn active' : 'switch-btn';
    document.getElementById('btn-pooling').className = mode === 'pooling' ? 'switch-btn active' : 'switch-btn';

    document.getElementById('panel-sharing').style.display = mode === 'sharing' ? 'flex' : 'none';
    document.getElementById('panel-pooling').classList.toggle('show', mode !== 'sharing');

    if (mode === 'sharing') {
        if (poolingMarkers) poolingMarkers.clearLayers();
        if (tripRouteLayer && map) map.removeLayer(tripRouteLayer);
        carregarListaCarros();
    } else {
        if (sharingMarkers) sharingMarkers.clearLayers();
        carregarViagens();
    }
}
