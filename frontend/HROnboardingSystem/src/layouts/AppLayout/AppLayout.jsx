import { Outlet } from 'react-router-dom';
import NavBar from '../NavBar/NavBar';

const AppLayout = () => {
  return (
    <div className="page-shell">
      <NavBar />
      <Outlet />
    </div>
  );
};

export default AppLayout;
