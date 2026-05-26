import React, { useState } from 'react';
import { useSelector } from 'react-redux';
import { hiringApi } from '../../services/hiringApi';

export default function TokenGenerator() {
  const [email, setEmail] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const userId = useSelector((state) => state.user.user?.userId);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    setResult(null);
    try {
      const data = await hiringApi.generateToken(email, userId);
      setResult(data);
      setEmail('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="hm-card">
      <div className="hm-section-header">
        <div>
          <h2>Registration Token</h2>
          <p>Enter a new hire's email to generate a 3-hour registration link and send the invitation.</p>
        </div>
      </div>

      <form className="hm-token-form" onSubmit={handleSubmit}>
        <input
          type="email"
          placeholder="new.hire@example.com"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <button type="submit" className="hm-btn send" disabled={loading}>
          {loading ? 'Sending…' : 'Generate & Send'}
        </button>
      </form>

      {error && <div className="hm-alert error">{error}</div>}

      {result && (
        <div className="hm-alert success">
          <strong>Invitation sent to {result.email}</strong>
          <div style={{ marginTop: 4, fontSize: 13 }}>
            Expires: {new Date(result.expiresAt).toLocaleString()}
          </div>
          {result.registrationLink && (
            <div className="hm-link-box">{result.registrationLink}</div>
          )}
        </div>
      )}
    </section>
  );
}
