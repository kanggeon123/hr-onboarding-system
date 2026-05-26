import { useEffect, useState } from "react";
import {
  getAllEmployees,
  searchEmployees,
  getEmployeeByUserId,
  getEmployeeById,
  updateEmployee,
} from "../../../services/employeeService";

import "./EmployeeProfiles.scss";

const ITEMS_PER_PAGE = 5;

function EmployeeProfiles() {
  const [employees, setEmployees] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [currentPage, setCurrentPage] = useState(1);

  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [personalInfoForm, setPersonalInfoForm] = useState(null);

  const [loading, setLoading] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");
  const [successMessage, setSuccessMessage] = useState("");

  useEffect(() => {
    loadEmployees();
  }, []);

  async function loadEmployees() {
    try {
      setLoading(true);
      setError("");

      const data = await getAllEmployees();
      setEmployees(Array.isArray(data) ? data : []);
      setCurrentPage(1);
    } catch (err) {
      setError(err.message || "Failed to load employees");
    } finally {
      setLoading(false);
    }
  }

  async function handleSearch(event) {
    event.preventDefault();

    try {
      setLoading(true);
      setError("");

      const trimmedKeyword = keyword.trim();

      if (trimmedKeyword === "") {
        const data = await getAllEmployees();
        setEmployees(Array.isArray(data) ? data : []);
      } else {
        const data = await searchEmployees(trimmedKeyword);
        setEmployees(Array.isArray(data) ? data : []);
      }

      setCurrentPage(1);
    } catch (err) {
      setError(err.message || "Failed to search employees");
    } finally {
      setLoading(false);
    }
  }

  function getEmployeeId(employee) {
    return employee.Id || employee.id || employee._id || employee.employeeId;
  }

  function getEmployeeName(employee) {
    const firstName = employee.firstName || "";
    const lastName = employee.lastName || "";
    const fullName = `${firstName} ${lastName}`.trim();

    return fullName || employee.name || "Unknown Employee";
  }

  function getStartingDate(employee) {
    return employee.StartingDate || employee.startingDate || employee.startDate || "N/A";
  }

  function getVisaStatus(employee) {
    const visaStatus = employee.VisaStatus || employee.visaStatus;
    if (!visaStatus) return "N/A";
    if (Array.isArray(visaStatus)) {
      const active = visaStatus.find((v) => v.activeFlag || v.ActiveFlag);
      const target = active || visaStatus[0];
      return target?.visaType || target?.VisaType || "N/A";
    }
    if (typeof visaStatus === "object") {
      return visaStatus.visaType || visaStatus.VisaType || "N/A";
    }
    return visaStatus;
  }

  function getVisaStatusList(employee) {
    if (!employee) return [];
    const visaStatus = employee.VisaStatus || employee.visaStatus;
    if (!visaStatus) return [];
    if (Array.isArray(visaStatus)) return visaStatus;
    if (typeof visaStatus === "object") return [visaStatus];
    return [];
  }

  function formatDate(dateValue) {
    if (!dateValue) return null;
    const date = new Date(dateValue);
    if (Number.isNaN(date.getTime())) return String(dateValue);
    return date.toLocaleDateString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
    });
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

  function showLastFourSsn(ssn) {
    if (!ssn) return "N/A";

    const cleanSsn = String(ssn);
    const lastFour = cleanSsn.slice(-4);

    return `***-**-${lastFour}`;
  }

  function handleEmergencyContactChange(index, field, value) {
    setPersonalInfoForm((prev) => {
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
    setPersonalInfoForm((prev) => ({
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
    setPersonalInfoForm((prev) => ({
      ...prev,
      emergencyContacts: prev.emergencyContacts.filter((_, i) => i !== index),
    }));
  }

  function maskSsn(ssn) {
    if (!ssn) return "N/A";

    const cleanSsn = String(ssn);
    const lastFour = cleanSsn.slice(-4);

    return `***-**-${lastFour}`;
  }

  function buildPersonalInfoForm(employee) {
    return {
      legalName: employee.legalName || employee.fullName || employee.name || "",
      firstName: employee.firstName || "",
      lastName: employee.lastName || "",
      preferredName: employee.preferredName || "",
      avatar: employee.avatar || employee.avatarUrl || "",

      dateOfBirth: employee.dateOfBirth || "",
      gender: employee.gender || "",
      ssn: employee.ssn || "",

      primaryAddressLine1:
        employee.primaryAddressLine1 || employee.addressLine1 || "",
      primaryAddressLine2:
        employee.primaryAddressLine2 || employee.addressLine2 || "",
      primaryCity: employee.primaryCity || employee.city || "",
      primaryState: employee.primaryState || employee.state || "",
      primaryZip: employee.primaryZip || employee.zipCode || "",

      secondaryAddressLine1: employee.secondaryAddressLine1 || "",
      secondaryAddressLine2: employee.secondaryAddressLine2 || "",
      secondaryCity: employee.secondaryCity || "",
      secondaryState: employee.secondaryState || "",
      secondaryZip: employee.secondaryZip || "",

      personalEmail: employee.personalEmail || employee.email || "",
      workEmail: employee.workEmail || "",
      cellPhone: employee.cellPhone || employee.phone || "",
      workPhone: employee.workPhone || "",

      workAuthorization:
        employee.workAuthorization || employee.visaStatus || "",
      workAuthorizationStartDate: employee.workAuthorizationStartDate || "",
      workAuthorizationEndDate: employee.workAuthorizationEndDate || "",
      employmentStartDate:
        employee.employmentStartDate ||
        employee.startingDate ||
        employee.startDate ||
        "",
      employmentEndDate: employee.employmentEndDate || "",

      emergencyContacts: Array.isArray(employee.emergencyContacts)
        ? employee.emergencyContacts
        : [],
    };
  }

  async function handleEditClick(employee) {
    const employeeId = getEmployeeId(employee);

    if (!employeeId) {
      setError("Employee ID is missing");
      return;
    }

    try {
      setDetailLoading(true);
      setError("");
      setSuccessMessage("");

      const data = await getEmployeeById(employeeId);

      console.log(data);

      setSelectedEmployee(data);
      setPersonalInfoForm(buildPersonalInfoForm(data));
    } catch (err) {
      setError(err.message || "Failed to load employee information");
    } finally {
      setDetailLoading(false);
    }
  }

  function handlePersonalInfoChange(event) {
    const { name, value } = event.target;

    setPersonalInfoForm((prev) => ({
      ...prev,
      [name]: value,
    }));
  }

  async function handlePersonalInfoSave(event) {
    event.preventDefault();

    if (!selectedEmployee || !personalInfoForm) return;

    const employeeId = getEmployeeId(selectedEmployee);

    if (!employeeId) {
      setError("Employee ID is missing");
      return;
    }

    try {
      setSaving(true);
      setError("");
      setSuccessMessage("");

      const updatedEmployee = {
        ...selectedEmployee,
        ...personalInfoForm,
      };

      await updateEmployee(employeeId, updatedEmployee);

      setSuccessMessage("Employee personal information has been updated.");

      await loadEmployees();

      const refreshedEmployee = await getEmployeeById(employeeId);
      setSelectedEmployee(refreshedEmployee);
      setPersonalInfoForm(buildPersonalInfoForm(refreshedEmployee));
    } catch (err) {
      setError(err.message || "Failed to update employee information");
    } finally {
      setSaving(false);
    }
  }

  function closePersonalInfoSection() {
    setSelectedEmployee(null);
    setPersonalInfoForm(null);
    setSuccessMessage("");
  }

  const totalPages = Math.max(1, Math.ceil(employees.length / ITEMS_PER_PAGE));

  const startIndex = (currentPage - 1) * ITEMS_PER_PAGE;

  const currentEmployees = employees.slice(
    startIndex,
    startIndex + ITEMS_PER_PAGE,
  );

  function goPreviousPage() {
    setCurrentPage((prev) => Math.max(prev - 1, 1));
  }

  function goNextPage() {
    setCurrentPage((prev) => Math.min(prev + 1, totalPages));
  }

  return (
    <div className="employee-profiles-page">
      <div className="employee-profiles-container">
        <form className="employee-search-bar" onSubmit={handleSearch}>
          <input
            type="text"
            placeholder="Search by name, SSN, starting date, or visa status"
            value={keyword}
            onChange={(event) => setKeyword(event.target.value)}
          />

          <button type="submit">Search</button>

          <button
            type="button"
            className="reset-button"
            onClick={() => {
              setKeyword("");
              loadEmployees();
            }}
          >
            Reset
          </button>
        </form>

        {error && <div className="employee-error-message">{error}</div>}

        <div className="employee-card-list">
          {loading && (
            <div className="employee-empty-message">Loading employees...</div>
          )}

          {!loading && currentEmployees.length === 0 && (
            <div className="employee-empty-message">No employees found.</div>
          )}

          {!loading &&
            currentEmployees.map((employee, index) => {
              const employeeId = getEmployeeId(employee);
              const isSelected =
                selectedEmployee &&
                getEmployeeId(selectedEmployee) === employeeId;

              return (
                <div
                  className={`employee-card ${isSelected ? "selected-card" : ""}`}
                  key={employeeId ?? index}
                >
                  <div className="employee-card-name-section">
                    <div className="employee-avatar">
                      {getEmployeeName(employee).charAt(0).toUpperCase()}
                    </div>

                    <div className="employee-name-text">
                      <h3>{getEmployeeName(employee)}</h3>
                      <p>{employee.Email || employee.email || "No email"}</p>
                    </div>
                  </div>

                  <div className="employee-card-info">
                    <span>Name</span>
                    <strong>{getEmployeeName(employee)}</strong>
                  </div>

                  <div className="employee-card-info">
                    <span>SSN</span>
                    <strong>{maskSsn(employee.SSN || employee.Ssn || employee.ssn)}</strong>
                  </div>

                  <div className="employee-card-info">
                    <span>Starting Date</span>
                    <strong>{getStartingDate(employee)}</strong>
                  </div>

                  <div className="employee-card-info">
                    <span>Visa Status</span>
                    <strong>{getVisaStatus(employee)}</strong>
                  </div>

                  <button
                    type="button"
                    className="employee-edit-button"
                    onClick={() => handleEditClick(employee)}
                  >
                    Edit
                  </button>
                </div>
              );
            })}
        </div>

        <div className="employee-pagination">
          <div className="pagination-buttons">
            <button
              type="button"
              onClick={goPreviousPage}
              disabled={currentPage === 1}
            >
              Previous
            </button>

            <button
              type="button"
              onClick={goNextPage}
              disabled={currentPage === totalPages}
            >
              Next
            </button>
          </div>

          <span>
            Page {currentPage} of {totalPages}
          </span>
        </div>

        {detailLoading && (
          <div className="personal-info-loading">
            Loading personal information...
          </div>
        )}

        {selectedEmployee && personalInfoForm && !detailLoading && (
          <div className="personal-info-section">
            <div className="personal-info-section-header">
              <div>
                <h2>Personal Information</h2>
                <p>
                  Editing {personalInfoForm.firstName}{" "}
                  {personalInfoForm.lastName}
                </p>
              </div>

              <button
                type="button"
                className="close-detail-button"
                onClick={closePersonalInfoSection}
              >
                Close
              </button>
            </div>

            {successMessage && (
              <div className="personal-info-success">{successMessage}</div>
            )}

            <form className="personal-info-form" onSubmit={handlePersonalInfoSave}>
  <div className="form-section">
    <h3>Name Section</h3>

    <div className="name-section-layout">
      <div className="avatar-preview">
        {personalInfoForm.avatar ? (
          <img src={personalInfoForm.avatar} alt="Employee avatar" />
        ) : (
          <span>
            {(personalInfoForm.legalName || personalInfoForm.firstName || "E")
              .charAt(0)
              .toUpperCase()}
          </span>
        )}
      </div>

      <div className="form-grid">
        <label>
          Legal Name
          <input
            type="text"
            name="legalName"
            value={personalInfoForm.legalName}
            onChange={handlePersonalInfoChange}
          />
        </label>

        <label>
          Preferred Name
          <input
            type="text"
            name="preferredName"
            value={personalInfoForm.preferredName}
            onChange={handlePersonalInfoChange}
          />
        </label>

        <label>
          Avatar URL
          <input
            type="text"
            name="avatar"
            value={personalInfoForm.avatar}
            onChange={handlePersonalInfoChange}
          />
        </label>

        <label>
          Date of Birth
          <input
            type="date"
            name="dateOfBirth"
            value={personalInfoForm.dateOfBirth}
            onChange={handlePersonalInfoChange}
          />
        </label>

        <label>
          Age
          <input
            type="text"
            value={getAge(personalInfoForm.dateOfBirth)}
            disabled
          />
        </label>

        <label>
          Gender
          <select
            name="gender"
            value={personalInfoForm.gender}
            onChange={handlePersonalInfoChange}
          >
            <option value="">Select gender</option>
            <option value="Male">Male</option>
            <option value="Female">Female</option>
            <option value="Other">Other</option>
            <option value="Prefer not to say">Prefer not to say</option>
          </select>
        </label>

        <label>
          SSN Last Four Digits
          <input
            type="text"
            value={showLastFourSsn(personalInfoForm.ssn)}
            disabled
          />
        </label>
      </div>
    </div>
  </div>

  <div className="form-section">
    <h3>Address Section</h3>

    <h4>Primary Address</h4>
    <div className="form-grid">
      <label>
        Address Line 1
        <input
          type="text"
          name="primaryAddressLine1"
          value={personalInfoForm.primaryAddressLine1}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Address Line 2
        <input
          type="text"
          name="primaryAddressLine2"
          value={personalInfoForm.primaryAddressLine2}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        City
        <input
          type="text"
          name="primaryCity"
          value={personalInfoForm.primaryCity}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        State
        <input
          type="text"
          name="primaryState"
          value={personalInfoForm.primaryState}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Zip
        <input
          type="text"
          name="primaryZip"
          value={personalInfoForm.primaryZip}
          onChange={handlePersonalInfoChange}
        />
      </label>
    </div>

    <h4>Secondary Address</h4>
    <div className="form-grid">
      <label>
        Address Line 1
        <input
          type="text"
          name="secondaryAddressLine1"
          value={personalInfoForm.secondaryAddressLine1}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Address Line 2
        <input
          type="text"
          name="secondaryAddressLine2"
          value={personalInfoForm.secondaryAddressLine2}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        City
        <input
          type="text"
          name="secondaryCity"
          value={personalInfoForm.secondaryCity}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        State
        <input
          type="text"
          name="secondaryState"
          value={personalInfoForm.secondaryState}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Zip
        <input
          type="text"
          name="secondaryZip"
          value={personalInfoForm.secondaryZip}
          onChange={handlePersonalInfoChange}
        />
      </label>
    </div>
  </div>

  <div className="form-section">
    <h3>Contact Info Section</h3>

    <div className="form-grid">
      <label>
        Personal Email
        <input
          type="email"
          name="personalEmail"
          value={personalInfoForm.personalEmail}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Work Email
        <input
          type="email"
          name="workEmail"
          value={personalInfoForm.workEmail}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Cell Phone
        <input
          type="text"
          name="cellPhone"
          value={personalInfoForm.cellPhone}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Work Phone
        <input
          type="text"
          name="workPhone"
          value={personalInfoForm.workPhone}
          onChange={handlePersonalInfoChange}
        />
      </label>
    </div>
  </div>

  <div className="form-section">
    <h3>Employment Section</h3>

    <div className="form-grid">
      <label>
        Work Authorization
        <input
          type="text"
          name="workAuthorization"
          value={personalInfoForm.workAuthorization}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Work Authorization Start Date
        <input
          type="date"
          name="workAuthorizationStartDate"
          value={personalInfoForm.workAuthorizationStartDate}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Work Authorization End Date
        <input
          type="date"
          name="workAuthorizationEndDate"
          value={personalInfoForm.workAuthorizationEndDate}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Employment Start Date
        <input
          type="date"
          name="employmentStartDate"
          value={personalInfoForm.employmentStartDate}
          onChange={handlePersonalInfoChange}
        />
      </label>

      <label>
        Employment End Date
        <input
          type="date"
          name="employmentEndDate"
          value={personalInfoForm.employmentEndDate}
          onChange={handlePersonalInfoChange}
        />
      </label>
    </div>

    <div className="emergency-contact-header">
      <h4>Emergency Contact</h4>

      <button type="button" onClick={addEmergencyContact}>
        Add Contact
      </button>
    </div>

    <div className="emergency-contact-list">
      {personalInfoForm.emergencyContacts.length === 0 && (
        <div className="empty-contact-message">
          No emergency contacts found.
        </div>
      )}

      {personalInfoForm.emergencyContacts.map((contact, index) => (
        <div className="emergency-contact-card" key={index}>
          <div className="form-grid">
            <label>
              Full Name
              <input
                type="text"
                value={contact.fullName || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(
                    index,
                    "fullName",
                    event.target.value
                  )
                }
              />
            </label>

            <label>
              Phone
              <input
                type="text"
                value={contact.phone || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(
                    index,
                    "phone",
                    event.target.value
                  )
                }
              />
            </label>

            <label>
              Address
              <input
                type="text"
                value={contact.address || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(
                    index,
                    "address",
                    event.target.value
                  )
                }
              />
            </label>
          </div>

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
  </div>

  {(() => {
    const visaList = getVisaStatusList(selectedEmployee);
    if (!visaList || visaList.length === 0) return null;

    return (
      <div className="form-section">
        <h3>Visa Status</h3>
        <div className="visa-status-list">
          {visaList.map((visa, index) => {
            const visaType = visa.visaType || visa.VisaType;
            const activeFlag = visa.activeFlag ?? visa.ActiveFlag;
            const startDate = visa.startDate || visa.StartDate;
            const endDate = visa.endDate || visa.EndDate;
            const lastModDate =
              visa.lastModificationDate || visa.LastModificationDate;
            const visaId = visa.id || visa.ID;

            return (
              <div className="visa-status-card" key={visaId || index}>
                {visaType && (
                  <div className="visa-status-row">
                    <span className="visa-label">Visa Type</span>
                    <span className="visa-value">{visaType}</span>
                  </div>
                )}

                {activeFlag !== undefined && activeFlag !== null && (
                  <div className="visa-status-row">
                    <span className="visa-label">Status</span>
                    <span
                      className={`visa-badge ${
                        activeFlag ? "visa-badge--active" : "visa-badge--inactive"
                      }`}
                    >
                      {activeFlag ? "Active" : "Inactive"}
                    </span>
                  </div>
                )}

                {formatDate(startDate) && (
                  <div className="visa-status-row">
                    <span className="visa-label">Start Date</span>
                    <span className="visa-value">{formatDate(startDate)}</span>
                  </div>
                )}

                {formatDate(endDate) && (
                  <div className="visa-status-row">
                    <span className="visa-label">End Date</span>
                    <span className="visa-value">{formatDate(endDate)}</span>
                  </div>
                )}

                {formatDate(lastModDate) && (
                  <div className="visa-status-row">
                    <span className="visa-label">Last Modified</span>
                    <span className="visa-value">{formatDate(lastModDate)}</span>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>
    );
  })()}

  <div className="personal-info-actions">
    <button
      type="button"
      className="cancel-button"
      onClick={closePersonalInfoSection}
    >
      Cancel
    </button>

    <button type="submit" className="save-button" disabled={saving}>
      {saving ? "Saving..." : "Save Changes"}
    </button>
  </div>
</form>
          </div>
        )}
      </div>
    </div>
  );
}

export default EmployeeProfiles;
