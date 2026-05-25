import { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import { getEmployee } from '../../../services/api';
import './PersonalInformationPage.css';

function InfoField({ label, value }) {
  return (
    <div className="info-field">
      <span className="info-label">{label}</span>
      <span className="info-value">{value || '—'}</span>
    </div>
  );
}

function Section({ title, children }) {
  return (
    <div className="section-card">
      <h2 className="section-title">{title}</h2>
      {children}
    </div>
  );
}

const PersonalInformationPage = () => {
  const { user } = useSelector((state) => state.user);
  const [employee, setEmployee] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user?.userId) return;
    getEmployee(user.userId)
      .then(setEmployee)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user?.userId]);

  if (loading) {
    return (
      <div className="page-content">
        <p className="pi-loading">Loading personal information…</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="page-content">
        <p className="pi-error">Failed to load data: {error}</p>
      </div>
    );
  }

  if (!employee) {
    return (
      <div className="page-content">
        <p className="pi-loading">No profile data found.</p>
      </div>
    );
  }

  const address = employee.Address?.[0];
  const visa = employee.VisaStatus?.[0];
  const emergencyContacts = employee.Contact?.filter((c) => c.Type === 'Emergency') ?? [];
  const reference = employee.Contact?.find((c) => c.Type === 'Reference');

  const formatDate = (val) => {
    if (!val) return '';
    try {
      return new Date(val).toLocaleDateString();
    } catch {
      return val;
    }
  };

  const calcAge = (val) => {
    if (!val) return null;
    try {
      const birth = new Date(val);
      const today = new Date();
      let age = today.getFullYear() - birth.getFullYear();
      const hadBirthday =
        today.getMonth() > birth.getMonth() ||
        (today.getMonth() === birth.getMonth() && today.getDate() >= birth.getDate());
      if (!hadBirthday) age--;
      return age;
    } catch {
      return null;
    }
  };

  return (
    <div className="page-content pi-page">
      <h1 className="pi-page-title">Personal Information</h1>

      <Section title="Basic Information">
        <div className="section-grid">
          <InfoField label="First Name" value={employee.FirstName} />
          <InfoField label="Last Name" value={employee.LastName} />
          <InfoField label="Middle Name" value={employee.MiddleName} />
          <InfoField label="Preferred Name" value={employee.PreferedName} />
          <InfoField label="Gender" value={employee.Gender} />
          <InfoField
            label="Date of Birth"
            value={
              employee.DOB
                ? `${formatDate(employee.DOB)}  (Age: ${calcAge(employee.DOB)})`
                : ''
            }
          />
          <InfoField label="SSN" value={employee.SSN ? `***-**-${employee.SSN.slice(-4)}` : ''} />
        </div>
      </Section>

      <Section title="Contact Information">
        <div className="section-grid">
          <InfoField label="Email" value={employee.Email} />
          <InfoField label="Cell Phone" value={employee.CellPhone} />
          <InfoField label="Alternate Phone" value={employee.AlternatePhone} />
        </div>
      </Section>

      {address && (
        <Section title="Address">
          <div className="section-grid">
            <InfoField label="Address Line 1" value={address.AddressLine1} />
            <InfoField label="Address Line 2" value={address.AddressLine2} />
            <InfoField label="City" value={address.City} />
            <InfoField label="State" value={address.State} />
            <InfoField label="Zip Code" value={address.ZipCode} />
          </div>
        </Section>
      )}

      <Section title="Work Authorization">
        <div className="section-grid">
          <InfoField label="Visa / Work Auth Type" value={visa?.VisaType} />
          <InfoField label="Start Date" value={formatDate(visa?.StartDate)} />
          <InfoField label="End Date" value={formatDate(visa?.EndDate)} />
        </div>
      </Section>

      <Section title="Driver's License">
        <div className="section-grid">
          <InfoField label="License Number" value={employee.DriverLicense || 'N/A'} />
          <InfoField
            label="Expiration Date"
            value={employee.DriverLicense ? formatDate(employee.DriverLicenseExpiration) : 'N/A'}
          />
        </div>
      </Section>

      {emergencyContacts.length > 0 && (
        <Section title="Emergency Contacts">
          {emergencyContacts.map((contact, idx) => (
            <div key={idx} className="contact-block">
              {emergencyContacts.length > 1 && (
                <p className="contact-index">Contact {idx + 1}</p>
              )}
              <div className="section-grid">
                <InfoField label="First Name" value={contact.FirstName} />
                <InfoField label="Last Name" value={contact.LastName} />
                <InfoField label="Middle Name" value={contact.MiddleName} />
                <InfoField label="Relationship" value={contact.Relationship} />
                <InfoField label="Email" value={contact.Email} />
                <InfoField label="Phone" value={contact.CellPhone} />
              </div>
            </div>
          ))}
        </Section>
      )}

      {reference && (
        <Section title="Reference">
          <div className="section-grid">
            <InfoField label="First Name" value={reference.FirstName} />
            <InfoField label="Last Name" value={reference.LastName} />
            <InfoField label="Middle Name" value={reference.MiddleName} />
            <InfoField label="Relationship" value={reference.Relationship} />
            <InfoField label="Email" value={reference.Email} />
            <InfoField label="Phone" value={reference.CellPhone} />
          </div>
        </Section>
      )}
    </div>
  );
};

export default PersonalInformationPage;
