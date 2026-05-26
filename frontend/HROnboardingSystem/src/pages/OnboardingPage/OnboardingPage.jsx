import { useState, useEffect } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { validateOnboarding } from '../../utils/validateOnboarding';
import { updatePersonalInfo } from '../../store/onboardingSlice/onboarding.slice';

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

export default function OnboardingPage() {
    const navigate = useNavigate();
    const dispatch = useDispatch();
    const onboarding = useSelector(s => s.onboarding);
    const userId = useSelector(s => s.user.user?.userId);
    const [errors, setErrors] = useState({});

    // Seed userId into the onboarding form on mount
    useEffect(() => {
        if (userId) {
            dispatch(updatePersonalInfo({ field: 'userId', value: userId }));
        }
    }, [userId, dispatch]);

    function handleContinue() {
        const validationErrors = validateOnboarding(onboarding);
        if (Object.keys(validationErrors).length > 0) {
            setErrors(validationErrors);
            // find the first error and scroll to (FormField)
            const firstErrorEl = document.querySelector('.form-field__error');
            if (firstErrorEl) {
                firstErrorEl.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
            return;
        }
        navigate('/onboarding/documents');
    }

    return (
        <div className="onboarding-page">
            <div className="onboarding-header">
                <h1 className="onboarding-heading">Onboarding Application</h1>
                <p className="onboarding-subheading">Please complete all required fields marked with *</p>
            </div>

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

            <div className="onboarding-footer">
                <button className="continue-btn" type="button" onClick={handleContinue}>
                    Continue
                </button>
            </div>
        </div>
    );
}
