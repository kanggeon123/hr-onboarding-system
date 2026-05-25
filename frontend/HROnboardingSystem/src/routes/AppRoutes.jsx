import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from '../components/ProtectedRoute/ProtectedRoute';
import AppLayout from '../layouts/AppLayout/AppLayout';
import LoginPage from '../pages/LoginPage/LoginPage';
import RegisterPage from '../pages/RegisterPage/RegisterPage';
import EmployeeHomePage from '../pages/Employee/HomePage/HomePage';
import EmployeeVisaStatusPage from '../pages/Employee/VisaStatusPage/VisaStatusPage';
import PersonalInformationPage from '../pages/Employee/PersonalInformationPage/PersonalInformationPage';
import HrHomePage from '../pages/HR/HomePage/HomePage';
import HrVisaStatusPage from '../pages/HR/VisaStatusPage/VisaStatusPage';
import HiringManagementPage from '../pages/HR/HiringManagementPage/HiringManagementPage';

const AppRoutes = () => {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route
        element={
          <ProtectedRoute requiredRole="EMPLOYEE">
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/employee/home" element={<EmployeeHomePage />} />
        <Route path="/employee/personal-information" element={<PersonalInformationPage />} />
        <Route path="/employee/visa-status" element={<EmployeeVisaStatusPage />} />
      </Route>

      <Route
        element={
          <ProtectedRoute requiredRole="HR">
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/hr/home" element={<HrHomePage />} />
        <Route path="/hr/visa-status" element={<HrVisaStatusPage />} />
        <Route path="/hr/hiring" element={<HiringManagementPage />} />
      </Route>

      <Route path="/" element={<Navigate to="/login" replace />} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
};

export default AppRoutes;
