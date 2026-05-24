import { BASE_URL } from '../../../services/api';
import FileUpload from '../../common/FileUpload/FileUpload';
import './DocumentCard.css';

export default function DocumentCard({ doc, onUpload, onPreview, isUploaded }) {
    const docUrl = doc.Path.startsWith('http') ? doc.Path : `${BASE_URL}${doc.Path}`;

    return (
        <div className={`doc-card ${isUploaded ? 'doc-card--uploaded' : ''}`}>
            <div className="doc-card__header">
                <div className="doc-card__title-row">
                    <h3 className="doc-card__title">{doc.Title}</h3>
                    <span className={`doc-card__badge ${doc.isRequired === 1 ? 'doc-card__badge--required' : 'doc-card__badge--optional'}`}>
                        {doc.isRequired === 1 ? 'Required' : 'Optional'}
                    </span>
                </div>
                {doc.Description && <p className="doc-card__desc">{doc.Description}</p>}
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
                        title={doc.Title}
                        onUploaded={result => onUpload(doc.Title, result)}
                    />
                </div>
            </div>

            {isUploaded && (
                <div className="doc-card__status">✓ Signed copy uploaded</div>
            )}
        </div>
    );
}
