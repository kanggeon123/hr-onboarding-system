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
