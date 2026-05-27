package org.beaconfire.application.controller;

import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.service.DigitalDocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DigitalDocumentController.class)
class DigitalDocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DigitalDocumentService digitalDocumentService;

    @Test
    void getAllTest() throws Exception {
        // given
        DigitalDocument doc1 = buildDoc(1, "W4", "W4 Form", "/forms/w4.pdf");
        DigitalDocument doc2 = buildDoc(2, "I9", "I9 Form", "/forms/i9.pdf");
        when(digitalDocumentService.findAll()).thenReturn(Arrays.asList(doc1, doc2));

        // when + then
        mockMvc.perform(get("/api/digital-documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].type").value("W4"))
                .andExpect(jsonPath("$[0].title").value("W4 Form"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].type").value("I9"));

        verify(digitalDocumentService, times(1)).findAll();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private DigitalDocument buildDoc(int id, String type, String title, String path) {
        DigitalDocument doc = new DigitalDocument();
        doc.setId(id);
        doc.setType(type);
        doc.setTitle(title);
        doc.setPath(path);
        doc.setIsRequired(true);
        return doc;
    }
}
