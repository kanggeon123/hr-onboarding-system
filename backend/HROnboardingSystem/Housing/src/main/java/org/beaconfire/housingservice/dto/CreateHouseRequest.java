package org.beaconfire.housingservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateHouseRequest {

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Max occupant is required")
    @Min(value = 1, message = "Max occupant must be at least 1")
    private Integer maxOccupant;

    @NotBlank(message = "Landlord first name is required")
    private String landlordFirstName;

    @NotBlank(message = "Landlord last name is required")
    private String landlordLastName;

    @NotBlank(message = "Landlord email is required")
    @Email(message = "Landlord email format is invalid")
    private String landlordEmail;

    private String landlordPhone;
}