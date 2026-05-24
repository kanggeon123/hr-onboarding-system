import { useDispatch, useSelector } from 'react-redux';
import {
    addEmergencyContact,
    updateEmergencyContact,
    removeEmergencyContact,
} from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './EmergencyContactSection.css';

export default function EmergencyContactSection({ errors = {} }) {
    const dispatch = useDispatch();
    const contacts = useSelector(s => s.onboarding.Contact.filter(c => c.Type === 'Emergency'));

    const handle = (index, field) => e =>
        dispatch(updateEmergencyContact({ index, field, value: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Emergency Contacts</h2>
            {errors.EmergencyContact && (
                <p className="ec-error">{errors.EmergencyContact}</p>
            )}
            {contacts.map((contact, i) => (
                <div key={i} className="ec-card">
                    <div className="ec-card-header">
                        <span className="ec-card-label">Contact {i + 1}</span>
                        {contacts.length > 1 && (
                            <button
                                type="button"
                                className="ec-remove-btn"
                                onClick={() => dispatch(removeEmergencyContact(i))}
                            >
                                Remove
                            </button>
                        )}
                    </div>
                    <div className="section-grid">
                        <FormField label="First Name" required error={errors[`EC_${i}_FirstName`]}>
                            <input value={contact.FirstName} onChange={handle(i, 'FirstName')} placeholder="First Name" />
                        </FormField>
                        <FormField label="Last Name" required error={errors[`EC_${i}_LastName`]}>
                            <input value={contact.LastName} onChange={handle(i, 'LastName')} placeholder="Last Name" />
                        </FormField>
                        <FormField label="Middle Name" error={errors[`EC_${i}_MiddleName`]}>
                            <input value={contact.MiddleName} onChange={handle(i, 'MiddleName')} placeholder="Middle Name" />
                        </FormField>
                        <FormField label="Phone" required error={errors[`EC_${i}_CellPhone`]}>
                            <input value={contact.CellPhone} onChange={handle(i, 'CellPhone')} placeholder="(555) 000-0000" />
                        </FormField>
                        <FormField label="Email" error={errors[`EC_${i}_Email`]}>
                            <input type="email" value={contact.Email} onChange={handle(i, 'Email')} placeholder="Email" />
                        </FormField>
                        <FormField label="Relationship" required error={errors[`EC_${i}_Relationship`]}>
                            <input value={contact.Relationship} onChange={handle(i, 'Relationship')} placeholder="e.g. Spouse, Parent" />
                        </FormField>
                    </div>
                </div>
            ))}
            <button
                type="button"
                className="ec-add-btn"
                onClick={() => dispatch(addEmergencyContact())}
            >
                + Add Emergency Contact
            </button>
        </section>
    );
}
