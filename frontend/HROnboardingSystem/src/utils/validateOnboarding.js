export function validateOnboarding(onboarding) {
    const errors = {};
    const addr = onboarding.address[0];

    if (!onboarding.firstName.trim()) errors.firstName = 'Required';
    if (!onboarding.lastName.trim()) errors.lastName = 'Required';
    if (!onboarding.cellPhone.trim()) errors.cellPhone = 'Required';
    if (!onboarding.email.trim()) errors.email = 'Required';
    if (!onboarding.ssn.trim()) errors.ssn = 'Required';
    if (!onboarding.dob.trim()) errors.dob = 'Required';
    if (!onboarding.gender) errors.gender = 'Required';

    if (!addr.addressLine1.trim()) errors.addressLine1 = 'Required';
    if (!addr.city.trim()) errors.city = 'Required';
    if (!addr.state.trim()) errors.state = 'Required';
    if (!addr.zipCode.trim()) errors.zipCode = 'Required';

    if (onboarding.isCitizenOrPR === null) {
        errors.isCitizenOrPR = 'Required';
    }

    if (onboarding.isCitizenOrPR === false) {
        const visa = onboarding.visaStatus[0];
        if (!visa.visaType) errors.visaType = 'Required';
        if (!visa.startDate) errors.visaStartDate = 'Required';
        if (!visa.endDate) errors.visaEndDate = 'Required';
        // Check that at least one work authorization document has been uploaded
        const hasDoc = onboarding.personalDocument.some(d => d.title === 'WorkAuthorizationDoc');
        if (!hasDoc) errors.workAuthDoc = 'Work authorization document upload required';
    }

    if (onboarding.isCitizenOrPR === true && !onboarding.citizenshipType) {
        errors.citizenshipType = 'Required';
    }

    if (onboarding.hasDriverLicense) {
        if (!onboarding.driverLicense.trim()) errors.driverLicense = 'Required';
        if (!onboarding.driverLicenseExpiration) errors.driverLicenseExpiration = 'Required';
    }

    const emergencyContacts = onboarding.contact.filter(c => c.type === 'Emergency');
    if (emergencyContacts.length === 0) {
        errors.emergencyContact = 'At least one emergency contact is required';
    }
    emergencyContacts.forEach((c, i) => {
        if (!c.firstName.trim()) errors[`EC_${i}_firstName`] = 'Required';
        if (!c.lastName.trim()) errors[`EC_${i}_lastName`] = 'Required';
        if (!c.cellPhone.trim()) errors[`EC_${i}_cellPhone`] = 'Required';
        if (!c.relationship.trim()) errors[`EC_${i}_relationship`] = 'Required';
    });

    return errors;
}
