import React from "react";

import { useState } from 'react';
import { hiringApi } from '../services/hiringApi.js';

export default function TokenGenerator() {
  const [email, setEmail] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    setResult(null);
    try {
      const data = await hiringApi.generateToken(email);
      setResult(data);
      setEmail('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="card">
      <h2>Registration Token Generation</h2>
      <p className="muted">Enter a new hire email. The backend creates a 3-hour token and logs the email message.</p>
      <form className="token-form" onSubmit={handleSubmit}>
        <input
          type="email"
          placeholder="new.hire@example.com"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          required
        />
        <button type="submit" disabled={loading}>{loading ? 'Sending...' : 'Generate Token and Send Email'}</button>
      </form>
      {error && <div className="alert error">{error}</div>}
      {result && (
        <div className="alert success">
          <strong>Token generated for {result.email}</strong>
          <div>Expires: {new Date(result.expiresAt).toLocaleString()}</div>
          <div className="link-box">{result.registrationLink}</div>
        </div>
      )}
    </section>
  );
}
