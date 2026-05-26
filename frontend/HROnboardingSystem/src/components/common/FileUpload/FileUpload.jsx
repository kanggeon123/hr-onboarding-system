import { useState, useRef } from 'react';
import { uploadDocuments } from '../../../services/api';
import './FileUpload.css';

export default function FileUpload({ label, title, onUploaded, error }) {
    const [uploading, setUploading] = useState(false);
    const [uploaded, setUploaded] = useState(false);
    const [uploadError, setUploadError] = useState('');
    const inputRef = useRef(null);

    async function handleChange(e) {
        const file = e.target.files[0];
        if (!file) return;
        setUploading(true);
        setUploadError('');
        try {
            const results = await uploadDocuments([file]);
            const doc = results[0];
            setUploaded(true);
            onUploaded({ title: title || file.name, path: doc.path, createDate: doc.createDate });
        } catch (err) {
            setUploadError(err.message);
        } finally {
            setUploading(false);
        }
    }

    return (
        <div className="file-upload">
            <div className="file-upload__row">
                <button
                    type="button"
                    className="file-upload__btn"
                    onClick={() => inputRef.current.click()}
                    disabled={uploading}
                >
                    {uploading ? 'Uploading...' : uploaded ? 'Replace File' : label || 'Upload File'}
                </button>
                {uploaded && <span className="file-upload__ok">Uploaded</span>}
            </div>
            <input
                ref={inputRef}
                type="file"
                className="file-upload__input"
                onChange={handleChange}
            />
            {(uploadError || error) && (
                <span className="file-upload__error">{uploadError || error}</span>
            )}
        </div>
    );
}
