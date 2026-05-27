package org.beaconfire.application.service;

import org.beaconfire.application.entity.DigitalDocument;
import org.beaconfire.application.repository.DigitalDocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DigitalDocumentServiceTest {

    @Mock private DigitalDocumentRepository digitalDocumentRepository;

    @InjectMocks
    private DigitalDocumentService digitalDocumentService;

    // -----------------------------------------------------------------------
    // findAll
    // -----------------------------------------------------------------------

    @Test
    void findAll_returnsAllDocuments() {
        // given
        DigitalDocument doc1 = buildDoc(1, "W4", "W4 Form");
        DigitalDocument doc2 = buildDoc(2, "I9", "I9 Form");
        when(digitalDocumentRepository.findAll()).thenReturn(Arrays.asList(doc1, doc2));

        // when
        List<DigitalDocument> result = digitalDocumentService.findAll();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getType()).isEqualTo("W4");
        assertThat(result.get(1).getType()).isEqualTo("I9");
        verify(digitalDocumentRepository, times(1)).findAll();
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        // given
        when(digitalDocumentRepository.findAll()).thenReturn(new ArrayList<>());

        // when
        List<DigitalDocument> result = digitalDocumentService.findAll();

        // then
        assertThat(result).isEmpty();
    }

    // -----------------------------------------------------------------------
    // findById
    // -----------------------------------------------------------------------

    @Test
    void findById_existingId_returnsDocument() {
        // given
        DigitalDocument doc = buildDoc(1, "W4", "W4 Form");
        when(digitalDocumentRepository.findById(1)).thenReturn(Optional.of(doc));

        // when
        DigitalDocument result = digitalDocumentService.findById(1);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getType()).isEqualTo("W4");
        verify(digitalDocumentRepository, times(1)).findById(1);
    }

    @Test
    void findById_nonExistingId_returnsNull() {
        // given: no document found
        when(digitalDocumentRepository.findById(999)).thenReturn(Optional.empty());

        // when
        DigitalDocument result = digitalDocumentService.findById(999);

        // then: service returns null when not found
        assertThat(result).isNull();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private DigitalDocument buildDoc(int id, String type, String title) {
        DigitalDocument doc = new DigitalDocument();
        doc.setId(id);
        doc.setType(type);
        doc.setTitle(title);
        doc.setIsRequired(true);
        doc.setPath("/forms/" + type.toLowerCase() + ".pdf");
        return doc;
    }
}
