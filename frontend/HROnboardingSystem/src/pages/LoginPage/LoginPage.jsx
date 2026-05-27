import { useEffect, useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { clearError, loginUser } from '../../store/userSlice/user.slice';
import { isHr } from '../../constants/auth';
import { fetchEmployee } from '../../store/employeeSlice/employee.slice';
import './LoginPage.scss';

const LoginPage = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const location = useLocation();
  const { loading, error, isAuthenticated, user } = useSelector((state) => state.user);
  const successMessage = location.state?.message;

  const [usernameOrEmail, setUsernameOrEmail] = useState('');
  const [password, setPassword] = useState('');

  useEffect(() => {
    if (isAuthenticated && user) {
      const redirectPath = isHr(user.roles) ? '/hr/home' : '/employee/personal-information';
      navigate(location.state?.from?.pathname || redirectPath, { replace: true });
    }
  }, [isAuthenticated, user, navigate, location.state]);

  useEffect(() => () => dispatch(clearError()), [dispatch]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    const result = await dispatch(loginUser({ usernameOrEmail, password }));
    if (loginUser.fulfilled.match(result)) {
      const roles = result.payload.roles;
      const userId = result.payload.userId;
      dispatch(fetchEmployee(userId));
      const path = isHr(roles) ? '/hr/home' : '/employee/personal-information';
      navigate(location.state?.from?.pathname || path, { replace: true });
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">BeaconFire HR Portal</p>
          <h1>Sign in</h1>
          <p className="auth-card__subtitle">Use your username or email to continue.</p>
        </div>

        {successMessage && (
          <p className="auth-card__notice auth-card__notice--success">{successMessage}</p>
        )}

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="auth-form__field">
            <span>Username or Email</span>
            <input
              type="text"
              value={usernameOrEmail}
              onChange={(e) => setUsernameOrEmail(e.target.value)}
              placeholder="hr_admin or you@company.com"
              required
              autoComplete="username"
            />
          </label>

          <label className="auth-form__field">
            <span>Password</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              required
              autoComplete="current-password"
            />
          </label>

          {error && <p className="auth-form__error">{error}</p>}

          <button type="submit" className="auth-form__submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <p className="auth-card__footer">
          New employee with a registration link?{' '}
          <Link to="/register">Create your account</Link>
        </p>
      </div>
    </div>
  );
};

export default LoginPage;
