import { useDispatch, useSelector } from 'react-redux';
import { updateAddress } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import { US_STATES } from '../../../utils/constants';
import '../section.css';
import './AddressSection.css';

export default function AddressSection({ errors = {} }) {
    const dispatch = useDispatch();
    const addr = useSelector(s => s.onboarding.Address[0]);

    const handle = field => e => dispatch(updateAddress({ [field]: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Current Address</h2>
            <FormField label="Address Line 1" required error={errors.AddressLine1}>
                <input value={addr.AddressLine1} onChange={handle('AddressLine1')} placeholder="Street address" />
            </FormField>
            <FormField label="Address Line 2" error={errors.AddressLine2}>
                <input value={addr.AddressLine2} onChange={handle('AddressLine2')} placeholder="Apt, suite, etc." />
            </FormField>
            <div className="address-row">
                <FormField label="City" required error={errors.City}>
                    <input value={addr.City} onChange={handle('City')} placeholder="City" />
                </FormField>
                <FormField label="State" required error={errors.State}>
                    <select value={addr.State} onChange={handle('State')}>
                        <option value="">Select state</option>
                        {US_STATES.map(s => <option key={s} value={s}>{s}</option>)}
                    </select>
                </FormField>
                <FormField label="ZIP Code" required error={errors.ZipCode}>
                    <input value={addr.ZipCode} onChange={handle('ZipCode')} placeholder="ZIP" />
                </FormField>
            </div>
        </section>
    );
}
