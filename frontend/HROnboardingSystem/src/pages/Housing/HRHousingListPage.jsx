import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import { getAllHouses } from "../../services/housingService";

function HRHousingListPage() {
  const navigate = useNavigate();

  const [houses, setHouses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // Load all houses when page loads
  useEffect(() => {
    loadHouses();
  }, []);

  async function loadHouses() {
    try {
      const data = await getAllHouses();

      setHouses(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  if (loading) {
    return <h2>Loading houses...</h2>;
  }

  if (error) {
    return <h2>Error: {error}</h2>;
  }

  return (
    <div>
      <h1>HR Housing Management</h1>

      <button onClick={() => navigate("/hr/housing/create")}>Add House</button>

      <table border="1" cellPadding="10">
        <thead>
          <tr>
            <th>House ID</th>
            <th>Address</th>
            <th>Max Occupant</th>
            <th>Landlord</th>
            <th>Action</th>
          </tr>
        </thead>

        <tbody>
          {houses.map((house) => (
            <tr key={house.houseId}>
              <td>{house.houseId}</td>
              <td>{house.address}</td>
              <td>{house.maxOccupant}</td>
              <td>{house.landlordFullName}</td>

              <td>
                <button
                  onClick={() => navigate(`/hr/housing/${house.houseId}`)}
                >
                  View Detail
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default HRHousingListPage;
