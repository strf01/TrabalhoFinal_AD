/* =========================================================================
   VEHICLE-SERVICE (Frontend)
   -------------------------------------------------------------------------
   Listagem, marcadores no mapa, gestao de estado/preco dos veiculos e
   garagem. Comunica com /api/vehicles/** atraves do API Gateway.
   ========================================================================= */

async function carregarListaCarros() {
    try {
        const resPub = await fetch(`${API_URL}/api/vehicles/available`);
        let allPublic = resPub.ok ? await resPub.json() : [];
        let myVehicles = [];

        if (currentUser.vehicles && currentUser.vehicles.length > 0) {
            for (const mat of currentUser.vehicles) {
                try {
                    const resMy = await fetch(`${API_URL}/api/vehicles/${mat}`);
                    if (resMy.ok) { myVehicles.push(await resMy.json()); }
                } catch (e) {}
            }
        }
        const myPlates = myVehicles.map(v => v.matricula);
        const publicVehicles = allPublic.filter(v => !myPlates.includes(v.matricula));

        const process = (list, isMine) => list.map(v => ({
            ...v,
            latitude: parseFloat(v.latitude) || 0,
            longitude: parseFloat(v.longitude) || 0,
            isMine: isMine,
            combustivelDisplay: v.combustivel || "N/A",
            seatsDisplay: v.lugares || "N/A",
            precoReal: (v.preco !== undefined && v.preco !== null) ? Number(v.preco) : 0
        }));

        renderMyList(process(myVehicles, true));
        renderPublicList(process(publicVehicles, false));
        renderMarkers([...process(myVehicles, true), ...process(publicVehicles, false)]);

    } catch (e) { console.error("Erro lista", e); }
}

function renderMyList(list) {
    const div = document.getElementById('my-cars-list'); div.innerHTML = '';
    if (list.length > 0) {
        document.getElementById('my-cars-section').classList.remove('hidden');
        list.forEach(v => div.appendChild(createItem(v)));
    } else document.getElementById('my-cars-section').classList.add('hidden');
}

function renderPublicList(list) {
    const div = document.getElementById('public-cars-list'); div.innerHTML = '';
    document.getElementById('public-count').innerText = list.length;
    list.forEach(v => div.appendChild(createItem(v)));
}

function createItem(v) {
    const el = document.createElement('div');
    el.className = (v.isMine && v.estado === 'INATIVO') ? 'list-item garage-car' : (v.isMine ? 'list-item my-car' : 'list-item');
    let icon = '⛽'; let info = v.combustivelDisplay;
    if (v.estado === 'INATIVO') { icon = '🏠'; info = 'Na Garagem'; }
    else if (v.combustivelDisplay === 'Eletrico') icon = '⚡';

    const precoFmt = v.precoReal.toFixed(2);
    let textoPreco = (v.estado === 'INATIVO') ? '--' : `${precoFmt}€/min`;

    el.innerHTML = `
        <div class="item-icon" style="background:${v.isMine ? 'rgba(59,130,246,0.2)' : 'rgba(255,255,255,0.05)'}; color:${v.isMine ? '#3b82f6' : '#aaa'};">${icon}</div>
        <div class="item-info"><div class="item-title">${v.marca} ${v.modelo}</div><div class="item-desc">${info}</div></div>
        <div class="item-price">${textoPreco}</div>`;
    el.onclick = () => { if (v.latitude && map) map.flyTo([v.latitude, v.longitude], 17); selectCarUI(v); };
    return el;
}

function renderMarkers(list) {
    if (!sharingMarkers) return;
    sharingMarkers.clearLayers();
    list.forEach(v => {
        if (!v.latitude || v.latitude === 0) return;
        let html = v.isMine ? '<div style="font-size:24px;filter:hue-rotate(120deg)">🚙</div>' : '<div style="font-size:24px;">🚙</div>';
        L.marker([v.latitude, v.longitude], { icon: L.divIcon({ html: html, className: 'marker-custom', iconSize: [30, 30] }) })
            .on('click', () => { map.flyTo([v.latitude, v.longitude], 17); selectCarUI(v); })
            .addTo(sharingMarkers);
    });
}

function selectCarUI(v) {
    document.getElementById('sharing-default-state').classList.add('hidden');
    document.getElementById('sharing-detail-state').classList.remove('hidden');
    document.getElementById('detail-car-name').innerText = `${v.marca} ${v.modelo}`;
    document.getElementById('detail-plate').innerText = v.matricula;
    document.getElementById('detail-fuel').innerText = v.combustivelDisplay;
    document.getElementById('detail-seats').innerText = v.seatsDisplay;
    document.getElementById('detail-price-val').innerText = v.precoReal.toFixed(2);

    const btnArea = document.getElementById('action-buttons-area'); btnArea.innerHTML = '';
    if (v.isMine) {
        let buttonsHtml = `
            <div style="background: rgba(255,255,255,0.05); padding: 10px; border-radius: 12px; margin-bottom: 15px; border: 1px solid rgba(255,255,255,0.1);">
                <div style="font-size: 0.75rem; color: #aaa; margin-bottom: 5px;">DEFINIR PRECO (€/min)</div>
                <div style="display: flex; gap: 8px;">
                    <input type="number" id="input-new-price" value="${v.precoReal.toFixed(2)}" step="0.01" min="0" style="flex:1; background: #222; border: 1px solid #444; color: white; padding: 8px; border-radius: 8px; outline: none;">
                    <button onclick="atualizarPreco('${v.matricula}')" style="background: #3b82f6; color: white; border: none; padding: 0 15px; border-radius: 8px;"><i class="fas fa-save"></i></button>
                </div>
            </div>
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap:10px;">`;
        if (v.estado === 'INATIVO') {
            buttonsHtml += `<button class="btn-action btn-success" style="grid-column: span 2;" onclick="publicarCarroAqui('${v.matricula}')"><i class="fas fa-globe"></i> Publicar Aqui</button>`;
        } else if (v.estado === 'DISPONIVEL') {
            buttonsHtml += `
                <button class="btn-action btn-danger" onclick="mudarEstado('${v.matricula}', 'INATIVO')"><i class="fas fa-home"></i> Recolher</button>
                <button class="btn-action" style="background:rgba(245, 158, 11, 0.2); color:#f59e0b; border:1px solid #f59e0b;" onclick="mudarEstado('${v.matricula}', 'MANUTENCAO')"><i class="fas fa-tools"></i> Manutencao</button>
            `;
        } else if (v.estado === 'MANUTENCAO') {
            buttonsHtml += `<button class="btn-action btn-success" style="grid-column: span 2;" onclick="mudarEstado('${v.matricula}', 'DISPONIVEL')"><i class="fas fa-check"></i> Terminar Manutencao</button>`;
        }
        buttonsHtml += `</div>`;
        btnArea.innerHTML = buttonsHtml;
    } else {
        if (v.estado === 'DISPONIVEL') btnArea.innerHTML = `<button class="btn-action btn-primary" onclick="startRental('${v.matricula}', '${v.marca} ${v.modelo}', ${v.precoReal})">Desbloquear</button>`;
        else btnArea.innerHTML = `<button class="btn-action" disabled style="opacity:0.5; background:#333;">Indisponivel</button>`;
    }
}

function closeDetails() {
    document.getElementById('sharing-detail-state').classList.add('hidden');
    document.getElementById('sharing-default-state').classList.remove('hidden');
}

async function mudarEstado(mat, est) {
    if (confirm("Confirmar?")) {
        await fetch(`${API_URL}/api/vehicles/${mat}/status?status=${est}`, { method: 'PUT' });
        closeDetails();
        carregarListaCarros();
    }
}

async function publicarCarroAqui(mat) {
    if (confirm("Publicar aqui?")) {
        await fetch(`${API_URL}/api/vehicles/${mat}/location?lat=${userLat}&lon=${userLon}`, { method: 'PUT' });
        await fetch(`${API_URL}/api/vehicles/${mat}/status?status=DISPONIVEL`, { method: 'PUT' });
        closeDetails();
        carregarListaCarros();
    }
}

async function atualizarPreco(mat) {
    const val = document.getElementById('input-new-price').value;
    if (confirm(`Mudar preco para ${val}?`)) {
        await fetch(`${API_URL}/api/vehicles/${mat}/price?price=${val}`, { method: 'PATCH' });
        alert("Atualizado!"); closeDetails(); carregarListaCarros();
    }
}

/* ---------------------------------------------------------------- */
/* Garagem: adicionar / detalhe de veiculo                          */
/* ---------------------------------------------------------------- */

function initGaragem() {
    carregarNavbar('Adicionar Veiculo', '/perfil.html');
    const user = requireLogin();

    const podeAceder = user.role.includes('GESTOR_DE_FROTA') ||
        user.role.includes('CONDUTOR') ||
        user.role.includes('ADMIN');

    if (!podeAceder) {
        alert("Acesso restrito a Gestores de Frota.");
        window.location.href = '/perfil.html';
        return;
    }

    document.getElementById('form-veiculo').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            matricula: document.getElementById('matricula').value.toUpperCase(),
            marca: document.getElementById('marca').value,
            modelo: document.getElementById('modelo').value,
            lugares: document.getElementById('lugares').value,
            consumo: document.getElementById('consumo').value,
            combustivel: document.getElementById('combustivel').value,
            estado: "INATIVO"
        };

        const res = await fetch(`${API_URL}/api/vehicles`, {
            method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload)
        });

        if (res.ok) {
            await fetch(`${API_URL}/api/users/${user.id}/vehicles/${payload.matricula}`, { method: 'POST' });
            window.location.href = '/perfil.html';
        } else alert("Erro ao criar veiculo");
    });
}

async function initVeiculo() {
    carregarNavbar('Detalhes', '/perfil.html');
    const params = new URLSearchParams(window.location.search);
    const mat = params.get('matricula');

    if (!mat) { alert("Veiculo nao especificado"); window.location.href = '/perfil.html'; return; }

    try {
        const res = await fetch(`${API_URL}/api/vehicles/${mat}`);
        if (!res.ok) throw new Error("Veiculo nao encontrado");
        const v = await res.json();

        document.getElementById('loading').style.display = 'none';
        document.getElementById('content').style.display = 'block';

        document.getElementById('v-marca-modelo').innerText = `${v.marca} ${v.modelo}`;
        document.getElementById('v-matricula').innerText = v.matricula;

        const statusEl = document.getElementById('v-status');
        statusEl.innerText = v.estado.replace('_', ' ');
        statusEl.className = `status-badge status-${v.estado}`;

        document.getElementById('v-combustivel').innerText = v.combustivel;
        document.getElementById('v-lugares').innerText = v.lugares;
        document.getElementById('v-consumo').innerText = v.consumo || "N/A";
        document.getElementById('v-preco').innerText = v.preco ? v.preco.toFixed(2) : "0.00";

        if (v.latitude && v.longitude) {
            document.getElementById('v-coords').innerText = `${v.latitude.toFixed(4)}, ${v.longitude.toFixed(4)}`;
        } else {
            document.getElementById('v-coords').innerText = "Sem sinal GPS";
        }

    } catch (e) {
        document.getElementById('loading').innerText = "Erro ao carregar dados.";
    }
}
