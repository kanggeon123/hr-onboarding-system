package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.exception.EmployeeNotFoundException;
import org.beaconfire.employee.repository.EmployeeOnboardingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeOnboardingServiceTest {

    @Mock
    private EmployeeOnboardingRepository employeeOnboardingRepository;

    private EmployeeOnboardingService employeeOnboardingService;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employeeOnboardingService = new EmployeeOnboardingService(employeeOnboardingRepository);

        employee = new Employee();
        employee.setId("emp-1");
        employee.setUserId("user-1");
        employee.setFirstName("John");
        employee.setLastName("Smith");
        employee.setEmail("john@test.com");
    }

    @Test
    void createEmployee_clearsIdBeforeSaveAndReturnsGeneratedId() {
        Employee request = new Employee();
        request.setId("client-sent-id");
        request.setFirstName("John");

        when(employeeOnboardingRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee saved = invocation.getArgument(0);
            assertNull(saved.getId());
            saved.setId("generated-id");
            return saved;
        });

        String result = employeeOnboardingService.createEmployee(request);

        assertEquals("generated-id", result);
        verify(employeeOnboardingRepository).save(request);
    }

    @Test
    void getEmployeeById_whenFound_returnsEmployee() {
        when(employeeOnboardingRepository.findById("emp-1")).thenReturn(Optional.of(employee));

        Employee result = employeeOnboardingService.getEmployeeById("emp-1");

        assertSame(employee, result);
        verify(employeeOnboardingRepository).findById("emp-1");
    }

    @Test
    void getEmployeeById_whenMissing_throwsEmployeeNotFoundException() {
        when(employeeOnboardingRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeOnboardingService.getEmployeeById("missing"));
    }

    @Test
    void patchEmployee_updatesOnlyNonNullFields() {
        Employee patch = new Employee();
        patch.setFirstName("Updated");
        patch.setLastName(null);
        patch.setEmail("updated@test.com");
        patch.setHouseId("300");

        when(employeeOnboardingRepository.findById("emp-1")).thenReturn(Optional.of(employee));

        employeeOnboardingService.patchEmployee("emp-1", patch);

        assertEquals("Updated", employee.getFirstName());
        assertEquals("Smith", employee.getLastName());
        assertEquals("updated@test.com", employee.getEmail());
        assertEquals("300", employee.getHouseId());
        verify(employeeOnboardingRepository).save(employee);
    }

    @Test
    void getEmployeeByUserId_whenFound_returnsEmployee() {
        when(employeeOnboardingRepository.findByUserId("user-1")).thenReturn(Optional.of(employee));

        Employee result = employeeOnboardingService.getEmployeeByUserId("user-1");

        assertSame(employee, result);
        verify(employeeOnboardingRepository).findByUserId("user-1");
    }

    @Test
    void addDocument_whenEmployeeHasNoDocuments_createsListAndSaves() {
        employee.setPersonalDocument(null);
        PersonalDocumentDoc document = new PersonalDocumentDoc();
        document.setId("doc-1");
        document.setTitle("Visa Document");
        when(employeeOnboardingRepository.findById("emp-1")).thenReturn(Optional.of(employee));

        employeeOnboardingService.addDocument("emp-1", document);

        assertNotNull(employee.getPersonalDocument());
        assertEquals(1, employee.getPersonalDocument().size());
        assertSame(document, employee.getPersonalDocument().get(0));
        verify(employeeOnboardingRepository).save(employee);
    }

    @Test
    void addDocument_whenEmployeeAlreadyHasDocuments_appendsDocument() {
        PersonalDocumentDoc existingDoc = new PersonalDocumentDoc();
        existingDoc.setId("doc-0");
        employee.setPersonalDocument(new java.util.ArrayList<>(Collections.singletonList(existingDoc)));

        PersonalDocumentDoc newDoc = new PersonalDocumentDoc();
        newDoc.setId("doc-1");
        when(employeeOnboardingRepository.findById("emp-1")).thenReturn(Optional.of(employee));

        employeeOnboardingService.addDocument("emp-1", newDoc);

        assertEquals(2, employee.getPersonalDocument().size());
        assertSame(newDoc, employee.getPersonalDocument().get(1));
        verify(employeeOnboardingRepository).save(employee);
    }
}
