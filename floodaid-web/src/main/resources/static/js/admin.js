const user = requireRole('ADMIN');
if (user) document.getElementById('uName').innerText = user.name;

// 1. Load System Summary
async function loadSummary() {
    try {
        const data = await apiGet('/admin/summary');

        // We use template literals to inject the numbers into the HTML
        document.getElementById('summary').innerHTML = `
            <div style="display: flex; flex-direction: column; gap: 0.75rem;">
                <div class="data-item" style="display: flex; justify-content: space-between;">
                    <span>Registered Victims</span> <b>${data.victims}</b>
                </div>
                <div class="data-item" style="display: flex; justify-content: space-between;">
                    <span>Volunteers (Pending)</span> <b>${data.volunteers} (${data.pendingApprovals})</b>
                </div>
                <div class="data-item" style="display: flex; justify-content: space-between;">
                    <span>Total SOS Requests</span> <b>${data.totalRequests}</b>
                </div>
                <div class="data-item" style="display: flex; justify-content: space-between;">
                    <span>Pending / Completed</span> <b>${data.pending} / ${data.completed}</b>
                </div>
            </div>
        `;
    } catch (e) {
        document.getElementById('summary').innerHTML = `<span style="color:red;">Error loading summary: ${e.message}</span>`;
    }
}

// 2. Load Pending Volunteers
async function loadPendingVols() {
    try {
        const list = await apiGet('/admin/pending-volunteers');

        if (list.length === 0) {
            document.getElementById('pendingVols').innerHTML = '<div class="data-item" style="color: var(--text-secondary);">No pending volunteers. Everyone is approved!</div>';
            return;
        }

        document.getElementById('pendingVols').innerHTML = list.map(u => `
            <div class="data-item" style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <b>${u.name}</b> (${u.username})<br>
                    <span style="font-size: 0.85rem; color: var(--text-secondary);">Role: ${u.role} | Area: ${u.area}</span>
                </div>
                <button onclick="approve('${u.username}')" class="btn-success" style="width: auto; padding: 0.5rem 1rem; font-size: 0.85rem;">Approve</button>
            </div>
        `).join('');
    } catch (e) {
        document.getElementById('pendingVols').innerHTML = `<div class="data-item" style="color:red;">Error loading volunteers: ${e.message}</div>`;
    }
}

// 3. Approve a Volunteer
async function approve(username) {
    try {
        await apiPost(`/admin/approve-volunteer?username=${encodeURIComponent(username)}`, {});
        alert("Volunteer approved successfully!");
        loadPendingVols(); // Refresh the list
        loadSummary();     // Refresh the summary counts
    } catch (e) {
        alert("Failed to approve: " + e.message);
    }
}

// 4. Broadcast Alert
async function broadcast() {
    try {
        const area = document.getElementById('alertArea').value || "ALL";
        const msg = document.getElementById('alertMsg').value;
        if (!msg) return alert("Please type a message first.");

        await apiPost('/alert/broadcast', {
            fromAdmin: user.username,
            area: area,
            message: msg
        });
        alert("Broadcast sent successfully.");
        document.getElementById('alertMsg').value = '';
    } catch (e) {
        alert("Broadcast failed: " + e.message);
    }
}

// Initialize everything when the page loads
loadSummary();
loadPendingVols();