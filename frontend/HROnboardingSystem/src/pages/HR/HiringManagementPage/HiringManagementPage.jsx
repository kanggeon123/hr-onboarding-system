import React, { useEffect, useState } from "react";
import TokenGenerator from '../../../components/onboarding/TokenGenerator.jsx';
import ApplicationList from '../../../components/onboarding/ApplicationList.jsx';
import ApplicationReview from '../../../components/onboarding/ApplicationReview.jsx';
import { hiringApi } from '../../../services/hiringApi.js';

export default function HiringManagementPage() {
  const [applications, setApplications] = useState([]);
  const [selected, setSelected] = useState(null);
  const [loadingList, setLoadingList] = useState(false);
  const [error, setError] = useState('');

  async function loadApplications() {
    setLoadingList(true);
    setError('');
    try {
      const data = await hiringApi.listApplications();
      setApplications(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoadingList(false);
    }
  }

  async function selectApplication(id) {
    setError('');
    try {
      const data = await hiringApi.getApplication(id);
      setSelected(data);
    } catch (err) {
      setError(err.message);
    }
  }

  function handleUpdated(updated) {
    setSelected(updated);
    setApplications((prev) => prev.map((item) => item.id === updated.id
      ? { ...item, status: updated.status, lastModificationDate: updated.lastModificationDate }
      : item
    ));
  }

  useEffect(() => {
    loadApplications();
  }, []);

  return (
    <main>
      <nav className="nav">
        <div className="brand">BeaconFire HR</div>
        <a>Employee Profiles</a>
        <a>Visa Status Management</a>
        <a className="active">Hiring Management</a>
        <a>House Management</a>
      </nav>

      <header className="hero">
        <h1>Hiring Management</h1>
        <p>Generate registration tokens and review onboarding applications.</p>
      </header>

      {error && <div className="alert error global">{error}</div>}
      <TokenGenerator />
      <div className="layout">
        <ApplicationList applications={applications} selectedId={selected?.id} onSelect={selectApplication} loading={loadingList} />
        <ApplicationReview application={selected} onUpdated={handleUpdated} />
      </div>
    </main>
  );
}
