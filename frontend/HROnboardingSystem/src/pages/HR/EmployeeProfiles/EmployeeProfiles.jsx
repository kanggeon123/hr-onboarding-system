import { useEffect, useState } from "react";
import { useSelector } from "react-redux";
import {
  getAllEmployees,
  searchEmployees,
  getEmployeeByUserId,
  getEmployeeById,
  updateEmployee,
} from "../../../services/employeeService";
import { isHr } from "../../../constants/auth";

import "./EmployeeProfiles.scss";

const ITEMS_PER_PAGE = 5;

function EmployeeProfiles() {
  const currentUser = useSelector((state) => state.user.user);
  const readOnly = isHr(currentUser?.roles ?? []);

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
    // API returns visaStatuses (plural); fall back to legacy field names
    const visaStatus =
      employee.visaStatuses ||
      employee.VisaStatuses ||
      employee.VisaStatus ||
      employee.visaStatus;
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
          firstName: "",
          lastName: "",
          fullName: "",
          phone: "",
          email: "",
          relationship: "",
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

  // Convert an ISO date string to YYYY-MM-DD format required by <input type="date">
  function toDateInputValue(dateStr) {
    if (!dateStr) return "";
    const date = new Date(dateStr);
    if (Number.isNaN(date.getTime())) return "";
    return date.toISOString().slice(0, 10);
  }

  function buildPersonalInfoForm(employee) {
    // Extract primary address (index 0) and secondary address (index 1) from the addresses array
    const addresses = Array.isArray(employee.addresses) ? employee.addresses : [];
    const primaryAddr = addresses[0] || {};
    const secondaryAddr = addresses[1] || {};

    // Filter contacts of type "Emergency" and normalise field names for the form
    const allContacts = Array.isArray(employee.contacts) ? employee.contacts : [];
    const emergencyContacts = allContacts
      .filter((c) => (c.type || c.Type || "").toLowerCase() === "emergency")
      .map((c) => ({
        firstName: c.firstName || "",
        lastName: c.lastName || "",
        fullName: c.fullName || `${c.firstName || ""} ${c.lastName || ""}`.trim(),
        phone: c.phone || c.cellPhone || c.alternatePhone || "",
        email: c.email || "",
        relationship: c.relationship || "",
      }));

    return {
      firstName: employee.firstName || "",
      middleName: employee.middleName || "",
      lastName: employee.lastName || "",
      preferredName: employee.preferredName || "",

      dateOfBirth: toDateInputValue(employee.dateOfBirth),
      gender: employee.gender || "",
      // API returns ssnLastFour; fall back to legacy ssn field
      ssn: employee.ssn || employee.ssnLastFour || "",

      driverLicense: employee.driverLicense || "",
      driverLicenseExpiration: toDateInputValue(employee.driverLicenseExpiration),

      // Address fields unpacked from the addresses array
      primaryAddressLine1: primaryAddr.addressLine1 || primaryAddr.AddressLine1 || "",
      primaryAddressLine2: primaryAddr.addressLine2 || primaryAddr.AddressLine2 || "",
      primaryCity: primaryAddr.city || primaryAddr.City || "",
      primaryState: primaryAddr.state || primaryAddr.State || "",
      primaryZip: primaryAddr.zipCode || primaryAddr.ZipCode || "",

      secondaryAddressLine1: secondaryAddr.addressLine1 || secondaryAddr.AddressLine1 || "",
      secondaryAddressLine2: secondaryAddr.addressLine2 || secondaryAddr.AddressLine2 || "",
      secondaryCity: secondaryAddr.city || secondaryAddr.City || "",
      secondaryState: secondaryAddr.state || secondaryAddr.State || "",
      secondaryZip: secondaryAddr.zipCode || secondaryAddr.ZipCode || "",

      personalEmail: employee.personalEmail || employee.email || "",
      cellPhone: employee.cellPhone || employee.phone || "",
      alternatePhone: employee.alternatePhone || "",

      employmentStartDate: toDateInputValue(
        employee.employmentStartDate || employee.startingDate || employee.startDate
      ),
      employmentEndDate: toDateInputValue(employee.employmentEndDate),

      emergencyContacts,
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
                    <strong>{showLastFourSsn(employee.SSN || employee.Ssn || employee.ssn)}</strong>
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
                  {readOnly ? "Viewing" : "Editing"} {personalInfoForm.firstName}{" "}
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

    <div className="form-grid">
      <label>
        First Name
        <input
          type="text"
          name="firstName"
          value={personalInfoForm.firstName}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Middle Name
        <input
          type="text"
          name="middleName"
          value={personalInfoForm.middleName}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Last Name
        <input
          type="text"
          name="lastName"
          value={personalInfoForm.lastName}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Preferred Name
        <input
          type="text"
          name="preferredName"
          value={personalInfoForm.preferredName}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Date of Birth
        <input
          type="date"
          name="dateOfBirth"
          value={personalInfoForm.dateOfBirth}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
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
          disabled={readOnly}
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
          disabled={readOnly}
        />
      </label>

      <label>
        Address Line 2
        <input
          type="text"
          name="primaryAddressLine2"
          value={personalInfoForm.primaryAddressLine2}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        City
        <input
          type="text"
          name="primaryCity"
          value={personalInfoForm.primaryCity}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        State
        <input
          type="text"
          name="primaryState"
          value={personalInfoForm.primaryState}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Zip
        <input
          type="text"
          name="primaryZip"
          value={personalInfoForm.primaryZip}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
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
          disabled={readOnly}
        />
      </label>

      <label>
        Address Line 2
        <input
          type="text"
          name="secondaryAddressLine2"
          value={personalInfoForm.secondaryAddressLine2}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        City
        <input
          type="text"
          name="secondaryCity"
          value={personalInfoForm.secondaryCity}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        State
        <input
          type="text"
          name="secondaryState"
          value={personalInfoForm.secondaryState}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Zip
        <input
          type="text"
          name="secondaryZip"
          value={personalInfoForm.secondaryZip}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>
    </div>
  </div>

  <div className="form-section">
    <h3>Contact Info Section</h3>

    <div className="form-grid">
      <label>
        Email
        <input
          type="email"
          name="personalEmail"
          value={personalInfoForm.personalEmail}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Cell Phone
        <input
          type="text"
          name="cellPhone"
          value={personalInfoForm.cellPhone}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Alternate Phone
        <input
          type="text"
          name="alternatePhone"
          value={personalInfoForm.alternatePhone}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>
    </div>
  </div>

  <div className="form-section">
    <h3>Employment Section</h3>

    <div className="form-grid">
      <label>
        Employment Start Date
        <input
          type="date"
          name="employmentStartDate"
          value={personalInfoForm.employmentStartDate}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Employment End Date
        <input
          type="date"
          name="employmentEndDate"
          value={personalInfoForm.employmentEndDate}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Driver License
        <input
          type="text"
          name="driverLicense"
          value={personalInfoForm.driverLicense}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>

      <label>
        Driver License Expiration
        <input
          type="date"
          name="driverLicenseExpiration"
          value={personalInfoForm.driverLicenseExpiration}
          onChange={handlePersonalInfoChange}
          disabled={readOnly}
        />
      </label>
    </div>

    <div className="emergency-contact-header">
      <h4>Emergency Contact</h4>

      {!readOnly && (
        <button type="button" onClick={addEmergencyContact}>
          Add Contact
        </button>
      )}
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
              First Name
              <input
                type="text"
                value={contact.firstName || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(index, "firstName", event.target.value)
                }
                disabled={readOnly}
              />
            </label>

            <label>
              Last Name
              <input
                type="text"
                value={contact.lastName || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(index, "lastName", event.target.value)
                }
                disabled={readOnly}
              />
            </label>

            <label>
              Phone
              <input
                type="text"
                value={contact.phone || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(index, "phone", event.target.value)
                }
                disabled={readOnly}
              />
            </label>

            <label>
              Email
              <input
                type="email"
                value={contact.email || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(index, "email", event.target.value)
                }
                disabled={readOnly}
              />
            </label>

            <label>
              Relationship
              <input
                type="text"
                value={contact.relationship || ""}
                onChange={(event) =>
                  handleEmergencyContactChange(index, "relationship", event.target.value)
                }
                disabled={readOnly}
              />
            </label>
          </div>

          {!readOnly && (
            <button
              type="button"
              className="remove-contact-button"
              onClick={() => removeEmergencyContact(index)}
            >
              Remove
            </button>
          )}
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
      {readOnly ? "Close" : "Cancel"}
    </button>

    {!readOnly && (
      <button type="submit" className="save-button" disabled={saving}>
        {saving ? "Saving..." : "Save Changes"}
      </button>
    )}
  </div>
</form>
          </div>
        )}
      </div>
    </div>
  );
}

export default EmployeeProfiles;
