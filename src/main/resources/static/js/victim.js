const user = requireRole('VICTIM');
if (user) document.getElementById('uName').innerText = user.name;

async function submitSOS() {
    try {
        const req = await apiPost('/rescue/sos', {
            victimName: user.name,
            victimPhone: user.phone,
            location: document.getElementById('sosLoc').value,
            peopleCount: parseInt(document.getElementById('sosPeople').value),
            vulnerablePeople: document.getElementById('sosVuln').value,
            details: document.getElementById('sosDetails').value,
            type: document.getElementById('sosType').value
        });
        alert("SOS Submitted! ID: " + req.id + "\nPriority: " + req.priority);
        loadMyRequests();
    } catch (e) { showError(e); }
}

async function reportMissing() {
    try {
        await apiPost('/missing', {
            name: document.getElementById('missName').value,
            description: document.getElementById('missDesc').value,
            lastSeen: document.getElementById('missLast').value,
            reporterContact: document.getElementById('missContact').value,
            reportedBy: user.name
        });
        alert("Missing person reported.");
    } catch (e) { showError(e); }
}

async function loadMyRequests() {
    try {
        const list = await apiGet(`/rescue/mine?name=${encodeURIComponent(user.name)}&phone=${encodeURIComponent(user.phone)}`);
        document.getElementById('myRequests').innerHTML = list.map(r => `
            <div class="card">
                <b>ID: ${r.id} | Status: ${r.status} | Priority: <span class="priority-${r.priority}">${r.priority}</span></b><br>
                Location: ${r.location} | People: ${r.peopleCount}<br>
                Volunteer: ${r.volunteerName}
            </div>
        `).join('') || 'No requests found.';
    } catch (e) { console.error(e); }
}

loadMyRequests();