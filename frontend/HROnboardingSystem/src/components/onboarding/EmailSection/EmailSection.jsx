import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { updatePersonalInfo } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './EmailSection.css';

export default function EmailSection({ errors = {} }) {
    const dispatch = useDispatch();
    const userEmail = useSelector(s => s.user.user?.email);
    const email = useSelector(s => s.onboarding.Email);

    useEffect(() => {
        // Sync email from user to onboarding
        if (userEmail && !email) {
            dispatch(updatePersonalInfo({ field: 'Email', value: userEmail }));
        }
    }, [userEmail, email, dispatch]);

    return (
        <section className="section-card">
            <h2 className="section-title">Email Address</h2>
            <FormField label="Email" required error={errors.Email}>
                <input value={email || userEmail} disabled placeholder="Email address" />
            </FormField>
            <p className="email-note">Email is pre-filled from your account and cannot be changed.</p>
        </section>
    );
}
