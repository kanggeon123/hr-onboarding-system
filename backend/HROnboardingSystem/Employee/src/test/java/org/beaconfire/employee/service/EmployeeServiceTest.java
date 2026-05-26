package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.document.VisaStatusDoc;
import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.dto.EmployeeSummaryResponse;
import org.beaconfire.employee.dto.UpdateEmployeeProfileRequest;
import org.beaconfire.employee.exception.EmployeeNotFoundException;
import org.beaconfire.employee.repository.EmployeeOnboardingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeOnboardingRepository employeeRepository;

    @Mock
    private EmployeeOnboardingRepository employeeOnboardingRepository;

    @Mock
    private S3Service s3Service;

    private EmployeeService employeeService;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository, employeeOnboardingRepository, s3Service);

        employee = new Employee();
        employee.setId("emp-1");
        employee.setUserId("user-1");
        employee.setFirstName("John");
        employee.setMiddleName("Q");
        employee.setLastName("Smith");
        employee.setPreferredName("Johnny");
        employee.setEmail("john@test.com");
        employee.setCellPhone("1234567890");
        employee.setSsn("123-45-6789");
        employee.setStartDate(new Date(1000L));

        VisaStatusDoc activeVisa = new VisaStatusDoc();
        activeVisa.setVisaType("F1");
        activeVisa.setActiveFlag(true);

        VisaStatusDoc inactiveVisa = new VisaStatusDoc();
        inactiveVisa.setVisaType("H1B");
        inactiveVisa.setActiveFlag(false);

        employee.setVisaStatus(Arrays.asList(inactiveVisa, activeVisa));
    }

    @Test
    void getEmployeeProfile_whenUserIdExists_returnsProfileWithMaskedSsnAndActiveVisa() {
        when(employeeOnboardingRepository.findByUserId("user-1")).thenReturn(Optional.of(employee));

        EmployeeProfileResponse result = employeeService.getEmployeeProfile("user-1");

        assertEquals("emp-1", result.getId());
        assertEquals("user-1", result.getUserId());
        assertEquals("John", result.getFirstName());
        assertEquals("6789", result.getSsnLastFour());
        assertEquals("F1", result.getActiveVisaType());
        verify(employeeOnboardingRepository).findByUserId("user-1");
    }

    @Test
    void getEmployeeProfile_whenUserIdMissing_throwsEmployeeNotFoundException() {
        when(employeeOnboardingRepository.findByUserId("missing")).thenReturn(Optional.empty());

        EmployeeNotFoundException ex = assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeProfile("missing"));

        assertEquals("Employee not found: missing", ex.getMessage());
    }

    @Test
    void getEmployeeProfileById_whenIdExists_returnsProfile() {
        when(employeeRepository.findById("emp-1")).thenReturn(Optional.of(employee));

        EmployeeProfileResponse result = employeeService.getEmployeeProfileById("emp-1");

        assertEquals("emp-1", result.getId());
        assertEquals("Johnny", result.getPreferredName());
        verify(employeeRepository).findById("emp-1");
    }

    @Test
    void updateEmployeeProfile_updatesOnlyNonNullFieldsAndSaves() {
        UpdateEmployeeProfileRequest request = new UpdateEmployeeProfileRequest();
        request.setFirstName("Updated");
        request.setPreferredName("Updater");
        request.setEmail("updated@test.com");
        request.setCellPhone(null);
        request.setHouseId("200");

        when(employeeRepository.findById("emp-1")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeProfileResponse result = employeeService.updateEmployeeProfile("emp-1", request);

        assertEquals("Updated", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("Updater", result.getPreferredName());
        assertEquals("updated@test.com", result.getEmail());
        assertEquals("1234567890", result.getCellPhone());
        assertEquals("200", result.getHouseId());
        verify(employeeRepository).save(employee);
    }

    @Test
    void getAllEmployees_mapsSummaryFields() {
        when(employeeRepository.findAll(any(Sort.class))).thenReturn(Collections.singletonList(employee));

        List<EmployeeSummaryResponse> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("John Q Smith", result.get(0).getLegalFullName());
        assertEquals("6789", result.get(0).getSsnLastFour());
        assertEquals("F1", result.get(0).getVisaType());
        verify(employeeRepository).findAll(Sort.by(Sort.Direction.ASC, "FirstName"));
    }

    @Test
    void searchEmployees_mapsRepositoryResultsToSummaries() {
        when(employeeRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCase(
                "john", "john", "john"))
                .thenReturn(Collections.singletonList(employee));

        List<EmployeeSummaryResponse> result = employeeService.searchEmployees("john");

        assertEquals(1, result.size());
        assertEquals("John Q Smith", result.get(0).getLegalFullName());
        verify(employeeRepository).findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCase(
                "john", "john", "john");
    }

    @Test
    void getEmployeeDocuments_whenNoDocuments_returnsEmptyList() {
        employee.setPersonalDocument(null);
        when(employeeRepository.findByUserId("user-1")).thenReturn(Optional.of(employee));

        List<EmployeeDocumentResponse> result = employeeService.getEmployeeDocuments("user-1");

        assertTrue(result.isEmpty());
        verifyNoInteractions(s3Service);
    }

    @Test
    void getEmployeeDocuments_whenDocumentsExist_mapsDocumentFields() {
        Date createDate = new Date(0L);
        PersonalDocumentDoc document = new PersonalDocumentDoc();
        document.setId("doc-1");
        document.setTitle("Visa Document");
        document.setComment("Approved");
        document.setPath("visa.pdf");
        document.setCreateDate(createDate);
        employee.setPersonalDocument(Collections.singletonList(document));
        when(employeeRepository.findByUserId("user-1")).thenReturn(Optional.of(employee));

        List<EmployeeDocumentResponse> result = employeeService.getEmployeeDocuments("user-1");

        assertEquals(1, result.size());
        assertEquals("doc-1", result.get(0).getId());
        assertEquals("Visa Document", result.get(0).getTitle());
        assertEquals("Approved", result.get(0).getComment());
        assertEquals("visa.pdf", result.get(0).getPath());
        assertEquals(createDate.toString(), result.get(0).getCreateDate());
    }
}
