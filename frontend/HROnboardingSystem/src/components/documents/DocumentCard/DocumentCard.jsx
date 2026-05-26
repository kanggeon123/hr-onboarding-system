import { BASE_URL } from '../../../services/api';
import FileUpload from '../../common/FileUpload/FileUpload';
import './DocumentCard.css';

export default function DocumentCard({ doc, onUpload, onPreview, isUploaded }) {
    const docUrl = doc.path.startsWith('http') ? doc.path : `${BASE_URL}${doc.path}`;

    return (
        <div className={`doc-card ${isUploaded ? 'doc-card--uploaded' : ''}`}>
            <div className="doc-card__header">
                <div className="doc-card__title-row">
                    <h3 className="doc-card__title">{doc.title}</h3>
                    <span className={`doc-card__badge ${!!doc.isRequired ? 'doc-card__badge--required' : 'doc-card__badge--optional'}`}>
                        {!!doc.isRequired ? 'Required' : 'Optional'}
                    </span>
                </div>
                {doc.description && <p className="doc-card__desc">{doc.description}</p>}
            </div>

            <div className="doc-card__actions">
                <div className="doc-card__links">
                    <a className="doc-card__link" href={docUrl} download target="_blank" rel="noreferrer">
                        Download
                    </a>
                    <button
                        type="button"
                        className="doc-card__preview-btn"
                        onClick={() => onPreview(doc)}
                    >
                        Preview
                    </button>
                </div>
                <div className="doc-card__upload">
                    <span className="doc-card__upload-label">Upload signed copy:</span>
                    <FileUpload
                        label={isUploaded ? 'Replace' : 'Upload Signed Copy'}
                        title={doc.title}
                        onUploaded={result => onUpload(doc.title, result)}
                    />
                </div>
            </div>

            {isUploaded && (
                <div className="doc-card__status">✓ Signed copy uploaded</div>
            )}
        </div>
    );
}
