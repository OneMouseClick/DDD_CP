const state = {
    suppliers: [],
    products: [],
    dishes: [],
    supplyOrders: [],
    deliveries: [],
    stockItems: [],

    orders: [],
    kitchenOrders: [],
};

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => Array.from(root.querySelectorAll(selector));

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function formatDate(value) {
    if (!value) return '—';
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString('ru-RU', {timeZone:'Europe/Moscow', dateStyle:'short', timeStyle:'short'});
}

function formatMoney(value) {
    if (value === null || value === undefined) return '—';
    return `${Number(value).toFixed(2)} ₽`;
}

function formatQuantity(value) {
    if (value === null || value === undefined) return '—';
    return Number(value).toLocaleString('ru-RU', { maximumFractionDigits: 3 });
}

function todayIso() {
    return new Date().toLocaleDateString('sv-SE', { timeZone: 'Europe/Moscow' });
}

function shortId(id) {
    return `<span title="${escapeHtml(id)}">№${escapeHtml(id.slice(0,8))}</span>`;
}

let toastTimer;
function toast(message, type = 'info') {
    const element = $('#toast');
    element.textContent = message;
    element.className = `toast visible ${type}`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
        element.className = 'toast';
    }, 4200);
}

async function api(path, options = {}) {
    const init = {
        headers: { Accept: 'application/json' },
        ...options,
    };
    if (options.body !== undefined) {
        init.headers['Content-Type'] = 'application/json';
        init.body = JSON.stringify(options.body);
    }

    const response = await fetch(path, init);
    if (response.status === 204) return null;

    const text = await response.text();
    let payload = null;
    if (text) {
        try {
            payload = JSON.parse(text);
        } catch {
            payload = { message: text };
        }
    }

    if (!response.ok) {
        const details = payload?.fieldErrors
            ? Object.values(payload.fieldErrors).join('; ')
            : '';
        const message = [payload?.message || `Ошибка ${response.status}`, details]
            .filter(Boolean)
            .join('. ');
        throw new Error(message);
    }
    return payload;
}

function statusClass(status) {
    if (['CONFIRMED', 'ACCEPTED', 'COMPLETED', 'READY', 'ADJUSTED', 'TAKEN'].includes(status)) {
        return 'badge-success';
    }
    if (['REJECTED', 'FAILED', 'CANCELLED', 'RETURNED', 'EXPIRED'].includes(status)) {
        return 'badge-danger';
    }
    if (['DRAFT', 'SENT', 'PLACED', 'COOKING', 'EXPECTED', 'DISPATCHED', 'ARRIVED', 'CHECKED', 'RETURN_REQUESTED'].includes(status)) {
        return 'badge-warning';
    }
    return 'badge-info';
}

function statusLabel(status) {
    const labels = {
        DRAFT: 'Черновик',
        SENT: 'Отправлен',
        CONFIRMED: 'Подтверждён',
        REJECTED: 'Отклонён',
        EXPECTED: 'Ожидается',
        DISPATCHED: 'Отгружена',
        ARRIVED: 'Прибыла',
        CHECKED: 'Проверена',
        ACCEPTED: 'Принята',
        RETURN_REQUESTED: 'Возврат запрошен',
        RETURNED: 'Возвращена',
        CANCELLED: 'Отменён',
        PLACED: 'На кухне',
        COOKING: 'Готовится',
        READY: 'Готов',
        COMPLETED: 'Выдан',
        TAKEN: 'Зафиксирован',
        ADJUSTED: 'Скорректирован',
        AVAILABLE: 'Доступна',
        DEPLETED: 'Исчерпана',
        EXPIRED: 'Просрочена',
        BLOCKED: 'Заблокирована',
        RECEIPT: 'Поступление',
        CONSUME: 'Расход',
        EXPIRY_WRITE_OFF: 'Списание просрочки',
        INVENTORY_ADJUSTMENT: 'Корректировка',
    };
    return labels[status] || status;
}

function renderBadge(status) {
    return `<span class="badge ${statusClass(status)}">${escapeHtml(statusLabel(status))}</span>`;
}

function setBusy(button, busy) {
    if (!button) return;
    button.disabled = busy;
    if (button.querySelector('svg')) return;
    button.dataset.originalText ??= button.textContent;
    button.textContent = busy ? 'Загрузка…' : button.dataset.originalText;
}

async function runAction(button, action, successMessage) {
    setBusy(button, true);
    try {
        await action();
        if (successMessage) toast(successMessage, 'success');
    } catch (error) {
        toast(error.message, 'error');
    } finally {
        setBusy(button, false);
    }
}

function optionList(items, labelKey, valueKey = 'id', emptyLabel = 'Нет данных') {
    if (!items.length) return `<option value="">${escapeHtml(emptyLabel)}</option>`;
    return items.map(item => `
        <option value="${escapeHtml(item[valueKey])}">${escapeHtml(item[labelKey])}</option>
    `).join('');
}

function renderReferenceLists() {
    const suppliers = state.suppliers.map(item => `<li>${escapeHtml(item.name)}</li>`).join('') || '<li>Пусто</li>';
    const products = state.products
        .map(item => `<li>${escapeHtml(item.name)} <span class="muted">(${escapeHtml(item.unit)})</span></li>`)
        .join('') || '<li>Пусто</li>';
    $('#reference-lists').innerHTML = `
        <div><strong>Поставщики</strong><ul>${suppliers}</ul></div>
        <div><strong>Продукты</strong><ul>${products}</ul></div>
    `;
}

function renderSupplyOrders() {
    const container = $('#supply-orders-list');
    $('#supply-orders-count').textContent = state.supplyOrders.length;
    if (!state.supplyOrders.length) {
        container.innerHTML = '<div class="empty">Заказов пока нет.</div>';
        return;
    }

    container.innerHTML = state.supplyOrders.map(order => {
        const lines = order.lines.length
            ? order.lines.map(line => `
                <div class="table-line">
                    <span class="grow">${escapeHtml(line.productName)} — ${formatQuantity(line.quantity)} ${escapeHtml(line.unit)}</span>
                    ${order.status === 'DRAFT' ? `
                        <input type="number" min="0.001" step="0.001" value="${escapeHtml(line.quantity)}" data-line-quantity="${escapeHtml(line.id)}" aria-label="Количество">
                        <button class="btn btn-sm" data-action="purchasing-change-line" data-order-id="${escapeHtml(order.id)}" data-line-id="${escapeHtml(line.id)}">Изменить</button>
                        <button class="btn btn-sm btn-danger" data-action="purchasing-remove-line" data-order-id="${escapeHtml(order.id)}" data-line-id="${escapeHtml(line.id)}">Удалить</button>
                    ` : ''}
                </div>
            `).join('')
            : '<div class="empty">Позиций нет.</div>';

        return `
            <div class="item-card">
                <div class="item-head">
                    <div>
                        <div class="item-title">${escapeHtml(order.supplierName)}</div>
                        <div class="item-subtitle">${shortId(order.id)} · создан ${formatDate(order.createdAt)}</div>
                    </div>
                    ${renderBadge(order.status)}
                </div>
                <div class="item-body">
                    <div class="table-like">${lines}</div>
                    ${order.status === 'DRAFT' ? `
                        <div class="item-row">
                            <select data-add-product="${escapeHtml(order.id)}">${optionList(state.products, 'name', 'id', 'Нет продуктов')}</select>
                            <input type="number" min="0.001" step="0.001" value="1" data-add-quantity="${escapeHtml(order.id)}" aria-label="Количество">
                            <button class="btn btn-sm" data-action="purchasing-add-line" data-order-id="${escapeHtml(order.id)}">Добавить позицию</button>
                        </div>
                        <div class="actions">
                            <button class="btn btn-primary btn-sm" data-action="purchasing-send-order" data-id="${escapeHtml(order.id)}">Отправить поставщику</button>
                        </div>
                    ` : ''}
                    ${order.status === 'SENT' ? `
                        <div class="actions">
                            <button class="btn btn-sm" data-action="purchasing-supplier-response" data-id="${escapeHtml(order.id)}" data-decision="CONFIRMED">Подтвердить ответ</button>
                            <button class="btn btn-danger btn-sm" data-action="purchasing-supplier-response" data-id="${escapeHtml(order.id)}" data-decision="REJECTED">Отклонить</button>
                        </div>
                    ` : ''}
                </div>
            </div>
        `;
    }).join('');
}

function renderDeliveries() {
    const container = $('#deliveries-list');
    $('#deliveries-count').textContent = state.deliveries.length;
    if (!state.deliveries.length) {
        container.innerHTML = '<div class="empty">Поставок пока нет. Создайте и отправьте заказ поставщику.</div>';
        return;
    }

    container.innerHTML = state.deliveries.map(delivery => {
        const lines = delivery.lines.map(line => `
            <div class="table-line">
                <span class="grow">${escapeHtml(line.productName)} — ${formatQuantity(line.quantity)} ${escapeHtml(line.unit)}</span>
                <input type="date" value="${todayIso()}" data-expiry-line="${escapeHtml(line.id)}" aria-label="Срок годности">
            </div>
        `).join('');

        return `
            <div class="item-card">
                <div class="item-head">
                    <div>
                        <div class="item-title">Поставка ${shortId(delivery.id)}</div>
                        <div class="item-subtitle">Заказ ${shortId(delivery.supplyOrderId)} · создана ${formatDate(delivery.createdAt)}</div>
                    </div>
                    ${renderBadge(delivery.status)}
                </div>
                <div class="item-body">
                    <div class="table-like">${lines}</div>
                    <div class="actions">
                        ${delivery.status === 'EXPECTED' ? `
                            <input type="text" placeholder="Ссылка на отгрузку" data-dispatch-reference="${escapeHtml(delivery.id)}">
                            <button class="btn btn-sm" data-action="purchasing-dispatch" data-id="${escapeHtml(delivery.id)}">Отгрузить</button>
                            <button class="btn btn-danger btn-sm" data-action="purchasing-cancel-delivery" data-id="${escapeHtml(delivery.id)}">Отменить</button>
                        ` : ''}
                        ${delivery.status === 'DISPATCHED' ? `
                            <button class="btn btn-sm" data-action="purchasing-arrive" data-id="${escapeHtml(delivery.id)}">Прибыла</button>
                        ` : ''}
                        ${delivery.status === 'ARRIVED' ? `
                            <button class="btn btn-primary btn-sm" data-action="purchasing-check" data-id="${escapeHtml(delivery.id)}" data-result="PASSED">Проверка пройдена</button>
                            <button class="btn btn-danger btn-sm" data-action="purchasing-check" data-id="${escapeHtml(delivery.id)}" data-result="FAILED">Проверка не пройдена</button>
                        ` : ''}
                        ${delivery.status === 'CHECKED' ? `
                            <button class="btn btn-primary btn-sm" data-action="purchasing-accept" data-id="${escapeHtml(delivery.id)}">Принять на склад</button>
                            <button class="btn btn-danger btn-sm" data-action="purchasing-reject" data-id="${escapeHtml(delivery.id)}">Отклонить</button>
                        ` : ''}
                        ${delivery.status === 'ACCEPTED' ? `<span class="muted small">Оприходовано в Inventory: ${escapeHtml(delivery.stockReceptionId || '—')}</span>` : ''}
                        ${delivery.status === 'REJECTED' ? `
                            <button class="btn btn-sm" data-action="purchasing-return" data-id="${escapeHtml(delivery.id)}">Запросить возврат</button>
                        ` : ''}
                        ${delivery.status === 'RETURN_REQUESTED' ? `
                            <button class="btn btn-sm" data-action="purchasing-confirm-return" data-id="${escapeHtml(delivery.id)}">Подтвердить возврат</button>
                        ` : ''}
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

function renderInventory() {
    $('#inventory-alerts').innerHTML = state.stockItems
        .filter(i => Number(i.availableQuantity) < Number(i.criticalThreshold))
        .map(i => `<div class="warning">
            <strong>Пополнить · ${escapeHtml(i.productName)}</strong>
            <span class="grow">Осталось ${formatQuantity(i.availableQuantity)} ${escapeHtml(i.unit)} · порог ${formatQuantity(i.criticalThreshold)}</span>
            <button data-action="restock" data-id="${i.productId}">К закупке →</button>
        </div>`).join('');
    const query = $('#search').value.trim().toLowerCase();
    const items = state.stockItems.filter(i => i.productName.toLowerCase().includes(query));
    $('#stock-items-count').textContent = items.length;
    const container = $('#stock-items-list');
    if (!items.length) {
        container.innerHTML = query ? '<div class="empty">Ничего не найдено</div>'
            : '<div class="empty">Пока нет запасов</div>';
        return;
    }
    container.innerHTML = items.map(item => {
        const batches = item.batches.map(batch => `
            <div class="table-line">
                <span class="grow">Партия ${shortId(batch.id)} · до ${escapeHtml(batch.expiryDate || '—')}</span>
                <span>${formatQuantity(batch.quantity)} ${escapeHtml(item.unit)}</span>
                ${renderBadge(batch.quantity > 0 && batch.expiryDate < todayIso() ? 'EXPIRED' : batch.status)}
                <button class="btn btn-sm" data-action="inventory-count-batch" data-product-id="${escapeHtml(item.productId)}" data-batch-id="${escapeHtml(batch.id)}" data-quantity="${escapeHtml(batch.quantity)}">Учесть</button>
            </div>
        `).join('');

        return `
            <div class="item-card">
                <div class="item-head">
                    <div>
                        <div class="item-title">${escapeHtml(item.productName)}</div>
                        <div class="item-subtitle">Доступно: ${formatQuantity(item.availableQuantity)} ${escapeHtml(item.unit)} · порог: ${formatQuantity(item.criticalThreshold)} · версия ${escapeHtml(item.version)}</div>
                    </div>
                    <div class="actions">
                        <button class="btn btn-sm" data-action="inventory-consume" data-product-id="${escapeHtml(item.productId)}">Расход</button>
                        <button class="btn btn-sm" data-action="inventory-write-off" data-product-id="${escapeHtml(item.productId)}">Списать просрочку</button>
                    </div>
                </div>
                <div class="item-body">
                    <div class="table-like">${batches || '<div class="empty">Партий нет.</div>'}</div>
                    <div class="item-row">
                        <button class="btn btn-sm btn-primary" data-action="inventory-take-count" data-product-id="${escapeHtml(item.productId)}">Новый подсчёт</button>
                        <button data-action="counts" data-id="${item.productId}">Сохранённые подсчёты</button>
                    </div>
                    <div id="counts-${item.productId}">
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

function renderMenu() {
    const container = $('#menu-list');
    container.innerHTML = state.dishes.length
        ? state.dishes.map(dish => `
            <div class="menu-item">
                <span>${escapeHtml(dish.name)}</span>
                <strong>${formatMoney(dish.price)}</strong>
            </div>
        `).join('')
        : '<div class="empty">Меню пусто.</div>';
}

function renderOrderCard(order) {
    const items = order.items.length
        ? order.items.map(item => `
            <div class="table-line">
                <span class="grow">${escapeHtml(item.dishName)} × ${escapeHtml(item.quantity)} = ${formatMoney(Number(item.unitPrice) * item.quantity)}</span>
                ${item.prepared ? renderBadge('READY') : ''}
                ${order.status === 'DRAFT' ? `
                    <input type="number" min="1" step="1" value="${escapeHtml(item.quantity)}" data-order-item-quantity="${escapeHtml(item.id)}" aria-label="Количество">
                    <button class="btn btn-sm" data-action="orders-change-item" data-order-id="${escapeHtml(order.id)}" data-item-id="${escapeHtml(item.id)}">Изменить</button>
                    <button class="btn btn-sm btn-danger" data-action="orders-remove-item" data-order-id="${escapeHtml(order.id)}" data-item-id="${escapeHtml(item.id)}">Удалить</button>
                ` : ''}
                ${order.status === 'COOKING' && !item.prepared ? `
                    <button class="btn btn-sm" data-action="orders-mark-prepared" data-order-id="${escapeHtml(order.id)}" data-item-id="${escapeHtml(item.id)}">Готова</button>
                ` : ''}
            </div>
        `).join('')
        : '<div class="empty">Позиций нет. Добавьте блюдо из меню.</div>';

    return `
        <div class="item-card">
            <div class="item-head">
                <div>
                    <div class="item-title">Заказ ${shortId(order.id)}</div>
                    <div class="item-subtitle">Создан ${formatDate(order.createdAt)} · сумма ${formatMoney(order.totalAmount)}</div>
                </div>
                ${renderBadge(order.status)}
            </div>
            <div class="item-body">
                <div class="table-like">${items}</div>
                ${order.status === 'DRAFT' ? `
                    <div class="item-row">
                        <select data-order-dish="${escapeHtml(order.id)}">${optionList(state.dishes, 'name', 'id', 'Нет блюд')}</select>
                        <input type="number" min="1" step="1" value="1" data-order-add-quantity="${escapeHtml(order.id)}" aria-label="Количество">
                        <button class="btn btn-sm" data-action="orders-add-item" data-order-id="${escapeHtml(order.id)}">Добавить позицию</button>
                    </div>
                    <div class="actions">
                        <button class="btn btn-primary btn-sm" data-action="orders-place" data-id="${escapeHtml(order.id)}">Передать на кухню</button>
                        <button class="btn btn-danger btn-sm" data-action="orders-cancel" data-id="${escapeHtml(order.id)}">Отменить</button>
                    </div>
                ` : ''}
                ${order.status === 'PLACED' ? `
                    <div class="actions">
                        <button class="btn btn-primary btn-sm" data-action="orders-start-cooking" data-id="${escapeHtml(order.id)}">Начать приготовление</button>
                        <button class="btn btn-danger btn-sm" data-action="orders-cancel" data-id="${escapeHtml(order.id)}">Отменить</button>
                    </div>
                ` : ''}
                ${order.status === 'READY' ? `
                    <div class="actions">
                        <button class="btn btn-primary btn-sm" data-action="orders-complete" data-id="${escapeHtml(order.id)}">Выдать заказ</button>
                    </div>
                ` : ''}
            </div>
        </div>
    `;
}

function renderOrders() {
    const drafts = state.orders.filter(o => o.status === 'DRAFT');
    $('#draft-count').textContent = drafts.length;
    $('#draft-list').innerHTML = drafts.map(renderOrderCard).join('') || '<div class="empty">Нет черновиков</div>';
    const history = state.orders.filter(o => ['COMPLETED','CANCELLED'].includes(o.status));
    $('#orders-count').textContent = history.length;
    $('#orders-list').innerHTML = history.length
        ? history.map(renderOrderCard).join('')
        : '<div class="empty">Заказов пока нет.</div>';

    $('#kitchen-orders-count').textContent = state.kitchenOrders.length;
    $('#kitchen-orders-list').innerHTML = state.kitchenOrders.length
        ? state.kitchenOrders.map(renderOrderCard).join('')
        : '<div class="empty">Кухонная доска пуста.</div>';
}

function newestFirst(a,b) {
    return Date.parse(b.createdAt) - Date.parse(a.createdAt);
}

async function loadPurchasing() {
    const [suppliers, products, supplyOrders, deliveries] = await Promise.all([
        api('/api/reference/suppliers'),
        api('/api/reference/products'),
        api('/api/purchasing/supply-orders'),
        api('/api/purchasing/deliveries'),
    ]);
    state.suppliers = suppliers;
    state.products = products;
    state.supplyOrders = supplyOrders.sort(newestFirst);
    state.deliveries = deliveries.sort(newestFirst);
    $('#supplier-select').innerHTML = optionList(suppliers, 'name', 'id', 'Нет поставщиков');
    renderReferenceLists();
    renderSupplyOrders();
    renderDeliveries();
}

async function loadInventory() {
    state.stockItems = await api('/api/inventory/stock');
    renderInventory();
}

async function loadOrders() {
    const [dishes, orders, kitchenOrders] = await Promise.all([
        api('/api/menu/dishes'),
        api('/api/orders'),
        api('/api/kitchen/board'),
    ]);
    state.dishes = dishes;
    state.orders = orders.sort(newestFirst);
    state.kitchenOrders = kitchenOrders;
    renderMenu();
    renderOrders();
}

async function loadAnalytics() {
    const fromInput = $('#analytics-from');
    const toInput = $('#analytics-to');
    if (!fromInput.value) fromInput.value = todayIso();
    if (!toInput.value) toInput.value = todayIso();
    await requestReport();
}

async function requestReport() {
    const from = $('#analytics-from').value;
    const to = $('#analytics-to').value;
    if (!from || !to) {
        toast('Укажите период отчёта', 'error');
        return;
    }
    const report = await api(`/api/analytics/completed-orders?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}`);
    $('#analytics-result').innerHTML = `
        <div class="report-stat">
            <span class="muted">Количество выданных заказов</span>
            <strong>${escapeHtml(report.orderCount)}</strong>
        </div>
        <div class="report-stat">
            <span class="muted">Общая сумма</span>
            <strong>${formatMoney(report.totalAmount)}</strong>
        </div>
    `;
    return report;
}

async function refreshTab(tab) {
    if (tab === 'purchasing') return loadPurchasing();
    if (tab === 'inventory') return loadInventory();
    if (tab === 'orders') return loadOrders();
    if (tab === 'analytics') return loadAnalytics();
    return null;
}

function setupTabs() {
    $$('.tab-button').forEach(button => {
        button.addEventListener('click', async () => {
            const tab = button.dataset.tab;
            $$('.tab-button').forEach(item => item.classList.toggle('active', item === button));
            $$('.tab-panel').forEach(panel => panel.classList.toggle('active', panel.id === `tab-${tab}`));
            try {
                await refreshTab(tab);
            } catch (error) {
                toast(error.message, 'error');
            }
        });
    });
}

document.addEventListener('click', async event => {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const action = button.dataset.action;
    const id = button.dataset.id;

    await runAction(button, async () => {
        if (action === 'counts') {
            const counts = await api(`/api/inventory/stock/${id}/inventory-counts`);
            const stock = state.stockItems.find(i => i.productId === id);
            $('#counts-' + id).innerHTML = counts.map(c => `
                <div class="table-line"><span class="grow">${formatDate(c.takenAt)} ·
                    ${c.lines.map(l => shortId(l.batchId) + ' ' + formatQuantity(l.countedQuantity)).join(', ')}</span>
                    ${c.status === 'ADJUSTED' ? 'Применён' : c.stockVersion !== stock.version ? 'Устарел'
                        : `<button data-action="adjust" data-id="${c.id}">Применить</button>`}</div>`).join('')
                || '<div class="empty">Подсчётов нет</div>';
            return;
        }
        if (action === 'adjust') {
            await api(`/api/inventory/inventory-counts/${id}/adjust`, {method:'POST'});
            return loadInventory();
        }
        if (action === 'restock') {
            const product = state.stockItems.find(i => i.productId === id);
            $('[data-tab="purchasing"]').click();
            $('#restock').value = id;
            $('#restock').textContent = 'К закупке · ' + product.productName + ' ×';
            $('#restock').hidden = false;
            window.scrollTo(0,0);
            return;
        }
        if (action === 'purchasing-refresh') return loadPurchasing();
        if (action === 'inventory-refresh') return loadInventory();
        if (action === 'orders-refresh') return loadOrders();
        if (action === 'analytics-refresh') return requestReport();

        if (action === 'purchasing-create-order') {
            const supplierId = $('#supplier-select').value;
            if (!supplierId) throw new Error('Сначала добавьте поставщика');
            const draft = await api('/api/purchasing/supply-orders', { method: 'POST', body: { supplierId } });
            await loadPurchasing();
            const select = $(`[data-add-product="${draft.id}"]`);
            if (select && !$('#restock').hidden) {
                select.value = $('#restock').value;
                $('#restock').hidden = true;
                select.focus();
            }
            return;
        }
        if (action === 'purchasing-add-line') {
            const orderId = button.dataset.orderId;
            const productId = $(`[data-add-product="${CSS.escape(orderId)}"]`).value;
            const quantity = Number($(`[data-add-quantity="${CSS.escape(orderId)}"]`).value);
            await api(`/api/purchasing/supply-orders/${orderId}/lines`, { method: 'POST', body: { productId, quantity } });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-change-line') {
            const orderId = button.dataset.orderId;
            const lineId = button.dataset.lineId;
            const quantity = Number($(`[data-line-quantity="${CSS.escape(lineId)}"]`).value);
            await api(`/api/purchasing/supply-orders/${orderId}/lines/${lineId}`, { method: 'PUT', body: { quantity } });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-remove-line') {
            await api(`/api/purchasing/supply-orders/${button.dataset.orderId}/lines/${button.dataset.lineId}`, { method: 'DELETE' });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-send-order') {
            await api(`/api/purchasing/supply-orders/${id}/send`, { method: 'POST' });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-supplier-response') {
            await api(`/api/purchasing/supply-orders/${id}/supplier-response`, {
                method: 'POST',
                body: { decision: button.dataset.decision, comment: 'Ответ из веб-интерфейса' },
            });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-dispatch') {
            const reference = $(`[data-dispatch-reference="${CSS.escape(id)}"]`).value.trim() || `WEB-${Date.now()}`;
            await api(`/api/purchasing/deliveries/${id}/dispatch`, { method: 'POST', body: { externalReference: reference } });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-arrive') {
            await api(`/api/purchasing/deliveries/${id}/arrival`, { method: 'POST' });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-check') {
            await api(`/api/purchasing/deliveries/${id}/check`, {
                method: 'POST',
                body: { result: button.dataset.result, comment: 'Проверка из веб-интерфейса' },
            });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-accept') {
            const expiryDates = {};
            $$(`[data-expiry-line]`, button.closest('.item-card')).forEach(input => {
                expiryDates[input.dataset.expiryLine] = input.value;
            });
            await api(`/api/purchasing/deliveries/${id}/accept`, { method: 'POST', body: { expiryDates } });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-reject') {
            const reason = window.prompt('Причина отклонения поставки', 'Продукция не соответствует требованиям');
            if (!reason) return;
            await api(`/api/purchasing/deliveries/${id}/reject`, { method: 'POST', body: { reason } });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-cancel-delivery') {
            await api(`/api/purchasing/deliveries/${id}/cancel`, { method: 'POST' });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-return') {
            await api(`/api/purchasing/deliveries/${id}/return`, { method: 'POST' });
            await loadPurchasing();
            return;
        }
        if (action === 'purchasing-confirm-return') {
            await api(`/api/purchasing/deliveries/${id}/confirm-return`, { method: 'POST' });
            await loadPurchasing();
            return;
        }

        if (action === 'inventory-consume') {
            const productId = button.dataset.productId;
            const quantity = Number(window.prompt('Количество для расхода', '1'));
            if (!Number.isFinite(quantity) || quantity <= 0) return;
            await api(`/api/inventory/stock/${productId}/consume`, { method: 'POST', body: { quantity } });
            await loadInventory();
            return;
        }
        if (action === 'inventory-write-off') {
            await api(`/api/inventory/stock/${button.dataset.productId}/write-off-expired`, { method: 'POST' });
            await loadInventory();
            return;
        }
        if (action === 'inventory-write-off-all') {
            await api('/api/inventory/stock/write-off-expired', { method: 'POST' });
            await loadInventory();
            return;
        }
        if (action === 'inventory-take-count') {
            const productId = button.dataset.productId;
            const item = state.stockItems.find(value => value.productId === productId);
            if (!item) return;
            const countedQuantities = {};
            for (const batch of item.batches) {
                const raw = window.prompt(`Подсчитано для партии ${batch.id} (сейчас ${batch.quantity})`, batch.quantity);
                if (raw === null) return;
                countedQuantities[batch.id] = Number(raw);
            }
            const count = await api(`/api/inventory/stock/${productId}/inventory-counts`, {
                method: 'POST',
                body: { countedQuantities },
            });
            const apply = window.confirm('Подсчёт зафиксирован. Применить корректировку?');
            if (apply) {
                await api(`/api/inventory/inventory-counts/${count.id}/adjust`, { method: 'POST' });
            }
            await loadInventory();
            return;
        }
        if (action === 'inventory-count-batch') {
            const productId = button.dataset.productId;
            const batchId = button.dataset.batchId;
            const raw = window.prompt('Подсчитанное количество для партии', button.dataset.quantity);
            if (raw === null) return;
            const count = await api(`/api/inventory/stock/${productId}/inventory-counts`, {
                method: 'POST',
                body: { countedQuantities: { [batchId]: Number(raw) } },
            });
            if (window.confirm('Применить корректировку по этому подсчёту?')) {
                await api(`/api/inventory/inventory-counts/${count.id}/adjust`, { method: 'POST' });
            }
            await loadInventory();
            return;
        }

        if (action === 'orders-create') {
            await api('/api/orders', { method: 'POST' });
            await loadOrders();
            return;
        }
        if (action === 'orders-add-item') {
            const orderId = button.dataset.orderId;
            const dishId = $(`[data-order-dish="${CSS.escape(orderId)}"]`).value;
            const quantity = Number($(`[data-order-add-quantity="${CSS.escape(orderId)}"]`).value);
            await api(`/api/orders/${orderId}/items`, { method: 'POST', body: { dishId, quantity } });
            await loadOrders();
            return;
        }
        if (action === 'orders-change-item') {
            const quantity = Number($(`[data-order-item-quantity="${CSS.escape(button.dataset.itemId)}"]`).value);
            await api(`/api/orders/${button.dataset.orderId}/items/${button.dataset.itemId}`, { method: 'PUT', body: { quantity } });
            await loadOrders();
            return;
        }
        if (action === 'orders-remove-item') {
            await api(`/api/orders/${button.dataset.orderId}/items/${button.dataset.itemId}`, { method: 'DELETE' });
            await loadOrders();
            return;
        }
        if (action === 'orders-place') {
            await api(`/api/orders/${id}/place`, { method: 'POST' });
            await loadOrders();
            return;
        }
        if (action === 'orders-start-cooking') {
            await api(`/api/orders/${id}/start-cooking`, { method: 'POST' });
            await loadOrders();
            return;
        }
        if (action === 'orders-mark-prepared') {
            await api(`/api/orders/${button.dataset.orderId}/items/${button.dataset.itemId}/prepared`, { method: 'POST' });
            await loadOrders();
            return;
        }
        if (action === 'orders-complete') {
            await api(`/api/orders/${id}/complete`, { method: 'POST' });
            await loadOrders();
            return;
        }
        if (action === 'orders-cancel') {
            await api(`/api/orders/${id}/cancel`, { method: 'POST' });
            await loadOrders();
            return;
        }
    });
});

$('#analytics-form').addEventListener('submit', async event => {
    event.preventDefault();
    try {
        await requestReport();
    } catch (error) {
        toast(error.message, 'error');
    }
});

$('#search').addEventListener('input', renderInventory);
$('#restock').onclick = event => event.target.hidden = true;
setupTabs();

(async () => {
    try {
        await loadPurchasing();
    } catch (error) {
        toast(error.message, 'error');
    }
})();
