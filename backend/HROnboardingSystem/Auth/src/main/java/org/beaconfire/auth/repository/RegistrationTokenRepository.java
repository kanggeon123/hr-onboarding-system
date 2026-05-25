package org.beaconfire.auth.repository;

import org.beaconfire.auth.entity.RegistrationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RegistrationTokenRepository extends JpaRepository<RegistrationToken, Integer> {

    Optional<RegistrationToken> findByToken(String token);

    void deleteByEmailIgnoreCase(String email);
}
