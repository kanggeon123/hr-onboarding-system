import { createSlice } from '@reduxjs/toolkit';

const userSlice = createSlice({
    name: 'user',
    initialState: {
        email: 'test@example.com',
        token: '',
        role: 'employee',
        employeeId: '',
    },
    reducers: {
        setUser(state, action) {
            Object.assign(state, action.payload);
        },
        clearUser(state) {
            state.email = '';
            state.token = '';
            state.role = '';
            state.employeeId = '';
        },
    },
});

export const { setUser, clearUser } = userSlice.actions;
export default userSlice.reducer;
