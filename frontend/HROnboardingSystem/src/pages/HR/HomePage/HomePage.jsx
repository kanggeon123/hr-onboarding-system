import { useSelector } from 'react-redux';
import './HomePage.scss';

const HomePage = () => {
  const { user } = useSelector((state) => state.user);

  return (
    <div className="home-page page-content">
      <h1>HR Dashboard</h1>
      <p>Welcome back, {user?.username}. Review applications and manage hiring from the navigation bar.</p>
    </div>
  );
};

export default HomePage;
