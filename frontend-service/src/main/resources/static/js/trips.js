/* =========================================================================
   TRIP-SERVICE (Frontend)
   -------------------------------------------------------------------------
   Alugueres (car sharing) e boleias (car pooling).
   Comunica com /api/rentals/** e /api/trips/** atraves do API Gateway.
   ========================================================================= */

/* ---------------------------------------------------------------- */
/* Alugueres (Sharing)                                              */
/* ---------------------------------------------------------------- */

async function startRental(mat, name, price) {
    if (!confirm(`Iniciar viagem a ${price}€/min?`)) return;
    try {
        const res = await fetch(`${API_URL}/api/rentals/start?userId=${currentUser.id}&matricula=${mat}`, { method: 'POST' });
        if (res.ok) {
            const rental = await res.json();
            activeRentalId = rental.id;
            currentCarPrice = price;
            tripStartTime = Date.now();
            document.getElementById('sharing-detail-state').classList.add('hidden');
            document.getElementById('sharing-default-state').classList.add('hidden');
            document.getElementById('active-trip-panel').style.display = 'block';
            document.getElementById('trip-car-name').innerText = name;

            if (sharingMarkers) sharingMarkers.clearLayers();

            tripInterval = setInterval(() => {
                const diff = (Date.now() - tripStartTime) / 1000;
                const cost = (diff / 60) * currentCarPrice;
                document.getElementById('trip-timer').innerText = `${Math.floor(diff / 60).toString().padStart(2, '0')}:${Math.floor(diff % 60).toString().padStart(2, '0')}`;
                document.getElementById('trip-cost').innerText = cost.toFixed(2);
            }, 1000);
        } else {
            alert("Nao foi possivel iniciar o aluguer.");
        }
    } catch (e) { console.error(e); }
}

async function endRental() {
    if (!confirm("Terminar viagem e pagar?")) return;
    clearInterval(tripInterval);
    try {
        const res = await fetch(`${API_URL}/api/rentals/${activeRentalId}/end`, { method: 'POST' });
        if (res.ok) {
            const rental = await res.json();
            const cost = rental.totalCost;
            alert(`Viagem terminada! Custo final: ${cost.toFixed(2)}€`);
            currentUser.balance -= cost;
            sessionStorage.setItem('usuario', JSON.stringify(currentUser));
            updateHeaderInfo();
            document.getElementById('active-trip-panel').style.display = 'none';
            document.getElementById('sharing-default-state').classList.remove('hidden');
            activeRentalId = null;
            carregarListaCarros();
        } else alert("Erro ao terminar viagem no servidor.");
    } catch (e) { console.error("Erro conexao:", e); alert("Erro de conexao."); }
}

/* ---------------------------------------------------------------- */
/* Boleias (Pooling)                                                */
/* ---------------------------------------------------------------- */

async function carregarViagens() {
    if (poolingMarkers) poolingMarkers.clearLayers();
    const divPublic = document.getElementById('pooling-list');
    const divMy = document.getElementById('my-bookings-list');
    const secMy = document.getElementById('my-booked-section');

    divPublic.innerHTML = '<p style="text-align:center; color:#666;">A carregar...</p>';
    divMy.innerHTML = '';

    try {
        const resAll = await fetch(`${API_URL}/api/trips`);
        const allTrips = await resAll.json();
        const resMy = await fetch(`${API_URL}/api/trips/booked/${currentUser.id}`);
        const myTrips = resMy.ok ? await resMy.json() : [];
        const myTripIds = myTrips.map(t => t.id);

        if (myTrips.length > 0) {
            secMy.classList.remove('hidden');
            myTrips.forEach(t => {
                divMy.appendChild(createTripCard(t, true));
                renderTripMarker(t, true);
            });
        } else secMy.classList.add('hidden');

        divPublic.innerHTML = '';
        const publicTrips = allTrips.filter(t => !myTripIds.includes(t.id) && t.status === 'ABERTO');
        if (publicTrips.length === 0) divPublic.innerHTML = '<p style="text-align:center; color:#666;">Sem boleias disponiveis.</p>';
        else {
            publicTrips.forEach(t => {
                divPublic.appendChild(createTripCard(t, false));
                renderTripMarker(t, false);
            });
        }
    } catch (e) { console.error(e); }
}

function createTripCard(t, isBooked) {
    const el = document.createElement('div');
    el.className = isBooked ? 'trip-card booked' : 'trip-card';

    const date = new Date(t.departureTime);
    const dateStr = date.toLocaleDateString('pt-PT', { day: '2-digit', month: 'short' });
    const timeStr = date.toLocaleTimeString('pt-PT', { hour: '2-digit', minute: '2-digit' });

    let btnHtml = '';
    if (t.driverId === currentUser.id) {
        btnHtml = `<button onclick="verPassageiros(${t.id})" style="background:rgba(255,255,255,0.1); border:1px solid #aaa; color:white; padding:4px 8px; border-radius:6px; cursor:pointer; font-size:0.75rem;">Passageiros</button>`;
    } else if (isBooked) {
        btnHtml = `<button onclick="cancelarReserva(${t.id})" style="background:rgba(239, 68, 68, 0.2); border:1px solid #ef4444; color:#ef4444; padding:4px 8px; border-radius:6px; cursor:pointer; font-size:0.75rem;">Cancelar</button>`;
    } else {
        btnHtml = `<button onclick="reservarBoleia(${t.id}, ${t.pricePerSeat})" style="background:#a855f7; border:none; color:white; padding:5px 12px; border-radius:6px; cursor:pointer;">Reservar</button>`;
    }

    el.innerHTML = `
        <div class="trip-route">
            <span class="route-point">${t.startLocationName}</span>
            <i class="fas fa-arrow-right route-arrow"></i>
            <span class="route-point">${t.endLocationName}</span>
        </div>
        <div class="trip-info">
            <span><i class="far fa-calendar"></i> ${dateStr} às ${timeStr}</span>
            <span><i class="fas fa-users"></i> ${t.availableSeats} lug.</span>
        </div>

        <div class="trip-driver-row">
            <div class="driver-name" id="driver-name-${t.id}">Motorista #${t.driverId}</div>
            <div class="trip-prefs-list" id="driver-prefs-${t.id}"></div>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; margin-top:10px;">
            <span class="trip-price">${t.pricePerSeat.toFixed(2)}€</span>
            ${btnHtml}
        </div>
    `;

    const detailsDiv = document.createElement('div');
    detailsDiv.id = `passengers-trip-${t.id}`;
    detailsDiv.style.display = 'none';
    detailsDiv.style.marginTop = '10px';
    detailsDiv.style.padding = '10px';
    detailsDiv.style.background = 'rgba(0,0,0,0.3)';
    detailsDiv.style.borderRadius = '8px';
    detailsDiv.style.fontSize = '0.85rem';
    el.appendChild(detailsDiv);

    carregarPreferenciasCondutor(t.driverId, t.id);
    return el;
}

async function carregarPreferenciasCondutor(driverId, tripId) {
    try {
        const res = await fetch(`${API_URL}/api/users/${driverId}`);
        if (res.ok) {
            const driver = await res.json();
            const nameEl = document.getElementById(`driver-name-${tripId}`);
            if (nameEl) nameEl.innerText = driver.name.split(' ')[0];

            const prefsEl = document.getElementById(`driver-prefs-${tripId}`);
            if (prefsEl && driver.preferences && driver.preferences.length > 0) {
                let iconsHtml = '';
                driver.preferences.forEach(prefKey => {
                    const p = PREF_MAP[prefKey];
                    if (p) { iconsHtml += `<span class="trip-pref-icon" title="${p.text}">${p.icon}</span>`; }
                });
                prefsEl.innerHTML = iconsHtml;
            }
        }
    } catch (e) { console.error("Erro ao carregar driver info", e); }
}

function renderTripMarker(t, isBooked) {
    if (!poolingMarkers) return;
    const iconHtml = isBooked
        ? '<div class="marker-trip" style="filter:drop-shadow(0 0 5px #10b981);">🎟️</div>'
        : '<div class="marker-trip">🙋‍♂️</div>';
    L.marker([t.startLat, t.startLong], {
        icon: L.divIcon({ html: iconHtml, className: 'marker-transparent', iconSize: [30, 30], iconAnchor: [15, 15] })
    })
        .bindPopup(`<b>${t.startLocationName} ➝ ${t.endLocationName}</b><br>${isBooked ? '<b style="color:green">RESERVADO</b>' : 'Disponivel'}`)
        .addTo(poolingMarkers);
}

async function verPassageiros(tripId) {
    const div = document.getElementById(`passengers-trip-${tripId}`);
    if (div.style.display === 'block') { div.style.display = 'none'; return; }
    div.innerHTML = 'A carregar passageiros...'; div.style.display = 'block';
    try {
        const res = await fetch(`${API_URL}/api/trips/${tripId}/passengers`);
        if (res.ok) {
            const names = await res.json();
            if (names.length === 0) div.innerHTML = '<span style="color:#aaa;">Ainda sem passageiros.</span>';
            else {
                div.innerHTML = '<div style="color:#a855f7; font-weight:bold; margin-bottom:5px;">Lista de Passageiros:</div>';
                names.forEach(name => { div.innerHTML += `<div>👤 ${name}</div>`; });
            }
        } else div.innerHTML = 'Erro ao carregar.';
    } catch (e) { div.innerHTML = 'Erro de conexao.'; }
}

async function cancelarReserva(tripId) {
    if (!confirm("Tens a certeza que queres cancelar esta reserva? (O valor sera reembolsado)")) return;
    try {
        const res = await fetch(`${API_URL}/api/trips/${tripId}/book/${currentUser.id}`, { method: 'DELETE' });
        if (res.ok) {
            alert("Reserva cancelada e montante reembolsado.");
            const resUser = await fetch(`${API_URL}/api/users/${currentUser.id}`);
            if (resUser.ok) {
                const updatedUser = await resUser.json();
                sessionStorage.setItem('usuario', JSON.stringify(updatedUser));
                currentUser = updatedUser;
                updateHeaderInfo();
            }
            carregarViagens();
        } else alert("Erro ao cancelar.");
    } catch (e) { console.error(e); }
}

async function reservarBoleia(id, price) {
    if (currentUser.balance < price) { alert("Saldo insuficiente"); return; }
    if (confirm(`Reservar por ${price}€?`)) {
        try {
            const res = await fetch(`${API_URL}/api/trips/${id}/book`, {
                method: 'POST', headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    passengerId: currentUser.id,
                    price: price,
                    pickupLat: userLat || 0,
                    pickupLong: userLon || 0
                })
            });
            if (res.ok) {
                alert("Reservado com sucesso!");
                currentUser.balance -= price;
                sessionStorage.setItem('usuario', JSON.stringify(currentUser));
                updateHeaderInfo();
                carregarViagens();
            } else alert("Erro: " + await res.text());
        } catch (e) { console.error(e); }
    }
}

/* ---------------------------------------------------------------- */
/* Criacao de boleia                                                */
/* ---------------------------------------------------------------- */

function toggleTripForm() {
    if (!currentUser.role.includes("CONDUTOR")) { alert("Apenas 'Condutores' podem criar viagens."); return; }
    const form = document.getElementById('create-trip-form');
    if (window.getComputedStyle(form).display === 'none') {
        form.style.display = 'block';
        carregarMeusCarrosDetalhes();
    } else form.style.display = 'none';
}

async function carregarMeusCarrosDetalhes() {
    const select = document.getElementById('trip-vehicle');
    // Limpa as opcoes anteriores
    select.innerHTML = '<option value="">Escolher Veiculo...</option>';

    // Reinicia a lista local da frota
    myFullFleet = [];

    // Verificacao de seguranca para garantir que o utilizador tem veiculos
    if (currentUser && currentUser.vehicles) {
        for (const mat of currentUser.vehicles) {
            try {
                // 1. Busca os detalhes do carro a API
                const r = await fetch(`${API_URL}/api/vehicles/${mat}`);
                const v = await r.json();

                // 2. Guarda na lista global (util para outras funcoes)
                myFullFleet.push(v);

                // 3. FILTRO LOGICO: So mostra no dropdown se estiver na "Garagem"
                if (v.estado === 'INATIVO') {
                    const opt = document.createElement('option');
                    opt.value = v.matricula;
                    opt.innerText = `${v.marca} ${v.modelo} (${v.lugares} lug.)`;
                    select.appendChild(opt);
                }
            } catch (e) {
                console.error("Erro ao carregar veiculo " + mat, e);
            }
        }
    }
}

function atualizarMaxLugares() {
    const mat = document.getElementById('trip-vehicle').value;
    const v = myFullFleet.find(ve => ve.matricula === mat);
    if (v) { document.getElementById('trip-seats').max = v.lugares - 1; document.getElementById('trip-seats').placeholder = `Max: ${v.lugares - 1}`; }
}

function ativarSelecaoMapa(tipo) {
    selectingType = tipo;
    document.getElementById('map').classList.add('selecting-mode');
    alert("Clica no mapa.");
}

async function desenharRotaPreview() {
    const lat1 = document.getElementById('origin-lat').value; const lon1 = document.getElementById('origin-lon').value;
    const lat2 = document.getElementById('dest-lat').value; const lon2 = document.getElementById('dest-lon').value;
    if (lat1 && lat2) {
        if (tripRouteLayer && map) map.removeLayer(tripRouteLayer);
        try {
            const r = await fetch(`http://router.project-osrm.org/route/v1/driving/${lon1},${lat1};${lon2},${lat2}?overview=full&geometries=geojson`);
            const d = await r.json();
            if (d.routes && d.routes.length > 0) {
                const coords = d.routes[0].geometry.coordinates.map(c => [c[1], c[0]]);
                tripRouteLayer = L.polyline(coords, { color: '#a855f7', weight: 5 }).addTo(map);
                map.fitBounds(tripRouteLayer.getBounds(), { padding: [50, 50] });
            }
        } catch (e) {
            if (map) tripRouteLayer = L.polyline([[lat1, lon1], [lat2, lon2]], { color: '#a855f7', weight: 4 }).addTo(map);
        }
    }
}

async function criarViagem() {
    const timeInput = document.getElementById('trip-time').value;
    if (!timeInput) { alert("Define uma hora!"); return; }
    const vehicleSelect = document.getElementById('trip-vehicle').value;
    if (!vehicleSelect || vehicleSelect === "") { alert("Tens de escolher um veiculo da lista!"); return; }

    const timeFormatted = timeInput.length === 16 ? timeInput + ":00" : timeInput;
    const payload = {
        driverId: currentUser.id,
        vehicleId: vehicleSelect,
        departureTime: timeFormatted,
        startLocationName: document.getElementById('trip-origin').value,
        endLocationName: document.getElementById('trip-dest').value,
        availableSeats: parseInt(document.getElementById('trip-seats').value) || 0,
        pricePerSeat: parseFloat(document.getElementById('trip-price').value) || 0.0,
        startLat: parseFloat(document.getElementById('origin-lat').value) || 0,
        startLong: parseFloat(document.getElementById('origin-lon').value) || 0,
        endLat: parseFloat(document.getElementById('dest-lat').value) || 0,
        endLong: parseFloat(document.getElementById('dest-lon').value) || 0,
    };

    try {
        const r = await fetch(`${API_URL}/api/trips`, {
            method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload)
        });
        if (r.ok) {
            alert("Viagem Criada com Sucesso!");
            toggleTripForm();
            carregarViagens();
        } else alert("Erro ao criar viagem.");
    } catch (e) { console.error(e); alert("Erro de conexao."); }
}

async function calcularPrecoSugerido() {
    const lat1 = document.getElementById('origin-lat').value;
    const lat2 = document.getElementById('dest-lat').value;
    const pax = document.getElementById('trip-seats').value;
    if (!lat1 || !lat2) { alert("Define a origem e destino primeiro!"); return; }
    if (!pax) { alert("Define o numero de lugares primeiro!"); return; }

    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (document.getElementById('dest-lon').value - document.getElementById('origin-lon').value) * Math.PI / 180;
    const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    const distKm = (R * c) * 1.3;

    const fuel = document.getElementById('sim-fuel').value || 1.80;
    const cons = document.getElementById('sim-consumption').value || 6.0;

    try {
        const res = await fetch(`${API_URL}/api/payments/simulate?distance=${distKm}&price=${fuel}&consumption=${cons}&passengers=${pax}`);
        if (res.ok) {
            const valor = await res.json();
            const valorBonito = (Math.ceil(valor * 2) / 2).toFixed(2);
            document.getElementById('trip-price').value = valorBonito;
            alert(`Preco sugerido: ${valorBonito}€\n(Baseado em ${distKm.toFixed(0)}km)`);
        }
    } catch (e) { console.error(e); }
}
