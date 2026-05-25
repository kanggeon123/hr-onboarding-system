const AUTH_BASE_URL = import.meta.env.VITE_AUTH_API_URL || 'http://localhost:8081';

async function request(path, options = {}) {
  const response = await fetch(`${AUTH_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  });

  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    const message = data.message || data.error || 'Request failed';
    throw new Error(message);
  }

  return data;
}

export function login(credentials) {
  return request('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(credentials),
  });
}

export function register(payload) {
  return request('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function validateRegistrationToken(token, email) {
  const params = new URLSearchParams({ token });
  if (email) {
    params.append('email', email);
  }
  return request(`/api/auth/tokens/validate?${params.toString()}`);
}

export function generateRegistrationToken(email, token) {
  return request('/api/auth/tokens', {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({ email }),
  });
}

export function getCurrentUser(token) {
  return request('/api/auth/me', {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });
}
