package org.beaconfire.application.document;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTest {

    // -----------------------------------------------------------------------
    // AddressDoc
    // -----------------------------------------------------------------------

    @Test
    void addressDoc_settersAndGetters() {
        AddressDoc addr = new AddressDoc();
        addr.setId("ADDR-1");
        addr.setAddressLine1("1 Main St");
        addr.setAddressLine2("Apt 2");
        addr.setCity("San Jose");
        addr.setState("CA");
        addr.setZipCode("95112");

        assertThat(addr.getId()).isEqualTo("ADDR-1");
        assertThat(addr.getAddressLine1()).isEqualTo("1 Main St");
        assertThat(addr.getAddressLine2()).isEqualTo("Apt 2");
        assertThat(addr.getCity()).isEqualTo("San Jose");
        assertThat(addr.getState()).isEqualTo("CA");
        assertThat(addr.getZipCode()).isEqualTo("95112");
    }

    @Test
    void addressDoc_equalsAndHashCode_sameFields() {
        AddressDoc a1 = new AddressDoc();
        a1.setId("ADDR-1");
        a1.setCity("San Jose");
        a1.setState("CA");

        AddressDoc a2 = new AddressDoc();
        a2.setId("ADDR-1");
        a2.setCity("San Jose");
        a2.setState("CA");

        assertThat(a1).isEqualTo(a2);
        assertThat(a1.hashCode()).isEqualTo(a2.hashCode());
    }

    @Test
    void addressDoc_notEqual_whenCityDiffers() {
        AddressDoc a1 = new AddressDoc();
        a1.setCity("San Jose");

        AddressDoc a2 = new AddressDoc();
        a2.setCity("New York");

        assertThat(a1).isNotEqualTo(a2);
    }

    // -----------------------------------------------------------------------
    // ContactDoc
    // -----------------------------------------------------------------------

    @Test
    void contactDoc_settersAndGetters() {
        ContactDoc contact = new ContactDoc();
        contact.setId("CON-1");
        contact.setFirstName("Alice");
        contact.setLastName("Smith");
        contact.setCellPhone("555-1111");
        contact.setAlternatePhone("555-2222");
        contact.setEmail("alice@example.com");
        contact.setRelationship("Spouse");
        contact.setType("Emergency");

        assertThat(contact.getId()).isEqualTo("CON-1");
        assertThat(contact.getFirstName()).isEqualTo("Alice");
        assertThat(contact.getLastName()).isEqualTo("Smith");
        assertThat(contact.getCellPhone()).isEqualTo("555-1111");
        assertThat(contact.getAlternatePhone()).isEqualTo("555-2222");
        assertThat(contact.getEmail()).isEqualTo("alice@example.com");
        assertThat(contact.getRelationship()).isEqualTo("Spouse");
        assertThat(contact.getType()).isEqualTo("Emergency");
    }

    @Test
    void contactDoc_equalsAndHashCode_sameFields() {
        ContactDoc c1 = new ContactDoc();
        c1.setId("CON-1");
        c1.setFirstName("Alice");
        c1.setEmail("alice@example.com");

        ContactDoc c2 = new ContactDoc();
        c2.setId("CON-1");
        c2.setFirstName("Alice");
        c2.setEmail("alice@example.com");

        assertThat(c1).isEqualTo(c2);
        assertThat(c1.hashCode()).isEqualTo(c2.hashCode());
    }

    // -----------------------------------------------------------------------
    // PersonalDocumentDoc
    // -----------------------------------------------------------------------

    @Test
    void personalDocumentDoc_settersAndGetters() {
        Date now = new Date();

        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setId("DOC-1");
        doc.setPath("/docs/i20.pdf");
        doc.setTitle("I20 Document");
        doc.setComment("Approved I20");
        doc.setCreateDate(now);

        assertThat(doc.getId()).isEqualTo("DOC-1");
        assertThat(doc.getPath()).isEqualTo("/docs/i20.pdf");
        assertThat(doc.getTitle()).isEqualTo("I20 Document");
        assertThat(doc.getComment()).isEqualTo("Approved I20");
        assertThat(doc.getCreateDate()).isEqualTo(now);
    }

    @Test
    void personalDocumentDoc_nullComment_isNull() {
        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setComment(null);

        assertThat(doc.getComment()).isNull();
    }

    // -----------------------------------------------------------------------
    // VisaStatusDoc
    // -----------------------------------------------------------------------

    @Test
    void visaStatusDoc_settersAndGetters() {
        Date start = new Date(1_000_000L);
        Date end   = new Date(2_000_000L);
        Date mod   = new Date(3_000_000L);

        VisaStatusDoc visa = new VisaStatusDoc();
        visa.setId("VISA-1");
        visa.setVisaType("OPT");
        visa.setActiveFlag(true);
        visa.setStartDate(start);
        visa.setEndDate(end);
        visa.setLastModificationDate(mod);

        assertThat(visa.getId()).isEqualTo("VISA-1");
        assertThat(visa.getVisaType()).isEqualTo("OPT");
        assertThat(visa.getActiveFlag()).isTrue();
        assertThat(visa.getStartDate()).isEqualTo(start);
        assertThat(visa.getEndDate()).isEqualTo(end);
        assertThat(visa.getLastModificationDate()).isEqualTo(mod);
    }

    @Test
    void visaStatusDoc_activeFlag_false() {
        VisaStatusDoc visa = new VisaStatusDoc();
        visa.setActiveFlag(false);

        assertThat(visa.getActiveFlag()).isFalse();
    }

    @Test
    void visaStatusDoc_equalsAndHashCode_sameFields() {
        VisaStatusDoc v1 = new VisaStatusDoc();
        v1.setId("VISA-1");
        v1.setVisaType("OPT");
        v1.setActiveFlag(true);

        VisaStatusDoc v2 = new VisaStatusDoc();
        v2.setId("VISA-1");
        v2.setVisaType("OPT");
        v2.setActiveFlag(true);

        assertThat(v1).isEqualTo(v2);
        assertThat(v1.hashCode()).isEqualTo(v2.hashCode());
    }

    // -----------------------------------------------------------------------
    // Employee
    // -----------------------------------------------------------------------

    @Test
    void employee_basicSettersAndGetters() {
        Date dob = new Date(0L);

        Employee emp = new Employee();
        emp.setId("EMP-001");
        emp.setUserId("USR-001");
        emp.setFirstName("John");
        emp.setLastName("Doe");
        emp.setMiddleName("A");
        emp.setPreferredName("Johnny");
        emp.setEmail("john@example.com");
        emp.setCellPhone("555-0001");
        emp.setAlternatePhone("555-0002");
        emp.setGender("Male");
        emp.setSsn("123-45-6789");
        emp.setDob(dob);
        emp.setDriverLicense("DL-12345");

        assertThat(emp.getId()).isEqualTo("EMP-001");
        assertThat(emp.getUserId()).isEqualTo("USR-001");
        assertThat(emp.getFirstName()).isEqualTo("John");
        assertThat(emp.getLastName()).isEqualTo("Doe");
        assertThat(emp.getMiddleName()).isEqualTo("A");
        assertThat(emp.getPreferredName()).isEqualTo("Johnny");
        assertThat(emp.getEmail()).isEqualTo("john@example.com");
        assertThat(emp.getCellPhone()).isEqualTo("555-0001");
        assertThat(emp.getAlternatePhone()).isEqualTo("555-0002");
        assertThat(emp.getGender()).isEqualTo("Male");
        assertThat(emp.getSsn()).isEqualTo("123-45-6789");
        assertThat(emp.getDob()).isEqualTo(dob);
        assertThat(emp.getDriverLicense()).isEqualTo("DL-12345");
    }

    @Test
    void employee_nestedDocumentLists() {
        AddressDoc addr = new AddressDoc();
        addr.setCity("San Jose");

        ContactDoc contact = new ContactDoc();
        contact.setFirstName("Alice");

        VisaStatusDoc visa = new VisaStatusDoc();
        visa.setVisaType("OPT");

        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setTitle("I20 Document");

        Employee emp = new Employee();
        emp.setAddress(Arrays.asList(addr));
        emp.setContact(Arrays.asList(contact));
        emp.setVisaStatus(Arrays.asList(visa));
        emp.setPersonalDocument(Arrays.asList(doc));

        assertThat(emp.getAddress()).hasSize(1);
        assertThat(emp.getAddress().get(0).getCity()).isEqualTo("San Jose");

        assertThat(emp.getContact()).hasSize(1);
        assertThat(emp.getContact().get(0).getFirstName()).isEqualTo("Alice");

        assertThat(emp.getVisaStatus()).hasSize(1);
        assertThat(emp.getVisaStatus().get(0).getVisaType()).isEqualTo("OPT");

        assertThat(emp.getPersonalDocument()).hasSize(1);
        assertThat(emp.getPersonalDocument().get(0).getTitle()).isEqualTo("I20 Document");
    }

    @Test
    void employee_startDateAndEndDate() {
        Date start = new Date(1_000_000L);
        Date end   = new Date(9_000_000L);

        Employee emp = new Employee();
        emp.setStartDate(start);
        emp.setEndDate(end);

        assertThat(emp.getStartDate()).isEqualTo(start);
        assertThat(emp.getEndDate()).isEqualTo(end);
    }
}
