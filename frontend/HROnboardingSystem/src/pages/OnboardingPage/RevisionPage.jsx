import { useState, useEffect } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { useNavigate, useParams } from 'react-router-dom';
import { loadOnboarding, addEmergencyContact } from '../../store/onboardingSlice/onboarding.slice';
import { validateOnboarding } from '../../utils/validateOnboarding';
import { buildSubmitPayload } from '../../utils/buildSubmitPayload';
import { getEmployee, getApplicationStatus, reviseApplication } from '../../services/api';

import PersonalInfoSection from '../../components/onboarding/PersonalInfoSection/PersonalInfoSection';
import AvatarSection from '../../components/onboarding/AvatarSection/AvatarSection';
import AddressSection from '../../components/onboarding/AddressSection/AddressSection';
import PhoneSection from '../../components/onboarding/PhoneSection/PhoneSection';
import EmailSection from '../../components/onboarding/EmailSection/EmailSection';
import IdentitySection from '../../components/onboarding/IdentitySection/IdentitySection';
import WorkAuthorizationSection from '../../components/onboarding/WorkAuthorizationSection/WorkAuthorizationSection';
import DriverLicenseSection from '../../components/onboarding/DriverLicenseSection/DriverLicenseSection';
import ReferenceSection from '../../components/onboarding/ReferenceSection/ReferenceSection';
import EmergencyContactSection from '../../components/onboarding/EmergencyContactSection/EmergencyContactSection';

import './OnboardingPage.css';

import {PENDING, REJECTED, APPROVED} from '../../constants/applicationStatus'

export default function RevisionPage() {
    const { employeeId } = useParams();
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const onboarding = useSelector(s => s.onboarding);
    const userId = useSelector(s => s.user.user?.userId);

    const [errors, setErrors] = useState({});
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState('');
    const [comment, setComment] = useState('');
    const [pageLoading, setPageLoading] = useState(true);
    const [loadError, setLoadError] = useState('');
    const [isRejected, setIsRejected] = useState(false);

    useEffect(() => {
        if (!employeeId) { setPageLoading(false); return; }

        Promise.all([
            getEmployee(employeeId),
            getApplicationStatus(employeeId).catch(() => null),
        ])
            .then(([emp, status]) => {
                dispatch(loadOnboarding(emp));
                if (status?.status === REJECTED) {
                    setIsRejected(true);
                    if (status.comment) setComment(status.comment);
                }
                // Redux not updated yet, get from emp directly
                const hasEmergency = emp.contact?.some(c => c.type === 'Emergency');
                if (!hasEmergency) dispatch(addEmergencyContact());
            })
            .catch(err => setLoadError(err.message))
            .finally(() => setPageLoading(false));
    }, [employeeId]);

    async function handleSubmitRevision() {
        const validationErrors = validateOnboarding(onboarding);
        if (Object.keys(validationErrors).length > 0) {
            setErrors(validationErrors);
            const firstErrorEl = document.querySelector('.form-field__error');
            if (firstErrorEl) {
                firstErrorEl.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
            return;
        }

        setSubmitting(true);
        setSubmitError('');
        try {
            const payload = { ...buildSubmitPayload(onboarding), UserID: userId };
            await reviseApplication(employeeId, payload);
            navigate(`/application/status/${employeeId}`);
        } catch (err) {
            setSubmitError(err.message);
            setSubmitting(false);
        }
    }

    if (pageLoading) {
        return (
            <div className="onboarding-page">
                <p style={{ textAlign: 'center', padding: '60px 0', color: '#6b7280' }}>
                    Loading your application...
                </p>
            </div>
        );
    }

    if (loadError) {
        return (
            <div className="onboarding-page">
                <p style={{ textAlign: 'center', padding: '60px 0', color: '#dc2626' }}>
                    Failed to load application: {loadError}
                </p>
            </div>
        );
    }

    return (
        <div className="onboarding-page">
            <div className="onboarding-header">
                <h1 className="onboarding-heading">Revise Your Application</h1>
                <p className="onboarding-subheading">
                    Please correct the information below and resubmit. Fields marked with * are required.
                </p>
            </div>

            {isRejected && comment && (
                <div className="revision-comment-banner revision-comment-banner--rejected">
                    <strong>⚠ Application Rejected — HR Feedback: </strong>{comment}
                </div>
            )}

            <PersonalInfoSection errors={errors} />
            <AvatarSection />
            <AddressSection errors={errors} />
            <PhoneSection errors={errors} />
            <EmailSection errors={errors} />
            <IdentitySection errors={errors} />
            <WorkAuthorizationSection errors={errors} />
            <DriverLicenseSection errors={errors} />
            <ReferenceSection errors={errors} />
            <EmergencyContactSection errors={errors} />

            {submitError && (
                <p className="document-submit-error">{submitError}</p>
            )}

            <div className="onboarding-footer">
                <button
                    className="continue-btn"
                    type="button"
                    disabled={submitting}
                    onClick={handleSubmitRevision}
                >
                    {submitting ? 'Submitting...' : 'Submit Revision'}
                </button>
            </div>
        </div>
    );
}
