import { Navigate, useLocation } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { isHr } from '../../constants/auth';

export function ProtectedRoute({ children, requiredRole }) {
  const { isAuthenticated, user } = useSelector((state) => state.user);
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (requiredRole === 'HR' && !isHr(user?.roles)) {
    return <Navigate to="/employee/home" replace />;
  }

  if (requiredRole === 'EMPLOYEE' && isHr(user?.roles)) {
    return <Navigate to="/hr/home" replace />;
  }

  return children;
}

export default ProtectedRoute;
