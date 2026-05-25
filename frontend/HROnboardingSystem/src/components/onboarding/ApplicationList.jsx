import React from 'react';

export default function ApplicationList({ applications, selectedId, onSelect, loading }) {
  return (
    <section className="hm-card">
      <div className="hm-section-header">
        <div>
          <h2>Pending Applications</h2>
          <p>Click <em>Review</em> to open an application in the panel on the right.</p>
        </div>
        {loading && <span className="hm-pill">Loading…</span>}
      </div>

      <div className="hm-table-wrap">
        <table className="hm-table">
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
                  <div className="hm-name">
                    <strong>{app.legalFullName}</strong>
                    <span className="hm-sub">{app.email}</span>
                  </div>
                </td>
                <td style={{ fontSize: 13 }}>{app.applicationType}</td>
                <td>
                  <span className={`hm-status ${app.status?.toLowerCase()}`}>
                    {app.status}
                  </span>
                </td>
                <td style={{ fontSize: 13, whiteSpace: 'nowrap' }}>
                  {new Date(app.lastModificationDate).toLocaleDateString()}
                </td>
                <td>
                  <button className="hm-btn secondary" onClick={() => onSelect(app.id)}>
                    Review
                  </button>
                </td>
              </tr>
            ))}

            {!applications.length && !loading && (
              <tr>
                <td colSpan="5" className="hm-empty">
                  No pending applications.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
