/* =========================================================================
   PAYMENT-SERVICE (Frontend)
   -------------------------------------------------------------------------
   Atividade (KPIs e grafico), historico de transacoes e carregamento de
   saldo. Comunica com /api/payments/** atraves do API Gateway.
   ========================================================================= */

/* ---------------------------------------------------------------- */
/* Atividade (resumo + grafico)                                     */
/* ---------------------------------------------------------------- */

async function initAtividade() {
    carregarDock('atividade');
    const user = requireLogin();
    if (!user) return;

    try {
        const rUser = await fetch(`${API_URL}/api/users/${user.id}`);
        const uData = await rUser.json();
        document.getElementById('user-balance').innerText = uData.balance.toFixed(2) + '€';
        document.getElementById('user-rating').innerHTML = `${uData.rating.toFixed(1)} <i class="fas fa-star" style="font-size:0.8rem; color:#fbbf24;"></i>`;
    } catch (e) {}

    try {
        const rHist = await fetch(`${API_URL}/api/payments/history/${user.id}`);
        const trans = await rHist.json();
        trans.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));

        document.getElementById('count-trips').innerText = trans.length;

        const listDiv = document.getElementById('lista-historico');
        listDiv.innerHTML = '';
        const recent = trans.slice(0, 5);

        if (recent.length === 0) listDiv.innerHTML = '<p style="text-align:center;color:#666;">Sem movimentos.</p>';
        else {
            for (const t of recent) {
                const isGanho = (t.payeeId === user.id);
                let title = 'Transferencia';
                let icon = 'fa-exchange-alt';
                let color = isGanho ? '#10b981' : '#ef4444';
                let bg = isGanho ? 'rgba(16,185,129,0.1)' : 'rgba(239,68,68,0.1)';

                if (t.status === 'REFUND') { title = 'Reembolso'; icon = 'fa-undo'; }
                else if (t.tripId === 0) { title = (t.payerId === t.payeeId) ? 'Carregamento' : 'Aluguer'; icon = (t.payerId === t.payeeId) ? 'fa-wallet' : 'fa-stopwatch'; }
                else { title = isGanho ? 'Boleia (Condutor)' : 'Boleia (Passageiro)'; icon = isGanho ? 'fa-steering-wheel' : 'fa-ticket-alt'; }

                listDiv.innerHTML += `
                <div class="history-item">
                    <div style="display:flex; align-items:center;">
                        <div style="width:40px;height:40px;border-radius:12px;background:${bg};color:${color};display:flex;align-items:center;justify-content:center;margin-right:15px;"><i class="fas ${icon}"></i></div>
                        <div><div style="font-weight:bold;">${title}</div><div style="font-size:0.75rem;color:#666;">${new Date(t.timestamp).toLocaleDateString()}</div></div>
                    </div>
                    <div style="font-weight:bold;color:${color};">${isGanho ? '+' : '-'}${t.amount.toFixed(2)}€</div>
                </div>`;
            }
        }
        renderGrafico(trans, user.id);
    } catch (e) { console.error(e); }
}

function renderGrafico(transactions, myId) {
    const ctx = document.getElementById('chartIncome').getContext('2d');
    const dias = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sab'];
    const dataIn = [];
    const labels = [];

    for (let i = 6; i >= 0; i--) {
        const d = new Date();
        d.setDate(new Date().getDate() - i);
        labels.push(dias[d.getDay()]);

        const total = transactions.filter(t => {
            const td = new Date(t.timestamp);
            return td.getDate() === d.getDate() && td.getMonth() === d.getMonth();
        }).reduce((acc, t) => {
            if (t.payeeId === myId) return acc + t.amount;
            if (t.payerId === myId) return acc - t.amount;
            return acc;
        }, 0);
        dataIn.push(total);
    }

    if (window.myChartInstance) window.myChartInstance.destroy();

    window.myChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                data: dataIn,
                backgroundColor: dataIn.map(v => v >= 0 ? '#10b981' : '#ef4444'),
                borderRadius: 4,
                barThickness: 12
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { display: true, grid: { display: false }, ticks: { color: '#888', font: { size: 10 } } },
                y: { display: true, grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#888', font: { size: 10 }, callback: function (value) { return value + '€'; } } }
            }
        }
    });
}

/* ---------------------------------------------------------------- */
/* Historico de transacoes                                          */
/* ---------------------------------------------------------------- */

async function initTransacoes() {
    carregarNavbar('Transacoes', '/atividade.html');
    const user = requireLogin();
    let allTransactions = [];

    const render = (list) => {
        const div = document.getElementById('transactions-list');
        div.innerHTML = '';
        if (list.length === 0) { div.innerHTML = '<p style="text-align:center;color:#666;margin-top:20px;">Vazio.</p>'; return; }

        list.forEach(t => {
            const isGanho = t.payeeId === user.id;
            const bg = isGanho ? 'rgba(16,185,129,0.1)' : 'rgba(239,68,68,0.1)';
            const color = isGanho ? '#10b981' : '#ef4444';
            let icon = 'fa-exchange-alt'; let title = 'Transferencia';

            if (t.status === 'REFUND') { icon = 'fa-undo-alt'; title = `Reembolso #${t.tripId}`; }
            else if (t.tripId === 0) { icon = (t.payerId === t.payeeId) ? 'fa-wallet' : 'fa-stopwatch'; title = (t.payerId === t.payeeId) ? 'Carregamento' : 'Aluguer'; }
            else { icon = isGanho ? 'fa-steering-wheel' : 'fa-ticket-alt'; title = `Boleia #${t.tripId}`; }

            div.innerHTML += `
            <div class="transaction-card">
                <div class="t-left">
                    <div class="t-icon" style="background:${bg};color:${color};"><i class="fas ${icon}"></i></div>
                    <div class="t-info"><h4>${title}</h4><p>${new Date(t.timestamp).toLocaleString()}</p></div>
                </div>
                <div class="t-amount ${isGanho ? 'plus' : 'minus'}">${isGanho ? '+' : '-'}${t.amount.toFixed(2)}€</div>
            </div>`;
        });
    };

    try {
        const r = await fetch(`${API_URL}/api/payments/history/${user.id}`);
        allTransactions = await r.json();
        allTransactions.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
        render(allTransactions);
    } catch (e) { document.getElementById('transactions-list').innerHTML = '<p>Erro.</p>'; }

    window.filtrar = (tipo, btn) => {
        document.querySelectorAll('.filter-chip').forEach(c => c.classList.remove('active'));
        btn.classList.add('active');
        let filtered = allTransactions;
        if (tipo === 'ganhos') filtered = allTransactions.filter(t => t.payeeId === user.id);
        else if (tipo === 'gastos') filtered = allTransactions.filter(t => t.payerId === user.id && t.payeeId !== user.id);
        render(filtered);
    };
}

/* ---------------------------------------------------------------- */
/* Carregar saldo (top-up) - botao global no Perfil                 */
/* ---------------------------------------------------------------- */

window.adicionarSaldo = async () => {
    // Busca o ID do utilizador diretamente da sessao para garantir que esta atualizado
    const userStored = sessionStorage.getItem('usuario');
    if (!userStored) {
        alert("Erro de sessao. Faz login novamente.");
        return;
    }
    const user = JSON.parse(userStored);

    const v = prompt("Valor a carregar (€):");
    if (v && !isNaN(v)) {
        try {
            const res = await fetch(`${API_URL}/api/payments/topup?userId=${user.id}&amount=${v}`, { method: 'POST' });
            if (res.ok) {
                alert("Saldo adicionado com sucesso!");
                window.location.reload();
            } else {
                alert("Erro ao adicionar saldo.");
            }
        } catch (e) {
            console.error(e);
            alert("Erro de conexao.");
        }
    } else if (v) {
        alert("Por favor insira um valor numerico valido.");
    }
};
