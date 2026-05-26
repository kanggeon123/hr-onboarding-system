export const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:10000';
export const AUTH_BASE_URL = 'http://localhost:8081';

function getAuthHeader() {
    const token = localStorage.getItem('hr_auth_token');
    return token ? { Authorization: `Bearer ${token}` } : {};
}

async function handleResponse(res) {
    // null: {}
    const body = await res.json().catch(() => ({}));
    if (!res.ok) {
        throw new Error(body.message || `Request failed: ${res.status}`);
    }
    return body;
}

export async function uploadDocuments(files) {
    const formData = new FormData();
    Array.from(files).forEach(file => formData.append('files', file));
    const res = await fetch(`${BASE_URL}/api/documents/upload`, {
        method: 'POST',
        headers: { ...getAuthHeader() },
        body: formData,
    });
    const body = await handleResponse(res);
    return body.data.PersonalDocument;
}

export async function getDocuments() {
    const res = await fetch(`${BASE_URL}/api/documents`, {
        headers: { ...getAuthHeader() },
    });
    const body = await handleResponse(res);
    return body.data.DigitalDocument;
}

export async function submitApplication(payload) {
    const res = await fetch(`${BASE_URL}/api/application/submit`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        body: JSON.stringify(payload),
    });
    return handleResponse(res);
}

export async function getApplicationStatus(employeeId) {
    const res = await fetch(`${BASE_URL}/api/application/status/${employeeId}`, {
        headers: { ...getAuthHeader() },
    });
    const body = await handleResponse(res);
    return body.data.ApplicationWorkFlow;
}

export async function getEmployee(employeeId) {
    const res = await fetch(`${BASE_URL}/api/application/${employeeId}`, {
        headers: { ...getAuthHeader() },
    });
    const body = await handleResponse(res);
    return body.data.Employee;
}

export async function reviseApplication(employeeId, payload) {
    const res = await fetch(`${BASE_URL}/api/application/${employeeId}/revise`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        body: JSON.stringify(payload),
    });
    return handleResponse(res);
}

export async function validateToken(token) {
    const res = await fetch(
        `${AUTH_BASE_URL}/api/auth/registration/validate?token=${encodeURIComponent(token)}`
    );
    return handleResponse(res);
}

export async function registerUser({ username, email, password, token }) {
    const res = await fetch(`${AUTH_BASE_URL}/api/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, email, password, token }),
    });
    return handleResponse(res);
}
