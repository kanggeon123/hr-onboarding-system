import React, { useEffect, useState } from 'react';
import { hiringApi } from '../../services/hiringApi';

function ReadOnlyField({ label, value }) {
  return (
    <div className="hm-field">
      <span>{label}</span>
      <strong>{value || '—'}</strong>
    </div>
  );
}

export default function ApplicationReview({ application, onUpdated }) {
  const [appComment, setAppComment] = useState('');
  const [rejectComment, setRejectComment] = useState('');
  const [documentComments, setDocumentComments] = useState({});
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [savingComment, setSavingComment] = useState(false);
  const [deciding, setDeciding] = useState(false); // 'approve' | 'reject' | false

  // Reset local state whenever a different application is opened
  useEffect(() => {
    setAppComment(application?.hrComment || '');
    setRejectComment('');
    setDocumentComments({});
    setError('');
    setMessage('');
  }, [application?.id]);

  if (!application) {
    return (
      <section className="hm-card hm-placeholder">
        Select an application on the left to review.
      </section>
    );
  }

  const isPending =
    application.status?.toLowerCase() === 'pending' ||
    application.status?.toLowerCase() === 'pending_review';

  async function saveAppComment() {
    setSavingComment(true);
    setError('');
    setMessage('');
    try {
      const updated = await hiringApi.addApplicationComment(application.id, appComment);
      onUpdated(updated);
      setMessage('Comment saved.');
    } catch (err) {
      setError(err.message);
    } finally {
      setSavingComment(false);
    }
  }

  async function saveDocumentComment(documentId) {
    setError('');
    setMessage('');
    try {
      const comment =
        documentComments[documentId] ??
        application.documents.find((d) => d.id === documentId)?.hrComment ??
        '';
      const updated = await hiringApi.addDocumentComment(application.id, documentId, comment);
      onUpdated(updated);
      setMessage('Document comment saved.');
    } catch (err) {
      setError(err.message);
    }
  }

  async function approve() {
    setDeciding('approve');
    setError('');
    setMessage('');
    try {
      const decision = await hiringApi.approve(application.id);
      setMessage(decision.message);
      onUpdated({
        ...application,
        status: decision.status,
        lastModificationDate: new Date().toISOString(),
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setDeciding(false);
    }
  }

  async function reject() {
    if (!rejectComment.trim()) {
      setError('Please provide a rejection reason before rejecting.');
      return;
    }
    setDeciding('reject');
    setError('');
    setMessage('');
    try {
      const decision = await hiringApi.reject(application.id, rejectComment);
      setMessage(decision.message);
      onUpdated({
        ...application,
        status: decision.status,
        hrComment: rejectComment,
        lastModificationDate: new Date().toISOString(),
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setDeciding(false);
    }
  }

  return (
    <section className="hm-card">
      {/* Header */}
      <div className="hm-review-header">
        <div>
          <h2 style={{ marginBottom: 4 }}>Application Review</h2>
          <p style={{ fontSize: 13, color: 'var(--text)' }}>
            All fields are read-only. Use the comment boxes below to leave notes.
          </p>
        </div>
        <span className={`hm-status ${application.status?.toLowerCase()}`}>
          {application.status}
        </span>
      </div>

      {error && <div className="hm-alert error">{error}</div>}
      {message && <div className="hm-alert success">{message}</div>}

      {/* Personal info grid */}
      <div className="hm-grid-two">
        <ReadOnlyField label="Legal Name" value={application.legalFullName} />
        <ReadOnlyField label="Preferred Name" value={application.preferredName} />
        <ReadOnlyField label="Email" value={application.email} />
        <ReadOnlyField label="Cell Phone" value={application.cellPhone} />
        <ReadOnlyField label="Gender" value={application.gender} />
        <ReadOnlyField label="Date of Birth" value={application.dateOfBirth} />
        <ReadOnlyField label="SSN (last 4)" value={application.ssnLastFour} />
        <ReadOnlyField label="Work Authorization" value={application.workAuthorization} />
        <ReadOnlyField
          label="Authorization Period"
          value={
            application.authorizationStartDate
              ? `${application.authorizationStartDate} → ${application.authorizationEndDate || 'N/A'}`
              : undefined
          }
        />
        <ReadOnlyField label="Current Address" value={application.currentAddress} />
        <ReadOnlyField label="Application Type" value={application.applicationType} />
      </div>

      {/* Application-level HR comment */}
      <div className="hm-comment-box">
        <label>HR Comment (application-level)</label>
        <textarea
          value={appComment}
          onChange={(e) => setAppComment(e.target.value)}
          placeholder="Add overall HR review notes…"
        />
        <button
          className="hm-btn secondary"
          onClick={saveAppComment}
          disabled={savingComment}
        >
          {savingComment ? 'Saving…' : 'Save Comment'}
        </button>
      </div>

      {/* Supporting documents */}
      <h3 style={{ margin: '24px 0 12px', fontSize: 15, fontWeight: 700 }}>
        Supporting Documents
      </h3>

      <div className="hm-documents">
        {application.documents?.length ? (
          application.documents.map((doc) => {
            const currentValue =
              documentComments[doc.id] ?? doc.hrComment ?? '';
            return (
              <div className="hm-doc-card" key={doc.id}>
                <div>
                  <strong>
                    {doc.title}
                    {doc.required && (
                      <span className="hm-required">Required</span>
                    )}
                  </strong>
                  <span className="hm-sub">
                    Uploaded: {new Date(doc.createdAt).toLocaleString()}
                  </span>
                  <div style={{ marginTop: 4 }}>
                    <a href={doc.path} target="_blank" rel="noreferrer">
                      Preview document ↗
                    </a>
                  </div>
                </div>
                <textarea
                  value={currentValue}
                  onChange={(e) =>
                    setDocumentComments((prev) => ({
                      ...prev,
                      [doc.id]: e.target.value,
                    }))
                  }
                  placeholder="Comment on this document…"
                />
                <button
                  className="hm-btn secondary"
                  onClick={() => saveDocumentComment(doc.id)}
                >
                  Save Document Comment
                </button>
              </div>
            );
          })
        ) : (
          <p style={{ fontSize: 14, color: 'var(--text)' }}>
            No documents submitted.
          </p>
        )}
      </div>

      {/* Approve / Reject */}
      {isPending && (
        <div className="hm-decision-panel">
          <label>Rejection Reason</label>
          <p className="hm-reject-hint">
            Required when rejecting. Explain what the employee must fix.
          </p>
          <textarea
            value={rejectComment}
            onChange={(e) => setRejectComment(e.target.value)}
            placeholder="e.g. Missing proof of work authorization…"
          />
          <div className="hm-actions">
            <button
              className="hm-btn danger"
              onClick={reject}
              disabled={!!deciding}
            >
              {deciding === 'reject' ? 'Rejecting…' : 'Reject'}
            </button>
            <button
              className="hm-btn primary"
              onClick={approve}
              disabled={!!deciding}
            >
              {deciding === 'approve' ? 'Approving…' : 'Approve'}
            </button>
          </div>
        </div>
      )}

      {!isPending && (
        <div className="hm-decision-panel">
          <p style={{ fontSize: 14, color: 'var(--text)', textAlign: 'center' }}>
            This application has already been <strong>{application.status?.toLowerCase()}</strong>.
            No further action is needed.
          </p>
        </div>
      )}
    </section>
  );
}
