package org.beaconfire.auth.repository;

import org.beaconfire.auth.entity.RegistrationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RegistrationTokenRepository extends JpaRepository<RegistrationToken, Integer> {

    Optional<RegistrationToken> findByTokenAndExpirationDateGreaterThanEqual(
            String token, LocalDateTime now);

}
