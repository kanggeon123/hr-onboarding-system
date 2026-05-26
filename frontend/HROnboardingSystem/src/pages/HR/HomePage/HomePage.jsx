import { useState, useEffect } from 'react';
import { useSelector } from 'react-redux';
import { getApplicationTracking } from '../../../services/visaStatusService';
import './HomePage.scss';

const ApplicationTrackingTable = () => {
    const [applications, setApplications] = useState([]);

    useEffect(() => {
        getApplicationTracking()
            .then(data => {
                const list = Array.isArray(data) ? data : [];
                list.sort((a, b) => 
                    new Date(b.lastModificationDate) - new Date(a.lastModificationDate) ||
                    a.name.localeCompare(b.name)
                );
                setApplications(list);
            })
            .catch(() => setApplications([]));
    }, []);

    return (
        <div className="tracking-table">
            <h2>Application Tracking</h2>
            <table>
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Type</th>
                        <th>Status</th>
                        <th>Last Modified</th>
                    </tr>
                </thead>
                <tbody>
                    {applications.map(app => (
                        <tr key={app.id}>
                            <td>{app.name || "N/A"}</td>
                            <td>{app.applicationType}</td>
                            <td>{app.status}</td>
                            <td>{app.lastModificationDate?.replace("T", " ") || "N/A"}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

const HomePage = () => {
    const { user } = useSelector((state) => state.user);

    return (
        <div className="home-page page-content">
            <div className="welcome-message">Welcome back, {user?.username}</div>
            <ApplicationTrackingTable />
        </div>
    );
};

export default HomePage;