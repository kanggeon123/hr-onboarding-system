import { useEffect } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { logout } from '../../store/userSlice/user.slice';
import { fetchEmployee } from '../../store/employeeSlice/employee.slice';
import { isHr } from '../../constants/auth';
import './NavBar.scss';

const NavBar = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useSelector((state) => state.user);
  const employee = useSelector((state) => state.employee.employee);

  useEffect(() => {
    if (user?.userId) {
      dispatch(fetchEmployee(user.userId));
    }
  }, [user, dispatch]);

  if (!isAuthenticated || !user) {
    return null;
  }

  const hrUser = isHr(user.roles);

  const visaType = employee?.visaStatus?.[0]?.visaType;
  const showVisaPage = visaType && visaType !== 'Citizen' && visaType !== 'Green Card';

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar__brand">BeaconFire Onboarding</div>

      <div className="navbar__links">
        {hrUser ? (
          <>
            <NavLink to="/hr/home">Home</NavLink>
            <NavLink to="/hr/employees">Employee Profiles</NavLink>
            <NavLink to="/hr/visa-status">Visa Status</NavLink>
            <NavLink to="/hr/hiring">Hiring Management</NavLink>
            <NavLink to="/hr/housing">Housing</NavLink>
          </>
        ) : (
          <>
            <NavLink to="/employee/home">Home</NavLink>
            <NavLink to="/employee/personal-information">Personal Information</NavLink>
            {showVisaPage && <NavLink to="/employee/visa-status">Visa Status</NavLink>}
            <NavLink to="/housing">Housing</NavLink>
          </>
        )}
      </div>

      <div className="navbar__user">
        <span>{user.username}</span>
        <button type="button" onClick={handleLogout}>Logout</button>
      </div>
    </nav>
  );
};

export default NavBar;
