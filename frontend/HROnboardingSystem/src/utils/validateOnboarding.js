export function validateOnboarding(onboarding) {
    const errors = {};
    const addr = onboarding.Address[0];

    if (!onboarding.FirstName.trim()) errors.FirstName = 'Required';
    if (!onboarding.LastName.trim()) errors.LastName = 'Required';
    if (!onboarding.CellPhone.trim()) errors.CellPhone = 'Required';
    if (!onboarding.Email.trim()) errors.Email = 'Required';
    if (!onboarding.SSN.trim()) errors.SSN = 'Required';
    if (!onboarding.DOB.trim()) errors.DOB = 'Required';
    if (!onboarding.Gender) errors.Gender = 'Required';

    if (!addr.AddressLine1.trim()) errors.AddressLine1 = 'Required';
    if (!addr.City.trim()) errors.City = 'Required';
    if (!addr.State.trim()) errors.State = 'Required';
    if (!addr.ZipCode.trim()) errors.ZipCode = 'Required';

    if (onboarding.isCitizenOrPR === null) {
        errors.isCitizenOrPR = 'Required';
    }

    if (onboarding.isCitizenOrPR === false) {
        const visa = onboarding.VisaStatus[0];
        if (!visa.VisaType) errors.VisaType = 'Required';
        if (!visa.StartDate) errors.VisaStartDate = 'Required';
        if (!visa.EndDate) errors.VisaEndDate = 'Required';
        // at least one meet
        const hasDoc = onboarding.PersonalDocument.some(d => d.Title === 'WorkAuthorizationDoc');
        if (!hasDoc) errors.WorkAuthDoc = 'Work authorization document upload required';
    }

    if (onboarding.isCitizenOrPR === true && !onboarding.citizenshipType) {
        errors.citizenshipType = 'Required';
    }

    if (onboarding.hasDriverLicense) {
        if (!onboarding.DriverLicense.trim()) errors.DriverLicense = 'Required';
        if (!onboarding.DriverLicenseExpiration) errors.DriverLicenseExpiration = 'Required';
    }

    const emergencyContacts = onboarding.Contact.filter(c => c.Type === 'Emergency');
    if (emergencyContacts.length === 0) {
        errors.EmergencyContact = 'At least one emergency contact is required';
    }
    emergencyContacts.forEach((c, i) => {
        if (!c.FirstName.trim()) errors[`EC_${i}_FirstName`] = 'Required';
        if (!c.LastName.trim()) errors[`EC_${i}_LastName`] = 'Required';
        if (!c.CellPhone.trim()) errors[`EC_${i}_CellPhone`] = 'Required';
        if (!c.Relationship.trim()) errors[`EC_${i}_Relationship`] = 'Required';
    });

    return errors;
}
