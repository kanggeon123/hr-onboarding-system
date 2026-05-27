package org.beaconfire.application.service;

import org.beaconfire.application.dto.PersonalDocumentResult;
import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.repository.DigitalDocumentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock private S3Service s3Service;
    @Mock private DigitalDocumentRepository digitalDocumentRepository;

    @InjectMocks
    private DocumentService documentService;

    @Test
    void uploadFilesTest() {
        // given
        MockMultipartFile file1 = new MockMultipartFile("files", "resume.pdf",
                "application/pdf", "pdf-content".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("files", "photo.png",
                "image/png", "png-content".getBytes());

        when(s3Service.uploadFile(file1)).thenReturn("https://bucket.s3.region.amazonaws.com/uuid1_resume.pdf");
        when(s3Service.uploadFile(file2)).thenReturn("https://bucket.s3.region.amazonaws.com/uuid2_photo.png");

        // when
        List<PersonalDocumentResult> results =
                documentService.uploadFiles(new MultipartFile[]{file1, file2});

        // then
        assertThat(results).hasSize(2);

        PersonalDocumentResult r1 = results.get(0);
        assertThat(r1.getTitle()).isEqualTo("resume.pdf");
        assertThat(r1.getPath()).isEqualTo("https://bucket.s3.region.amazonaws.com/uuid1_resume.pdf");
        assertThat(r1.getCreateDate()).isNotNull();

        PersonalDocumentResult r2 = results.get(1);
        assertThat(r2.getTitle()).isEqualTo("photo.png");
        assertThat(r2.getPath()).isEqualTo("https://bucket.s3.region.amazonaws.com/uuid2_photo.png");

        verify(s3Service, times(1)).uploadFile(file1);
        verify(s3Service, times(1)).uploadFile(file2);
    }

    @Test
    void allDigitalDocumentsTest() {
        // given
        DigitalDocument doc1 = buildDoc(1, "W4", "W-4 form", "/forms/w4.pdf", "W4 Form", true);
        DigitalDocument doc2 = buildDoc(2, "I9", "I-9 form", "/forms/i9.pdf", "I9 Form", true);
        when(digitalDocumentRepository.findAll()).thenReturn(Arrays.asList(doc1, doc2));

        // when
        List<DigitalDocument> results = documentService.getAllDigitalDocuments();

        // then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getType()).isEqualTo("W4");
        assertThat(results.get(1).getType()).isEqualTo("I9");
        verify(digitalDocumentRepository, times(1)).findAll();
    }

    private DigitalDocument buildDoc(int id, String type, String description,
                                      String path, String title, boolean isRequired) {
        DigitalDocument doc = new DigitalDocument();
        doc.setId(id);
        doc.setType(type);
        doc.setDescription(description);
        doc.setPath(path);
        doc.setTitle(title);
        doc.setIsRequired(isRequired);
        return doc;
    }
}
