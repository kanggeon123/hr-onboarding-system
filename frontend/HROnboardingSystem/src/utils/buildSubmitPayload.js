/**
 * Strip UI-only fields from onboarding state before sending to the backend.
 * The Redux state uses camelCase, which matches the backend directly.
 */
export function buildSubmitPayload(onboarding) {
    const {
        isCitizenOrPR,
        citizenshipType,
        hasDriverLicense,
        ...employeeFields
    } = onboarding;

    if (!hasDriverLicense) {
        employeeFields.driverLicense = '';
        employeeFields.driverLicenseExpiration = '';
    }

    return employeeFields;
}
