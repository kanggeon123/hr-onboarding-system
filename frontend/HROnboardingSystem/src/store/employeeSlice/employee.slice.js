import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import { getEmployeeByUserId } from '../../services/visaStatusService';

export const fetchEmployee = createAsyncThunk(
  'employee/fetchEmployee',
  async (userId, { rejectWithValue }) => {
    try {
      const res = await getEmployeeByUserId(userId);
      return res.data.Employee;
    } catch (error) {
      return rejectWithValue(error.message);
    }
  }
);

const employeeSlice = createSlice({
  name: 'employee',
  initialState: {
    employee: null,
    loading: false,
    error: null,
  },
  reducers: {
    clearEmployee: (state) => {
      state.employee = null;
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchEmployee.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchEmployee.fulfilled, (state, action) => {
        state.loading = false;
        state.employee = action.payload;
      })
      .addCase(fetchEmployee.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  },
});



export const { clearEmployee } = employeeSlice.actions;
export default employeeSlice.reducer;