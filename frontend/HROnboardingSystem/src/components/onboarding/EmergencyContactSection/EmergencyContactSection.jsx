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
    const contacts = useSelector(s => s.onboarding.contact.filter(c => c.type === 'Emergency'));

    const handle = (index, field) => e =>
        dispatch(updateEmergencyContact({ index, field, value: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Emergency Contacts</h2>
            {errors.emergencyContact && (
                <p className="ec-error">{errors.emergencyContact}</p>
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
                        <FormField label="First Name" required error={errors[`EC_${i}_firstName`]}>
                            <input value={contact.firstName} onChange={handle(i, 'firstName')} placeholder="First Name" />
                        </FormField>
                        <FormField label="Last Name" required error={errors[`EC_${i}_lastName`]}>
                            <input value={contact.lastName} onChange={handle(i, 'lastName')} placeholder="Last Name" />
                        </FormField>
                        <FormField label="Cell Phone" required error={errors[`EC_${i}_cellPhone`]}>
                            <input value={contact.cellPhone} onChange={handle(i, 'cellPhone')} placeholder="(555) 000-0000" />
                        </FormField>
                        <FormField label="Alternate Phone" error={errors[`EC_${i}_alternatePhone`]}>
                            <input value={contact.alternatePhone} onChange={handle(i, 'alternatePhone')} placeholder="(555) 000-0000" />
                        </FormField>
                        <FormField label="Email" error={errors[`EC_${i}_email`]}>
                            <input type="email" value={contact.email} onChange={handle(i, 'email')} placeholder="Email" />
                        </FormField>
                        <FormField label="Relationship" required error={errors[`EC_${i}_relationship`]}>
                            <input value={contact.relationship} onChange={handle(i, 'relationship')} placeholder="e.g. Spouse, Parent" />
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
