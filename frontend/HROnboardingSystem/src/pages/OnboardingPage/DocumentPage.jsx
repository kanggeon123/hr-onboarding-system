import { useState, useEffect } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { getDocuments, submitApplication } from '../../services/api';
import { addPersonalDocument, resetOnboarding } from '../../store/onboardingSlice/onboarding.slice';
import { setUser } from '../../store/userSlice/user.slice';
import { buildSubmitPayload } from '../../utils/buildSubmitPayload';
import DocumentCard from '../../components/documents/DocumentCard/DocumentCard';
import DocumentPreview from '../../components/documents/DocumentPreview/DocumentPreview';
import './DocumentPage.css';

export default function DocumentPage() {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const onboarding = useSelector(s => s.onboarding);
    const userId = useSelector(s => s.user.user?.userId);

    const [documents, setDocuments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [fetchError, setFetchError] = useState('');
    const [previewDoc, setPreviewDoc] = useState(null);
    const [uploadedTitles, setUploadedTitles] = useState(new Set());
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState('');

    useEffect(() => {
        getDocuments()
            .then(docs => setDocuments(docs))
            .catch(err => setFetchError(err.message))
            .finally(() => setLoading(false));
    }, []);

    function handleUpload(docTitle, uploadedDoc) {
        dispatch(addPersonalDocument(uploadedDoc));
        // for enable submit button
        setUploadedTitles(prev => new Set([...prev, docTitle]));
    }

    // whether submit
    const requiredDocs = documents.filter(d => d.isRequired === true);
    const allRequiredUploaded = requiredDocs.length > 0 &&
        requiredDocs.every(d => uploadedTitles.has(d.title));

    async function handleSubmit() {
        setSubmitting(true);
        setSubmitError('');
        try {
            const payload = { ...buildSubmitPayload(onboarding), UserID: userId };
            const result = await submitApplication(payload);
            const empId = result.data.EmployeeID;
            dispatch(setUser({ employeeId: empId }));
            dispatch(resetOnboarding());
            navigate(`/application/status/${empId}`);
        } catch (err) {
            setSubmitError(err.message);
            setSubmitting(false);
        }
    }

    return (
        <div className="document-page">
            <div className="document-header">
                <h1 className="document-heading">Required Documents</h1>
                <p className="document-subheading">
                    Download each document, sign it, then upload your signed copy. All required documents must be uploaded before submitting.
                </p>
            </div>

            {loading && <p className="document-loading">Loading documents...</p>}
            {fetchError && <p className="document-fetch-error">Error: {fetchError}</p>}

            {!loading && !fetchError && (
                <>
                    {documents.length === 0 ? (
                        <p className="document-empty">No documents to sign at this time.</p>
                    ) : (
                        documents.map(doc => (
                            <DocumentCard
                                key={doc.title}
                                doc={doc}
                                onUpload={handleUpload}
                                onPreview={setPreviewDoc}
                                isUploaded={uploadedTitles.has(doc.title)}
                            />
                        ))
                    )}

                    {requiredDocs.length > 0 && !allRequiredUploaded && (
                        <p className="document-notice">
                            Please upload all required documents before submitting.
                        </p>
                    )}

                    {submitError && <p className="document-submit-error">{submitError}</p>}

                    <div className="document-footer">
                        <button
                            type="button"
                            className="back-btn"
                            onClick={() => navigate('/onboarding')}
                        >
                            ← Back
                        </button>
                        <button
                            type="button"
                            className="submit-btn"
                            disabled={!allRequiredUploaded || submitting}
                            onClick={handleSubmit}
                        >
                            {submitting ? 'Submitting...' : 'Submit Application'}
                        </button>
                    </div>
                </>
            )}

            <DocumentPreview doc={previewDoc} onClose={() => setPreviewDoc(null)} />
        </div>
    );
}
