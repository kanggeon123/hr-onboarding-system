import { useDispatch, useSelector } from 'react-redux';
import { setReferenceContact } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './ReferenceSection.css';

export default function ReferenceSection({ errors = {} }) {
    const dispatch = useDispatch();
    const ref = useSelector(s => s.onboarding.contact.find(c => c.type === 'Reference')) || {};

    const handle = field => e => dispatch(setReferenceContact({ [field]: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Reference</h2>
            <p className="section-subtitle">Who recommended you to this position?</p>
            <div className="section-grid">
                <FormField label="First Name" error={errors.Ref_firstName}>
                    <input value={ref.firstName || ''} onChange={handle('firstName')} placeholder="First Name" />
                </FormField>
                <FormField label="Last Name" error={errors.Ref_lastName}>
                    <input value={ref.lastName || ''} onChange={handle('lastName')} placeholder="Last Name" />
                </FormField>
                <FormField label="Cell Phone" error={errors.Ref_cellPhone}>
                    <input value={ref.cellPhone || ''} onChange={handle('cellPhone')} placeholder="(555) 000-0000" />
                </FormField>
                <FormField label="Alternate Phone" error={errors.Ref_alternatePhone}>
                    <input value={ref.alternatePhone || ''} onChange={handle('alternatePhone')} placeholder="(555) 000-0000" />
                </FormField>
                <FormField label="Email" error={errors.Ref_email}>
                    <input type="email" value={ref.email || ''} onChange={handle('email')} placeholder="Email" />
                </FormField>
                <FormField label="Relationship" error={errors.Ref_relationship}>
                    <input value={ref.relationship || ''} onChange={handle('relationship')} placeholder="e.g. Former Manager" />
                </FormField>
            </div>
        </section>
    );
}
