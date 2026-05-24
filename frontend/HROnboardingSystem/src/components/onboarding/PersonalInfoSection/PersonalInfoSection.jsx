import { useDispatch, useSelector } from 'react-redux';
import { updatePersonalInfo } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './PersonalInfoSection.css';

export default function PersonalInfoSection({ errors = {} }) {
    const dispatch = useDispatch();
    const { FirstName, LastName, MiddleName, PreferedName } = useSelector(s => s.onboarding);

    const handle = field => e => dispatch(updatePersonalInfo({ field, value: e.target.value }));

    // function handle(field, e) {
    //     dispatch(
    //         updatePersonalInfo({
    //             field: field,
    //             value: e.target.value
    //         })
    //     );
    // }

    return (
        <section className="section-card">
            <h2 className="section-title">Personal Information</h2>
            <div className="section-grid">
                <FormField label="First Name" required error={errors.FirstName}>
                    <input value={FirstName} onChange={handle('FirstName')} placeholder="First Name" />
                </FormField>
                <FormField label="Last Name" required error={errors.LastName}>
                    <input value={LastName} onChange={handle('LastName')} placeholder="Last Name" />
                </FormField>
                <FormField label="Middle Name" error={errors.MiddleName}>
                    <input value={MiddleName} onChange={handle('MiddleName')} placeholder="Middle Name" />
                </FormField>
                <FormField label="Preferred Name" error={errors.PreferedName}>
                    <input value={PreferedName} onChange={handle('PreferedName')} placeholder="Preferred Name" />
                </FormField>
            </div>
        </section>
    );
}
