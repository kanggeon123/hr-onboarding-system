import { useDispatch, useSelector } from 'react-redux';
import {
    setHasDriverLicense,
    updatePersonalInfo,
    addPersonalDocument,
} from '../../../store/onboardingSlice/onboarding.slice';
import FormField from '../../common/FormField/FormField';
import FileUpload from '../../common/FileUpload/FileUpload';
import '../section.css';
import './DriverLicenseSection.css';

export default function DriverLicenseSection({ errors = {} }) {
    const dispatch = useDispatch();
    const { hasDriverLicense, DriverLicense, DriverLicenseExpiration } = useSelector(s => s.onboarding);

    return (
        <section className="section-card">
            <h2 className="section-title">Driver&apos;s License</h2>
            <label className="checkbox-label">
                <input
                    type="checkbox"
                    checked={hasDriverLicense}
                    onChange={e => dispatch(setHasDriverLicense(e.target.checked))}
                />
                I have a driver&apos;s license
            </label>

            {hasDriverLicense && (
                <div className="dl-fields">
                    <div className="section-grid">
                        <FormField label="License Number" required error={errors.DriverLicense}>
                            <input
                                value={DriverLicense}
                                onChange={e => dispatch(updatePersonalInfo({ field: 'DriverLicense', value: e.target.value }))}
                                placeholder="License number"
                            />
                        </FormField>
                        <FormField label="Expiration Date" required error={errors.DriverLicenseExpiration}>
                            <input
                                type="date"
                                value={DriverLicenseExpiration}
                                onChange={e => dispatch(updatePersonalInfo({ field: 'DriverLicenseExpiration', value: e.target.value }))}
                            />
                        </FormField>
                    </div>
                    <FormField label="Upload Driver's License Copy">
                        <FileUpload
                            label="Upload License"
                            title="DriverLicenseDoc"
                            onUploaded={doc => dispatch(addPersonalDocument(doc))}
                        />
                    </FormField>
                </div>
            )}
        </section>
    );
}
