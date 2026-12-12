const user = requireRole('VOLUNTEER'); // Note: MedicalVolunteers also extend Volunteer, so this works
if (user) document.getElementById('uName').innerText = user.name + " (" + user.role + ")";

async function loadPending() {
    try {
        const list = await apiGet('/rescue/pending');
        document.getElementById('pendingList').innerHTML = list.map(r => `
            <div class="card">
                <b>ID: ${r.id} | Priority: <span class="priority-${r.priority}">${r.priority}</span></b><br>
                Location: ${r.location} | People: ${r.peopleCount} | Vulnerable: ${r.vulnerablePeople}<br>
                Details: ${r.details} <br>
                <button onclick="acceptReq(${r.id})" class="btn-success" style="margin-top:10px;">Accept Request</button>
            </div>
        `).join('') || 'No pending requests.';
    } catch (e) { console.error(e); }
}

async function acceptReq(id) {
    try {
        await apiPost(`/rescue/${id}/accept?volunteer=${encodeURIComponent(user.name)}`, {});
        alert("Accepted!");
        loadPending();
        loadAssignments();
    } catch (e) { showError(e); }
}

async function loadAssignments() {
    try {
        const list = await apiGet(`/rescue/assignments?volunteer=${encodeURIComponent(user.name)}`);
        document.getElementById('myAssignments').innerHTML = list.map(r => `
            <div class="card">
                <b>ID: ${r.id} | Status: ${r.status}</b><br>
                Location: ${r.location} | Victim: ${r.victimName} (${r.victimPhone})<br>
                <button onclick="updateStatus(${r.id}, 'IN_PROGRESS')">Mark In Progress</button>
                <button onclick="updateStatus(${r.id}, 'COMPLETED')" class="btn-success">Mark Completed</button>
            </div>
        `).join('') || 'No assignments.';
    } catch (e) { console.error(e); }
}

async function updateStatus(id, status) {
    try {
        await apiPost(`/rescue/${id}/status`, { status: status, volunteer: user.name });
        loadAssignments();
    } catch (e) { showError(e); }
}

async function distribute() {
    try {
        await apiPost('/relief/distribute', {
            householdId: parseInt(document.getElementById('distHhId').value),
            itemName: document.getElementById('distItem').value,
            quantity: parseInt(document.getElementById('distQty').value),
            volunteerName: user.name,
            override: false
        });
        alert("Distribution recorded successfully.");
    } catch (e) { showError(e); }
}

loadPending();
loadAssignments();