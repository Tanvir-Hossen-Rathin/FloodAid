const API_BASE = '/api';

async function apiGet(path) {
    const res = await fetch(API_BASE + path);
    if (!res.ok) throw new Error(await res.text());
    return res.json();
}

async function apiPost(path, body) {
    const res = await fetch(API_BASE + path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!res.ok) {
        const err = await res.text();
        throw new Error(err || 'Request failed');
    }
    return res.json();
}

function getSession() {
    return JSON.parse(localStorage.getItem('floodaid_user') || 'null');
}

function requireRole(role) {
    const u = getSession();
    if (!u || u.role !== role) {
        window.location.href = '/index.html';
        return null;
    }
    return u;
}

function logout() {
    localStorage.removeItem('floodaid_user');
    window.location.href = '/index.html';
}

function showError(err) {
    alert("Error: " + err.message);
}