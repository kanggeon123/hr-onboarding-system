// import {BASE_URL, AUTH_BASE_URL} from './api'

// function getAuthHeader() {
//     const token = localStorage.getItem('hr_auth_token');
//     return token ? { Authorization: `Bearer ${token}` } : {};
// }


// export async function getEmployeeByUserId(userId) {
//     const res = await fetch(`${BASE_URL}/api/employees/user/${userId}`, {
//         headers: { ...getAuthHeader() },
//     });
//     return handleResponse(res);
// }

// export async function getApplicationTracking() {
//     const res = await fetch(`${BASE_URL}/api/visa-status/tracking`, {
//         headers: getAuthHeader()
//     });
//     return await res.json();
// }

// export async function getAllVisaStatuses() {
//     const res = await fetch(`${BASE_URL}/api/visa-status/all`, {
//         headers: getAuthHeader()
//     });
//     return await res.json();
// }

// export async function getVisaStatus(employeeId) {
//     const res = await fetch(`${BASE_URL}/api/visa-status/employee/${employeeId}`, {
//         headers: { ...getAuthHeader() },
//     });
//     return handleResponse(res);
// }

// export const uploadOPTDocument = (applicationId, employeeId, file) => {
//     const formData = new FormData();
//     formData.append('file', file);
//     return fetch(`${BASE_URL}/api/visa-status/${applicationId}/employee/${employeeId}/upload/opt`, {
//         method: 'POST',
//         headers: { 'Authorization': getAuthHeader().Authorization },
//         body: formData,
//     });
// };

// export async function updateApplicationStatus(applicationId, status, comment) {
//     let url = `${BASE_URL}/api/visa-status/${applicationId}?status=${status}`;
//     if (comment) {
//         url += `&comment=${encodeURIComponent(comment)}`;
//     }
//     const res = await fetch(url, {
//         method: 'PATCH',
//         headers: getAuthHeader()
//     });
//     return await res.json();
// }

// export async function createVisaApplication(employeeId) {
//     const params = new URLSearchParams({
//         employeeId,
//         applicationType: 'OPT',
//         status: 'PENDING_I20',
//     });
//     const res = await fetch(`${BASE_URL}/api/visa-status?${params.toString()}`, {
//         method: 'POST',
//         headers: { ...getAuthHeader() },
//     });
//     return handleResponse(res);
// }

// export const uploadDocument = (applicationId, employeeId, file) => {
//     const formData = new FormData();
//     formData.append('file', file);
//     return fetch(`${BASE_URL}/api/application/${applicationId}/employee/${employeeId}/upload/opt`, {
//         method: 'POST',
//         body: formData,
//     });
// };

