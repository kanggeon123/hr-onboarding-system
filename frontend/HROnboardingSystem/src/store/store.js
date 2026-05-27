import { configureStore } from '@reduxjs/toolkit';
import userReducer from './userSlice/user.slice';
import onboardingReducer from './onboardingSlice/onboarding.slice';
import employeeReducer from './employeeSlice/employee.slice';

const store = configureStore({
    reducer: {
        user: userReducer,
        onboarding: onboardingReducer,
        employee: employeeReducer,
    },
    devTools: true,
});

export default store;
