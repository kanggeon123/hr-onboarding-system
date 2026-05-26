import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
  getEmployeeByUserId,
  updateEmployee,
  getEmployeeDocumentsByUserId,
} from "../../services/employeeService";

import "./EmployeePersonalInformation.scss";

function EmployeePersonalInformation() {
  const { employeeId } = useParams();
  const { userId } = useParams();

  const [employee, setEmployee] = useState(null);
  const [profile, setProfile] = useState(null);
  const [documents, setDocuments] = useState([]);

  const [editingSection, setEditingSection] = useState(null);
  const [editForm, setEditForm] = useState(null);

  const [loading, setLoading] = useState(false);
  const [documentsLoading, setDocumentsLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");
  const [successMessage, setSuccessMessage] = useState("");

  useEffect(() => {
    loadEmployeeInformation();
    loadEmployeeDocuments();
  }, [employeeId, userId]);

  async function loadEmployeeInformation() {
    try {
      setLoading(true);
      setError("");
      setSuccessMessage("");

      const data = await getEmployeeByUserId(userId);

      setEmployee(data);
      setProfile(buildProfile(data));
    } catch (err) {
      setError(err.message || "Failed to load personal information");
    } finally {
      setLoading(false);
    }
  }

  async function loadEmployeeDocuments() {
    try {
      setDocumentsLoading(true);

      const data = await getEmployeeDocumentsByUserId(userId);
      setDocuments(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error(err);
    } finally {
      setDocumentsLoading(false);
    }
  }

  function buildProfile(employeeData) {
    return {
      legalName:
        employeeData.legalName ||
        employeeData.fullName ||
        employeeData.name ||
        `${employeeData.firstName || ""} ${employeeData.lastName || ""}`.trim(),

      preferredName: employeeData.preferredName || "",
      avatar: employeeData.avatar || employeeData.avatarUrl || "",

      dateOfBirth: employeeData.dateOfBirth || "",
      gender: employeeData.gender || "",
      ssn: employeeData.ssn || "",

      primaryAddressLine1:
        employeeData.primaryAddressLine1 || employeeData.addressLine1 || "",
      primaryAddressLine2:
        employeeData.primaryAddressLine2 || employeeData.addressLine2 || "",
      primaryCity: employeeData.primaryCity || employeeData.city || "",
      primaryState: employeeData.primaryState || employeeData.state || "",
      primaryZip: employeeData.primaryZip || employeeData.zipCode || "",

      secondaryAddressLine1: employeeData.secondaryAddressLine1 || "",
      secondaryAddressLine2: employeeData.secondaryAddressLine2 || "",
      secondaryCity: employeeData.secondaryCity || "",
      secondaryState: employeeData.secondaryState || "",
      secondaryZip: employeeData.secondaryZip || "",

      personalEmail: employeeData.personalEmail || employeeData.email || "",
      workEmail: employeeData.workEmail || "",
      cellPhone: employeeData.cellPhone || employeeData.phone || "",
      workPhone: employeeData.workPhone || "",

      workAuthorization:
        employeeData.workAuthorization || employeeData.visaStatus || "",
      workAuthorizationStartDate: employeeData.workAuthorizationStartDate || "",
      workAuthorizationEndDate: employeeData.workAuthorizationEndDate || "",
      employmentStartDate:
        employeeData.employmentStartDate ||
        employeeData.startingDate ||
        employeeData.startDate ||
        "",
      employmentEndDate: employeeData.employmentEndDate || "",

      emergencyContacts: Array.isArray(employeeData.emergencyContacts)
        ? employeeData.emergencyContacts
        : [],
    };
  }

  function getAge(dateOfBirth) {
    if (!dateOfBirth) return "N/A";

    const birthDate = new Date(dateOfBirth);
    const today = new Date();

    if (Number.isNaN(birthDate.getTime())) return "N/A";

    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDifference = today.getMonth() - birthDate.getMonth();

    if (
      monthDifference < 0 ||
      (monthDifference === 0 && today.getDate() < birthDate.getDate())
    ) {
      age--;
    }

    return age;
  }

  function showValue(value) {
    return value || "N/A";
  }

  function showLastFourSsn(ssn) {
    if (!ssn) return "N/A";

    const cleanSsn = String(ssn);
    const lastFour = cleanSsn.slice(-4);

    return `***-**-${lastFour}`;
  }

  function formatAddress(line1, line2, city, state, zip) {
    const firstLine = [line1, line2].filter(Boolean).join(", ");
    const secondLine = [city, state, zip].filter(Boolean).join(", ");

    if (!firstLine && !secondLine) return "N/A";

    return [firstLine, secondLine].filter(Boolean).join("\n");
  }

  function openEdit(sectionName, sectionData) {
    setEditingSection(sectionName);
    setEditForm(sectionData);
    setSuccessMessage("");
  }

  function closeEdit() {
    setEditingSection(null);
    setEditForm(null);
  }

  function handleInputChange(event) {
    const { name, value } = event.target;

    setEditForm((prev) => ({
      ...prev,
      [name]: value,
    }));
  }

  function handleEmergencyContactChange(index, field, value) {
    setEditForm((prev) => {
      const updatedContacts = [...prev.emergencyContacts];

      updatedContacts[index] = {
        ...updatedContacts[index],
        [field]: value,
      };

      return {
        ...prev,
        emergencyContacts: updatedContacts,
      };
    });
  }

  function addEmergencyContact() {
    setEditForm((prev) => ({
      ...prev,
      emergencyContacts: [
        ...prev.emergencyContacts,
        {
          fullName: "",
          phone: "",
          address: "",
        },
      ],
    }));
  }

  function removeEmergencyContact(index) {
    setEditForm((prev) => ({
      ...prev,
      emergencyContacts: prev.emergencyContacts.filter((_, i) => i !== index),
    }));
  }

  async function saveSection(event) {
    event.preventDefault();

    if (!employee || !profile || !editForm) return;

    try {
      setSaving(true);
      setError("");
      setSuccessMessage("");

      const updatedEmployee = {
        ...employee,
        ...editForm,
      };

      await updateEmployee(employeeId, updatedEmployee);

      setSuccessMessage("Personal information has been updated.");
      closeEdit();
      await loadEmployeeInformation();
    } catch (err) {
      setError(err.message || "Failed to update personal information");
    } finally {
      setSaving(false);
    }
  }

  if (loading || !profile) {
    return (
      <div className="employee-dashboard-page">
        <div className="employee-dashboard-loading">
          Loading personal information...
        </div>
      </div>
    );
  }

  return (
    <div className="employee-dashboard-page">
      <div className="employee-dashboard-container">
        {error && <div className="employee-dashboard-error">{error}</div>}

        {successMessage && (
          <div className="employee-dashboard-success">{successMessage}</div>
        )}

        <div className="profile-card-grid">
          <section className="profile-card name-card">
            <div className="profile-card-header blue-header">
              <div className="header-title">
                <span className="card-icon">👤</span>
                <h2>Name</h2>
              </div>
            </div>

            <div className="name-card-body">
              <div className="dashboard-avatar">
                {profile.avatar ? (
                  <img src={profile.avatar} alt="Employee avatar" />
                ) : (
                  <span>
                    {(profile.legalName || profile.preferredName || "E")
                      .charAt(0)
                      .toUpperCase()}
                  </span>
                )}
              </div>

              <div className="field-grid two-column name-info-grid">
                <InfoField
                  label="Legal Name"
                  value={showValue(profile.legalName)}
                />
                <InfoField
                  label="Preferred Name"
                  value={showValue(profile.preferredName)}
                />
                <InfoField
                  label="Date of Birth"
                  value={showValue(profile.dateOfBirth)}
                />
                <InfoField label="Age" value={getAge(profile.dateOfBirth)} />
                <InfoField label="Gender" value={showValue(profile.gender)} />
                <InfoField label="SSN" value={showLastFourSsn(profile.ssn)} />
              </div>
            </div>

            <CardEditButton
              onClick={() =>
                openEdit("Name", {
                  legalName: profile.legalName,
                  preferredName: profile.preferredName,
                  avatar: profile.avatar,
                  dateOfBirth: profile.dateOfBirth,
                  gender: profile.gender,
                  ssn: profile.ssn,
                })
              }
            />
          </section>

          <section className="profile-card">
            <div className="profile-card-header">
              <div className="header-title">
                <span className="card-icon">🏠</span>
                <h2>Address</h2>
              </div>
            </div>

            <div className="field-list">
              <InfoField
                label="Primary Address"
                value={formatAddress(
                  profile.primaryAddressLine1,
                  profile.primaryAddressLine2,
                  profile.primaryCity,
                  profile.primaryState,
                  profile.primaryZip,
                )}
                multiline
              />

              <InfoField
                label="Secondary Address"
                value={formatAddress(
                  profile.secondaryAddressLine1,
                  profile.secondaryAddressLine2,
                  profile.secondaryCity,
                  profile.secondaryState,
                  profile.secondaryZip,
                )}
                multiline
              />
            </div>

            <CardEditButton
              onClick={() =>
                openEdit("Address", {
                  primaryAddressLine1: profile.primaryAddressLine1,
                  primaryAddressLine2: profile.primaryAddressLine2,
                  primaryCity: profile.primaryCity,
                  primaryState: profile.primaryState,
                  primaryZip: profile.primaryZip,
                  secondaryAddressLine1: profile.secondaryAddressLine1,
                  secondaryAddressLine2: profile.secondaryAddressLine2,
                  secondaryCity: profile.secondaryCity,
                  secondaryState: profile.secondaryState,
                  secondaryZip: profile.secondaryZip,
                })
              }
            />
          </section>

          <section className="profile-card">
            <div className="profile-card-header green-header">
              <div className="header-title">
                <span className="card-icon">☎️</span>
                <h2>Contact Info</h2>
              </div>
            </div>

            <div className="field-grid two-column">
              <InfoField
                label="Personal Email"
                value={showValue(profile.personalEmail)}
              />
              <InfoField
                label="Work Email"
                value={showValue(profile.workEmail)}
              />
              <InfoField
                label="Cell Phone"
                value={showValue(profile.cellPhone)}
              />
              <InfoField
                label="Work Phone"
                value={showValue(profile.workPhone)}
              />
            </div>

            <CardEditButton
              onClick={() =>
                openEdit("Contact Info", {
                  personalEmail: profile.personalEmail,
                  workEmail: profile.workEmail,
                  cellPhone: profile.cellPhone,
                  workPhone: profile.workPhone,
                })
              }
            />
          </section>

          <section className="profile-card">
            <div className="profile-card-header orange-header">
              <div className="header-title">
                <span className="card-icon">💼</span>
                <h2>Employment</h2>
              </div>
            </div>

            <div className="field-grid two-column">
              <InfoField
                label="Work Authorization"
                value={showValue(profile.workAuthorization)}
              />
              <InfoField
                label="Authorization Start Date"
                value={showValue(profile.workAuthorizationStartDate)}
              />
              <InfoField
                label="Authorization End Date"
                value={showValue(profile.workAuthorizationEndDate)}
              />
              <InfoField
                label="Employment Start Date"
                value={showValue(profile.employmentStartDate)}
              />
              <InfoField
                label="Employment End Date"
                value={showValue(profile.employmentEndDate)}
              />
            </div>

            <CardEditButton
              onClick={() =>
                openEdit("Employment", {
                  workAuthorization: profile.workAuthorization,
                  workAuthorizationStartDate:
                    profile.workAuthorizationStartDate,
                  workAuthorizationEndDate: profile.workAuthorizationEndDate,
                  employmentStartDate: profile.employmentStartDate,
                  employmentEndDate: profile.employmentEndDate,
                })
              }
            />
          </section>

          <section className="profile-card">
            <div className="profile-card-header">
              <div className="header-title">
                <span className="card-icon">🚨</span>
                <h2>Emergency Contact</h2>
              </div>
            </div>

            <div className="emergency-list-view">
              {profile.emergencyContacts.length === 0 && (
                <div className="empty-card-message">
                  No emergency contacts found.
                </div>
              )}

              {profile.emergencyContacts.map((contact, index) => (
                <div className="emergency-row" key={index}>
                  <strong>{contact.fullName || "N/A"}</strong>
                  <span>{contact.phone || "N/A"}</span>
                  <p>{contact.address || "N/A"}</p>
                </div>
              ))}
            </div>

            <CardEditButton
              onClick={() =>
                openEdit("Emergency Contact", {
                  emergencyContacts: profile.emergencyContacts,
                })
              }
            />
          </section>

          <section className="profile-card">
            <div className="profile-card-header teal-header">
              <div className="header-title">
                <span className="card-icon">📄</span>
                <h2>Uploaded Documents</h2>
              </div>
            </div>

            <div className="documents-list-view">
              {documentsLoading && (
                <div className="empty-card-message">Loading documents...</div>
              )}

              {!documentsLoading && documents.length === 0 && (
                <div className="empty-card-message">No documents found.</div>
              )}

              {!documentsLoading &&
                documents.map((document, index) => {
                  const documentTitle =
                    document.title ||
                    "Untitled Document";

                  const previewUrl =
                    document.previewUrl

                  const downloadUrl =
                    document.downloadUrl

                  return (
                    <div
                      className="document-card-row"
                      key={document.id || documentTitle || index}
                    >
                      <a
                        className="document-file-name"
                        href={downloadUrl || "#"}
                        target="_blank"
                        rel="noreferrer"
                        onClick={(event) => {
                          if (!downloadUrl) {
                            event.preventDefault();
                          }
                        }}
                        title={documentTitle}
                      >
                        {documentTitle}
                      </a>

                      {previewUrl ? (
                        <a
                          className="document-preview-button"
                          href={previewUrl}
                          target="_blank"
                          rel="noreferrer"
                          title="Preview document"
                        >
                          👁
                        </a>
                      ) : (
                        <button
                          type="button"
                          className="document-preview-button disabled"
                          disabled
                          title="Preview not available"
                        >
                          👁
                        </button>
                      )}
                    </div>
                  );
                })}
            </div>
          </section>
        </div>

        {editingSection && editForm && (
          <div className="edit-panel-backdrop">
            <div className="edit-panel">
              <div className="edit-panel-header">
                <h2>Edit {editingSection}</h2>
                <button type="button" onClick={closeEdit}>
                  ×
                </button>
              </div>

              <form onSubmit={saveSection}>
                {editingSection === "Name" && (
                  <div className="edit-form-grid">
                    <EditInput
                      label="Legal Name"
                      name="legalName"
                      value={editForm.legalName}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Preferred Name"
                      name="preferredName"
                      value={editForm.preferredName}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Avatar URL"
                      name="avatar"
                      value={editForm.avatar}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Date of Birth"
                      type="date"
                      name="dateOfBirth"
                      value={editForm.dateOfBirth}
                      onChange={handleInputChange}
                    />

                    <label>
                      Gender
                      <select
                        name="gender"
                        value={editForm.gender}
                        onChange={handleInputChange}
                      >
                        <option value="">Select gender</option>
                        <option value="Male">Male</option>
                        <option value="Female">Female</option>
                        <option value="Other">Other</option>
                        <option value="Prefer not to say">
                          Prefer not to say
                        </option>
                      </select>
                    </label>

                    <EditInput
                      label="SSN"
                      name="ssn"
                      value={editForm.ssn}
                      onChange={handleInputChange}
                    />
                  </div>
                )}

                {editingSection === "Address" && (
                  <>
                    <h3 className="edit-subtitle">Primary Address</h3>
                    <div className="edit-form-grid">
                      <EditInput
                        label="Address Line 1"
                        name="primaryAddressLine1"
                        value={editForm.primaryAddressLine1}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="Address Line 2"
                        name="primaryAddressLine2"
                        value={editForm.primaryAddressLine2}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="City"
                        name="primaryCity"
                        value={editForm.primaryCity}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="State"
                        name="primaryState"
                        value={editForm.primaryState}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="Zip"
                        name="primaryZip"
                        value={editForm.primaryZip}
                        onChange={handleInputChange}
                      />
                    </div>

                    <h3 className="edit-subtitle">Secondary Address</h3>
                    <div className="edit-form-grid">
                      <EditInput
                        label="Address Line 1"
                        name="secondaryAddressLine1"
                        value={editForm.secondaryAddressLine1}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="Address Line 2"
                        name="secondaryAddressLine2"
                        value={editForm.secondaryAddressLine2}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="City"
                        name="secondaryCity"
                        value={editForm.secondaryCity}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="State"
                        name="secondaryState"
                        value={editForm.secondaryState}
                        onChange={handleInputChange}
                      />
                      <EditInput
                        label="Zip"
                        name="secondaryZip"
                        value={editForm.secondaryZip}
                        onChange={handleInputChange}
                      />
                    </div>
                  </>
                )}

                {editingSection === "Contact Info" && (
                  <div className="edit-form-grid">
                    <EditInput
                      label="Personal Email"
                      type="email"
                      name="personalEmail"
                      value={editForm.personalEmail}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Work Email"
                      type="email"
                      name="workEmail"
                      value={editForm.workEmail}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Cell Phone"
                      name="cellPhone"
                      value={editForm.cellPhone}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Work Phone"
                      name="workPhone"
                      value={editForm.workPhone}
                      onChange={handleInputChange}
                    />
                  </div>
                )}

                {editingSection === "Employment" && (
                  <div className="edit-form-grid">
                    <EditInput
                      label="Work Authorization"
                      name="workAuthorization"
                      value={editForm.workAuthorization}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Work Authorization Start Date"
                      type="date"
                      name="workAuthorizationStartDate"
                      value={editForm.workAuthorizationStartDate}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Work Authorization End Date"
                      type="date"
                      name="workAuthorizationEndDate"
                      value={editForm.workAuthorizationEndDate}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Employment Start Date"
                      type="date"
                      name="employmentStartDate"
                      value={editForm.employmentStartDate}
                      onChange={handleInputChange}
                    />
                    <EditInput
                      label="Employment End Date"
                      type="date"
                      name="employmentEndDate"
                      value={editForm.employmentEndDate}
                      onChange={handleInputChange}
                    />
                  </div>
                )}

                {editingSection === "Emergency Contact" && (
                  <div className="emergency-edit-list">
                    <button
                      type="button"
                      className="add-contact-button"
                      onClick={addEmergencyContact}
                    >
                      Add Contact
                    </button>

                    {editForm.emergencyContacts.map((contact, index) => (
                      <div className="emergency-edit-card" key={index}>
                        <EditInput
                          label="Full Name"
                          value={contact.fullName || ""}
                          onChange={(event) =>
                            handleEmergencyContactChange(
                              index,
                              "fullName",
                              event.target.value,
                            )
                          }
                        />
                        <EditInput
                          label="Phone"
                          value={contact.phone || ""}
                          onChange={(event) =>
                            handleEmergencyContactChange(
                              index,
                              "phone",
                              event.target.value,
                            )
                          }
                        />
                        <EditInput
                          label="Address"
                          value={contact.address || ""}
                          onChange={(event) =>
                            handleEmergencyContactChange(
                              index,
                              "address",
                              event.target.value,
                            )
                          }
                        />

                        <button
                          type="button"
                          className="remove-contact-button"
                          onClick={() => removeEmergencyContact(index)}
                        >
                          Remove
                        </button>
                      </div>
                    ))}
                  </div>
                )}

                <div className="edit-panel-actions">
                  <button
                    type="button"
                    className="cancel-button"
                    onClick={closeEdit}
                  >
                    Cancel
                  </button>

                  <button
                    type="submit"
                    className="save-button"
                    disabled={saving}
                  >
                    {saving ? "Saving..." : "Save"}
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

function InfoField({ label, value, multiline = false }) {
  return (
    <div className="info-field">
      <span>{label}</span>
      <strong className={multiline ? "multiline-value" : ""}>{value}</strong>
    </div>
  );
}

function CardEditButton({ onClick }) {
  return (
    <div className="profile-card-footer">
      <button type="button" onClick={onClick}>
        ✎ Edit
      </button>
    </div>
  );
}

function EditInput({ label, type = "text", name, value, onChange }) {
  return (
    <label>
      {label}
      <input type={type} name={name} value={value || ""} onChange={onChange} />
    </label>
  );
}

export default EmployeePersonalInformation;
