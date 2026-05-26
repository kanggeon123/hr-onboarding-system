import { BASE_URL } from '../../../services/api';
import './DocumentPreview.css';

export default function DocumentPreview({ doc, onClose }) {
    if (!doc) return null;
    const docUrl = doc.path.startsWith('http') ? doc.path : `${BASE_URL}${doc.path}`;

    // close when click outside the box
    function handleBackdrop(e) {
        if (e.target === e.currentTarget) onClose();
    }

    return (
        <div className="preview-overlay" onClick={handleBackdrop}>
            <div className="preview-modal">
                <div className="preview-modal__header">
                    <span className="preview-modal__title">{doc.title}</span>
                    <button className="preview-modal__close" onClick={onClose} type="button">✕</button>
                </div>
                <object
                    className="preview-modal__object"
                    data={docUrl}
                    type="application/pdf"
                    width="100%"
                    height="600"
                >
                    <p className="preview-modal__fallback">
                        Preview is not available in your browser.{' '}
                        <a href={docUrl} target="_blank" rel="noreferrer">Download instead</a>
                    </p>
                </object>
            </div>
        </div>
    );
}
