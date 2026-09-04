// app.js - logica compartida para tickets (frontend-only)
const STORAGE_KEY = 'tickets_v1';

function uid() {
    return 't_' + Date.now() + '_' + Math.floor(Math.random() * 1000);
}

function formatDate(ts) {
    const d = new Date(ts);
    return d.toLocaleString();
}

function getTickets() {
    try { 
        return JSON.parse(localStorage.getItem(STORAGE_KEY)) || []; 
    } catch(e) { 
        return []; 
    }
}

function saveTickets(tickets) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(tickets));
}

function addSampleDataIfEmpty() {
    const current = getTickets();
    if (current.length === 0) {
        const sample = [
            { id: uid(), title: 'No funciona la impresora', description: 'La impresora en sala 3 no responde', requester: 'Maria', priority: 'Alta', status: 'Abierto', createdAt: Date.now() - 86400000 },
            { id: uid(), title: 'Correo corporativo', description: 'Problemas para iniciar sesion en el correo', requester: 'Carlos', priority: 'Media', status: 'En progreso', createdAt: Date.now() - 3600000 },
            { id: uid(), title: 'Solicitud de acceso', description: 'Acceso a carpeta compartida', requester: 'Ana', priority: 'Baja', status: 'Cerrado', createdAt: Date.now() - 7200000 }
        ];
        saveTickets(sample);
    }
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str).replace(/[&<>"']/g, function(m) { 
        return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]; 
    });
}

function badgeClass(status) {
    switch(status) {
        case 'Abierto': return 'bg-danger';
        case 'En progreso': return 'bg-warning text-dark';
        case 'Cerrado': return 'bg-success';
        default: return 'bg-secondary';
    }
}
// Renderiza tabla de tickets si existe la tabla en la página
function renderTickets() {
    const tbody = document.getElementById('ticketsTable');
    if (!tbody) return;
    tbody.innerHTML = '';
    const searchEl = document.getElementById('searchInput');
    const filterEl = document.getElementById('filterStatus');
    const search = searchEl ? searchEl.value.toLowerCase() : '';
    const filter = filterEl ? filterEl.value : 'all';
    const tickets = getTickets();
    let idx = 1;
    let openCount = 0, closedCount = 0;
    tickets.forEach(t => {
        if (filter !== 'all' && t.status !== filter) return;
        if (search) {
            const hay = (t.title + ' ' + t.description + ' ' + t.requester).toLowerCase().includes(search);
            if (!hay) return;
        }
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${idx++}</td>
            <td><strong>${escapeHtml(t.title)}</strong><br><small class="text-muted">${escapeHtml(t.description.substring(0,80))}${t.description.length>80? '...':''}</small></td>
            <td>${escapeHtml(t.requester)}</td>
            <td>${escapeHtml(t.priority)}</td>
            <td><span class="badge ${badgeClass(t.status)} status-badge" data-id="${t.id}">${t.status}</span></td>
            <td>${formatDate(t.createdAt)}</td>
            <td>
                <button class="btn btn-sm btn-primary btn-edit" data-id="${t.id}">Editar</button>
                <button class="btn btn-sm btn-danger btn-delete" data-id="${t.id}">Eliminar</button>
            </td>
        `;
        tbody.appendChild(tr);
        if (t.status === 'Abierto') openCount++;
        if (t.status === 'Cerrado') closedCount++;
    });
    // actualizar contadores si existen
    const totalEl = document.getElementById('totalCount');
    const openEl = document.getElementById('openCount');
    const closedEl = document.getElementById('closedCount');
    if (totalEl) totalEl.textContent = getTickets().length;
    if (openEl) openEl.textContent = openCount;
    if (closedEl) closedEl.textContent = closedCount;

    // attach action handlers
    document.querySelectorAll('.btn-edit').forEach(b => b.addEventListener('click', onEdit));
    document.querySelectorAll('.btn-delete').forEach(b => b.addEventListener('click', onDelete));
    document.querySelectorAll('.status-badge').forEach(b => b.addEventListener('click', onToggleStatus));
}

function onEdit(ev) {
    const id = ev.currentTarget.dataset.id;
    const tickets = getTickets();
    const t = tickets.find(x => x.id === id);
    if (!t) return;
    const ticketIdEl = document.getElementById('ticketId');
    if (!ticketIdEl) return;
    document.getElementById('ticketId').value = t.id;
    document.getElementById('title').value = t.title;
    document.getElementById('description').value = t.description;
    document.getElementById('requester').value = t.requester;
    document.getElementById('priority').value = t.priority;
    document.getElementById('status').value = t.status;
    document.getElementById('modalTitle').textContent = 'Editar ticket';
    const modal = new bootstrap.Modal(document.getElementById('ticketModal'));
    modal.show();
}

function onDelete(ev) {
    const id = ev.currentTarget.dataset.id;
    if (!confirm('¿Eliminar este ticket?')) return;
    let tickets = getTickets();
    tickets = tickets.filter(t => t.id !== id);
    saveTickets(tickets);
    renderTickets();
}

function onToggleStatus(ev) {
    const id = ev.currentTarget.dataset.id;
    const tickets = getTickets();
    const t = tickets.find(x => x.id === id);
    if (!t) return;
    if (t.status === 'Abierto') t.status = 'En progreso';
    else if (t.status === 'En progreso') t.status = 'Cerrado';
    else t.status = 'Abierto';
    saveTickets(tickets);
    renderTickets();
}

function validateForm(form) {
    const inputs = form.querySelectorAll('[required]');
    let ok = true;
    inputs.forEach(i => {
        i.classList.remove('is-invalid');
        if (!i.checkValidity()) { i.classList.add('is-invalid'); ok = false; }
    });
    return ok;
}

function renderDashboard() {
    // update counts (if elements exist)
    const totalEl = document.getElementById('totalCount');
    const openEl = document.getElementById('openCount');
    const closedEl = document.getElementById('closedCount');
    if (!totalEl && !openEl && !closedEl) return;
    const tickets = getTickets();
    const openCount = tickets.filter(t => t.status === 'Abierto').length;
    const closedCount = tickets.filter(t => t.status === 'Cerrado').length;
    if (totalEl) totalEl.textContent = tickets.length;
    if (openEl) openEl.textContent = openCount;
    if (closedEl) closedEl.textContent = closedCount;
}

// Inicialización común
document.addEventListener('DOMContentLoaded', function() {
    addSampleDataIfEmpty();
    renderTickets();
    renderDashboard();

    // Formularios y bindings solo si están presentes en la página
    const form = document.getElementById('ticketForm');
    if (form) {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            if (!validateForm(form)) return;
            const id = document.getElementById('ticketId').value;
            const title = document.getElementById('title').value.trim();
            const description = document.getElementById('description').value.trim();
            const requester = document.getElementById('requester').value.trim();
            const priority = document.getElementById('priority').value;
            const status = document.getElementById('status').value;
            const tickets = getTickets();
            if (id) {
                const existing = tickets.find(t => t.id === id);
                if (existing) {
                    existing.title = title;
                    existing.description = description;
                    existing.requester = requester;
                    existing.priority = priority;
                    existing.status = status;
                }
            } else {
                tickets.push({ id: uid(), title, description, requester, priority, status, createdAt: Date.now() });
            }
            saveTickets(tickets);
            const modalEl = document.getElementById('ticketModal');
            const bsModal = bootstrap.Modal.getInstance(modalEl);
            if (bsModal) bsModal.hide();
            form.reset();
            document.getElementById('ticketId').value = '';
            document.getElementById('modalTitle').textContent = 'Nuevo ticket';
            renderTickets();
            renderDashboard();
        });

        const btnNew = document.getElementById('btnNew');
        if (btnNew) {
            btnNew.addEventListener('click', function() {
                form.reset();
                document.getElementById('ticketId').value = '';
                document.getElementById('modalTitle').textContent = 'Nuevo ticket';
            });
        }

        const searchEl = document.getElementById('searchInput');
        const filterEl = document.getElementById('filterStatus');
        const resetEl = document.getElementById('btnReset');
        if (searchEl) searchEl.addEventListener('input', renderTickets);
        if (filterEl) filterEl.addEventListener('change', renderTickets);
        if (resetEl) resetEl.addEventListener('click', function() { if (searchEl) searchEl.value=''; if (filterEl) filterEl.value='all'; renderTickets(); });
    }
});