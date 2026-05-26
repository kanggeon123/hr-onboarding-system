import { useState, useEffect, useRef } from "react";
import { useSelector } from "react-redux";
import { getVisaStatus, getEmployeeByUserId, uploadOPTDocument } from "../../../services/visaStatusService";


import './VisaStatusPage.scss';

const STATUS_STEP = {
    PENDING_I20: 0,
    REJECTED_I20: 0,
    PENDING_RECEIPT: 1,
    REJECTED_RECEIPT: 1,
    PENDING_EAD: 2,
    REJECTED_EAD: 2,
    PENDING_REVIEW: 2,
    APPROVED: 3,
};

const applicationSteps = [
    { label: "Step 1: I-983 & I-20", description: "Download the I-983 form, fill it out and submit to your school. Once your school issues a new I-20, upload it here. File max size is 10MB." },
    { label: "Step 2: OPT STEM Receipt", description: "Please upload your OPT STEM Receipt. File max size is 10MB." },
    { label: "Step 3: OPT STEM EAD", description: "Please upload your OPT STEM EAD. File max size is 10MB." },
];


const ApplicationSteps = () => {
    const [workflow, setWorkflow] = useState(null);
    const [uploading, setUploading] = useState(false);
    const { userId } = useSelector(state => state.user.user);
    const fileInputRef = useRef(null);


    useEffect(() => {
        getEmployeeByUserId(userId)
            .then(res => {
                const emp = res.data.Employee;
                return getVisaStatus(emp.ID);
            })
            .then(data => setWorkflow(data))
            .catch(() => {});
    }, [userId]);

    const currentStep = workflow ? STATUS_STEP[workflow.status] : -1;
    const isRejected = workflow?.status?.startsWith("REJECTED");

    const getStepStatus = (index) => {
        if (currentStep === 3) return "completed";
        if (index < currentStep) return "completed";
        if (index === currentStep) {
            if (workflow.status === "PENDING_REVIEW") return "pending";
            return isRejected ? "rejected" : "pending";
        }
        return "not-started";
    };

    const getStatusLabel = (status) => {
        switch (status) {
            case "completed": return "✓ Completed";
            case "pending": return "⏳ In Progress";
            case "rejected": return "✗ Rejected";
            default: return "Not Started";
        }
    };

    const handleDownloadI983 = () => {
        const a = document.createElement('a');
        a.href = '/forms/I-983.pdf';
        a.download = 'I-983.pdf';
        a.click();
    };

    const handleUpload = async (e) => {
        const file = e.target.files[0];
        if (!file) return;
        setUploading(true);
        try {
            await uploadOPTDocument(workflow.id, workflow.employeeId, file);
            const res = await getEmployeeByUserId(userId);
            const emp = res.data.Employee;
            const data = await getVisaStatus(emp.ID);
            setWorkflow(data);
        } finally {
            setUploading(false);
        }
    };

    return (
        <div className="application-steps">
            {applicationSteps.map((step, index) => {
                const stepStatus = getStepStatus(index);
                return (
                    <div key={index} className={`step-item step-${stepStatus}`}>
                        <div className="step-header">
                            <span className="step-label">{step.label}</span>
                            <span className={`step-status ${stepStatus}`}>
                                {getStatusLabel(stepStatus)}
                            </span>
                        </div>

                        {stepStatus === "pending" || stepStatus === "rejected" ? (
                            <div className="step-content">
                                {stepStatus === "rejected" && workflow.comment && (
                                    <div className="step-comment">
                                        <strong>HR Feedback:</strong> {workflow.comment}
                                    </div>
                                )}

                                <div className="description">{step.description}</div>

                                {index === 0 && (
                                    <div className="step-actions">
                                        <button onClick={handleDownloadI983}>Download I-983</button>
                                        
                                        <input
                                            type="file"
                                            ref={fileInputRef}
                                            style={{ display: 'none' }}
                                            onChange={handleUpload}
                                        />
                                        <button 
                                            onClick={() => fileInputRef.current.click()} 
                                            disabled={uploading}
                                        >
                                            {uploading ? 
                                                <>
                                                    <span className="spinner">⏳</span> Uploading...
                                                </> : 'Upload I-20'}
                                        </button>
                                    </div>
                                )}
                                {index === 1 && (
                                    <div className="step-actions">
                                        <input
                                            type="file"
                                            ref={fileInputRef}
                                            style={{ display: 'none' }}
                                            onChange={handleUpload}
                                        />
                                        <button 
                                            onClick={() => fileInputRef.current.click()} 
                                            disabled={uploading}
                                        >
                                            { uploading ? 
                                                <>
                                                    <span className="spinner">⏳</span> Uploading...
                                                </> : 'Upload Receipt'}
                                        </button>
                                    </div>
                                )}
                                {index === 2 && (
                                    <div className="step-actions">
                                        <input
                                            type="file"
                                            ref={fileInputRef}
                                            style={{ display: 'none' }}
                                            onChange={handleUpload}
                                        />
                                        <button onClick={() => fileInputRef.current.click()}>
                                            Upload EAD
                                        </button>
                                    </div>
                                )}

                                {workflow.status === "PENDING_REVIEW" && (
                                    <div className="step-message">Waiting for HR review...</div>
                                )}
                                {workflow.status === "APPROVED" && (
                                    <div className="step-message">Your application has been approved.</div>
                                )}
                            </div>
                        ) : null}
                    </div>
                );
            })}
        </div>
    );
};

const ApplicationFiles = () => {
    const { userId } = useSelector(state => state.user.user);
    const [previewDoc, setPreviewDoc] = useState(null);
    const [documents, setDocuments] = useState([]);

    useEffect(() => {
        getEmployeeByUserId(userId)
            .then(res => {
                const emp = res.data.Employee;
                const docs = emp.PersonalDocument || [];
                docs.sort((a, b) => new Date(b.CreateDate || b.createDate) - new Date(a.CreateDate || a.createDate));
                setDocuments(docs);
            })
            .catch(() => {});
    }, [userId]);

    return (
        <div className="application-files">
            <ul className="file-list">
                {documents.map((doc, index) => (
                    <li key={index} className="file-item" onClick={() => setPreviewDoc(doc)}>
                        <div className="file-row">
                            <span className="file-icon">📄</span>
                            <span className="file-title">{doc.Title || doc.title || 'Document'}</span>
                            <span className="file-date">{doc.CreateDate || doc.createDate || ''}</span>
                        </div>
                        {(doc.Comment || doc.comment) && (
                            <div className="file-comment">
                                <strong>Comment:</strong> {doc.Comment || doc.comment}
                            </div>
                        )}
                    </li>
                ))}
            </ul>

            {previewDoc && (
                <div className="preview-overlay" onClick={() => setPreviewDoc(null)}>
                    <div className="preview-modal" onClick={e => e.stopPropagation()}>
                        <div className="preview-header">
                            <span>{previewDoc.Title || previewDoc.title}</span>
                            <button onClick={() => setPreviewDoc(null)}>✕</button>
                        </div>
                        <object data={previewDoc.Path || previewDoc.path} type="application/pdf" className="preview-iframe" />
                        <div className="preview-footer">
                            <button onClick={() => {
                                const a = document.createElement('a');
                                a.href = previewDoc.Path || previewDoc.path;
                                a.download = (previewDoc.Title || previewDoc.title) + '.pdf';
                                a.click();
                            }}>Download</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

const VisaStatusPage = () => {
    const [activeTab, setActiveTab] = useState("steps");
    const user = useSelector(state => state.user.user);


    return (
        <div className="visa-status-page">
             <div className="header">
                <div className="title">Visa Status Management</div>
                <div className="buttons-container">
                    <button
                        className={`tab-btn ${activeTab === "steps" ? "active" : ""}`}
                        onClick={() => setActiveTab("steps")}
                    >
                        Application Steps
                    </button>
                    <button
                        className={`tab-btn ${activeTab === "files" ? "active" : ""}`}
                        onClick={() => setActiveTab("files")}
                    >
                        Documents List
                    </button>
                </div>
            </div>

            <hr />

            <div className="content">
                {activeTab === "steps" ? <ApplicationSteps /> : <ApplicationFiles />}
            </div>
        </div>
    )
}

export default VisaStatusPage;