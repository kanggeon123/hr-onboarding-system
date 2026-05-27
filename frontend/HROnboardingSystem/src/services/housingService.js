const API_BASE_URL =
  import.meta.env.VITE_HOUSING_SERVICE_URL || "http://localhost:10000";
const EMPLOYEE_API_BASE_URL = "http://localhost:10000";

function getAuthHeaders() {
  const token =
    localStorage.getItem("hr_auth_token") ||
    localStorage.getItem("token") ||
    localStorage.getItem("jwt");

  return {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function handleResponse(response) {
  if (!response.ok) {
    const errorData = await response.json().catch(() => null);
    throw new Error(
      errorData?.message || `Request failed with ${response.status}`,
    );
  }

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();

  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

export async function getMyHouse(userID) {
  const response = await fetch(
    `${API_BASE_URL}/houses/my-house?UserID=${userID}`,
    {
      headers: getAuthHeaders(),
    },
  );

  return handleResponse(response);
}

export async function getAllHouses() {
  const response = await fetch(`${API_BASE_URL}/houses`, {
    headers: getAuthHeaders(),
  });

  return handleResponse(response);
}

export async function getHouseById(houseId) {
  const response = await fetch(`${API_BASE_URL}/houses/${houseId}`, {
    headers: getAuthHeaders(),
  });

  return handleResponse(response);
}

export async function createHouse(houseData) {
  const response = await fetch(`${API_BASE_URL}/houses`, {
    method: "POST",
    headers: getAuthHeaders(),
    body: JSON.stringify(houseData),
  });

  return handleResponse(response);
}

export async function getResidentsByHouseId(houseId) {
  const response = await fetch(`${API_BASE_URL}/houses/${houseId}/residents`, {
    headers: getAuthHeaders(),
  });

  return handleResponse(response);
}

export async function createFacility(houseId, facilityData) {
  const response = await fetch(`${API_BASE_URL}/houses/${houseId}/facilities`, {
    method: "POST",
    headers: getAuthHeaders(),
    body: JSON.stringify(facilityData),
  });

  return handleResponse(response);
}

export async function updateFacility(facilityId, facilityData) {
  const response = await fetch(`${API_BASE_URL}/facilities/${facilityId}`, {
    method: "PUT",
    headers: getAuthHeaders(),
    body: JSON.stringify(facilityData),
  });

  return handleResponse(response);
}

export async function deleteFacility(facilityId) {
  const response = await fetch(`${API_BASE_URL}/facilities/${facilityId}`, {
    method: "DELETE",
    headers: getAuthHeaders(),
  });

  return handleResponse(response);
}

export async function getReportsByHouseId(houseId, page = 0, size = 5) {
  const response = await fetch(
    `${API_BASE_URL}/houses/${houseId}/reports?page=${page}&size=${size}`,
    {
      headers: getAuthHeaders(),
    },
  );

  return handleResponse(response);
}

export async function getReportById(reportId) {
  const response = await fetch(`${API_BASE_URL}/reports/${reportId}`, {
    headers: getAuthHeaders(),
  });

  return handleResponse(response);
}

export async function createReport(reportData) {
  const response = await fetch(`${API_BASE_URL}/reports`, {
    method: "POST",
    headers: getAuthHeaders(),
    body: JSON.stringify(reportData),
  });

  return handleResponse(response);
}

export async function addReportComment(reportId, commentData) {
  const response = await fetch(`${API_BASE_URL}/reports/${reportId}/comments`, {
    method: "POST",
    headers: getAuthHeaders(),
    body: JSON.stringify(commentData),
  });

  return handleResponse(response);
}

export async function updateReportComment(commentId, commentData) {
  const response = await fetch(`${API_BASE_URL}/comments/${commentId}`, {
    method: "PUT",
    headers: getAuthHeaders(),
    body: JSON.stringify(commentData),
  });

  return handleResponse(response);
}

export async function updateReportStatus(reportId, status) {
  const response = await fetch(`${API_BASE_URL}/reports/${reportId}/status`, {
    method: "PUT",
    headers: getAuthHeaders(),
    body: JSON.stringify({ status }),
  });

  return handleResponse(response);
}

export async function assignEmployeeToHouse(employeeId, houseId) {
  const response = await fetch(
    `${EMPLOYEE_API_BASE_URL}/employees/housing/${employeeId}/house/${houseId}`,
    {
      method: "PATCH",
      headers: getAuthHeaders(),
    },
  );

  return handleResponse(response);
}
