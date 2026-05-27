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
import OnboardingPage from '../pages/OnboardingPage/OnboardingPage';
import DocumentPage from '../pages/OnboardingPage/DocumentPage';
import ApplicationStatusPage from '../pages/OnboardingPage/ApplicationStatusPage';
import RevisionPage from '../pages/OnboardingPage/RevisionPage';
import HRHousingListPage from '../pages/Housing/HRHousingListPage';
import CreateHousePage from '../pages/Housing/CreateHousePage';
import HRHouseDetailPage from '../pages/Housing/HRHouseDetailPage';
import EmployeeHousingPage from '../pages/Housing/EmployeeHousingPage';

import EmployeeProfiles from '../pages/HR/EmployeeProfiles/EmployeeProfiles'
import EmployeePersonalInformation from '../pages/PersonalInformation/EmployeePersonalInformation'

import { useSelector } from 'react-redux';

const AppRoutes = () => {
  const VisaRouteGuard = () => {
    const visaType = useSelector(state => state.employee.employee?.visaStatus?.[0]?.visaType);
    console.log('[VisaRouteGuard] visaType:', visaType);
    if (!visaType || visaType === 'Citizen' || visaType === 'Green Card') {
      return <Navigate to="/employee/home" replace />;
    }
    return <EmployeeVisaStatusPage />;
  };

  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route path="/onboarding" element={<OnboardingPage />} />
      <Route path="/onboarding/documents" element={<DocumentPage />} />
      <Route path="/application/status/:employeeId" element={<ApplicationStatusPage />} />
      <Route path="/application/:employeeId/revise" element={<RevisionPage />} />

      <Route
        element={
          <ProtectedRoute requiredRole="EMPLOYEE">
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/employee/home" element={<EmployeeHomePage />} />
        <Route path="/employee/personal-information" element={<PersonalInformationPage />} />
        {/* <Route path="/employee/visa-status" element={<EmployeeVisaStatusPage />} /> */}
        <Route path="/employee/visa-status" element={<VisaRouteGuard />} />
        <Route path="/housing" element={<EmployeeHousingPage />} />
        <Route path="/employee/personal-information/:employeeId" element={<EmployeePersonalInformation />} />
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
        <Route path="/hr/housing" element={<HRHousingListPage />} />
        <Route path="/hr/housing/create" element={<CreateHousePage />} />
        <Route path="/hr/housing/:houseId" element={<HRHouseDetailPage />} />
        <Route path="/hr/employees" element={<EmployeeProfiles />} />
      </Route>

      

      <Route path="/" element={<Navigate to="/login" replace />} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
};

export default AppRoutes;
