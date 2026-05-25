import { useState } from "react";

import { useNavigate } from "react-router-dom";

import { createHouse } from "../../services/housingService";

function CreateHousePage() {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    address: "",
    maxOccupant: "",
    landlordFirstName: "",
    landlordLastName: "",
    landlordEmail: "",
    landlordPhone: "",
  });

  const [error, setError] = useState("");

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData({
      ...formData,
      [name]: value,
    });
  }

  async function handleSubmit(event) {
    event.preventDefault();

    setError("");

    if (!Number.isInteger(Number(formData.maxOccupant))) {
      setError("Max Occupant must be an integer");
      return;
    }

    if (Number(formData.maxOccupant) < 0) {
      setError("Max Occupant cannot be negative");
      return;
    }

    try {
      const requestBody = {
        ...formData,
        maxOccupant: Number(formData.maxOccupant),
      };

      await createHouse(requestBody);

      navigate("/hr/housing");
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <h1>Create House</h1>

      {error && <p style={{ color: "red" }}>{error}</p>}

      <form onSubmit={handleSubmit}>
        <div>
          <label>Address:</label>
          <br />

          <input
            name="address"
            value={formData.address}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>Max Occupant:</label>
          <br />

          <input
            name="maxOccupant"
            type="number"
            min="0"
            step="1"
            value={formData.maxOccupant}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>Landlord First Name:</label>
          <br />

          <input
            name="landlordFirstName"
            value={formData.landlordFirstName}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>Landlord Last Name:</label>
          <br />

          <input
            name="landlordLastName"
            value={formData.landlordLastName}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>Landlord Email:</label>
          <br />

          <input
            name="landlordEmail"
            type="email"
            value={formData.landlordEmail}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>Landlord Phone:</label>
          <br />

          <input
            name="landlordPhone"
            value={formData.landlordPhone}
            onChange={handleChange}
          />
        </div>

        <br />

        <button type="submit">Create House</button>

        <button
          type="button"
          onClick={() => navigate("/hr/housing")}
          style={{ marginLeft: "10px" }}
        >
          Cancel
        </button>
      </form>
    </div>
  );
}

export default CreateHousePage;
