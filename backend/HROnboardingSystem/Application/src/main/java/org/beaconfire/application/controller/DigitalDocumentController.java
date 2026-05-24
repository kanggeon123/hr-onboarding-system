package org.beaconfire.application.controller;

import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.service.DigitalDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/digital-documents")
@RequiredArgsConstructor
public class DigitalDocumentController {

    private final DigitalDocumentService digitalDocumentService;

    @GetMapping
    public List<DigitalDocument> getAll() {
        return digitalDocumentService.findAll();
    }
}