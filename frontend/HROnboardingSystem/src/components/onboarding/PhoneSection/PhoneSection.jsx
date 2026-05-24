import { useDispatch, useSelector } from 'react-redux';
import { updatePersonalInfo } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './PhoneSection.css';

export default function PhoneSection({ errors = {} }) {
    const dispatch = useDispatch();
    const { CellPhone, AlternatePhone } = useSelector(s => s.onboarding);

    const handle = field => e => dispatch(updatePersonalInfo({ field, value: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Phone Numbers</h2>
            <div className="section-grid">
                <FormField label="Cell Phone" required error={errors.CellPhone}>
                    <input value={CellPhone} onChange={handle('CellPhone')} placeholder="(111) 000-0000" />
                </FormField>
                <FormField label="Work Phone" error={errors.AlternatePhone}>
                    <input value={AlternatePhone} onChange={handle('AlternatePhone')} placeholder="(111) 000-0000" />
                </FormField>
            </div>
        </section>
    );
}
