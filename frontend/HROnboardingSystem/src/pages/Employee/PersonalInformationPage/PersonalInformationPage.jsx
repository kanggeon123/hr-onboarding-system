import { useSelector } from 'react-redux';

const PersonalInformationPage = () => {
  const { user } = useSelector((state) => state.user);

  return (
    <div className="page-content">
      <h1>Personal Information</h1>
      <p>
        Welcome, {user?.username}. This page will display your profile sections
        once onboarding is complete.
      </p>
    </div>
  );
};

export default PersonalInformationPage;
