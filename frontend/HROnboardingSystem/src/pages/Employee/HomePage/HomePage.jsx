import { useSelector } from 'react-redux';
import './HomePage.scss';

const HomePage = () => {
  const { user } = useSelector((state) => state.user);
  const displayName = user?.username || 'there';

  return (
    <div className="home-page page-content">
      <h1>Hello {displayName}, Welcome to BeaconFire</h1>
      <p>Your onboarding portal is ready.</p>
    </div>
  );
};

export default HomePage;
