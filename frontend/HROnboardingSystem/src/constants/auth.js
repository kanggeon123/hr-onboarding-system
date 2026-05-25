export const AUTH_TOKEN_KEY = 'hr_auth_token';
export const AUTH_USER_KEY = 'hr_auth_user';

export const ROLE_HR = 'HR';
export const ROLE_EMPLOYEE = 'EMPLOYEE';

export function isHr(roles = []) {
  return roles.includes(ROLE_HR);
}

export function isEmployee(roles = []) {
  return roles.includes(ROLE_EMPLOYEE);
}
