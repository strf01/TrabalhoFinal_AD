/* =========================================================================
   UI / SESSAO (Helpers partilhados)
   -------------------------------------------------------------------------
   Funcoes transversais de sessao e navegacao usadas por todas as paginas.
   ========================================================================= */

// Verifica se existe sessao valida. Se nao, redireciona para login.
function requireLogin() {
    const userStored = sessionStorage.getItem('usuario');
    if (!userStored) {
        window.location.href = '/login.html';
        return null;
    }

    try {
        const user = JSON.parse(userStored);
        // VALIDACAO CRITICA: Se o user nao tiver ID (dados corrompidos), limpa e sai.
        if (!user || !user.id) {
            console.error("Sessao invalida detetada. A limpar...");
            sessionStorage.clear();
            window.location.href = '/login.html';
            return null;
        }
        return user;
    } catch (e) {
        sessionStorage.clear();
        window.location.href = '/login.html';
        return null;
    }
}

// Injeta a Barra Superior com botao de voltar
function carregarNavbar(titulo, backUrl) {
    const el = document.getElementById('navbar-placeholder');
    if (el) {
        el.innerHTML = `
        <div class="nav-header">
            <button class="btn-back" onclick="window.location.href='${backUrl}'">
                <i class="fas fa-arrow-left"></i>
            </button>
            <h2 style="margin:0;">${titulo}</h2>
        </div>`;
    }
}

// Injeta a Dock Inferior (Menu Principal)
function carregarDock(activeTab) {
    const el = document.getElementById('dock-placeholder');
    if (el) {
        const activeClass = (tab) => (tab === activeTab ? 'active' : '');
        el.innerHTML = `
        <nav class="dock-nav">
            <a href="/home.html" class="nav-item ${activeClass('home')}"><i class="fas fa-map-marked-alt"></i></a>
            <a href="/atividade.html" class="nav-item ${activeClass('atividade')}"><i class="fas fa-chart-pie"></i></a>
            <a href="/perfil.html" class="nav-item ${activeClass('perfil')}"><i class="fas fa-user"></i></a>
        </nav>`;
    }
}

// Atualiza info no Header (Nome e Saldo) da Home
function updateHeaderInfo() {
    const elUser = document.getElementById('header-user');
    const elBal = document.getElementById('header-balance');
    if (elUser) elUser.innerText = currentUser.name.split(' ')[0];
    if (elBal) {
        // Protecao contra undefined no balance
        const saldo = (currentUser.balance !== undefined && currentUser.balance !== null) ? Number(currentUser.balance).toFixed(2) : "0.00";
        elBal.innerText = `${saldo}€`;
    }
}
