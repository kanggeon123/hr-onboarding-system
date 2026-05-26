import { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import { getEmployee } from '../../../services/api';
import { getEmployeeByUserId } from '../../../services/employeeService'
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
    getEmployeeByUserId(user.userId)
      .then((data) => {
        console.log(data);
        setEmployee(data);
      })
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

  const address = employee.addresses?.[0];
  const visa = employee.visaStatuses?.[0];
  const emergencyContacts = employee.contacts?.filter((c) => c.type === 'Emergency') ?? [];
  const reference = employee.contacts?.find((c) => c.type === 'Reference');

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
          <InfoField label="First Name" value={employee.firstName} />
          <InfoField label="Last Name" value={employee.lastName} />
          <InfoField label="Middle Name" value={employee.middleName} />
          <InfoField label="Preferred Name" value={employee.preferredName} />
          <InfoField label="Gender" value={employee.gender} />
          <InfoField
            label="Date of Birth"
            value={
              employee.dateOfBirth
                ? `${formatDate(employee.dateOfBirth)}  (Age: ${calcAge(employee.dateOfBirth)})`
                : ''
            }
          />
          <InfoField label="SSN" value={employee.ssnLastFour ? `***-**-${employee.ssnLastFour}` : ''} />
        </div>
      </Section>

      <Section title="Contact Information">
        <div className="section-grid">
          <InfoField label="Email" value={employee.email} />
          <InfoField label="Cell Phone" value={employee.cellPhone} />
          <InfoField label="Alternate Phone" value={employee.alternatePhone} />
        </div>
      </Section>

      {address && (
        <Section title="Address">
          <div className="section-grid">
            <InfoField label="Address Line 1" value={address.addressLine1} />
            <InfoField label="Address Line 2" value={address.addressLine2} />
            <InfoField label="City" value={address.city} />
            <InfoField label="State" value={address.state} />
            <InfoField label="Zip Code" value={address.zipCode} />
          </div>
        </Section>
      )}

      <Section title="Work Authorization">
        <div className="section-grid">
          <InfoField label="Visa / Work Auth Type" value={visa?.visaType} />
          <InfoField label="Start Date" value={formatDate(visa?.startDate)} />
          <InfoField label="End Date" value={formatDate(visa?.endDate)} />
        </div>
      </Section>

      <Section title="Driver's License">
        <div className="section-grid">
          <InfoField label="License Number" value={employee.driverLicense || 'N/A'} />
          <InfoField
            label="Expiration Date"
            value={employee.driverLicense ? formatDate(employee.driverLicenseExpiration) : 'N/A'}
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
                <InfoField label="First Name" value={contact.firstName} />
                <InfoField label="Last Name" value={contact.lastName} />
                <InfoField label="Cell Phone" value={contact.cellPhone} />
                <InfoField label="Alternate Phone" value={contact.alternatePhone} />
                <InfoField label="Email" value={contact.email} />
                <InfoField label="Relationship" value={contact.relationship} />
              </div>
            </div>
          ))}
        </Section>
      )}

      {reference && (
        <Section title="Reference">
          <div className="section-grid">
            <InfoField label="First Name" value={reference.firstName} />
            <InfoField label="Last Name" value={reference.lastName} />
            <InfoField label="Cell Phone" value={reference.cellPhone} />
            <InfoField label="Alternate Phone" value={reference.alternatePhone} />
            <InfoField label="Email" value={reference.email} />
            <InfoField label="Relationship" value={reference.relationship} />
          </div>
        </Section>
      )}
    </div>
  );
};

export default PersonalInformationPage;
