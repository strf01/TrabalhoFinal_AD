/* =========================================================================
   AUTH-SERVICE (Frontend)
   -------------------------------------------------------------------------
   Login, registo e gestao de conta (perfil, password, definicoes).
   Comunica com /api/users/** atraves do API Gateway.
   ========================================================================= */

/* ---------------------------------------------------------------- */
/* 1. Login / Registo                                               */
/* ---------------------------------------------------------------- */

function initLogin() {
    const fakeEvent = { preventDefault: () => {} };
    handleLogin(fakeEvent);
}

function initRegister() {
    const fakeEvent = { preventDefault: () => {} };
    handleRegister(fakeEvent);
}

function toggleAuth() {
    const formLogin = document.getElementById('form-login');
    const formReg = document.getElementById('form-register');

    if (formReg.classList.contains('hidden')) {
        formLogin.classList.add('hidden');
        formReg.classList.remove('hidden');
    } else {
        formReg.classList.add('hidden');
        formLogin.classList.remove('hidden');
    }
}

async function handleLogin(e) {
    if (e && e.preventDefault) e.preventDefault();
    const usernameEl = document.getElementById('login-username');
    const passwordEl = document.getElementById('login-password');

    // Evita erro se os elementos nao existirem na pagina
    if (!usernameEl || !passwordEl) return;

    const username = usernameEl.value;
    const password = passwordEl.value;

    try {
        const res = await fetch(`${API_URL}/api/users/login`, {
            method: 'POST', headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (!res.ok) throw new Error("Credenciais incorretas");

        const user = await res.json();
        sessionStorage.setItem('usuario', JSON.stringify(user));
        window.location.href = '/home.html';
    } catch (err) { alert(err.message || "Erro de conexao"); }
}

async function handleRegister(e) {
    if (e && e.preventDefault) e.preventDefault();

    const newUser = {
        username: document.getElementById('reg-username').value,
        name: document.getElementById('reg-name').value,
        password: document.getElementById('reg-password').value,
        balance: 0.0,
        rating: 5.0,
        isBlocked: false,
        role: ["PASSAGEIRO"] // Essencial para evitar erro 400 no backend
    };

    try {
        const res = await fetch(`${API_URL}/api/users`, {
            method: 'POST', headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(newUser)
        });

        if (res.ok) { alert('Conta criada! Faz login.'); toggleAuth(); }
        else {
            const body = await res.text();
            let msg = "Erro ao criar conta.";
            try {
                const json = JSON.parse(body);
                if (json.message) msg = json.message;
                else if (typeof json === 'string') msg = json;
            } catch (e) { if (body && body.length < 200) msg = body; }
            alert(msg);
        }
    } catch (err) { alert("Erro de conexao"); }
}

/* ---------------------------------------------------------------- */
/* 2. Perfil                                                        */
/* ---------------------------------------------------------------- */

async function initPerfil() {
    carregarDock('perfil');
    const user = requireLogin();
    if (!user) return; // Se requireLogin retornar null, para tudo.

    try {
        const res = await fetch(`${API_URL}/api/users/${user.id}`);
        if (!res.ok) throw new Error("Erro ao buscar utilizador");

        const data = await res.json();

        // Previne crash se balance for null
        const saldo = (data.balance !== undefined && data.balance !== null) ? data.balance : 0.0;

        sessionStorage.setItem('usuario', JSON.stringify(data));

        document.getElementById('profile-name').innerText = data.name;
        document.getElementById('profile-balance').innerText = saldo.toFixed(2);
        document.getElementById('profile-avatar').innerText = data.name.charAt(0).toUpperCase();
        if (data.role) document.getElementById('profile-roles').innerText = data.role.join(' & ').replace(/_/g, ' ');

        const garageSection = document.getElementById('garage-section');
        const temPermissaoGaragem = data.role.includes('GESTOR_DE_FROTA') ||
            data.role.includes('CONDUTOR') ||
            data.role.includes('ADMIN');

        if (garageSection) {
            garageSection.style.display = temPermissaoGaragem ? 'block' : 'none';
        }

        if (data.role.includes('ADMIN')) {
            document.getElementById('btn-admin-panel').style.display = 'flex';
        }

        const gList = document.getElementById('garage-list');
        gList.innerHTML = '';
        if (data.vehicles && data.vehicles.length > 0) {
            for (const mat of data.vehicles) {
                const rV = await fetch(`${API_URL}/api/vehicles/${mat}`);
                if (rV.ok) {
                    const v = await rV.json();
                    gList.innerHTML += `
                    <div class="garage-card" onclick="window.location.href='/sub_veiculo.html?matricula=${v.matricula}'">
                        <span style="font-size:1.5rem;">🚗</span>
                        <div style="flex:1;">
                            <div style="font-weight:bold;">${v.marca} ${v.modelo}</div>
                            <div style="font-size:0.8rem;color:#aaa;">${v.estado}</div>
                        </div>
                        <i class="fas fa-chevron-right" style="color:#555;font-size:0.8rem;"></i>
                    </div>`;
                }
            }
        } else { gList.innerHTML = '<p style="text-align:center;color:#666;">Garagem vazia.</p>'; }

    } catch (e) { console.error("Erro no perfil:", e); }
}

/* ---------------------------------------------------------------- */
/* 3. Editar Perfil                                                 */
/* ---------------------------------------------------------------- */

async function initEditar() {
    carregarNavbar('Editar Perfil', '/perfil.html');
    const user = requireLogin();

    try {
        const res = await fetch(`${API_URL}/api/users/${user.id}`);
        const u = await res.json();

        document.getElementById('edit-name').value = u.name;
        document.getElementById('edit-username').value = u.username;
        document.getElementById('edit-avatar-display').innerText = u.name.charAt(0).toUpperCase();

        if (u.preferences) {
            document.querySelectorAll('.pref-checkbox').forEach(chk => {
                if (u.preferences.includes(chk.value)) chk.checked = true;
            });
        }
    } catch (e) { console.error("Erro load", e); }

    document.getElementById('form-editar').addEventListener('submit', async (e) => {
        e.preventDefault();
        const newName = document.getElementById('edit-name').value;
        const prefs = Array.from(document.querySelectorAll('.pref-checkbox:checked')).map(c => c.value);

        try {
            const res = await fetch(`${API_URL}/api/users/${user.id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name: newName, preferences: prefs })
            });

            if (res.ok) {
                const uLocal = JSON.parse(sessionStorage.getItem('usuario'));
                uLocal.name = newName;
                sessionStorage.setItem('usuario', JSON.stringify(uLocal));
                alert('Perfil atualizado!');
                window.location.href = '/perfil.html';
            } else alert('Erro ao atualizar.');
        } catch (e) { alert('Erro conexao.'); }
    });
}

/* ---------------------------------------------------------------- */
/* 4. Seguranca (mudar password)                                    */
/* ---------------------------------------------------------------- */

function initSeguranca() {
    carregarNavbar('Seguranca', '/perfil.html');
    const user = requireLogin();

    document.getElementById('form-password').addEventListener('submit', async (e) => {
        e.preventDefault();
        const currentPass = document.getElementById('current-pass').value;
        const newPass = document.getElementById('new-pass').value;
        const confirmPass = document.getElementById('confirm-pass').value;

        if (newPass !== confirmPass) return alert("As passwords nao coincidem!");
        if (newPass.length < 4) return alert("Minimo 4 caracteres.");

        try {
            const res = await fetch(`${API_URL}/api/users/${user.id}/password`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ currentPassword: currentPass, newPassword: newPass })
            });

            if (res.ok) {
                alert('Password alterada!');
                window.location.href = '/perfil.html';
            } else {
                const err = await res.json();
                alert("Erro: " + (err.message || "Dados invalidos"));
            }
        } catch (e) { alert("Erro conexao."); }
    });
}

/* ---------------------------------------------------------------- */
/* 5. Definicoes (gestao de roles)                                  */
/* ---------------------------------------------------------------- */

function initDefinicoes() {
    carregarNavbar('Definicoes', '/perfil.html');
    const user = requireLogin();
    const roles = user.role || [];

    if (roles.includes('PASSAGEIRO')) document.getElementById('chk-passageiro').checked = true;
    if (roles.includes('CONDUTOR')) document.getElementById('chk-condutor').checked = true;
    if (roles.includes('GESTOR_DE_FROTA')) document.getElementById('chk-gestor_de_frota').checked = true;

    window.toggleRole = async (chk) => {
        const roleName = chk.value;
        const method = chk.checked ? 'PATCH' : 'DELETE';

        try {
            const res = await fetch(`${API_URL}/api/users/${user.id}/roles?role=${roleName}`, { method: method });
            if (res.ok) {
                const updatedUser = await res.json();
                sessionStorage.setItem('usuario', JSON.stringify(updatedUser));
                console.log(`Role ${roleName} atualizada.`);
            } else {
                const err = await res.json();
                alert("Erro: " + (err.message || "Nao permitido"));
                chk.checked = !chk.checked;
            }
        } catch (e) {
            console.error(e);
            alert("Erro de conexao");
            chk.checked = !chk.checked;
        }
    };
}
