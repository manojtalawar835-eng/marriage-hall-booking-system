
const API = '/api/v1/hall-bookings';

let hallData = {};
let modal;

const $ = id => document.getElementById(id);

// Initialize application
document.addEventListener('DOMContentLoaded', async () => {
    modal = new bootstrap.Modal($('bookingModal'));

    $('eventDate').min = new Date(Date.now() + 86400000)
        .toISOString().slice(0, 10);

    $('hallName').addEventListener('change', updateHallFields);

    // Customer name: block numbers and special characters while typing/pasting.
    // Only uppercase/lowercase English letters and spaces are accepted.
    $('customerName').addEventListener('input', function () {
        const cursorPosition = this.selectionStart;
        const cleanedValue = this.value.replace(/[^a-zA-Z ]/g, '').replace(/\s{2,}/g, ' ');
        if (this.value !== cleanedValue) {
            this.value = cleanedValue;
            this.setSelectionRange(Math.max(0, cursorPosition - 1), Math.max(0, cursorPosition - 1));
        }
    });

    $('bookingForm').addEventListener('submit', saveBooking);

    await loadHalls();
    await loadBookings();
});

// API request function
async function request(url, options = {}) {
    let res;

    try {
        res = await fetch(url, {
            ...options,
            headers: {
                'Content-Type': 'application/json',
                ...(options.headers || {})
            }
        });
    } catch (error) {
        console.error('Network Error:', error);

        throw new Error(
            'Cannot connect to server. Check whether Spring Boot is running.'
        );
    }

    if (res.status === 204) {
        return null;
    }

    const responseText = await res.text();

    let data = {};

    try {
        data = responseText ? JSON.parse(responseText) : {};
    } catch {
        data = { message: responseText };
    }

    if (!res.ok) {
        console.error('API Error:', {
            status: res.status,
            response: data
        });

        throw new Error(
            data.message ||
            data.error ||
            `Server error: ${res.status} ${res.statusText}`
        );
    }

    return data;
}

// Display messages
function showMessage(msg, type = 'success') {
    $('message').className = 'alert alert-' + type;
    $('message').textContent = msg;

    window.scrollTo({
        top: 0,
        behavior: 'smooth'
    });
}

// Load available halls
async function loadHalls() {
    try {
        hallData = await request(API + '/halls');

        $('hallName').innerHTML =
            '<option value="">Choose a hall</option>' +
            Object.entries(hallData).map(([name, v]) => `
                <option value="${esc(name)}">
                    ${esc(name)} — ₹${Number(v.rentAmount).toLocaleString('en-IN')}
                </option>
            `).join('');

    } catch (error) {
        console.error('Hall Loading Error:', error);
        showMessage(error.message, 'danger');
    }
}

// Update hall capacity and rent
function updateHallFields() {
    const h = hallData[$('hallName').value];

    $('hallCapacity').value = h ? h.capacity : '';
    $('rentAmount').value = h ? Number(h.rentAmount) : '';
}

// Load all bookings
async function loadBookings() {
    try {
        const rows = await request(API);
        render(rows);
    } catch (error) {
        console.error('Booking Loading Error:', error);
        showMessage(error.message, 'danger');
    }
}

// Display bookings
function render(rows) {
    $('rowCount').textContent = rows.length + ' record(s)';
    $('totalCount').textContent = rows.length;

    $('confirmedCount').textContent =
        rows.filter(x => x.bookingStatus === 'CONFIRMED').length;

    $('pendingCount').textContent =
        rows.filter(x => x.bookingStatus === 'PENDING').length;

    $('bookingRows').innerHTML = rows.length
        ? rows.map(b => `
            <tr>
                <td>#${b.bookingId}</td>
                <td class="fw-semibold">${esc(b.customerName)}</td>
                <td>${esc(b.hallName)}</td>
                <td>${esc(b.eventDate)}</td>
                <td>${b.hallCapacity}</td>
                <td>₹${Number(b.rentAmount).toLocaleString('en-IN')}</td>
                <td>
                    <span class="status status-${esc(b.bookingStatus)}">
                        ${esc(b.bookingStatus)}
                    </span>
                </td>
                <td>
                    <button class="action-btn action-edit"
                        onclick="editBooking(${b.bookingId})">
                        Edit
                    </button>

                    <button class="action-btn action-cancel"
                        onclick="cancelBooking(${b.bookingId})"
                        ${b.bookingStatus === 'CANCELLED' ? 'disabled' : ''}>
                        Cancel
                    </button>

                    <button class="action-btn action-delete"
                        onclick="deleteBooking(${b.bookingId})">
                        Delete
                    </button>
                </td>
            </tr>
        `).join('')
        : `
            <tr>
                <td colspan="8" class="text-center text-secondary py-4">
                    No bookings found.
                </td>
            </tr>
        `;
}

// Escape HTML values
function esc(s) {
    return String(s ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[c]));
}

// Open new booking form
function openNew() {
    $('bookingForm').reset();

    $('bookingId').value = '';
    $('modalTitle').textContent = 'Create booking';

    $('eventDate').min = new Date(Date.now() + 86400000)
        .toISOString().slice(0, 10);

    updateHallFields();

    modal.show();
}

// Edit booking
async function editBooking(id) {
    try {
        const b = await request(API + '/' + id);

        $('bookingId').value = b.bookingId;
        $('customerName').value = b.customerName;
        $('hallName').value = b.hallName;

        updateHallFields();

        $('eventDate').value = b.eventDate;
        // Load the saved values so capacity and rent can be edited independently.
        $('hallCapacity').value = b.hallCapacity;
        $('rentAmount').value = b.rentAmount;
        $('bookingStatus').value = b.bookingStatus;

        $('modalTitle').textContent = 'Edit booking #' + id;

        modal.show();

    } catch (error) {
        showMessage(error.message, 'danger');
    }
}

// Save new booking or update existing booking
async function saveBooking(e) {
    e.preventDefault();

    const id = $('bookingId').value;
    const h = hallData[$('hallName').value];

    const customerName = $('customerName').value.trim();

    // Validate customer name
    if (!/^[A-Za-z]+(?: [A-Za-z]+)*$/.test(customerName)) {
        showMessage(
            'Customer name must contain English letters only. Use single spaces between names.',
            'warning'
        );
        $('customerName').focus();
        return;
    }

    const capacity = Number($('hallCapacity').value);
    const rent = Number($('rentAmount').value);

    if (!h) {
        showMessage('Please choose a hall from the dropdown list.', 'danger');
        return;
    }
    if (!Number.isInteger(capacity) || capacity <= 50) {
        showMessage('Hall capacity must be a whole number greater than 50.', 'warning');
        $('hallCapacity').focus();
        return;
    }
    if (!Number.isFinite(rent) || rent <= 0) {
        showMessage('Rent amount must be greater than zero.', 'warning');
        $('rentAmount').focus();
        return;
    }

    const dto = {
        customerName: customerName,
        hallName: $('hallName').value,
        eventDate: $('eventDate').value,
        hallCapacity: capacity,
        rentAmount: rent,
        bookingStatus: $('bookingStatus').value
    };

    if (!dto.customerName || !dto.eventDate) {
        showMessage('Please fill in all required fields.', 'warning');
        return;
    }

    try {
        await request(
            id ? API + '/' + id : API,
            {
                method: id ? 'PUT' : 'POST',
                body: JSON.stringify(dto)
            }
        );

        modal.hide();

        showMessage(
            id
                ? 'Booking updated successfully.'
                : 'Booking created successfully.'
        );

        await loadBookings();

    } catch (error) {
        console.error('Save Booking Error:', error);
        showMessage(error.message, 'danger');
    }
}

// Cancel booking
async function cancelBooking(id) {
    if (!confirm(
        'Are you sure you want to CANCEL this booking? The booking record will remain in the system.'
    )) {
        return;
    }

    try {
        const b = await request(API + '/' + id);

        b.bookingStatus = 'CANCELLED';

        await request(API + '/' + id, {
            method: 'PUT',
            body: JSON.stringify(b)
        });

        showMessage('Booking cancelled.');

        await loadBookings();

    } catch (error) {
        showMessage(error.message, 'danger');
    }
}

// Delete booking
async function deleteBooking(id) {
    if (!confirm(
        'Are you sure you want to PERMANENTLY DELETE booking #' +
        id + '? This cannot be undone.'
    )) {
        return;
    }

    try {
        await request(API + '/' + id, {
            method: 'DELETE'
        });

        showMessage('Booking deleted.');

        await loadBookings();

    } catch (error) {
        showMessage(error.message, 'danger');
    }
}

// Filter bookings by event dates
async function reportDates() {
    const s = $('startDate').value;
    const e = $('endDate').value;

    if (!s || !e) {
        showMessage(
            'Select both start and end dates.',
            'warning'
        );
        return;
    }

    if (s > e) {
        showMessage(
            'Start date cannot be after end date.',
            'warning'
        );
        return;
    }

    try {
        const rows = await request(
            `${API}/reports/dates?start=${encodeURIComponent(s)}&end=${encodeURIComponent(e)}`
        );

        render(rows);

    } catch (error) {
        showMessage(error.message, 'danger');
    }
}

// Filter bookings by minimum hall capacity
async function reportCapacity() {
    const c = Number($('minCapacity').value);

    if (c <= 50) {
        showMessage(
            'Capacity must be greater than 50.',
            'warning'
        );
        return;
    }

    try {
        const rows = await request(
            `${API}/reports/capacity?minCapacity=${encodeURIComponent(c)}`
        );

        render(rows);

    } catch (error) {
        showMessage(error.message, 'danger');
    }
}

// Filter bookings by status
async function reportStatus() {
    const s = $('filterStatus').value;

    if (!s) {
        await loadBookings();
        return;
    }

    try {
        const rows = await request(
            `${API}/reports/status?status=${encodeURIComponent(s)}`
        );

        render(rows);

    } catch (error) {
        showMessage(error.message, 'danger');
    }
}
