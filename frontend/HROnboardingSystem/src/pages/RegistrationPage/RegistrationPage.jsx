import { useEffect, useRef, useState } from 'react';
import { useLocation } from 'react-router-dom';
import FormField from '../../components/common/FormField/FormField';
import { validateToken, registerUser } from '../../services/api';
import './RegistrationPage.css';

const EMAIL_REGEX = /.+@.+\..+/;

function RegistrationPage() {
    const location = useLocation();
    const tokenRef = useRef('');

    const [validating, setValidating] = useState(true);
    const [tokenValid, setTokenValid] = useState(null);
    const [form, setForm] = useState({ username: '', email: '', password: '' });
    const [errors, setErrors] = useState({});
    const [submitting, setSubmitting] = useState(false);
    const [success, setSuccess] = useState(false);
    const [apiError, setApiError] = useState('');

    // extract token
    useEffect(() => {
        const token = new URLSearchParams(location.search).get('token');
        if (!token) {
            setTokenValid(false);
            setValidating(false);
            return;
        }
        tokenRef.current = token;
        validateToken(token)
            .then(res => setTokenValid(res.data.valid))
            .catch(() => setTokenValid(false))
            .finally(() => setValidating(false));
    }, [location.search]);

    function handleChange(e) {
        const { name, value } = e.target;
        setForm(prev => ({ ...prev, [name]: value }));
        
        if (errors[name]) {
            setErrors(prev => ({ ...prev, [name]: '' }));
        }
    }

    function validate() {
        const newErrors = {};
        if (!form.username.trim()) {
            newErrors.username = 'Username is required.';
        }
        if (!form.email.trim()) {
            newErrors.email = 'Email is required.';
        } else if (!EMAIL_REGEX.test(form.email)) {
            newErrors.email = 'Please enter a valid email address.';
        }
        if (!form.password) {
            newErrors.password = 'Password is required.';
        } else if (form.password.length < 6) {
            newErrors.password = 'Password must be at least 6 characters.';
        }
        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    }

    async function handleSubmit(e) {
        // avoid flush after submit
        e.preventDefault();
        if (!validate()) return;
        setSubmitting(true);
        setApiError('');
        try {
            await registerUser({ ...form, token: tokenRef.current });
            setSuccess(true);
        } catch (err) {
            setApiError(err.message || 'Registration failed. Please try again.');
        } finally {
            setSubmitting(false);
        }
    }

    if (validating) {
        return (
            <div className="reg-container">
                <p className="reg-loading">Validating your registration link</p>
            </div>
        );
    }

    if (tokenValid === false) {
        return (
            <div className="reg-container">
                <h1 className="reg-title">Registration</h1>
                <div className="reg-invalid">
                    <span className="reg-invalid-icon">⚠</span>
                    The registration token is invalid.
                </div>
            </div>
        );
    }

    if (success) {
        return (
            <div className="reg-container">
                <h1 className="reg-title">Registration</h1>
                <div className="reg-success">
                    <span className="reg-success-icon">✓</span>
                    Registration successful. You can now log in.
                </div>
            </div>
        );
    }

    return (
        <div className="reg-container">
            <h1 className="reg-title">Create Your Account</h1>
            <form className="reg-form" onSubmit={handleSubmit} noValidate>
                <FormField label="Username" required error={errors.username}>
                    <input
                        type="text"
                        name="username"
                        value={form.username}
                        onChange={handleChange}
                        placeholder="Enter your username"
                        autoComplete="username"
                    />
                </FormField>

                <FormField label="Email" required error={errors.email}>
                    <input
                        type="email"
                        name="email"
                        value={form.email}
                        onChange={handleChange}
                        placeholder="Enter your email"
                        autoComplete="email"
                    />
                </FormField>

                <FormField label="Password" required error={errors.password}>
                    <input
                        type="password"
                        name="password"
                        value={form.password}
                        onChange={handleChange}
                        placeholder="At least 6 characters"
                        autoComplete="new-password"
                    />
                </FormField>

                {apiError && <p className="reg-api-error">{apiError}</p>}

                <button
                    type="submit"
                    className="reg-submit-btn"
                    disabled={submitting}
                >
                    {submitting ? 'Registering…' : 'Register'}
                </button>
            </form>
        </div>
    );
}

export default RegistrationPage;
