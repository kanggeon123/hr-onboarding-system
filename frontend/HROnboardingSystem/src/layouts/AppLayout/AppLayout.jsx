import { useEffect } from 'react';
import { Outlet } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import NavBar from '../NavBar/NavBar';
import { fetchEmployee } from '../../store/employeeSlice/employee.slice';
import { isHr } from '../../constants/auth';

const AppLayout = () => {
  const dispatch = useDispatch();
  const { user } = useSelector((state) => state.user);
  const employee = useSelector((state) => state.employee.employee);

  useEffect(() => {
    // HR 用户不需要自己的 employee 数据
    if (user?.id && !isHr(user.roles) && !employee) {
      dispatch(fetchEmployee(user.id));
    }
  }, [user?.id]);

  return (
    <div className="page-shell">
      <NavBar />
      <Outlet />
    </div>
  );
};

export default AppLayout;
