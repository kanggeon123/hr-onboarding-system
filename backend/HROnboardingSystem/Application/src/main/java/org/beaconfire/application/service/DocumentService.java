package org.beaconfire.application.service;

import org.beaconfire.application.dto.PersonalDocumentResult;
import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.repository.DigitalDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final S3Service s3Service;
    private final DigitalDocumentRepository digitalDocumentRepository;

    public DocumentService(S3Service s3Service, DigitalDocumentRepository digitalDocumentRepository) {
        this.s3Service = s3Service;
        this.digitalDocumentRepository = digitalDocumentRepository;
    }

    public List<PersonalDocumentResult> uploadFiles(MultipartFile[] files) {
        return Arrays.stream(files)
                .map(file -> {
                    String path = s3Service.uploadFile(file);
                    return new PersonalDocumentResult(file.getOriginalFilename(), path, new Date());
                })
                .collect(Collectors.toList());
    }

    public List<DigitalDocument> getAllDigitalDocuments() {
        return digitalDocumentRepository.findAll();
    }
}
