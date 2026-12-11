let vehicles = [];
let bookings = [];

function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast show ${type}`;
    setTimeout(() => { toast.className = 'toast'; }, 3500);
}

// Navigation tabs
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
        btn.classList.add('active');
        document.getElementById(btn.dataset.tab).classList.add('active');
    });
});

async function loadVehicles() {
    const res = await fetch('/api/vehicles');
    vehicles = await res.json();
    renderFleet();
    populateVehicleDropdown();
    updateStats();
    await updateQuote();
}

async function loadBookings() {
    const res = await fetch('/api/bookings');
    bookings = await res.json();
    renderBookings();
    updateStats();
}

async function refreshAll() {
    await Promise.all([loadVehicles(), loadBookings()]);
}

function updateStats() {
    document.getElementById('statTotal').textContent = vehicles.length;
    document.getElementById('statAvailable').textContent = vehicles.filter(v => v.available).length;
    document.getElementById('statActive').textContent = bookings.filter(b => b.status === 'ACTIVE').length;
    const revenue = bookings.reduce((sum, b) => sum + b.totalCost, 0);
    document.getElementById('statRevenue').textContent = `$${revenue.toFixed(0)}`;
}

function renderFleet() {
    const search = document.getElementById('searchInput').value.toLowerCase();
    const typeFilter = document.getElementById('typeFilter').value;
    const onlyAvail = document.getElementById('availableOnly').checked;
    const grid = document.getElementById('vehicleGrid');

    const filtered = vehicles.filter(v => {
        const matchesSearch = `${v.brand} ${v.model}`.toLowerCase().includes(search);
        const matchesType = typeFilter === 'ALL' || v.type === typeFilter;
        const matchesAvail = !onlyAvail || v.available;
        return matchesSearch && matchesType && matchesAvail;
    });

    if (!filtered.length) {
        grid.innerHTML = '<p style="color:#64748b">No vehicles match your filters.</p>';
        return;
    }

    grid.innerHTML = filtered.map(v => `
        <div class="vehicle-card">
            <div>
                <div class="card-top">
                    <span class="badge">${v.type}</span>
                    <span class="status-pill ${v.available ? '' : 'rented'}">
                        ${v.available ? 'Available' : 'Rented'}
                    </span>
                </div>
                <div class="vehicle-title">${v.brand} ${v.model}</div>
                <div class="vehicle-specs">${v.fuelType} • ${v.seats} Seats</div>
                <div class="vehicle-rule">${v.pricingRule}</div>
            </div>
            <div>
                <div class="vehicle-price">$${v.baseRate.toFixed(2)} <span>/ day</span></div>
                <button class="btn-primary full-width" ${!v.available ? 'disabled' : ''}
                    onclick="chooseVehicle(${v.id})">
                    ${v.available ? 'Book This Car' : 'Currently Rented'}
                </button>
            </div>
        </div>
    `).join('');
}

function populateVehicleDropdown() {
    const select = document.getElementById('vehicleSelect');
    const available = vehicles.filter(v => v.available);
    select.innerHTML = available.length
        ? available.map(v => `<option value="${v.id}">${v.brand} ${v.model} (${v.type} - $${v.baseRate}/day)</option>`).join('')
        : '<option value="">No vehicles available</option>';
}

function chooseVehicle(id) {
    document.getElementById('vehicleSelect').value = id;
    updateQuote();
    document.getElementById('bookingForm').scrollIntoView({ behavior: 'smooth' });
}

async function updateQuote() {
    const vehicleId = document.getElementById('vehicleSelect').value;
    const days = document.getElementById('daysInput').value;
    const quoteDisplay = document.getElementById('quoteDisplay');
    const quoteRule = document.getElementById('quoteRule');

    if (!vehicleId || days < 1) {
        quoteDisplay.textContent = '$0.00';
        quoteRule.textContent = '—';
        return;
    }

    const res = await fetch(`/api/quote?vehicleId=${vehicleId}&days=${days}`);
    const data = await res.json();
    if (res.ok) {
        quoteDisplay.textContent = `$${data.totalCost.toFixed(2)}`;
        quoteRule.textContent = data.rule;
    }
}

function renderBookings() {
    const tbody = document.getElementById('bookingsBody');
    if (!bookings.length) {
        tbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#64748b">No bookings recorded yet.</td></tr>';
        return;
    }

    tbody.innerHTML = bookings.map(b => `
        <tr>
            <td><strong>#${b.id}</strong></td>
            <td>${b.vehicleName}</td>
            <td>${b.customerName}<br><small style="color:#64748b">${b.customerEmail}</small></td>
            <td>${b.customerPhone}</td>
            <td>${b.days}</td>
            <td><strong>$${b.totalCost.toFixed(2)}</strong></td>
            <td><span class="status-pill ${b.status === 'ACTIVE' ? 'rented' : ''}">${b.status}</span></td>
            <td>
                ${b.status === 'ACTIVE'
                    ? `<button class="btn-return" onclick="returnCar(${b.id})">Mark Returned</button>`
                    : '<span style="color:#64748b">Completed</span>'}
            </td>
        </tr>
    `).join('');
}

async function returnCar(bookingId) {
    const res = await fetch('/api/bookings/return', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ bookingId })
    });
    const data = await res.json();
    if (res.ok) {
        showToast(data.message, 'success');
        await refreshAll();
    } else {
        showToast(data.error || 'Return failed', 'error');
    }
}

document.getElementById('bookingForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        vehicleId: Number(document.getElementById('vehicleSelect').value),
        days: Number(document.getElementById('daysInput').value),
        customerName: document.getElementById('customerName').value,
        customerEmail: document.getElementById('customerEmail').value,
        customerPhone: document.getElementById('customerPhone').value
    };

    const res = await fetch('/api/bookings', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });
    const data = await res.json();

    if (res.ok) {
        showToast(`${data.message} Charged $${data.totalCost.toFixed(2)}`, 'success');
        e.target.reset();
        document.getElementById('daysInput').value = 3;
        await refreshAll();
    } else {
        showToast(data.error || 'Booking failed', 'error');
    }
});

document.getElementById('addVehicleForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        brand: document.getElementById('vBrand').value,
        model: document.getElementById('vModel').value,
        type: document.getElementById('vType').value,
        fuelType: document.getElementById('vFuel').value,
        seats: Number(document.getElementById('vSeats').value),
        baseRate: Number(document.getElementById('vRate').value)
    };

    const res = await fetch('/api/vehicles', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });
    const data = await res.json();

    if (res.ok) {
        showToast(data.message, 'success');
        e.target.reset();
        await refreshAll();
        document.querySelector('[data-tab="fleetTab"]').click();
    } else {
        showToast(data.error || 'Could not add vehicle', 'error');
    }
});

document.getElementById('searchInput').addEventListener('input', renderFleet);
document.getElementById('typeFilter').addEventListener('change', renderFleet);
document.getElementById('availableOnly').addEventListener('change', renderFleet);
document.getElementById('vehicleSelect').addEventListener('change', updateQuote);
document.getElementById('daysInput').addEventListener('input', updateQuote);

refreshAll();
