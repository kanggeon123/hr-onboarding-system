import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import {
  addReportComment,
  assignEmployeeToHouse,
  createFacility,
  deleteFacility,
  getHouseById,
  getReportById,
  getReportsByHouseId,
  updateFacility,
  updateReportComment,
  updateReportStatus,
} from "../../services/housingService";

const REPORT_STATUSES = ["Open", "In Progress", "Closed"];

function HRHouseDetailPage() {
  const { houseId } = useParams();
  const navigate = useNavigate();

  const [house, setHouse] = useState(null);
  const [reports, setReports] = useState([]);

  const [pageInfo, setPageInfo] = useState({
    pageNumber: 0,
    pageSize: 5,
    totalPages: 0,
    last: true,
  });

  const [facilityForm, setFacilityForm] = useState({
    type: "",
    description: "",
    quantity: "",
  });

  const [editingFacilityId, setEditingFacilityId] = useState(null);
  const [isFacilityModalOpen, setIsFacilityModalOpen] = useState(false);

  const [selectedReport, setSelectedReport] = useState(null);

  const [assignEmployeeId, setAssignEmployeeId] = useState("");
  const [assignLoading, setAssignLoading] = useState(false);
  const currentOccupants = house?.residents?.length || 0;
  const maxOccupants = house?.maxOccupant || house?.maxOccupants || 0;
  const isHouseFull = maxOccupants > 0 && currentOccupants >= maxOccupants;

  const [commentText, setCommentText] = useState("");
  const [editingCommentId, setEditingCommentId] = useState(null);
  const [editingCommentText, setEditingCommentText] = useState("");

  const [loading, setLoading] = useState(true);
  const [reportLoading, setReportLoading] = useState(false);
  const [error, setError] = useState("");

  const currentEmployeeId =
    localStorage.getItem("employeeId") ||
    localStorage.getItem("userId") ||
    "HR_USER";

  useEffect(() => {
    loadPage(0);
  }, [houseId]);

  async function loadPage(pageNumber = pageInfo.pageNumber) {
    try {
      setLoading(true);
      setError("");

      const houseData = await getHouseById(houseId);
      const reportData = await getReportsByHouseId(houseId, pageNumber, 5);

      setHouse(houseData);

      setReports(reportData.content || []);

      setPageInfo({
        pageNumber: reportData.pageNumber,
        pageSize: reportData.pageSize,
        totalPages: reportData.totalPages,
        last: reportData.last,
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function handleFacilityChange(event) {
    const { name, value } = event.target;

    setFacilityForm({
      ...facilityForm,
      [name]: value,
    });
  }

  function validateFacilityForm() {
    if (!facilityForm.type.trim()) {
      return "Facility type is required";
    }

    if (!Number.isInteger(Number(facilityForm.quantity))) {
      return "Quantity must be integer";
    }

    if (Number(facilityForm.quantity) < 0) {
      return "Quantity cannot be negative";
    }

    return "";
  }

  async function handleFacilitySubmit(event) {
    event.preventDefault();

    const validationError = validateFacilityForm();

    if (validationError) {
      setError(validationError);
      return;
    }

    try {
      setError("");

      const requestBody = {
        type: facilityForm.type,
        description: facilityForm.description,
        quantity: Number(facilityForm.quantity),
      };

      if (editingFacilityId) {
        await updateFacility(editingFacilityId, requestBody);
      } else {
        await createFacility(houseId, requestBody);
      }

      setFacilityForm({
        type: "",
        description: "",
        quantity: "",
      });

      setEditingFacilityId(null);
      setIsFacilityModalOpen(false);

      await loadPage(pageInfo.pageNumber);
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAssignEmployee() {
    if (!assignEmployeeId.trim()) {
      setError("Please enter an employee ID");
      return;
    }

    try {
      setAssignLoading(true);
      setError("");

      await assignEmployeeToHouse(assignEmployeeId.trim(), houseId);

      setAssignEmployeeId("");

      await loadPage(pageInfo.pageNumber);
    } catch (err) {
      setError(err.message);
    } finally {
      setAssignLoading(false);
    }
  }

  function handleEditFacility(facility) {
    setEditingFacilityId(facility.facilityId);

    setFacilityForm({
      type: facility.type || "",
      description: facility.description || "",
      quantity: String(facility.quantity ?? ""),
    });

    setIsFacilityModalOpen(true);
  }

  async function handleDeleteFacility(facilityId) {
    const confirmed = window.confirm(
      "Are you sure you want to delete this facility?",
    );

    if (!confirmed) {
      return;
    }

    try {
      setError("");

      await deleteFacility(facilityId);

      await loadPage(pageInfo.pageNumber);
    } catch (err) {
      setError(err.message);
    }
  }

  async function openReportDetail(reportId) {
    try {
      setReportLoading(true);
      setError("");

      const data = await getReportById(reportId);

      setSelectedReport(data);

      setCommentText("");
      setEditingCommentId(null);
      setEditingCommentText("");
    } catch (err) {
      setError(err.message);
    } finally {
      setReportLoading(false);
    }
  }

  async function refreshSelectedReport() {
    if (!selectedReport?.reportId) {
      return;
    }

    const detail = await getReportById(selectedReport.reportId);

    setSelectedReport(detail);

    const reportData = await getReportsByHouseId(
      houseId,
      pageInfo.pageNumber,
      pageInfo.pageSize,
    );

    setReports(reportData.content || []);
  }

  async function handleStatusChange(event) {
    try {
      setError("");

      await updateReportStatus(selectedReport.reportId, event.target.value);

      await refreshSelectedReport();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAddComment(event) {
    event.preventDefault();

    if (!commentText.trim()) {
      setError("Comment cannot be empty");
      return;
    }

    try {
      setError("");

      await addReportComment(selectedReport.reportId, {
        employeeId: currentEmployeeId,
        comment: commentText,
      });

      setCommentText("");

      await refreshSelectedReport();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleUpdateComment(commentId) {
    if (!editingCommentText.trim()) {
      setError("Comment cannot be empty");
      return;
    }

    try {
      setError("");

      await updateReportComment(commentId, {
        employeeId: currentEmployeeId,
        comment: editingCommentText,
      });

      setEditingCommentId(null);
      setEditingCommentText("");

      await refreshSelectedReport();
    } catch (err) {
      setError(err.message);
    }
  }

  function formatDate(value) {
    if (!value) {
      return "N/A";
    }

    return new Date(value).toLocaleString();
  }

  function getResidentName(resident) {
    return (
      resident.preferredName ||
      resident.firstName ||
      `${resident.firstName || ""} ${resident.lastName || ""}`.trim()
    );
  }

  if (loading) {
    return <h2>Loading house detail...</h2>;
  }

  if (!house) {
    return <h2>House not found</h2>;
  }

  return (
    <div style={{ padding: "20px" }}>
      <button onClick={() => navigate("/hr/housing")}>Back</button>
      <h1>House Detail</h1>

      {error && <p style={{ color: "red" }}>{error}</p>}

      <section>
        <h2>Basic House Information</h2>

        <p>
          <strong>Address:</strong> {house.address}
        </p>

        <p>
          <strong>Max Occupant:</strong> {house.maxOccupant}
        </p>

        <p>
          <strong>Current Residents:</strong> {house.residents?.length || 0}
        </p>

        <p>
          <strong>Landlord:</strong> {house.landlordFullName}
        </p>

        <p>
          <strong>Phone:</strong> {house.landlordPhone || "N/A"}
        </p>

        <p>
          <strong>Email:</strong> {house.landlordEmail || "N/A"}
        </p>
      </section>

      <hr />

      <section>
        <div
          style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
          }}
        >
          <h2>Facility Information</h2>

          <button
            onClick={() => {
              setEditingFacilityId(null);

              setFacilityForm({
                type: "",
                description: "",
                quantity: "",
              });

              setIsFacilityModalOpen(true);
            }}
          >
            Add Facility
          </button>
        </div>

        <table border="1" cellPadding="10">
          <thead>
            <tr>
              <th>ID</th>
              <th>Type</th>
              <th>Description</th>
              <th>Quantity</th>
              <th>Action</th>
            </tr>
          </thead>

          <tbody>
            {house.facilities?.length > 0 ? (
              house.facilities.map((facility) => (
                <tr key={facility.facilityId}>
                  <td>{facility.facilityId}</td>
                  <td>{facility.type}</td>
                  <td>{facility.description || "N/A"}</td>
                  <td>{facility.quantity}</td>

                  <td>
                    <button onClick={() => handleEditFacility(facility)}>
                      Edit
                    </button>

                    <button
                      style={{ marginLeft: "10px" }}
                      onClick={() => handleDeleteFacility(facility.facilityId)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="5">No facilities found</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>

      <hr />

      <section>
        <h2>Facility Reports</h2>

        <table border="1" cellPadding="10">
          <thead>
            <tr>
              <th>ID</th>
              <th>Title</th>
              <th>Status</th>
              <th>Create Date</th>
              <th>Action</th>
            </tr>
          </thead>

          <tbody>
            {reports.length > 0 ? (
              reports.map((report) => (
                <tr key={report.reportId}>
                  <td>{report.reportId}</td>

                  <td>{report.title}</td>

                  <td>{report.status}</td>

                  <td>{formatDate(report.createDate)}</td>

                  <td>
                    <button onClick={() => openReportDetail(report.reportId)}>
                      View Detail
                    </button>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="5">No reports found</td>
              </tr>
            )}
          </tbody>
        </table>

        <br />

        <button
          disabled={pageInfo.pageNumber <= 0}
          onClick={() => loadPage(pageInfo.pageNumber - 1)}
        >
          Previous
        </button>

        <span style={{ margin: "0 10px" }}>
          Page {pageInfo.pageNumber + 1} / {pageInfo.totalPages || 1}
        </span>

        <button
          disabled={pageInfo.last}
          onClick={() => loadPage(pageInfo.pageNumber + 1)}
        >
          Next
        </button>
      </section>

      <hr />

      <section>
        <h2>Residents</h2>

        {!isHouseFull ? (
          <div style={{ marginBottom: "16px" }}>
            <h3>Assign Employee to This House</h3>

            <input
              type="text"
              placeholder="Enter employee ID"
              value={assignEmployeeId}
              onChange={(event) => setAssignEmployeeId(event.target.value)}
              style={{ marginRight: "8px" }}
            />

            <button onClick={handleAssignEmployee} disabled={assignLoading}>
              {assignLoading ? "Assigning..." : "Assign Employee"}
            </button>
          </div>
        ) : (
          <p style={{ color: "red", marginBottom: "16px" }}>
            This house is full. You cannot assign more employees.
          </p>
        )}

        <table border="1" cellPadding="10">
          <thead>
            <tr>
              <th>Name</th>
              <th>Phone</th>
              <th>Email</th>
            </tr>
          </thead>
          <tbody>
            {house.residents?.length > 0 ? (
              house.residents.map((resident) => (
                <tr key={resident.id || resident.userId}>
                  <td>{getResidentName(resident)}</td>

                  <td>{resident.cellPhone || "N/A"}</td>

                  <td>{resident.email || "N/A"}</td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="3">No residents found</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>

      {isFacilityModalOpen && (
        <div
          style={{
            position: "fixed",
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            background: "rgba(0,0,0,0.4)",
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            zIndex: 1000,
          }}
        >
          <div
            style={{
              background: "white",
              padding: "20px",
              width: "400px",
              borderRadius: "8px",
            }}
          >
            <h2>{editingFacilityId ? "Edit Facility" : "Add Facility"}</h2>

            <form onSubmit={handleFacilitySubmit}>
              <div>
                <label>Type</label>
                <br />

                <input
                  name="type"
                  value={facilityForm.type}
                  onChange={handleFacilityChange}
                />
              </div>

              <div>
                <label>Description</label>
                <br />

                <input
                  name="description"
                  value={facilityForm.description}
                  onChange={handleFacilityChange}
                />
              </div>

              <div>
                <label>Quantity</label>
                <br />

                <input
                  name="quantity"
                  type="number"
                  min="0"
                  step="1"
                  value={facilityForm.quantity}
                  onChange={handleFacilityChange}
                />
              </div>

              <br />

              <button type="submit">
                {editingFacilityId ? "Update" : "Create"}
              </button>

              <button
                type="button"
                style={{ marginLeft: "10px" }}
                onClick={() => {
                  setIsFacilityModalOpen(false);

                  setEditingFacilityId(null);

                  setFacilityForm({
                    type: "",
                    description: "",
                    quantity: "",
                  });
                }}
              >
                Cancel
              </button>
            </form>
          </div>
        </div>
      )}

      {reportLoading && <h3>Loading report detail...</h3>}

      {selectedReport && (
        <div
          style={{
            position: "fixed",
            top: "5%",
            left: "20%",
            width: "60%",
            maxHeight: "85%",
            overflowY: "auto",
            background: "white",
            border: "1px solid black",
            padding: "20px",
            zIndex: 1000,
          }}
        >
          <button onClick={() => setSelectedReport(null)}>Close</button>

          <h2>Report Detail</h2>

          <p>
            <strong>Title:</strong> {selectedReport.title}
          </p>

          <p>
            <strong>Description:</strong> {selectedReport.description}
          </p>

          <p>
            <strong>Status:</strong>{" "}
            <select value={selectedReport.status} onChange={handleStatusChange}>
              {REPORT_STATUSES.map((status) => (
                <option key={status} value={status}>
                  {status}
                </option>
              ))}
            </select>
          </p>

          <h3>Comments</h3>

          {selectedReport.comments?.length > 0 ? (
            selectedReport.comments.map((comment) => (
              <div
                key={comment.detailId}
                style={{
                  border: "1px solid #ccc",
                  padding: "10px",
                  marginBottom: "10px",
                }}
              >
                <p>
                  <strong>Created By:</strong> {comment.employeeId}
                </p>

                <p>
                  <strong>Date:</strong> {formatDate(comment.commentDate)}
                </p>

                {editingCommentId === comment.detailId ? (
                  <div>
                    <textarea
                      rows="3"
                      style={{
                        width: "100%",
                      }}
                      value={editingCommentText}
                      onChange={(e) => setEditingCommentText(e.target.value)}
                    />

                    <br />

                    <button
                      onClick={() => handleUpdateComment(comment.detailId)}
                    >
                      Save
                    </button>

                    <button
                      style={{
                        marginLeft: "10px",
                      }}
                      onClick={() => {
                        setEditingCommentId(null);

                        setEditingCommentText("");
                      }}
                    >
                      Cancel
                    </button>
                  </div>
                ) : (
                  <div>
                    <p>{comment.comment}</p>

                    {String(comment.employeeId) ===
                      String(currentEmployeeId) && (
                      <button
                        onClick={() => {
                          setEditingCommentId(comment.detailId);

                          setEditingCommentText(comment.comment || "");
                        }}
                      >
                        Edit Comment
                      </button>
                    )}
                  </div>
                )}
              </div>
            ))
          ) : (
            <p>No comments yet</p>
          )}

          <h3>Add Comment</h3>

          <form onSubmit={handleAddComment}>
            <textarea
              rows="4"
              style={{ width: "100%" }}
              value={commentText}
              onChange={(e) => setCommentText(e.target.value)}
            />

            <br />

            <button type="submit">Add Comment</button>
          </form>
        </div>
      )}
    </div>
  );
}

export default HRHouseDetailPage;
