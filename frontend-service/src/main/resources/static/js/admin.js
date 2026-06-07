/* =========================================================================
   ADMIN (Frontend)
   -------------------------------------------------------------------------
   Painel de gestao de utilizadores (bloquear, saldo, permissoes).
   Cruza auth-service (/api/users) e payment-service (/api/payments).
   ========================================================================= */

let currentEditingUser = null;

async function initAdmin() {
    carregarNavbar('Gestao', '/perfil.html');
    const user = requireLogin();
    if (!user.role.includes('ADMIN')) { alert("Acesso Negado"); window.location.href = '/home.html'; return; }

    const loadUsers = async () => {
        const container = document.getElementById('users-list');
        try {
            const r = await fetch(`${API_URL}/api/users`);
            const users = await r.json();
            container.innerHTML = '';

            users.forEach(u => {
                const isBlocked = u.isBlocked === true;
                const rolesHtml = u.role.map(r => {
                    const cleanRole = r.replace('GESTOR_DE_FROTA', 'Gestor').replace('CONDUTOR', 'Condutor').replace('PASSAGEIRO', 'Pax').replace('ADMIN', 'Admin');
                    return `<span class="mini-tag ${r === 'ADMIN' ? 'admin' : ''}">${cleanRole}</span>`;
                }).join('');

                const initial = u.name.charAt(0).toUpperCase();
                const lockBtn = isBlocked
                    ? `<button class="action-btn btn-unlock" title="Desbloquear" onclick="toggleBlockUser(${u.id}, '${u.username}', true)"><i class="fas fa-lock"></i></button>`
                    : `<button class="action-btn btn-lock" title="Bloquear" onclick="toggleBlockUser(${u.id}, '${u.username}', false)"><i class="fas fa-lock-open"></i></button>`;

                container.innerHTML += `
                <div class="user-card ${isBlocked ? 'blocked' : ''}">
                    <div class="user-avatar-small">${initial}</div>
                    <div class="user-details">
                        <h4>${u.name}</h4>
                        <div class="user-meta">
                            <span>ID: ${u.id}</span>
                            <span style="color:${u.balance >= 0 ? '#10b981' : '#ef4444'}">${u.balance.toFixed(2)}€</span>
                        </div>
                        <div class="role-tags">${rolesHtml}</div>
                    </div>
                    <div class="user-actions">
                        <button class="action-btn btn-money" title="Carregar Saldo" onclick="adicionarSaldoAdmin(${u.id}, '${u.name}')"><i class="fas fa-coins"></i></button>
                        <button class="action-btn btn-edit" title="Editar Permissoes" onclick="abrirModal(${u.id})"><i class="fas fa-pen"></i></button>
                        ${lockBtn}
                    </div>
                </div>`;
            });
        } catch (e) {
            console.error(e);
            container.innerHTML = '<p style="text-align:center; color:#ef4444;">Erro ao carregar dados.</p>';
        }
    };

    loadUsers();

    // Funcoes de Admin acessiveis via HTML
    window.adicionarSaldoAdmin = async (id, name) => {
        const v = prompt(`Saldo para ${name}?`);
        if (v) {
            await fetch(`${API_URL}/api/payments/topup?userId=${id}&amount=${v}`, { method: 'POST' });
            loadUsers();
        }
    };

    window.toggleBlockUser = async (id, username, isBlocked) => {
        if (id === user.id) return alert("Nao podes bloquear-te a ti mesmo.");
        if (confirm(`${isBlocked ? 'Desbloquear' : 'Bloquear'} ${username}?`)) {
            await fetch(`${API_URL}/api/users/${id}/block?blocked=${!isBlocked}`, { method: 'PATCH' });
            loadUsers();
        }
    };

    window.abrirModal = async (id) => {
        const r = await fetch(`${API_URL}/api/users/${id}`);
        currentEditingUser = await r.json();
        document.getElementById('modal-username').innerText = "Editar: " + currentEditingUser.username;
        document.getElementById('chk-condutor').checked = currentEditingUser.role.includes('CONDUTOR');
        document.getElementById('chk-gestor').checked = currentEditingUser.role.includes('GESTOR_DE_FROTA');
        document.getElementById('chk-admin').checked = currentEditingUser.role.includes('ADMIN');
        document.getElementById('modal-roles').style.display = 'flex';
    };

    window.fecharModal = () => { document.getElementById('modal-roles').style.display = 'none'; currentEditingUser = null; };

    window.guardarRoles = async () => {
        if (!currentEditingUser) return;
        const id = currentEditingUser.id;
        const manage = async (role, check) => {
            const has = currentEditingUser.role.includes(role);
            if (check && !has) await fetch(`${API_URL}/api/users/${id}/roles?role=${role}`, { method: 'PATCH' });
            if (!check && has) await fetch(`${API_URL}/api/users/${id}/roles?role=${role}`, { method: 'DELETE' });
        };
        await manage('CONDUTOR', document.getElementById('chk-condutor').checked);
        await manage('GESTOR_DE_FROTA', document.getElementById('chk-gestor').checked);
        await manage('ADMIN', document.getElementById('chk-admin').checked);
        fecharModal();
        loadUsers();
    };
}
