import { AUTH_TOKEN_KEY } from "../constants/auth";

const EMPLOYEE_API_BASE_URL = "http://localhost:10000";

function getAuthHeader() {
  const token = localStorage.getItem(AUTH_TOKEN_KEY);
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export async function getAllEmployees() {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/housing`, {
    headers: { ...getAuthHeader() },
  });


  if (!response.ok) {
    throw new Error("Failed to fetch employees");
  }

  return response.json();
}

export async function searchEmployees(keyword) {
  const response = await fetch(
    `${EMPLOYEE_API_BASE_URL}/employees/housing/search?keyword=${encodeURIComponent(keyword)}`,
    {
      headers: { ...getAuthHeader() },
    }
  );

  if (!response.ok) {
    throw new Error("Failed to search employees");
  }

  return response.json();
}

export async function getEmployeeById(employeeId) {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/employee/${employeeId}`, {
    headers: { ...getAuthHeader() },
  });

  if (!response.ok) {
    throw new Error("Failed to fetch employee detail");
  }

  return response.json();
}

export async function getEmployeeByUserId(userId) {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/${userId}`, {
    headers: { ...getAuthHeader() },
  });

  if (!response.ok) {
    throw new Error("Failed to fetch employee detail");
  }

  return response.json();
}

export async function getEmployeeDocumentsByUserId(userId) {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/${userId}/documents`, {
    headers: { ...getAuthHeader() },
  });

  if (!response.ok) {
    throw new Error("Failed to fetch employee documents");
  }

  return response.json();
}

export async function updateEmployee(employeeId, employeeData) {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/${employeeId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      ...getAuthHeader(),
    },
    body: JSON.stringify(employeeData),
  });

  if (!response.ok) {
    throw new Error("Failed to update employee");
  }

  return response.json();
}