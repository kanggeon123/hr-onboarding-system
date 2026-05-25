package com.beaconfire.hiring.repository;

import com.beaconfire.hiring.entity.OnboardingApplication;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OnboardingApplicationRepository extends MongoRepository<OnboardingApplication, String> {
    Optional<OnboardingApplication> findByEmail(String email);
}
