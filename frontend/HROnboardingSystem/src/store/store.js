import { configureStore } from '@reduxjs/toolkit';
import userSlice from './userSlice/user.slice';

const store = configureStore({
    reducer: {
        user: userSlice,
    },

    devTools: true,
});

export default store;