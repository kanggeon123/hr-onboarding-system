import { createSlice } from '@reduxjs/toolkit';

const blankEmergencyContact = () => ({
    firstName: '',
    lastName: '',
    cellPhone: '',
    alternatePhone: '',
    email: '',
    relationship: '',
    type: 'Emergency',
});

const onboardingSlice = createSlice({
    name: 'onboarding',
    initialState: {
        // Employee fields
        userId: '',
        firstName: '',
        lastName: '',
        middleName: '',
        preferredName: '',
        email: '',
        cellPhone: '',
        alternatePhone: '',
        ssn: '',
        dob: '',
        gender: '',
        driverLicense: '',
        driverLicenseExpiration: '',
        address: [{ addressLine1: '', addressLine2: '', city: '', state: '', zipCode: '' }],
        visaStatus: [{ visaType: '', activeFlag: true, startDate: '', endDate: '' }],
        contact: [blankEmergencyContact()],
        personalDocument: [],

        // UI-only state
        isCitizenOrPR: null,
        citizenshipType: '',
        hasDriverLicense: false,
    },
    reducers: {
        updatePersonalInfo(state, action) {
            const { field, value } = action.payload;
            state[field] = value;
        },
        updateAddress(state, action) {
            // Merge multiple fields into the first address entry
            Object.assign(state.address[0], action.payload);
        },
        setVisaStatus(state, action) {
            Object.assign(state.visaStatus[0], action.payload);
        },
        setIsCitizenOrPR(state, action) {
            state.isCitizenOrPR = action.payload;
        },
        setCitizenshipType(state, action) {
            state.citizenshipType = action.payload;
        },
        setHasDriverLicense(state, action) {
            state.hasDriverLicense = action.payload;
        },
        setDriverLicense(state, action) {
            state.driverLicense = action.payload.number;
            state.driverLicenseExpiration = action.payload.expiration;
        },
        addEmergencyContact(state) {
            state.contact.push(blankEmergencyContact());
        },
        updateEmergencyContact(state, action) {
            const { index, field, value } = action.payload;
            const emergencyContacts = state.contact.filter(c => c.type === 'Emergency');
            const target = emergencyContacts[index];
            const globalIndex = state.contact.indexOf(target);
            if (globalIndex !== -1) {
                state.contact[globalIndex][field] = value;
            }
        },
        removeEmergencyContact(state, action) {
            const index = action.payload;
            const emergencyContacts = state.contact.filter(c => c.type === 'Emergency');
            if (emergencyContacts.length <= 1) return;
            const target = emergencyContacts[index];
            const globalIndex = state.contact.indexOf(target);
            if (globalIndex !== -1) {
                state.contact.splice(globalIndex, 1);
            }
        },
        setReferenceContact(state, action) {
            const refIndex = state.contact.findIndex(c => c.type === 'Reference');
            const updated = { type: 'Reference', ...action.payload };
            if (refIndex === -1) {
                state.contact.push(updated);
            } else {
                Object.assign(state.contact[refIndex], updated);
            }
        },
        addPersonalDocument(state, action) {
            state.personalDocument.push(action.payload);
        },
        loadOnboarding(state, action) {
            // emp comes from backend already in camelCase
            const emp = action.payload;
            // Convert various date formats to YYYY-MM-DD string
            const toDateStr = (val) => {
                if (!val) return '';
                const s = typeof val === 'number' ? new Date(val).toISOString() : String(val);
                return s.includes('T') ? s.split('T')[0] : s;
            };
            // Scalar fields
            state.userId = emp.userId || '';
            state.firstName = emp.firstName || '';
            state.lastName = emp.lastName || '';
            state.middleName = emp.middleName || '';
            state.preferredName = emp.preferredName || '';
            state.email = emp.email || '';
            state.cellPhone = emp.cellPhone || '';
            state.alternatePhone = emp.alternatePhone || '';
            state.ssn = emp.ssn || '';
            state.dob = toDateStr(emp.dob);
            state.gender = emp.gender || '';
            state.driverLicense = emp.driverLicense || '';
            state.driverLicenseExpiration = toDateStr(emp.driverLicenseExpiration);
            // List fields
            state.address = emp.address?.length ? emp.address : state.address;
            state.visaStatus = emp.visaStatus?.length
                ? emp.visaStatus.map(v => ({
                    ...v,
                    startDate: toDateStr(v.startDate),
                    endDate: toDateStr(v.endDate),
                    lastModificationDate: toDateStr(v.lastModificationDate),
                }))
                : state.visaStatus;
            state.contact = emp.contact?.length ? emp.contact : [blankEmergencyContact()];
            state.personalDocument = emp.personalDocument || [];
            // Derive UI-only flags from loaded visa data
            const visa = state.visaStatus[0];
            const citizenTypes = ['Green Card', 'Citizen'];
            if (citizenTypes.includes(visa?.visaType)) {
                state.isCitizenOrPR   = true;
                state.citizenshipType = visa.visaType;
            } else if (visa?.visaType) {
                state.isCitizenOrPR   = false;
                state.citizenshipType = '';
            } else {
                state.isCitizenOrPR   = null;
                state.citizenshipType = '';
            }
            state.hasDriverLicense = !!(emp.driverLicense);
        },
        resetOnboarding() {
            return {
                userId: '',
                firstName: '', lastName: '', middleName: '', preferredName: '',
                email: '', cellPhone: '', alternatePhone: '',
                ssn: '', dob: '', gender: '',
                driverLicense: '', driverLicenseExpiration: '',
                address: [{ addressLine1: '', addressLine2: '', city: '', state: '', zipCode: '' }],
                visaStatus: [{ visaType: '', activeFlag: true, startDate: '', endDate: '' }],
                contact: [blankEmergencyContact()],
                personalDocument: [],
                isCitizenOrPR: null,
                citizenshipType: '',
                hasDriverLicense: false,
            };
        },
    },
});

export const {
    updatePersonalInfo,
    updateAddress,
    setVisaStatus,
    setIsCitizenOrPR,
    setCitizenshipType,
    setHasDriverLicense,
    setDriverLicense,
    addEmergencyContact,
    updateEmergencyContact,
    removeEmergencyContact,
    setReferenceContact,
    addPersonalDocument,
    loadOnboarding,
    resetOnboarding,
} = onboardingSlice.actions;

export default onboardingSlice.reducer;
