import { useState, useRef } from 'react';
import { useDispatch } from 'react-redux';
import { addPersonalDocument } from '../../../store/onboardingSlice/onboarding.slice';
import { uploadDocuments } from '../../../services/api';
import '../section.css';
import './AvatarSection.css';

const DEFAULT_AVATAR = `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Ccircle cx='50' cy='50' r='50' fill='%23e5e7eb'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%239ca3af'/%3E%3Cellipse cx='50' cy='85' rx='28' ry='20' fill='%239ca3af'/%3E%3C/svg%3E`;

export default function AvatarSection() {
    const dispatch = useDispatch();
    const [preview, setPreview] = useState(DEFAULT_AVATAR);
    const [uploading, setUploading] = useState(false);
    const [error, setError] = useState('');
    const inputRef = useRef(null);

    async function handleFile(e) {
        const file = e.target.files[0];
        if (!file) return;
        // temp image address
        setPreview(URL.createObjectURL(file));
        setUploading(true);
        setError('');
        try {
            const results = await uploadDocuments([file]);
            dispatch(addPersonalDocument({ Title: 'Avatar', Path: results[0].Path, CreateDate: results[0].CreateDate }));
        } catch (err) {
            setError(err.message);
        } finally {
            setUploading(false);
        }
    }

    return (
        <section className="section-card">
            <h2 className="section-title">Profile Photo</h2>
            <div className="avatar-section">
                <img className="avatar-preview" src={preview} alt="Profile" />
                <div className="avatar-controls">
                    <button
                        type="button"
                        className="avatar-btn"
                        onClick={() => inputRef.current.click()}
                        disabled={uploading}
                    >
                        {uploading ? 'Uploading...' : 'Upload Photo'}
                    </button>
                    <p className="avatar-hint">Optional. A default photo will be used if none is uploaded.</p>
                    {error && <span className="avatar-error">{error}</span>}
                </div>
                <input ref={inputRef} type="file" accept="image/*" className="avatar-input" onChange={handleFile} />
            </div>
        </section>
    );
}
