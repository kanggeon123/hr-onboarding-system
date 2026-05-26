const EMPLOYEE_API_BASE_URL = "http://localhost:10000";

export async function getAllEmployees() {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/housing`);

  if (!response.ok) {
    throw new Error("Failed to fetch employees");
  }

  return response.json();
}

export async function searchEmployees(keyword) {
  const response = await fetch(
    `${EMPLOYEE_API_BASE_URL}/employees/search?keyword=${encodeURIComponent(keyword)}`
  );

  if (!response.ok) {
    throw new Error("Failed to search employees");
  }

  return response.json();
}

export async function getEmployeeByUserId(userId) {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/${userId}`);

  if (!response.ok) {
    throw new Error("Failed to fetch employee detail");
  }

  return response.json();
}

export async function getEmployeeDocuments(userId) {
  const response = await fetch(`${EMPLOYEE_API_BASE_URL}/employees/${employeeId}/documents`);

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
    },
    body: JSON.stringify(employeeData),
  });

  if (!response.ok) {
    throw new Error("Failed to update employee");
  }

  return response.json();
}