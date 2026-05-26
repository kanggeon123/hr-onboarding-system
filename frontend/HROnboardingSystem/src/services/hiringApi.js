const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:10000/api/hr/hiring';

function getAuthHeader() {
  const token = localStorage.getItem('hr_auth_token');
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...getAuthHeader(), ...(options.headers || {}) },
    ...options,
  });

  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message || `Request failed with status ${response.status}`);
  }
  return response.json();
}

export const hiringApi = {
  generateToken(email, userId) {
    return request(`/registration-token?userId=${userId}`, {
      method: 'POST',
      body: JSON.stringify({ email }),
    });
  },
  listApplications() {
    return request('/applications');
  },
  getApplication(id) {
    return request(`/applications/${id}`);
  },
  addApplicationComment(id, comment) {
    return request(`/applications/${id}/comment`, {
      method: 'PATCH',
      body: JSON.stringify({ comment }),
    });
  },
  addDocumentComment(applicationId, documentId, comment) {
    return request(`/applications/${applicationId}/documents/${documentId}/comment`, {
      method: 'PATCH',
      body: JSON.stringify({ comment }),
    });
  },
  approve(id) {
    return request(`/applications/${id}/approve`, { method: 'POST' });
  },
  reject(id, comment) {
    return request(`/applications/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ comment }),
    });
  },
};
