import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getApplicationStatus } from '../../services/api';
import './ApplicationStatusPage.css';

import { PENDING, REJECTED, APPROVED } from '../../constants/applicationStatus';

export default function ApplicationStatusPage() {
    const { employeeId } = useParams();
    const navigate = useNavigate();
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        if (!employeeId) {
            setLoading(false);
            return;
        }
        getApplicationStatus(employeeId)
            .then(data => {
                if (data.Status === APPROVED) {
                    navigate('/employee/home');
                } else if (data.Status === REJECTED) {
                    navigate(`/application/${employeeId}/revise`);
                }
            })
            .catch(err => setError(err.message))
            .finally(() => setLoading(false));
    }, [employeeId, navigate]);

    if (loading) {
        return (
            <div className="status-page">
                <div className="status-card">
                    <p className="status-message">Loading your application status...</p>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="status-page">
                <div className="status-card">
                    <div className="status-icon" style={{ background: '#fee2e2', color: '#dc2626' }}>!</div>
                    <h1 className="status-title">Unable to Load Status</h1>
                    <p className="status-message">{error}</p>
                </div>
            </div>
        );
    }

    // Pending
    return (
        <div className="status-page">
            <div className="status-card">
                <h1 className="status-title">Application Submitted</h1>
                <p className="status-message">
                    Please wait for HR to review your application.
                </p>
            </div>
        </div>
    );
}
