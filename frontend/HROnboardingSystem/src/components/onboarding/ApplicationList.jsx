import React from "react";

export default function ApplicationList({ applications, selectedId, onSelect, loading }) {
  return (
    <section className="card">
      <div className="section-header">
        <div>
          <h2>Ongoing Onboarding Applications</h2>
          <p className="muted">HR can click each item to review the submitted form and documents.</p>
        </div>
        {loading && <span className="pill">Loading</span>}
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Type</th>
              <th>Status</th>
              <th>Last Modified</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {applications.map((app) => (
              <tr key={app.id} className={selectedId === app.id ? 'selected-row' : ''}>
                <td>
                  <strong>{app.legalFullName}</strong>
                  <div className="muted small">{app.email}</div>
                </td>
                <td>{app.applicationType}</td>
                <td><span className={`status ${app.status.toLowerCase()}`}>{app.status}</span></td>
                <td>{new Date(app.lastModificationDate).toLocaleString()}</td>
                <td><button className="secondary" onClick={() => onSelect(app.id)}>Review</button></td>
              </tr>
            ))}
            {!applications.length && !loading && (
              <tr><td colSpan="5" className="empty">No ongoing applications.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
