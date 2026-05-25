import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { clearError, registerUser } from '../../store/userSlice/user.slice';
import { validateRegistrationToken } from '../../api/authApi';
import '../LoginPage/LoginPage.scss';

const RegisterPage = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { loading, error } = useSelector((state) => state.user);

  const tokenFromUrl = searchParams.get('token') || '';
  const emailFromUrl = searchParams.get('email') || '';

  const [token, setToken] = useState(tokenFromUrl);
  const [email, setEmail] = useState(emailFromUrl);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [tokenStatus, setTokenStatus] = useState({ loading: !!tokenFromUrl, valid: false, message: '' });
  const [localError, setLocalError] = useState('');

  useEffect(() => () => dispatch(clearError()), [dispatch]);

  useEffect(() => {
    if (!tokenFromUrl) {
      setTokenStatus({
        loading: false,
        valid: false,
        message: 'Registration requires a valid token link from HR.',
      });
      return;
    }

    const validate = async () => {
      try {
        const result = await validateRegistrationToken(tokenFromUrl, emailFromUrl || undefined);
        setTokenStatus({
          loading: false,
          valid: result.valid,
          message: result.message,
        });
        if (result.valid && result.email) {
          setEmail(result.email);
        }
      } catch (err) {
        setTokenStatus({
          loading: false,
          valid: false,
          message: err.message,
        });
      }
    };

    validate();
  }, [tokenFromUrl, emailFromUrl]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setLocalError('');

    if (password !== confirmPassword) {
      setLocalError('Passwords do not match.');
      return;
    }

    if (!tokenStatus.valid) {
      setLocalError('Registration token is invalid or expired.');
      return;
    }

    const result = await dispatch(
      registerUser({ token, username, email, password })
    );

    if (registerUser.fulfilled.match(result)) {
      // navigate('/login', {
      //   replace: true,
      //   state: { message: 'Account created. Please sign in and complete onboarding.' },
      // });
      navigate('/onboarding', { replace: true });
    }
  };

  const noticeClass = tokenStatus.loading
    ? 'auth-card__notice auth-card__notice--info'
    : tokenStatus.valid
      ? 'auth-card__notice auth-card__notice--success'
      : 'auth-card__notice auth-card__notice--error';

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">Employee Registration</p>
          <h1>Create account</h1>
          <p className="auth-card__subtitle">
            Complete registration using the link sent by HR.
          </p>
        </div>

        {!tokenStatus.loading && (
          <p className={noticeClass}>{tokenStatus.message}</p>
        )}

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="auth-form__field">
            <span>Registration Token</span>
            <input
              type="text"
              value={token}
              onChange={(e) => setToken(e.target.value)}
              placeholder="Paste token from email link"
              required
              readOnly={!!tokenFromUrl}
            />
          </label>

          <label className="auth-form__field">
            <span>Email</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@company.com"
              required
              readOnly={tokenStatus.valid}
            />
          </label>

          <label className="auth-form__field">
            <span>Username</span>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Choose a unique username"
              minLength={3}
              required
            />
          </label>

          <label className="auth-form__field">
            <span>Password</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="At least 8 characters"
              minLength={8}
              required
            />
          </label>

          <label className="auth-form__field">
            <span>Confirm Password</span>
            <input
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="Re-enter password"
              minLength={8}
              required
            />
          </label>

          {(localError || error) && (
            <p className="auth-form__error">{localError || error}</p>
          )}

          <button
            type="submit"
            className="auth-form__submit"
            disabled={loading || tokenStatus.loading || !tokenStatus.valid}
          >
            {loading ? 'Creating account...' : 'Create account'}
          </button>
        </form>

        <p className="auth-card__footer">
          Already registered? <Link to="/login">Sign in</Link>
        </p>
      </div>
    </div>
  );
};

export default RegisterPage;
