import { useDispatch, useSelector } from 'react-redux';
import { setReferenceContact } from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import '../section.css';
import './ReferenceSection.css';

export default function ReferenceSection({ errors = {} }) {
    const dispatch = useDispatch();
    const ref = useSelector(s => s.onboarding.Contact.find(c => c.Type === 'Reference')) || {};

    const handle = field => e => dispatch(setReferenceContact({ [field]: e.target.value }));

    return (
        <section className="section-card">
            <h2 className="section-title">Reference</h2>
            <p className="section-subtitle">Who recommended you to this position?</p>
            <div className="section-grid">
                <FormField label="First Name" error={errors.Ref_FirstName}>
                    <input value={ref.FirstName || ''} onChange={handle('FirstName')} placeholder="First Name" />
                </FormField>
                <FormField label="Last Name" error={errors.Ref_LastName}>
                    <input value={ref.LastName || ''} onChange={handle('LastName')} placeholder="Last Name" />
                </FormField>
                <FormField label="Middle Name" error={errors.Ref_MiddleName}>
                    <input value={ref.MiddleName || ''} onChange={handle('MiddleName')} placeholder="Middle Name" />
                </FormField>
                <FormField label="Phone" error={errors.Ref_CellPhone}>
                    <input value={ref.CellPhone || ''} onChange={handle('CellPhone')} placeholder="(555) 000-0000" />
                </FormField>
                <FormField label="Email" error={errors.Ref_Email}>
                    <input type="email" value={ref.Email || ''} onChange={handle('Email')} placeholder="Email" />
                </FormField>
                <FormField label="Relationship" error={errors.Ref_Relationship}>
                    <input value={ref.Relationship || ''} onChange={handle('Relationship')} placeholder="e.g. Former Manager" />
                </FormField>
            </div>
        </section>
    );
}
