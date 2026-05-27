import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import {
  addReportComment,
  createReport,
  getMyHouse,
  getReportsByHouseId,
  getReportById,
  updateReportComment,
} from "../../services/housingService";

import { fetchEmployee } from '../../store/employeeSlice/employee.slice';

function EmployeeHousingPage() {
  const userId = useSelector((state) => state.user.user?.userId);

  const dispatch = useDispatch();
  const employee = useSelector((state) => state.employee.employee);
  const employeeId = employee?.id;

  const [house, setHouse] = useState(null);
  const [reports, setReports] = useState([]);
  const [selectedReport, setSelectedReport] = useState(null);

  const [pageInfo, setPageInfo] = useState({
    pageNumber: 0,
    pageSize: 5,
    totalPages: 0,
    last: true,
  });

  const [reportForm, setReportForm] = useState({
    facilityId: "",
    title: "",
    description: "",
    employeeId: ""
  });

  const [commentText, setCommentText] = useState("");
  const [editingCommentId, setEditingCommentId] = useState(null);
  const [editingCommentText, setEditingCommentText] = useState("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    loadEmployeeHousing();
  }, []);

  useEffect(() => {
    if (userId) {
      dispatch(fetchEmployee(userId));
    }
  }, [userId, dispatch]);


  async function loadEmployeeHousing(pageNumber = 0) {
    try {
      setLoading(true);
      setError("");

      const houseData = await getMyHouse(userId);

      const reportData = await getReportsByHouseId(
        houseData.houseId,
        pageNumber,
        5,
      );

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

  function handleReportFormChange(event) {
    const { name, value } = event.target;

    setReportForm({
      ...reportForm,
      [name]: value,
    });
  }
  async function handleCreateReport(event) {
    event.preventDefault();

    if (!reportForm.facilityId) {
      setError("Facility is required");
      return;
    }

    if (!reportForm.title.trim()) {
      setError("Title is required");
      return;
    }

    try {
      setError("");

      await createReport({
        facilityId: Number(reportForm.facilityId),
        employeeId,
        title: reportForm.title,
        description: reportForm.description,
      });

      setReportForm({
        facilityId: "",
        title: "",
        description: "",
      });

      await loadEmployeeHousing(0);
    } catch (err) {
      setError(err.message);
    }
  }

  async function openReportDetail(reportId) {
    try {
      setError("");

      const data = await getReportById(reportId);
      setSelectedReport(data);

      setCommentText("");
      setEditingCommentId(null);
      setEditingCommentText("");
    } catch (err) {
      setError(err.message);
    }
  }

  async function refreshSelectedReport() {
    if (!selectedReport?.reportId) {
      return;
    }

    const data = await getReportById(selectedReport.reportId);
    setSelectedReport(data);

    const reportData = await getReportsByHouseId(
      house.houseId,
      pageInfo.pageNumber,
      pageInfo.pageSize,
    );

    setReports(reportData.content || []);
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
        employeeId,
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
        employeeId,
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
      `${resident.firstName || ""} ${resident.lastName || ""}`.trim() ||
      "N/A"
    );
  }

  if (loading) {
    return <h2>Loading housing information...</h2>;
  }

  if (error && !house) {
    return <p style={{ color: "red" }}>{error}</p>;
  }

  return (
    <div style={{ padding: "20px" }}>
      <h1>My Housing</h1>

      {error && <p style={{ color: "red" }}>{error}</p>}

      <section>
        <h2>House Detail</h2>

        <p>
          <strong>Address:</strong> {house.address}
        </p>

        <p>
          <strong>Landlord:</strong> {house.landlordFullName}
        </p>

        <p>
          <strong>Landlord Phone:</strong> {house.landlordPhone || "N/A"}
        </p>

        <p>
          <strong>Landlord Email:</strong> {house.landlordEmail || "N/A"}
        </p>
      </section>

      <hr />

      <section>
        <h2>Roommates</h2>

        <table border="1" cellPadding="10">
          <thead>
            <tr>
              <th>Name</th>
              <th>Phone</th>
            </tr>
          </thead>

          <tbody>
            {house.residents?.length > 0 ? (
              house.residents.map((resident) => (
                <tr key={resident.id || resident.userId}>
                  <td>{getResidentName(resident)}</td>
                  <td>{resident.cellPhone || "N/A"}</td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="2">No roommates found</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>

      <hr />

      <section>
        <h2>Report Facility Issue</h2>

        <form onSubmit={handleCreateReport}>
          <div>
            <label>Facility</label>
            <br />

            <select
              name="facilityId"
              value={reportForm.facilityId}
              onChange={handleReportFormChange}
            >
              <option value="">Select facility</option>

              {house.facilities?.map((facility) => (
                <option key={facility.facilityId} value={facility.facilityId}>
                  {facility.type} - Quantity: {facility.quantity}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label>Title</label>
            <br />

            <input
              name="title"
              value={reportForm.title}
              onChange={handleReportFormChange}
            />
          </div>

          <div>
            <label>Description</label>
            <br />

            <textarea
              name="description"
              rows="4"
              value={reportForm.description}
              onChange={handleReportFormChange}
            />
          </div>

          <br />

          <button type="submit">Submit Report</button>
        </form>
      </section>

      <hr />

      <section>
        <h2>Facility Reports</h2>

        <table border="1" cellPadding="10">
          <thead>
            <tr>
              <th>Title</th>
              <th>Description</th>
              <th>Created By</th>
              <th>Report Date</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>

          <tbody>
            {reports.length > 0 ? (
              reports.map((report) => (
                <tr key={report.reportId}>
                  <td>{report.title}</td>
                  <td>{report.description || "N/A"}</td>
                  <td>{report.employeeId}</td>
                  <td>{formatDate(report.createDate)}</td>
                  <td>{report.status}</td>
                  <td>
                    <button onClick={() => openReportDetail(report.reportId)}>
                      View Detail
                    </button>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="6">No reports found</td>
              </tr>
            )}
          </tbody>
        </table>

        <br />

        <button
          disabled={pageInfo.pageNumber <= 0}
          onClick={() => loadEmployeeHousing(pageInfo.pageNumber - 1)}
        >
          Previous
        </button>

        <span style={{ margin: "0 10px" }}>
          Page {pageInfo.pageNumber + 1} / {pageInfo.totalPages || 1}
        </span>

        <button
          disabled={pageInfo.last}
          onClick={() => loadEmployeeHousing(pageInfo.pageNumber + 1)}
        >
          Next
        </button>
      </section>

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
            <strong>Description:</strong> {selectedReport.description || "N/A"}
          </p>

          <p>
            <strong>Created By:</strong> {selectedReport.employeeId}
          </p>

          <p>
            <strong>Report Date:</strong>{" "}
            {formatDate(selectedReport.createDate)}
          </p>

          <p>
            <strong>Status:</strong> {selectedReport.status}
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
                      style={{ width: "100%" }}
                      value={editingCommentText}
                      onChange={(event) =>
                        setEditingCommentText(event.target.value)
                      }
                    />

                    <br />

                    <button
                      onClick={() => handleUpdateComment(comment.detailId)}
                    >
                      Save
                    </button>

                    <button
                      style={{ marginLeft: "10px" }}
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

                    {String(comment.employeeId) === String(employeeId) && (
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
              onChange={(event) => setCommentText(event.target.value)}
            />

            <br />

            <button type="submit">Add Comment</button>
          </form>
        </div>
      )}
    </div>
  );
}

export default EmployeeHousingPage;
