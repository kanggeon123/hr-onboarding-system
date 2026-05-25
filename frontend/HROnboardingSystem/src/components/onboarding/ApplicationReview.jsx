import React from "react";

import { useState } from 'react';
import { hiringApi } from '../services/hiringApi.js';

function ReadOnlyField({ label, value }) {
  return (
    <div className="field">
      <span>{label}</span>
      <strong>{value || '—'}</strong>
    </div>
  );
}

export default function ApplicationReview({ application, onUpdated }) {
  const [appComment, setAppComment] = useState(application?.hrComment || '');
  const [rejectComment, setRejectComment] = useState('');
  const [documentComments, setDocumentComments] = useState({});
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  if (!application) {
    return <section className="card placeholder">Select an application to review.</section>;
  }

  async function saveAppComment() {
    setError('');
    setMessage('');
    try {
      const updated = await hiringApi.addApplicationComment(application.id, appComment);
      onUpdated(updated);
      setMessage('Application comment saved.');
    } catch (err) {
      setError(err.message);
    }
  }

  async function saveDocumentComment(documentId) {
    setError('');
    setMessage('');
    try {
      const comment = documentComments[documentId] ?? application.documents.find((doc) => doc.id === documentId)?.hrComment ?? '';
      const updated = await hiringApi.addDocumentComment(application.id, documentId, comment);
      onUpdated(updated);
      setMessage('Document comment saved.');
    } catch (err) {
      setError(err.message);
    }
  }

  async function approve() {
    setError('');
    setMessage('');
    try {
      const decision = await hiringApi.approve(application.id);
      setMessage(decision.message);
      onUpdated({ ...application, status: decision.status, lastModificationDate: new Date().toISOString() });
    } catch (err) {
      setError(err.message);
    }
  }

  async function reject() {
    setError('');
    setMessage('');
    try {
      const decision = await hiringApi.reject(application.id, rejectComment || appComment);
      setMessage(decision.message);
      onUpdated({ ...application, status: decision.status, hrComment: rejectComment || appComment, lastModificationDate: new Date().toISOString() });
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="card review-card">
      <div className="section-header">
        <div>
          <h2>Application Review</h2>
          <p className="muted">All form fields are read-only for HR review.</p>
        </div>
        <span className={`status ${application.status.toLowerCase()}`}>{application.status}</span>
      </div>

      {error && <div className="alert error">{error}</div>}
      {message && <div className="alert success">{message}</div>}

      <div className="grid two">
        <ReadOnlyField label="Legal Name" value={application.legalFullName} />
        <ReadOnlyField label="Preferred Name" value={application.preferredName} />
        <ReadOnlyField label="Email" value={application.email} />
        <ReadOnlyField label="Cell Phone" value={application.cellPhone} />
        <ReadOnlyField label="Work Phone" value={application.workPhone} />
        <ReadOnlyField label="SSN Last Four" value={application.ssnLastFour} />
        <ReadOnlyField label="Date of Birth" value={application.dateOfBirth} />
        <ReadOnlyField label="Gender" value={application.gender} />
        <ReadOnlyField label="Work Authorization" value={application.workAuthorization} />
        <ReadOnlyField label="Authorization Dates" value={`${application.authorizationStartDate || '—'} to ${application.authorizationEndDate || '—'}`} />
        <ReadOnlyField label="Current Address" value={application.currentAddress} />
        <ReadOnlyField label="Application Type" value={application.applicationType} />
      </div>

      <div className="comment-box">
        <label>Comment for entire application</label>
        <textarea value={appComment} onChange={(event) => setAppComment(event.target.value)} placeholder="Add HR review comments..." />
        <button className="secondary" onClick={saveAppComment}>Save Application Comment</button>
      </div>

      <h3>Supporting Documentation</h3>
      <div className="documents">
        {application.documents.map((doc) => {
          const currentValue = documentComments[doc.id] ?? doc.hrComment ?? '';
          return (
            <div className="document-card" key={doc.id}>
              <div>
                <strong>{doc.title}</strong>
                {doc.required && <span className="required">Required</span>}
                <div className="muted small">Uploaded: {new Date(doc.createdAt).toLocaleString()}</div>
                <a href={doc.path} target="_blank" rel="noreferrer">Preview document</a>
              </div>
              <textarea
                value={currentValue}
                onChange={(event) => setDocumentComments((prev) => ({ ...prev, [doc.id]: event.target.value }))}
                placeholder="Comment on this document..."
              />
              <button className="secondary" onClick={() => saveDocumentComment(doc.id)}>Save Document Comment</button>
            </div>
          );
        })}
      </div>

      <div className="decision-panel">
        <textarea value={rejectComment} onChange={(event) => setRejectComment(event.target.value)} placeholder="Required if rejecting. Explain what the employee must fix." />
        <div className="actions">
          <button className="danger" onClick={reject}>Reject</button>
          <button className="primary" onClick={approve}>Approve</button>
        </div>
      </div>
    </section>
  );
}
