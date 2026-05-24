import { configureStore } from '@reduxjs/toolkit';
import userReducer from './userSlice/user.slice';
import onboardingReducer from './onboardingSlice/onboarding.slice';

const store = configureStore({
    reducer: {
        user: userReducer,
        onboarding: onboardingReducer,
    },
    devTools: true,
});

export default store;
