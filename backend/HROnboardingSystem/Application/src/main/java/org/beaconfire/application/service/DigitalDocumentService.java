package org.beaconfire.application.service;

import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.repository.DigitalDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DigitalDocumentService {

    private final DigitalDocumentRepository digitalDocumentRepository;

    public List<DigitalDocument> findAll() {
        return digitalDocumentRepository.findAll();
    }

    public DigitalDocument findById(Integer id) {
        return digitalDocumentRepository.findById(id).orElse(null);
    }
}