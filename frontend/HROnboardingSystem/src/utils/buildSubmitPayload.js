export function buildSubmitPayload(onboarding) {
    const {
        // exclude these three fields
        isCitizenOrPR,
        citizenshipType,
        hasDriverLicense,
        ...employeeFields
    } = onboarding;

    if (!hasDriverLicense) {
        employeeFields.DriverLicense = '';
        employeeFields.DriverLicenseExpiration = '';
    }

    return employeeFields;
}
