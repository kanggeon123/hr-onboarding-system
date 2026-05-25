import { useDispatch, useSelector } from 'react-redux';
import { updatePersonalInfo } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import { GENDER_OPTIONS } from '../../../utils/constants';
import '../section.css';
import './IdentitySection.css';

export default function IdentitySection({ errors = {} }) {
    const dispatch = useDispatch();
    const { SSN, DOB, Gender } = useSelector(s => s.onboarding);

    const handle = field => e => dispatch(updatePersonalInfo({ field, value: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Identity</h2>
            <div className="section-grid">
                <FormField label="Social Security Number (SSN)" required error={errors.SSN}>
                    <input value={SSN} onChange={handle('SSN')} placeholder="XXX-XX-XXXX" />
                </FormField>
                <FormField label="Date of Birth" required error={errors.DOB}>
                    <input type="date" value={DOB} onChange={handle('DOB')} />
                </FormField>
                <FormField label="Gender" required error={errors.Gender}>
                    <select value={Gender} onChange={handle('Gender')}>
                        <option value="">Select gender</option>
                        {GENDER_OPTIONS.map(g => <option key={g} value={g}>{g}</option>)}
                    </select>
                </FormField>
            </div>
        </section>
    );
}
