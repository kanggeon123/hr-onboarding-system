import { useDispatch, useSelector } from 'react-redux';
import { updatePersonalInfo } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './PersonalInfoSection.css';

export default function PersonalInfoSection({ errors = {} }) {
    const dispatch = useDispatch();
    const { firstName, lastName, middleName, preferredName } = useSelector(s => s.onboarding);

    const handle = field => e => dispatch(updatePersonalInfo({ field, value: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Personal Information</h2>
            <div className="section-grid">
                <FormField label="First Name" required error={errors.firstName}>
                    <input value={firstName} onChange={handle('firstName')} placeholder="First Name" />
                </FormField>
                <FormField label="Last Name" required error={errors.lastName}>
                    <input value={lastName} onChange={handle('lastName')} placeholder="Last Name" />
                </FormField>
                <FormField label="Middle Name" error={errors.middleName}>
                    <input value={middleName} onChange={handle('middleName')} placeholder="Middle Name" />
                </FormField>
                <FormField label="Preferred Name" error={errors.preferredName}>
                    <input value={preferredName} onChange={handle('preferredName')} placeholder="Preferred Name" />
                </FormField>
            </div>
        </section>
    );
}
