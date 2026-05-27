package org.beaconfire.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.application.dto.PersonalDocumentResult;
import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.service.DocumentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentService documentService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void uploadTest() throws Exception {
        List<PersonalDocumentResult> uploaded = Arrays.asList(
                new PersonalDocumentResult("resume.pdf",
                        "https://bucket.s3.us-east-1.amazonaws.com/uuid_resume.pdf", new Date()),
                new PersonalDocumentResult("photo.png",
                        "https://bucket.s3.us-east-1.amazonaws.com/uuid_photo.png", new Date())
        );
        when(documentService.uploadFiles(any())).thenReturn(uploaded);

        MockMultipartFile file1 = new MockMultipartFile("files", "resume.pdf",
                "application/pdf", "content".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("files", "photo.png",
                "image/png", "content".getBytes());

        // POST /api/documents/upload
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file1)
                        .file(file2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Files uploaded successfully"))
                .andExpect(jsonPath("$.data.PersonalDocument").isArray())
                .andExpect(jsonPath("$.data.PersonalDocument.length()").value(2))
                .andExpect(jsonPath("$.data.PersonalDocument[0].Title").value("resume.pdf"))
                .andExpect(jsonPath("$.data.PersonalDocument[1].Title").value("photo.png"));
    }


    @Test
    void retrieveDocumentTest() throws Exception {
        List<DigitalDocument> docs = Arrays.asList(
                buildDoc(1, "W4", "W-4 tax form", "/templates/w4.pdf", "W4 Form", true),
                buildDoc(2, "I9", "I-9 employment form", "/templates/i9.pdf", "I9 Form", true)
        );
        when(documentService.getAllDigitalDocuments()).thenReturn(docs);

        // GET /api/documents
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Documents retrieved successfully"))
                .andExpect(jsonPath("$.data.DigitalDocument").isArray())
                .andExpect(jsonPath("$.data.DigitalDocument.length()").value(2))
                .andExpect(jsonPath("$.data.DigitalDocument[0].Type").value("W4"))
                .andExpect(jsonPath("$.data.DigitalDocument[0].Title").value("W4 Form"))
                .andExpect(jsonPath("$.data.DigitalDocument[1].Type").value("I9"));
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
