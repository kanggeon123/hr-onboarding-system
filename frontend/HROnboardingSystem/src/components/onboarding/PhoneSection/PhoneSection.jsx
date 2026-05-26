import { useDispatch, useSelector } from 'react-redux';
import { updatePersonalInfo } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './PhoneSection.css';

export default function PhoneSection({ errors = {} }) {
    const dispatch = useDispatch();
    const { cellPhone, alternatePhone } = useSelector(s => s.onboarding);

    const handle = field => e => dispatch(updatePersonalInfo({ field, value: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Phone Numbers</h2>
            <div className="section-grid">
                <FormField label="Cell Phone" required error={errors.cellPhone}>
                    <input value={cellPhone} onChange={handle('cellPhone')} placeholder="(111) 000-0000" />
                </FormField>
                <FormField label="Work Phone" error={errors.alternatePhone}>
                    <input value={alternatePhone} onChange={handle('alternatePhone')} placeholder="(111) 000-0000" />
                </FormField>
            </div>
        </section>
    );
}
