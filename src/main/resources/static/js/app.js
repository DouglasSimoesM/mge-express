let catalog = [];
let approvedPartners = [];

const money = value => value == null
    ? 'Sob orçamento'
    : Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

async function load() {
    const servicesResponse = await fetch('/api/servicos', { cache: 'no-store' });
    if (!servicesResponse.ok) throw new Error('Não foi possível carregar os serviços.');
    catalog = await servicesResponse.json();
    render(catalog);

    const serviceSelect = document.querySelector('#servicoSelect');
    serviceSelect.innerHTML = '<option value="">Selecione um serviço</option>' + catalog.map(service =>
        `<option value="${service.id}">${escapeHtml(service.name)} — ${service.fixedPrice ? money(service.price) : 'Sob orçamento'}</option>`
    ).join('');

    const partnersResponse = await fetch('/api/parceiros/aprovados', { cache: 'no-store' });
    if (partnersResponse.ok) {
        approvedPartners = await partnersResponse.json();
        document.querySelector('#profissionalSelect').innerHTML =
            '<option value="">Deixar em aberto</option>' + approvedPartners.map(partner =>
                `<option value="${partner.id}">${escapeHtml(partner.name)} · ${escapeHtml(partner.region || '')}</option>`
            ).join('');
    }
}

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, char => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[char]);
}

function render(items) {
    document.querySelector('#servicos').innerHTML = items.map(service => `
        <article class="card">
            <div class="text-amber-500 text-2xl">⚡</div>
            <p class="text-xs font-bold text-blue-800 mt-2">${escapeHtml(service.category)}</p>
            <h3 class="font-extrabold text-lg">${escapeHtml(service.name)}</h3>
            <p class="muted text-sm mt-1">${escapeHtml(service.description || '')}</p>
            <p class="font-black text-xl mt-4">${service.fixedPrice ? money(service.price) : 'Sob orçamento'}</p>
            <button class="btn mt-3" type="button" data-service-id="${service.id}">Solicitar orçamento</button>
        </article>
    `).join('');

    document.querySelectorAll('[data-service-id]').forEach(button => {
        button.addEventListener('click', () => {
            document.querySelector('#servicoSelect').value = button.dataset.serviceId;
            document.querySelector('#pedido').scrollIntoView({ behavior: 'smooth' });
        });
    });
}

document.querySelector('#busca').addEventListener('input', event => {
    const term = event.target.value.toLowerCase();
    render(catalog.filter(service =>
        `${service.name} ${service.category} ${service.description || ''}`.toLowerCase().includes(term)
    ));
});

document.querySelector('#pedido').addEventListener('submit', async event => {
    event.preventDefault();

    const form = event.currentTarget;
    const messageElement = document.querySelector('#msg');
    const submitButton = form.querySelector('button[type="submit"], button:not([type])');
    const formData = new FormData(form);

    if (!formData.get('servicoId')) {
        messageElement.textContent = 'Selecione um serviço antes de continuar.';
        return;
    }

    // Abre uma aba durante o clique do usuário para evitar bloqueio de pop-up
    // enquanto o navegador aguarda a gravação do pedido no servidor.
    const whatsappWindow = window.open('about:blank', '_blank');
    if (whatsappWindow) {
        whatsappWindow.document.write('<p style="font-family:Arial;padding:24px">Registrando seu pedido na MGE Express...</p>');
    }

    if (submitButton) submitButton.disabled = true;
    messageElement.textContent = 'Registrando seu pedido...';

    try {
        const response = await fetch('/api/pedidos', {
            method: 'POST',
            body: formData,
            cache: 'no-store'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || `Erro HTTP ${response.status}`);
        }

        // Esta resposta só é recebida depois que o Spring salva o pedido.
        const order = await response.json();
        if (!order.id) throw new Error('O servidor não retornou o número do pedido.');

        const desiredDate = String(formData.get('dataHora') || '').replace('T', ' às ');
        const partner = approvedPartners.find(item => String(item.id) === String(order.partnerId));
        const amount = order.fixedPrice
            ? money(order.grossAmount)
            : 'A combinar após avaliação';

        const lines = [
            'Olá! Solicitei um atendimento na MGE Express.',
            '',
            `PEDIDO Nº: #${order.id}`,
            `Serviço: ${order.serviceName}`,
            `Valor: ${amount}`,
            '',
            'DADOS DO CLIENTE',
            `Nome: ${order.customerName}`,
            `WhatsApp: ${order.whatsapp}`,
            `Endereço: ${order.address}`,
            `Data e horário desejados: ${desiredDate}`,
            '',
            'DESCRIÇÃO DO PROBLEMA',
            order.description,
            `Profissional: ${partner ? partner.name : 'A definir pela MGE Express'}`,
            `Foto: ${order.photoPath ? 'Anexada ao pedido no sistema' : 'Não anexada'}`,
            '',
            'Aguardo a confirmação do atendimento. Obrigado!'
        ];

        const whatsappUrl = `https://wa.me/5511999685608?text=${encodeURIComponent(lines.join('\n'))}`;
        messageElement.textContent = `Pedido #${order.id} registrado com sucesso! Abrindo WhatsApp...`;

        if (whatsappWindow) {
            whatsappWindow.location.href = whatsappUrl;
        } else {
            window.location.href = whatsappUrl;
        }

        form.reset();
    } catch (error) {
        if (whatsappWindow) whatsappWindow.close();
        messageElement.textContent = `Não foi possível registrar o pedido: ${error.message}`;
    } finally {
        if (submitButton) submitButton.disabled = false;
    }
});

load().catch(error => {
    document.querySelector('#msg').textContent = error.message;
});

if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => navigator.serviceWorker.register('/service-worker.js').catch(console.error));
}
