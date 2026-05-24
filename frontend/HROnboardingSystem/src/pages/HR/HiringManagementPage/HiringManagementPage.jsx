import { useState } from 'react';
import { useSelector } from 'react-redux';
import { generateRegistrationToken } from '../../../api/authApi';
import '../../LoginPage/LoginPage.scss';

const HiringManagementPage = () => {
  const { token } = useSelector((state) => state.user);
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    setResult(null);

    try {
      const response = await generateRegistrationToken(email, token);
      setResult(response);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="hiring-page">
      <h1>Hiring Management</h1>
      <p>Generate a registration token and share the link with a new hire.</p>

      <form className="auth-form" onSubmit={handleSubmit}>
        <label className="auth-form__field">
          <span>New Hire Email</span>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="newhire@company.com"
            required
          />
        </label>

        {error && <p className="auth-form__error">{error}</p>}

        <button type="submit" className="auth-form__submit" disabled={loading}>
          {loading ? 'Generating...' : 'Generate Token and Send Email'}
        </button>
      </form>

      {result && (
        <div className="hiring-page__result">
          <p><strong>Token:</strong> {result.token}</p>
          <p><strong>Expires:</strong> {result.expirationDate}</p>
          <p><strong>Registration link:</strong>{' '}
            <a href={result.registrationLink} target="_blank" rel="noreferrer">
              {result.registrationLink}
            </a>
          </p>
          <p>{result.message}</p>
        </div>
      )}
    </div>
  );
};

export default HiringManagementPage;
