import { useDispatch, useSelector } from 'react-redux';
import { updateAddress } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import { US_STATES } from '../../../utils/constants';
import '../section.css';
import './AddressSection.css';

export default function AddressSection({ errors = {} }) {
    const dispatch = useDispatch();
    const addr = useSelector(s => s.onboarding.address[0]);

    const handle = field => e => dispatch(updateAddress({ [field]: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Current Address</h2>
            <FormField label="Address Line 1" required error={errors.addressLine1}>
                <input value={addr.addressLine1} onChange={handle('addressLine1')} placeholder="Street address" />
            </FormField>
            <FormField label="Address Line 2" error={errors.addressLine2}>
                <input value={addr.addressLine2} onChange={handle('addressLine2')} placeholder="Apt, suite, etc." />
            </FormField>
            <div className="address-row">
                <FormField label="City" required error={errors.city}>
                    <input value={addr.city} onChange={handle('city')} placeholder="City" />
                </FormField>
                <FormField label="State" required error={errors.state}>
                    <select value={addr.state} onChange={handle('state')}>
                        <option value="">Select state</option>
                        {US_STATES.map(s => <option key={s} value={s}>{s}</option>)}
                    </select>
                </FormField>
                <FormField label="ZIP Code" required error={errors.zipCode}>
                    <input value={addr.zipCode} onChange={handle('zipCode')} placeholder="ZIP" />
                </FormField>
            </div>
        </section>
    );
}
