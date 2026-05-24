import { createSlice } from '@reduxjs/toolkit';

const blankEmergencyContact = () => ({
    FirstName: '',
    LastName: '',
    MiddleName: '',
    CellPhone: '',
    Email: '',
    Relationship: '',
    Type: 'Emergency',
});

const onboardingSlice = createSlice({
    name: 'onboarding',
    initialState: {
        // Employee fields
        FirstName: '',
        LastName: '',
        MiddleName: '',
        PreferedName: '',
        Email: '',
        CellPhone: '',
        AlternatePhone: '',
        SSN: '',
        DOB: '',
        Gender: '',
        DriverLicense: '',
        DriverLicenseExpiration: '',
        Address: [{ AddressLine1: '', AddressLine2: '', City: '', State: '', ZipCode: '' }],
        VisaStatus: [{ VisaType: '', ActiveFlag: true, StartDate: '', EndDate: '' }],
        Contact: [blankEmergencyContact()],
        PersonalDocument: [],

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
            // merge multiple fileds
            Object.assign(state.Address[0], action.payload);
        },
        setVisaStatus(state, action) {
            Object.assign(state.VisaStatus[0], action.payload);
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
            state.DriverLicense = action.payload.number;
            state.DriverLicenseExpiration = action.payload.expiration;
        },
        addEmergencyContact(state) {
            state.Contact.push(blankEmergencyContact());
        },
        updateEmergencyContact(state, action) {
            const { index, field, value } = action.payload;
            const emergencyContacts = state.Contact.filter(c => c.Type === 'Emergency');
            const target = emergencyContacts[index];
            const globalIndex = state.Contact.indexOf(target);
            if (globalIndex !== -1) {
                state.Contact[globalIndex][field] = value;
            }
        },
        removeEmergencyContact(state, action) {
            const index = action.payload;
            const emergencyContacts = state.Contact.filter(c => c.Type === 'Emergency');
            if (emergencyContacts.length <= 1) return;
            const target = emergencyContacts[index];
            const globalIndex = state.Contact.indexOf(target);
            if (globalIndex !== -1) {
                state.Contact.splice(globalIndex, 1);
            }
        },
        setReferenceContact(state, action) {
            const refIndex = state.Contact.findIndex(c => c.Type === 'Reference');
            const updated = { Type: 'Reference', ...action.payload };
            if (refIndex === -1) {
                state.Contact.push(updated);
            } else {
                Object.assign(state.Contact[refIndex], updated);
            }
        },
        addPersonalDocument(state, action) {
            state.PersonalDocument.push(action.payload);
        },
        loadOnboarding(state, action) {
            // emp from backend
            const emp = action.payload;
            // YYYY-MM-DD
            const toDateStr = (val) => {
                if (!val) return '';
                const s = typeof val === 'number' ? new Date(val).toISOString() : String(val);
                return s.includes('T') ? s.split('T')[0] : s;
            };
            // Scalar fields
            state.FirstName = emp.FirstName || '';
            state.LastName = emp.LastName || '';
            state.MiddleName = emp.MiddleName || '';
            state.PreferedName = emp.PreferedName || '';
            state.Email = emp.Email || '';
            state.CellPhone = emp.CellPhone || '';
            state.AlternatePhone = emp.AlternatePhone || '';
            state.SSN = emp.SSN || '';
            state.DOB = toDateStr(emp.DOB);
            state.Gender = emp.Gender || '';
            state.DriverLicense = emp.DriverLicense || '';
            state.DriverLicenseExpiration = toDateStr(emp.DriverLicenseExpiration);
            // List fields
            state.Address = emp.Address?.length ? emp.Address : state.Address;
            state.VisaStatus = emp.VisaStatus?.length
                ? emp.VisaStatus.map(v => ({
                    ...v,
                    StartDate: toDateStr(v.StartDate),
                    EndDate: toDateStr(v.EndDate),
                    LastModificationDate: toDateStr(v.LastModificationDate),
                }))
                : state.VisaStatus;
            state.Contact = emp.Contact?.length ? emp.Contact : [blankEmergencyContact()];
            state.PersonalDocument = emp.PersonalDocument || [];
            // Derive UI-only flags from data
            const visa = state.VisaStatus[0];
            const citizenTypes = ['Green Card', 'Citizen'];
            if (citizenTypes.includes(visa?.VisaType)) {
                state.isCitizenOrPR   = true;
                state.citizenshipType = visa.VisaType;
            } else if (visa?.VisaType) {
                state.isCitizenOrPR   = false;
                state.citizenshipType = '';
            } else {
                state.isCitizenOrPR   = null;
                state.citizenshipType = '';
            }
            state.hasDriverLicense = !!(emp.DriverLicense);
        },
        resetOnboarding() {
            return {
                FirstName: '', LastName: '', MiddleName: '', PreferedName: '',
                Email: '', CellPhone: '', AlternatePhone: '',
                SSN: '', DOB: '', Gender: '',
                DriverLicense: '', DriverLicenseExpiration: '',
                Address: [{ AddressLine1: '', AddressLine2: '', City: '', State: '', ZipCode: '' }],
                VisaStatus: [{ VisaType: '', ActiveFlag: true, StartDate: '', EndDate: '' }],
                Contact: [blankEmergencyContact()],
                PersonalDocument: [],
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
