import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import * as authApi from '../../api/authApi';
import { AUTH_TOKEN_KEY, AUTH_USER_KEY } from '../../constants/auth';

function loadStoredAuth() {
  try {
    const token = localStorage.getItem(AUTH_TOKEN_KEY);
    const user = JSON.parse(localStorage.getItem(AUTH_USER_KEY) || 'null');
    if (token && user) {
      return { token, user, isAuthenticated: true };
    }
  } catch {
    localStorage.removeItem(AUTH_TOKEN_KEY);
    localStorage.removeItem(AUTH_USER_KEY);
  }
  return { token: null, user: null, isAuthenticated: false };
}

export const loginUser = createAsyncThunk(
  'user/login',
  async ({ usernameOrEmail, password }, { rejectWithValue }) => {
    try {
      return await authApi.login({ usernameOrEmail, password });
    } catch (error) {
      return rejectWithValue(error.message);
    }
  }
);

export const registerUser = createAsyncThunk(
  'user/register',
  async (payload, { rejectWithValue }) => {
    try {
      const data = await authApi.register(payload);
      return data;
    } catch (error) {
      return rejectWithValue(error.message);
    }
  }
);

export const fetchCurrentUser = createAsyncThunk(
  'user/fetchCurrentUser',
  async (_, { getState, rejectWithValue }) => {
    const token = getState().user.token;
    if (!token) {
      return rejectWithValue('Not authenticated');
    }
    try {
      return await authApi.getCurrentUser(token);
    } catch (error) {
      return rejectWithValue(error.message);
    }
  }
);

const storedAuth = loadStoredAuth();

const userSlice = createSlice({
  name: 'user',
  initialState: {
    token: storedAuth.token,
    user: storedAuth.user,
    isAuthenticated: storedAuth.isAuthenticated,
    loading: false,
    error: null,
  },
  reducers: {
    logout: (state) => {
      state.token = null;
      state.user = null;
      state.isAuthenticated = false;
      state.error = null;
      localStorage.removeItem(AUTH_TOKEN_KEY);
      localStorage.removeItem(AUTH_USER_KEY);
    },
    clearError: (state) => {
      state.error = null;
    },
    setUser: (state, action) => {
      state.user = { ...state.user, ...action.payload };
      localStorage.setItem(AUTH_USER_KEY, JSON.stringify(state.user));
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(loginUser.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(loginUser.fulfilled, (state, action) => {
        state.loading = false;
        state.token = action.payload.token;
        state.user = {
          userId: action.payload.userId,
          username: action.payload.username,
          email: action.payload.email,
          roles: action.payload.roles,
        };
        state.isAuthenticated = true;
        localStorage.setItem(AUTH_TOKEN_KEY, action.payload.token);
        localStorage.setItem(AUTH_USER_KEY, JSON.stringify(state.user));
      })
      .addCase(loginUser.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      .addCase(registerUser.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(registerUser.fulfilled, (state, action) => {
        state.loading = false;
        state.user = {
          userId: action.payload.userId,
          username: action.payload.username,
          email: action.payload.email,
        };
      })
      .addCase(registerUser.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      .addCase(fetchCurrentUser.fulfilled, (state, action) => {
        state.user = {
          userId: action.payload.userId,
          username: action.payload.username,
          email: action.payload.email,
          roles: action.payload.roles,
        };
        localStorage.setItem(AUTH_USER_KEY, JSON.stringify(state.user));
      })
      .addCase(fetchCurrentUser.rejected, (state) => {
        state.token = null;
        state.user = null;
        state.isAuthenticated = false;
        localStorage.removeItem(AUTH_TOKEN_KEY);
        localStorage.removeItem(AUTH_USER_KEY);
      });
  },
});

export const { logout, clearError, setUser } = userSlice.actions;
export default userSlice.reducer;
