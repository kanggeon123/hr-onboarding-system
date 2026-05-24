import { Provider } from 'react-redux';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import store from './store/store';

import OnboardingPage from './pages/OnboardingPage/OnboardingPage';
import DocumentPage from './pages/OnboardingPage/DocumentPage';
import ApplicationStatusPage from './pages/OnboardingPage/ApplicationStatusPage';
import RevisionPage from './pages/OnboardingPage/RevisionPage';

import EmployeeHomePage from './pages/Employee/HomePage/HomePage';
import EmployeeVisaStatusPage from './pages/Employee/VisaStatusPage/VisaStatusPage';
import HRHomePage from './pages/HR/HomePage/HomePage';
import HRVisaStatusPage from './pages/HR/VisaStatusPage/VisaStatusPage';
import RegistrationPage from './pages/RegistrationPage/RegistrationPage';

import './App.css';

function App() {
    return (
        <Provider store={store}>
            <BrowserRouter>
                <Routes>
                    <Route path="/" element={<Navigate to="/onboarding" replace />} />
                    <Route path="/onboarding" element={<OnboardingPage />} />
                    <Route path="/onboarding/documents" element={<DocumentPage />} />
                    <Route path="/application/status/:employeeId" element={<ApplicationStatusPage />} />
                    <Route path="/application/:employeeId/revise" element={<RevisionPage />} />
                    <Route path="/employee/home" element={<EmployeeHomePage />} />
                    <Route path="/employee/visa-status" element={<EmployeeVisaStatusPage />} />
                    <Route path="/hr/home" element={<HRHomePage />} />
                    <Route path="/hr/visa-status" element={<HRVisaStatusPage />} />
                    <Route path="/registration" element={<RegistrationPage />} />
                </Routes>
            </BrowserRouter>
        </Provider>
    );
}

export default App;
