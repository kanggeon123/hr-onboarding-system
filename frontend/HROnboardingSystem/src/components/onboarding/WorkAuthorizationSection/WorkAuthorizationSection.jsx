import { useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import {
    setIsCitizenOrPR,
    setCitizenshipType,
    setVisaStatus,
    addPersonalDocument,
} from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import FileUpload from '../../common/FileUpload/FileUpload';
import { VISA_TYPES } from '../../../utils/constants';
import '../section.css';
import './WorkAuthorizationSection.css';

export default function WorkAuthorizationSection({ errors = {} }) {
    const dispatch = useDispatch();
    const { isCitizenOrPR, citizenshipType, VisaStatus } = useSelector(s => s.onboarding);
    const visa = VisaStatus[0];

    // dropdown selection
    const [dropdownSelection, setDropdownSelection] = useState(visa.VisaType || '');

    function handleCitizenChange(value) {
        dispatch(setIsCitizenOrPR(value));
        if (value) {
            dispatch(setVisaStatus({ VisaType: '', StartDate: '', EndDate: '' }));
            setDropdownSelection('');
        }
    }

    function handleCitizenshipType(type) {
        dispatch(setCitizenshipType(type));
        dispatch(setVisaStatus({ VisaType: type }));
    }

    function handleVisaDropdown(e) {
        const val = e.target.value;
        setDropdownSelection(val);
        if (val !== 'Other') {
            dispatch(setVisaStatus({ VisaType: val }));
        } else {
            dispatch(setVisaStatus({ VisaType: '' }));
        }
    }

    return (
        <section className="section-card">
            <h2 className="section-title">Work Authorization</h2>

            <FormField label="Are you a citizen or permanent resident of the U.S.?" required error={errors.isCitizenOrPR}>
                <div className="radio-group">
                    <label className="radio-label">
                        <input
                            type="radio"
                            name="citizen"
                            checked={isCitizenOrPR === true}
                            onChange={() => handleCitizenChange(true)}
                        />
                        Yes
                    </label>
                    <label className="radio-label">
                        <input
                            type="radio"
                            name="citizen"
                            checked={isCitizenOrPR === false}
                            onChange={() => handleCitizenChange(false)}
                        />
                        No
                    </label>
                </div>
            </FormField>

            {isCitizenOrPR === true && (
                <FormField label="Citizenship Type" required error={errors.citizenshipType}>
                    <div className="radio-group">
                        {['Green Card', 'Citizen'].map(type => (
                            <label key={type} className="radio-label">
                                <input
                                    type="radio"
                                    name="citizenshipType"
                                    checked={citizenshipType === type}
                                    onChange={() => handleCitizenshipType(type)}
                                />
                                {type}
                            </label>
                        ))}
                    </div>
                </FormField>
            )}

            {isCitizenOrPR === false && (
                <div className="visa-fields">
                    <FormField label="Work Authorization Type" required error={errors.VisaType}>
                        <select value={dropdownSelection} onChange={handleVisaDropdown}>
                            <option value="">Select type</option>
                            {VISA_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
                        </select>
                    </FormField>

                    {dropdownSelection === 'Other' && (
                        <FormField label="Specify Work Authorization" required>
                            <input
                                value={visa.VisaType}
                                onChange={e => dispatch(setVisaStatus({ VisaType: e.target.value }))}
                                placeholder="Describe your work authorization"
                            />
                        </FormField>
                    )}

                    <div className="section-grid">
                        <FormField label="Start Date" required error={errors.VisaStartDate}>
                            <input
                                type="date"
                                value={visa.StartDate}
                                onChange={e => dispatch(setVisaStatus({ StartDate: e.target.value }))}
                            />
                        </FormField>
                        <FormField
                            label={dropdownSelection === 'Other' ? 'Expiration Date' : 'End Date'}
                            required
                            error={errors.VisaEndDate}
                        >
                            <input
                                type="date"
                                value={visa.EndDate}
                                onChange={e => dispatch(setVisaStatus({ EndDate: e.target.value }))}
                            />
                        </FormField>
                    </div>

                    <FormField label="Upload Work Authorization Document" required error={errors.WorkAuthDoc}>
                        <FileUpload
                            label="Upload Document"
                            title="WorkAuthorizationDoc"
                            onUploaded={doc => dispatch(addPersonalDocument(doc))}
                            error={errors.WorkAuthDoc}
                        />
                    </FormField>
                </div>
            )}
        </section>
    );
}
