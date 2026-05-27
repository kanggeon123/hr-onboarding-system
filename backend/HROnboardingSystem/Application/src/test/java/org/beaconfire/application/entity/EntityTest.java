package org.beaconfire.application.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EntityTest {

    // -----------------------------------------------------------------------
    // ApplicationWorkFlow — setters / getters
    // -----------------------------------------------------------------------

    @Test
    void applicationWorkFlow_settersAndGetters() {
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 10, 0);

        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setId(1);
        w.setEmployeeId("EMP-001");
        w.setStatus("PENDING_I20");
        w.setApplicationType("OPT");
        w.setComment("Test comment");
        w.setCreateDate(now);
        w.setLastModificationDate(now);

        assertThat(w.getId()).isEqualTo(1);
        assertThat(w.getEmployeeId()).isEqualTo("EMP-001");
        assertThat(w.getStatus()).isEqualTo("PENDING_I20");
        assertThat(w.getApplicationType()).isEqualTo("OPT");
        assertThat(w.getComment()).isEqualTo("Test comment");
        assertThat(w.getCreateDate()).isEqualTo(now);
        assertThat(w.getLastModificationDate()).isEqualTo(now);
    }

    @Test
    void applicationWorkFlow_equalsAndHashCode_sameFields() {
        ApplicationWorkFlow w1 = new ApplicationWorkFlow();
        w1.setId(1);
        w1.setEmployeeId("EMP-001");
        w1.setStatus("PENDING_I20");
        w1.setApplicationType("OPT");

        ApplicationWorkFlow w2 = new ApplicationWorkFlow();
        w2.setId(1);
        w2.setEmployeeId("EMP-001");
        w2.setStatus("PENDING_I20");
        w2.setApplicationType("OPT");

        assertThat(w1).isEqualTo(w2);
        assertThat(w1.hashCode()).isEqualTo(w2.hashCode());
    }

    @Test
    void applicationWorkFlow_notEqual_whenIdDiffers() {
        ApplicationWorkFlow w1 = new ApplicationWorkFlow();
        w1.setId(1);
        w1.setEmployeeId("EMP-001");

        ApplicationWorkFlow w2 = new ApplicationWorkFlow();
        w2.setId(2);
        w2.setEmployeeId("EMP-001");

        assertThat(w1).isNotEqualTo(w2);
    }

    @Test
    void applicationWorkFlow_toString_containsFields() {
        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setId(99);
        w.setEmployeeId("EMP-099");
        w.setStatus("APPROVED");

        String str = w.toString();
        assertThat(str).contains("99");
        assertThat(str).contains("EMP-099");
        assertThat(str).contains("APPROVED");
    }

    // -----------------------------------------------------------------------
    // DigitalDocument — setters / getters
    // -----------------------------------------------------------------------

    @Test
    void digitalDocument_settersAndGetters() {
        DigitalDocument doc = new DigitalDocument();
        doc.setId(10);
        doc.setType("W4");
        doc.setIsRequired(true);
        doc.setPath("/forms/w4.pdf");
        doc.setDescription("W4 tax form");
        doc.setTitle("W4 Form");

        assertThat(doc.getId()).isEqualTo(10);
        assertThat(doc.getType()).isEqualTo("W4");
        assertThat(doc.getIsRequired()).isTrue();
        assertThat(doc.getPath()).isEqualTo("/forms/w4.pdf");
        assertThat(doc.getDescription()).isEqualTo("W4 tax form");
        assertThat(doc.getTitle()).isEqualTo("W4 Form");
    }

    @Test
    void digitalDocument_equalsAndHashCode_sameFields() {
        DigitalDocument d1 = new DigitalDocument();
        d1.setId(1);
        d1.setType("I9");
        d1.setIsRequired(true);
        d1.setPath("/forms/i9.pdf");
        d1.setTitle("I9 Form");

        DigitalDocument d2 = new DigitalDocument();
        d2.setId(1);
        d2.setType("I9");
        d2.setIsRequired(true);
        d2.setPath("/forms/i9.pdf");
        d2.setTitle("I9 Form");

        assertThat(d1).isEqualTo(d2);
        assertThat(d1.hashCode()).isEqualTo(d2.hashCode());
    }

    @Test
    void digitalDocument_notRequired_isRequiredFalse() {
        DigitalDocument doc = new DigitalDocument();
        doc.setIsRequired(false);

        assertThat(doc.getIsRequired()).isFalse();
    }

    // -----------------------------------------------------------------------
    // ApplicationStatus — enum values
    // -----------------------------------------------------------------------

    @Test
    void applicationStatus_allTenValuesExist() {
        // verify valueOf() resolves every constant without throwing
        assertThat(ApplicationStatus.valueOf("PENDING_I20")).isEqualTo(ApplicationStatus.PENDING_I20);
        assertThat(ApplicationStatus.valueOf("PENDING_RECEIPT")).isEqualTo(ApplicationStatus.PENDING_RECEIPT);
        assertThat(ApplicationStatus.valueOf("PENDING_EAD")).isEqualTo(ApplicationStatus.PENDING_EAD);
        assertThat(ApplicationStatus.valueOf("PENDING_REVIEW")).isEqualTo(ApplicationStatus.PENDING_REVIEW);
        assertThat(ApplicationStatus.valueOf("REJECTED_I20")).isEqualTo(ApplicationStatus.REJECTED_I20);
        assertThat(ApplicationStatus.valueOf("REJECTED_RECEIPT")).isEqualTo(ApplicationStatus.REJECTED_RECEIPT);
        assertThat(ApplicationStatus.valueOf("REJECTED_EAD")).isEqualTo(ApplicationStatus.REJECTED_EAD);
        assertThat(ApplicationStatus.valueOf("APPROVED")).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(ApplicationStatus.valueOf("PENDING")).isEqualTo(ApplicationStatus.PENDING);
        assertThat(ApplicationStatus.valueOf("REJECTED")).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    void applicationStatus_nameMatchesConstant() {
        assertThat(ApplicationStatus.PENDING_I20.name()).isEqualTo("PENDING_I20");
        assertThat(ApplicationStatus.APPROVED.name()).isEqualTo("APPROVED");
        assertThat(ApplicationStatus.PENDING.name()).isEqualTo("PENDING");
        assertThat(ApplicationStatus.REJECTED.name()).isEqualTo("REJECTED");
    }

    @Test
    void applicationStatus_valuesHasCorrectSize() {
        assertThat(ApplicationStatus.values()).hasSize(10);
    }
}
