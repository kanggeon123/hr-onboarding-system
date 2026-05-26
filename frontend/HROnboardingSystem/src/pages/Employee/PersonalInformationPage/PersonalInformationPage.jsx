import { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import { getEmployeeByUserId, updateEmployee, getEmployeeDocumentsByUserId } from '../../../services/employeeService';
import './PersonalInformationPage.css';

/* ── Read-only field ──────────────────────────── */
function InfoField({ label, value }) {
  return (
    <div className="info-field">
      <span className="info-label">{label}</span>
      <span className="info-value">{value || '—'}</span>
    </div>
  );
}

/* ── Editable field ───────────────────────────── */
function EditField({ label, value, onChange, type = 'text' }) {
  return (
    <div className="info-field">
      <label className="info-label">{label}</label>
      <input
        className="info-input"
        type={type}
        value={value ?? ''}
        onChange={(e) => onChange(e.target.value)}
      />
    </div>
  );
}

/* ── Section card with optional edit button ──── */
function Section({ title, editing, onEdit, onSave, onCancel, saving, sectionError, children }) {
  return (
    <div className="section-card">
      <div className="section-header">
        <h2 className="section-title">{title}</h2>
        {!editing ? (
          onEdit && <button className="btn-edit" onClick={onEdit}>Edit</button>
        ) : (
          <div className="section-actions">
            <button className="btn-cancel" onClick={onCancel} disabled={saving}>
              Cancel
            </button>
            <button className="btn-save" onClick={onSave} disabled={saving}>
              {saving ? 'Saving…' : 'Save'}
            </button>
          </div>
        )}
      </div>
      {sectionError && <p className="section-error">{sectionError}</p>}
      {children}
    </div>
  );
}

/* ── Detect file type from URL ────────────────── */
const IMAGE_EXTS = new Set(['png', 'jpg', 'jpeg', 'gif', 'webp', 'bmp', 'svg']);
const PDF_EXTS   = new Set(['pdf']);

function getFileExt(url) {
  if (!url) return '';
  try {
    const path = url.split('?')[0];                 // strip query string
    const filename = decodeURIComponent(path).split('/').pop(); // last path segment
    return filename.split('.').pop().toLowerCase();
  } catch {
    return '';
  }
}

/* ── Document preview modal ───────────────────── */
function DocPreviewModal({ doc, onClose }) {
  const ext     = getFileExt(doc.path);
  const isImage = IMAGE_EXTS.has(ext);
  const isPdf   = PDF_EXTS.has(ext);

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-container" onClick={(e) => e.stopPropagation()}>
        {/* Header */}
        <div className="modal-header">
          <h3 className="modal-title">{doc.title}</h3>
          <button className="modal-close" onClick={onClose} aria-label="Close">✕</button>
        </div>

        {/* Optional comment / date strip */}
        {(doc.comment || doc.createDate) && (
          <div className="modal-meta">
            {doc.comment   && <span className="modal-comment">{doc.comment}</span>}
            {doc.createDate && <span className="modal-date">{doc.createDate}</span>}
          </div>
        )}

        {/* Preview body */}
        <div className="modal-body">
          {isImage ? (
            <img
              src={doc.path}
              alt={doc.title}
              className="modal-img"
            />
          ) : isPdf ? (
            <iframe
              src={doc.path}
              className="modal-iframe"
              title={doc.title}
            />
          ) : (
            <div className="modal-unsupported">
              <p>Preview not available for this file type.</p>
              {doc.path && (
                <a
                  href={doc.path}
                  target="_blank"
                  rel="noreferrer"
                  className="btn-download"
                >
                  Open to view
                </a>
              )}
            </div>
          )}
        </div>

        {/* Footer: download button */}
        {doc.path && (
          <div className="modal-footer">
            <a
              href={doc.path}
              download
              target="_blank"
              rel="noreferrer"
              className="btn-download"
            >
              Download
            </a>
          </div>
        )}
      </div>
    </div>
  );
}

/* ── Main page ────────────────────────────────── */
const PersonalInformationPage = () => {
  const { user } = useSelector((state) => state.user);
  const [employee, setEmployee] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Inline-edit state
  const [editingSection, setEditingSection] = useState(null);
  const [draft, setDraft] = useState({});
  const [saving, setSaving] = useState(false);
  const [sectionError, setSectionError] = useState('');

  // Documents state
  const [docs, setDocs] = useState([]);
  const [docsLoading, setDocsLoading] = useState(true);
  const [previewDoc, setPreviewDoc] = useState(null);

  useEffect(() => {
    if (!user?.userId) return;
    getEmployeeByUserId(user.userId)
      .then((data) => setEmployee(data))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user?.userId]);

  useEffect(() => {
    if (!user?.userId) return;
    getEmployeeDocumentsByUserId(user.userId)
      .then((data) => {
        setDocs(Array.isArray(data) ? data : []);
      })
      .catch(() => setDocs([]))
      .finally(() => setDocsLoading(false));
  }, [user?.userId]);

  if (loading) return <div className="page-content"><p className="pi-loading">Loading personal information…</p></div>;
  if (error)   return <div className="page-content"><p className="pi-error">Failed to load data: {error}</p></div>;
  if (!employee) return <div className="page-content"><p className="pi-loading">No profile data found.</p></div>;

  /* ── Derived read-only values ─────────────────── */
  const address = employee.addresses?.[0];
  const visa = employee.visaStatuses?.[0];
  const emergencyContacts = employee.contacts?.filter((c) => c.type === 'Emergency') ?? [];
  const reference = employee.contacts?.find((c) => c.type === 'Reference');

  /* ── Helpers ──────────────────────────────────── */
  const formatDate = (val) => {
    if (!val) return '';
    try { return new Date(val).toLocaleDateString(); } catch { return val; }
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
    } catch { return null; }
  };

  // Convert ISO datetime → HTML date input value (YYYY-MM-DD)
  const toDateInput = (iso) => (iso ? iso.split('T')[0] : '');

  /* ── Edit helpers ─────────────────────────────── */
  const isEditing = (section) => editingSection === section;

  const startEdit = (section, initialDraft) => {
    setEditingSection(section);
    setDraft(initialDraft);
    setSectionError('');
  };

  const cancelEdit = () => {
    setEditingSection(null);
    setDraft({});
    setSectionError('');
  };

  const set = (key, value) => setDraft((d) => ({ ...d, [key]: value }));

  const updateContact = (idx, key, value) =>
    setDraft((d) => ({
      ...d,
      contacts: d.contacts.map((c, i) => (i === idx ? { ...c, [key]: value } : c)),
    }));

  const updateReference = (key, value) =>
    setDraft((d) => ({ ...d, reference: { ...d.reference, [key]: value } }));

  /* ── Build PUT payload matching UpdateEmployeeProfileRequest ── */
  const buildPayload = (section) => {
    // Base: carry existing values for all fields not being edited
    const base = {
      firstName: employee.firstName,
      lastName: employee.lastName,
      middleName: employee.middleName,
      preferredName: employee.preferredName,
      email: employee.email,
      cellPhone: employee.cellPhone,
      alternatePhone: employee.alternatePhone,
      gender: employee.gender,
      dateOfBirth: employee.dateOfBirth || null,
      startDate: employee.employmentStartDate || null,
      endDate: employee.employmentEndDate || null,
      driverLicense: employee.driverLicense,
      driverLicenseExpiration: employee.driverLicenseExpiration || null,
      houseId: employee.houseId || null,
      contacts: employee.contacts ?? [],
      addresses: employee.addresses ?? [],
      visaStatuses: employee.visaStatuses ?? [],
    };

    switch (section) {
      case 'basic':
        return {
          ...base,
          firstName: draft.firstName,
          lastName: draft.lastName,
          middleName: draft.middleName,
          preferredName: draft.preferredName,
          gender: draft.gender,
          dateOfBirth: draft.dateOfBirth || null,
        };
      case 'contact':
        return { ...base, email: draft.email, cellPhone: draft.cellPhone, alternatePhone: draft.alternatePhone };
      case 'address':
        return { ...base, addresses: [draft] };
      case 'visa':
        return {
          ...base,
          visaStatuses: [
            {
              ...(visa ?? {}),
              visaType: draft.visaType,
              startDate: draft.startDate || null,
              endDate: draft.endDate || null,
            },
          ],
        };
      case 'license':
        return {
          ...base,
          driverLicense: draft.driverLicense,
          driverLicenseExpiration: draft.driverLicenseExpiration || null,
        };
      case 'emergency':
        return {
          ...base,
          contacts: [
            ...draft.contacts.map((c) => ({ ...c, type: 'Emergency' })),
            ...(employee.contacts?.filter((c) => c.type !== 'Emergency') ?? []),
          ],
        };
      case 'reference':
        return {
          ...base,
          contacts: [
            ...(employee.contacts?.filter((c) => c.type !== 'Reference') ?? []),
            ...(draft.reference ? [{ ...draft.reference, type: 'Reference' }] : []),
          ],
        };
      default:
        return base;
    }
  };

  const saveSection = async (section) => {
    setSaving(true);
    setSectionError('');
    try {
      const payload = buildPayload(section);
      const updated = await updateEmployee(employee.id, payload);
      setEmployee(updated);
      setEditingSection(null);
      setDraft({});
    } catch (err) {
      setSectionError(err.message);
    } finally {
      setSaving(false);
    }
  };

  // Convenience: generate common Section props for a given section key
  const sp = (section, initialDraftFn) => ({
    editing: isEditing(section),
    saving,
    sectionError: isEditing(section) ? sectionError : '',
    onEdit: () => startEdit(section, initialDraftFn()),
    onSave: () => saveSection(section),
    onCancel: cancelEdit,
  });

  /* ── Render ───────────────────────────────────── */
  return (
    <div className="page-content pi-page">
      <h1 className="pi-page-title">Personal Information</h1>

      {/* ── Basic Information ── */}
      <Section
        title="Basic Information"
        {...sp('basic', () => ({
          firstName: employee.firstName,
          lastName: employee.lastName,
          middleName: employee.middleName,
          preferredName: employee.preferredName,
          gender: employee.gender,
          dateOfBirth: toDateInput(employee.dateOfBirth),
        }))}
      >
        <div className="section-grid">
          {isEditing('basic') ? (
            <>
              <EditField label="First Name"      value={draft.firstName}     onChange={(v) => set('firstName', v)} />
              <EditField label="Last Name"       value={draft.lastName}      onChange={(v) => set('lastName', v)} />
              <EditField label="Middle Name"     value={draft.middleName}    onChange={(v) => set('middleName', v)} />
              <EditField label="Preferred Name"  value={draft.preferredName} onChange={(v) => set('preferredName', v)} />
              <EditField label="Gender"          value={draft.gender}        onChange={(v) => set('gender', v)} />
              <EditField label="Date of Birth"   value={draft.dateOfBirth}   onChange={(v) => set('dateOfBirth', v)} type="date" />
            </>
          ) : (
            <>
              <InfoField label="First Name"     value={employee.firstName} />
              <InfoField label="Last Name"      value={employee.lastName} />
              <InfoField label="Middle Name"    value={employee.middleName} />
              <InfoField label="Preferred Name" value={employee.preferredName} />
              <InfoField label="Gender"         value={employee.gender} />
              <InfoField
                label="Date of Birth"
                value={
                  employee.dateOfBirth
                    ? `${formatDate(employee.dateOfBirth)}  (Age: ${calcAge(employee.dateOfBirth)})`
                    : ''
                }
              />
              <InfoField label="SSN" value={employee.ssnLastFour ? `***-**-${employee.ssnLastFour}` : ''} />
            </>
          )}
        </div>
      </Section>

      {/* ── Contact Information ── */}
      <Section
        title="Contact Information"
        {...sp('contact', () => ({
          email: employee.email,
          cellPhone: employee.cellPhone,
          alternatePhone: employee.alternatePhone,
        }))}
      >
        <div className="section-grid">
          {isEditing('contact') ? (
            <>
              <EditField label="Email"           value={draft.email}          onChange={(v) => set('email', v)} type="email" />
              <EditField label="Cell Phone"      value={draft.cellPhone}      onChange={(v) => set('cellPhone', v)} />
              <EditField label="Alternate Phone" value={draft.alternatePhone} onChange={(v) => set('alternatePhone', v)} />
            </>
          ) : (
            <>
              <InfoField label="Email"           value={employee.email} />
              <InfoField label="Cell Phone"      value={employee.cellPhone} />
              <InfoField label="Alternate Phone" value={employee.alternatePhone} />
            </>
          )}
        </div>
      </Section>

      {/* ── Address ── */}
      <Section
        title="Address"
        {...sp('address', () => ({
          addressLine1: address?.addressLine1 ?? '',
          addressLine2: address?.addressLine2 ?? '',
          city:         address?.city ?? '',
          state:        address?.state ?? '',
          zipCode:      address?.zipCode ?? '',
        }))}
      >
        <div className="section-grid">
          {isEditing('address') ? (
            <>
              <EditField label="Address Line 1" value={draft.addressLine1} onChange={(v) => set('addressLine1', v)} />
              <EditField label="Address Line 2" value={draft.addressLine2} onChange={(v) => set('addressLine2', v)} />
              <EditField label="City"           value={draft.city}         onChange={(v) => set('city', v)} />
              <EditField label="State"          value={draft.state}        onChange={(v) => set('state', v)} />
              <EditField label="Zip Code"       value={draft.zipCode}      onChange={(v) => set('zipCode', v)} />
            </>
          ) : address ? (
            <>
              <InfoField label="Address Line 1" value={address.addressLine1} />
              <InfoField label="Address Line 2" value={address.addressLine2} />
              <InfoField label="City"           value={address.city} />
              <InfoField label="State"          value={address.state} />
              <InfoField label="Zip Code"       value={address.zipCode} />
            </>
          ) : (
            <p className="pi-empty">No address on file.</p>
          )}
        </div>
      </Section>

      {/* ── Work Authorization ── */}
      <Section
        title="Work Authorization"
        {...sp('visa', () => ({
          visaType:  visa?.visaType ?? '',
          startDate: toDateInput(visa?.startDate),
          endDate:   toDateInput(visa?.endDate),
        }))}
      >
        <div className="section-grid">
          {isEditing('visa') ? (
            <>
              <EditField label="Visa / Work Auth Type" value={draft.visaType}  onChange={(v) => set('visaType', v)} />
              <EditField label="Start Date"            value={draft.startDate} onChange={(v) => set('startDate', v)} type="date" />
              <EditField label="End Date"              value={draft.endDate}   onChange={(v) => set('endDate', v)} type="date" />
            </>
          ) : (
            <>
              <InfoField label="Visa / Work Auth Type" value={visa?.visaType} />
              <InfoField label="Start Date"            value={formatDate(visa?.startDate)} />
              <InfoField label="End Date"              value={formatDate(visa?.endDate)} />
            </>
          )}
        </div>
      </Section>

      {/* ── Driver's License ── */}
      <Section
        title="Driver's License"
        {...sp('license', () => ({
          driverLicense:           employee.driverLicense ?? '',
          driverLicenseExpiration: toDateInput(employee.driverLicenseExpiration),
        }))}
      >
        <div className="section-grid">
          {isEditing('license') ? (
            <>
              <EditField label="License Number"   value={draft.driverLicense}           onChange={(v) => set('driverLicense', v)} />
              <EditField label="Expiration Date"  value={draft.driverLicenseExpiration}  onChange={(v) => set('driverLicenseExpiration', v)} type="date" />
            </>
          ) : (
            <>
              <InfoField label="License Number"  value={employee.driverLicense || 'N/A'} />
              <InfoField label="Expiration Date" value={employee.driverLicense ? formatDate(employee.driverLicenseExpiration) : 'N/A'} />
            </>
          )}
        </div>
      </Section>

      {/* ── Emergency Contacts ── */}
      <Section
        title="Emergency Contacts"
        {...sp('emergency', () => ({
          contacts: emergencyContacts.map((c) => ({ ...c })),
        }))}
      >
        {isEditing('emergency') ? (
          draft.contacts?.map((contact, idx) => (
            <div key={idx} className="contact-block">
              {draft.contacts.length > 1 && <p className="contact-index">Contact {idx + 1}</p>}
              <div className="section-grid">
                <EditField label="First Name"      value={contact.firstName}     onChange={(v) => updateContact(idx, 'firstName', v)} />
                <EditField label="Last Name"       value={contact.lastName}      onChange={(v) => updateContact(idx, 'lastName', v)} />
                <EditField label="Cell Phone"      value={contact.cellPhone}     onChange={(v) => updateContact(idx, 'cellPhone', v)} />
                <EditField label="Alternate Phone" value={contact.alternatePhone} onChange={(v) => updateContact(idx, 'alternatePhone', v)} />
                <EditField label="Email"           value={contact.email}         onChange={(v) => updateContact(idx, 'email', v)} type="email" />
                <EditField label="Relationship"    value={contact.relationship}  onChange={(v) => updateContact(idx, 'relationship', v)} />
              </div>
            </div>
          ))
        ) : emergencyContacts.length > 0 ? (
          emergencyContacts.map((contact, idx) => (
            <div key={idx} className="contact-block">
              {emergencyContacts.length > 1 && <p className="contact-index">Contact {idx + 1}</p>}
              <div className="section-grid">
                <InfoField label="First Name"      value={contact.firstName} />
                <InfoField label="Last Name"       value={contact.lastName} />
                <InfoField label="Cell Phone"      value={contact.cellPhone} />
                <InfoField label="Alternate Phone" value={contact.alternatePhone} />
                <InfoField label="Email"           value={contact.email} />
                <InfoField label="Relationship"    value={contact.relationship} />
              </div>
            </div>
          ))
        ) : (
          <p className="pi-empty">No emergency contacts on file.</p>
        )}
      </Section>

      {/* ── Reference ── */}
      <Section
        title="Reference"
        {...sp('reference', () => ({
          reference: reference
            ? { ...reference }
            : { firstName: '', lastName: '', cellPhone: '', alternatePhone: '', email: '', relationship: '' },
        }))}
      >
        <div className="section-grid">
          {isEditing('reference') ? (
            <>
              <EditField label="First Name"      value={draft.reference?.firstName}     onChange={(v) => updateReference('firstName', v)} />
              <EditField label="Last Name"       value={draft.reference?.lastName}      onChange={(v) => updateReference('lastName', v)} />
              <EditField label="Cell Phone"      value={draft.reference?.cellPhone}     onChange={(v) => updateReference('cellPhone', v)} />
              <EditField label="Alternate Phone" value={draft.reference?.alternatePhone} onChange={(v) => updateReference('alternatePhone', v)} />
              <EditField label="Email"           value={draft.reference?.email}         onChange={(v) => updateReference('email', v)} type="email" />
              <EditField label="Relationship"    value={draft.reference?.relationship}  onChange={(v) => updateReference('relationship', v)} />
            </>
          ) : reference ? (
            <>
              <InfoField label="First Name"      value={reference.firstName} />
              <InfoField label="Last Name"       value={reference.lastName} />
              <InfoField label="Cell Phone"      value={reference.cellPhone} />
              <InfoField label="Alternate Phone" value={reference.alternatePhone} />
              <InfoField label="Email"           value={reference.email} />
              <InfoField label="Relationship"    value={reference.relationship} />
            </>
          ) : (
            <p className="pi-empty">No reference on file.</p>
          )}
        </div>
      </Section>
      {/* ── Personal Documents ── */}
      <Section title="Personal Documents">
        {docsLoading ? (
          <p className="pi-loading">Loading documents…</p>
        ) : docs.length > 0 ? (
          <ul className="doc-list">
            {docs.map((doc, idx) => (
              <li key={`${doc.title}-${idx}`} className="doc-row">
                <div className="doc-info">
                  <span className="doc-title">{doc.title}</span>
                  {doc.createDate && (
                    <span className="doc-date">{doc.createDate}</span>
                  )}
                </div>
                <button
                  className="doc-preview-btn"
                  onClick={() => setPreviewDoc(doc)}
                  aria-label={`Preview ${doc.title}`}
                >
                  +
                </button>
              </li>
            ))}
          </ul>
        ) : (
          <p className="pi-empty">No documents on file.</p>
        )}
      </Section>

      {/* ── Document preview modal ── */}
      {previewDoc && (
        <DocPreviewModal doc={previewDoc} onClose={() => setPreviewDoc(null)} />
      )}
    </div>
  );
};

export default PersonalInformationPage;
