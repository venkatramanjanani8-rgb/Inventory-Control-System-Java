document.addEventListener('DOMContentLoaded', () => {
    initAnalyticsCharts();
    initDeleteConfirmations();
    initStockPreview();
});

function initDeleteConfirmations() {
    document.querySelectorAll('form[data-confirm]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            const message = form.getAttribute('data-confirm') || 'Are you sure you want to delete this item?';
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });
}

function initStockPreview() {
    const productSelect = document.getElementById('stockProductSelect');
    const typeSelect = document.getElementById('stockTypeSelect');
    const qtyInput = document.getElementById('stockQtyInput');
    const previewEl = document.getElementById('stockPreviewText');
    if (!productSelect || !typeSelect || !qtyInput || !previewEl) return;

    function updatePreview() {
        const opt = productSelect.options[productSelect.selectedIndex];
        const current = parseInt(opt?.getAttribute('data-qty') || '0', 10);
        const qty = parseInt(qtyInput.value || '0', 10);
        const type = typeSelect.value;

        let next = current;
        if (type === 'STOCK_IN') next = current + Math.max(0, qty);
        else if (type === 'STOCK_OUT') next = current - Math.max(0, qty);
        else if (type === 'ADJUSTMENT') next = qty;

        previewEl.textContent = next < 0
            ? `Invalid: ${current} → ${next} (negative stock is blocked)`
            : `Preview: ${current} units → ${next} units`;
        previewEl.style.color = next < 0 ? '#B91C1C' : '#0F766E';
    }

    productSelect.addEventListener('change', updatePreview);
    typeSelect.addEventListener('change', updatePreview);
    qtyInput.addEventListener('input', updatePreview);
    updatePreview();
}

async function initAnalyticsCharts() {
    const catCanvas = document.getElementById('categoryDistributionChart');
    const valCanvas = document.getElementById('inventoryValueChart');
    const statusCanvas = document.getElementById('statusOverviewChart');
    const movementCanvas = document.getElementById('monthlyMovementChart');
    if (!catCanvas && !valCanvas && !statusCanvas && !movementCanvas) return;

    try {
        const response = await fetch('/api/analytics');
        if (!response.ok) return;
        const data = await response.json();

        if (catCanvas && window.Chart) {
            new Chart(catCanvas, {
                type: 'doughnut',
                data: {
                    labels: data.categoryLabels,
                    datasets: [{
                        data: data.categoryUnits,
                        backgroundColor: data.categoryColors,
                        borderWidth: 2,
                        borderColor: '#FFFFFF'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '62%',
                    plugins: { legend: { position: 'bottom' } }
                }
            });
        }

        if (valCanvas && window.Chart) {
            new Chart(valCanvas, {
                type: 'bar',
                data: {
                    labels: data.categoryLabels,
                    datasets: [{
                        label: 'Inventory Value ($)',
                        data: data.categoryValues,
                        backgroundColor: data.categoryColors,
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } }
                }
            });
        }

        if (statusCanvas && window.Chart) {
            new Chart(statusCanvas, {
                type: 'bar',
                data: {
                    labels: ['In Stock', 'Low Stock', 'Out of Stock'],
                    datasets: [{
                        label: 'Products',
                        data: data.statusCounts,
                        backgroundColor: ['#25C6B7', '#FFD166', '#FF7657'],
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } }
                }
            });
        }

        if (movementCanvas && window.Chart) {
            new Chart(movementCanvas, {
                type: 'bar',
                data: {
                    labels: data.monthLabels,
                    datasets: [
                        { label: 'Stock In', data: data.stockInByMonth, backgroundColor: '#7655E9', borderRadius: 6 },
                        { label: 'Stock Out', data: data.stockOutByMonth, backgroundColor: '#FF7657', borderRadius: 6 }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { position: 'bottom' } }
                }
            });
        }
    } catch (err) {
        console.error('Failed to load analytics:', err);
    }
}
