import React, { useState, useEffect } from 'react';
import { getAllVisaStatuses, updateApplicationStatus } from '../../../services/api';
import './VisaStatusPage.scss';

const VisaStatusPage = () => {
    const [statuses, setStatuses] = useState([]);
    const [rejectingId, setRejectingId] = useState(null);
    const [comment, setComment] = useState('');
    const [expandedDocs, setExpandedDocs] = useState(null);

    useEffect(() => {
        loadData();
    }, []);

    const loadData = () => {
        getAllVisaStatuses()
            .then(data => {
                const list = Array.isArray(data) ? data : [];
                list.forEach(app => {
                    if (app.documents) {
                        app.documents.sort((a, b) => new Date(b.createDate) - new Date(a.createDate));
                    }
                });
                setStatuses(list);
            })
            .catch(() => setStatuses([]));
    };

    const handleApprove = (applicationId) => {
        updateApplicationStatus(applicationId, 'APPROVED')
            .then(() => loadData())
            .catch(err => alert('Approve failed: ' + err.message));
    };

    const getRejectStatus = (currentStatus) => {
        switch (currentStatus) {
            case 'PENDING_I20': return 'REJECTED_I20';
            case 'PENDING_RECEIPT': return 'REJECTED_RECEIPT';
            case 'PENDING_EAD': return 'REJECTED_EAD';
            case 'PENDING_REVIEW': return 'REJECTED_EAD';
            default: return 'REJECTED_I20';
        }
    };
    
    const handleReject = (applicationId, currentStatus) => {
        const rejectStatus = getRejectStatus(currentStatus);
        updateApplicationStatus(applicationId, rejectStatus, comment || undefined)
            .then(() => {
                setRejectingId(null);
                setComment('');
                loadData();
            })
            .catch(err => alert('Reject failed: ' + err.message));
    };

    return (
        <div className="visa-status-page">
            <div className="header">
                <div className="title">Visa Status Management</div>
            </div>

            <hr />

            <div className="content">
                <table>
                    <thead>
                        <tr>
                            <th>Name</th>
                            <th>Work Authorization</th>
                            <th>Expiration Date</th>
                            <th>Days Left</th>
                            <th>Status</th>
                            <th>Action</th>
                            <th>Documents</th>
                        </tr>
                    </thead>
                    <tbody>
                        {statuses.map(app => (
                            <React.Fragment key={app.employeeId}>
                                <tr>
                                    <td>{app.name || 'N/A'}</td>
                                    <td>{app.workAuthorization || 'N/A'}</td>
                                    <td>{app.expirationDate || 'N/A'}</td>
                                    <td className={app.daysLeft != null && app.daysLeft < 30 ? 'days-warning' : ''}>
                                        {app.daysLeft != null ? app.daysLeft : 'N/A'}
                                    </td>
                                    <td>{app.applicationStatus}</td>
                                    <td className="action-cell">
                                        {app.action === 'APPROVE_OR_REJECT' && (
                                            <>
                                                <button className="btn-approve" onClick={() => handleApprove(app.applicationId)}>Approve</button>
                                                <button className="btn-reject" onClick={() => setRejectingId(app.applicationId)}>Reject</button>
                                            </>
                                        )}
                                        {app.action === 'REJECT' && (
                                            <button className="btn-reject" onClick={() => setRejectingId(app.applicationId)}>Reject</button>
                                        )}
                                        {app.action === 'NONE' && <span className="no-action">N/A</span>}
                                    </td>
                                    <td>
                                        <button
                                            className="btn-docs"
                                            title="view"
                                            onClick={() => setExpandedDocs(expandedDocs === app.applicationId ? null : app.applicationId)}
                                        >
                                            📄
                                        </button>
                                    </td>
                                </tr>

                                {rejectingId === app.applicationId && (
                                    <tr key={`reject-${app.applicationId}`} className="reject-row">
                                        <td colSpan="7">
                                            <div className="reject-panel">
                                                <textarea
                                                    placeholder="Add comment (optional)..."
                                                    value={comment}
                                                    onChange={e => setComment(e.target.value)}
                                                />
                                                <div className="reject-actions">
                                                <button className="btn-confirm-reject" onClick={() => handleReject(app.applicationId, app.applicationStatus)}>Confirm Reject</button>
                                                    <button className="btn-cancel" onClick={() => { setRejectingId(null); setComment(''); }}>Cancel</button>
                                                </div>
                                            </div>
                                        </td>
                                    </tr>
                                )}

                                {expandedDocs === app.applicationId && (
                                    <tr key={`docs-${app.applicationId}`} className="docs-row">
                                        <td colSpan="7">
                                            <div className="docs-panel">
                                                {app.documents && app.documents.length > 0 ? (
                                                    <ul>
                                                        {app.documents.map((doc, i) => (
                                                            <li key={i}>
                                                                <a href={doc.path} target="_blank" rel="noreferrer">{doc.title || 'Document'}</a>
                                                                {doc.comment && <span className="doc-comment">— {doc.comment}</span>}
                                                                {doc.createDate && <span className="doc-date">{doc.createDate}</span>}
                                                            </li>
                                                        ))}
                                                    </ul>
                                                ) : (
                                                    <p>No documents uploaded.</p>
                                                )}
                                            </div>
                                        </td>
                                    </tr>
                                )}
                            </React.Fragment>   
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default VisaStatusPage;