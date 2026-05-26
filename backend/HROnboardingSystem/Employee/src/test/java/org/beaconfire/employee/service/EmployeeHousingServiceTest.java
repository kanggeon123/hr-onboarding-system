package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.RoommateResponse;
import org.beaconfire.employee.repository.EmployeeHousingRepository;
import org.beaconfire.employee.repository.EmployeeOnboardingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeHousingServiceTest {

    @Mock
    private EmployeeHousingRepository employeeHousingRepository;

    @Mock
    private EmployeeOnboardingRepository employeeOnboardingRepository;

    @Mock
    private S3Service s3Service;

    private EmployeeHousingService employeeHousingService;
    private Employee john;
    private Employee mary;

    @BeforeEach
    void setUp() {
        employeeHousingService = new EmployeeHousingService(
                employeeHousingRepository,
                employeeOnboardingRepository,
                s3Service
        );

        john = new Employee();
        john.setId("emp-1");
        john.setUserId("user-1");
        john.setHouseId("100");
        john.setFirstName("John");
        john.setLastName("Smith");
        john.setPreferredName("Johnny");
        john.setEmail("john@test.com");
        john.setCellPhone("1234567890");

        mary = new Employee();
        mary.setId("emp-2");
        mary.setUserId("user-2");
        mary.setHouseId("100");
        mary.setFirstName("Mary");
        mary.setLastName("Lee");
        mary.setPreferredName("Mary");
        mary.setEmail("mary@test.com");
        mary.setCellPhone("2223334444");
    }

    @Test
    void getAllEmployees_returnsEmployeesOrderedByUserId() {
        when(employeeHousingRepository.findAllByOrderByUserIdAsc())
                .thenReturn(Arrays.asList(john, mary));

        List<Employee> result = employeeHousingService.getAllEmployees();

        assertEquals(2, result.size());
        assertEquals("user-1", result.get(0).getUserId());
        assertEquals("user-2", result.get(1).getUserId());
        verify(employeeHousingRepository).findAllByOrderByUserIdAsc();
    }

    @Test
    void getEmployeeById_whenFound_returnsEmployee() {
        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));

        Employee result = employeeHousingService.getEmployeeById("emp-1");

        assertEquals("emp-1", result.getId());
        assertEquals("John", result.getFirstName());
        verify(employeeHousingRepository).findById("emp-1");
    }

    @Test
    void getEmployeeById_whenMissing_throwsRuntimeException() {
        when(employeeHousingRepository.findById("missing")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> employeeHousingService.getEmployeeById("missing"));

        assertEquals("Employee not found", ex.getMessage());
        verify(employeeHousingRepository).findById("missing");
    }

    @Test
    void getEmployeeByUserId_whenFound_returnsEmployeeFromOnboardingRepository() {
        when(employeeOnboardingRepository.findByUserId("user-1")).thenReturn(Optional.of(john));

        Employee result = employeeHousingService.getEmployeeByUserId("user-1");

        assertEquals("emp-1", result.getId());
        verify(employeeOnboardingRepository).findByUserId("user-1");
    }

    @Test
    void createEmployee_savesAndReturnsEmployee() {
        when(employeeHousingRepository.save(john)).thenReturn(john);

        Employee result = employeeHousingService.createEmployee(john);

        assertSame(john, result);
        verify(employeeHousingRepository).save(john);
    }

    @Test
    void updateEmployee_whenFound_replacesEditableFields() {
        Employee request = new Employee();
        request.setUserId("user-10");
        request.setHouseId("200");
        request.setFirstName("Updated");
        request.setLastName("Name");
        request.setMiddleName("M");
        request.setPreferredName("UpdateNick");
        request.setEmail("updated@test.com");
        request.setCellPhone("9999999999");
        request.setAlternatePhone("8888888888");
        request.setGender("Male");
        request.setSsn("123-45-6789");
        request.setDriverLicense("D1234567");

        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));
        when(employeeHousingRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeHousingService.updateEmployee("emp-1", request);

        assertEquals("user-10", result.getUserId());
        assertEquals("200", result.getHouseId());
        assertEquals("Updated", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals("updated@test.com", result.getEmail());
        assertEquals("123-45-6789", result.getSsn());
        verify(employeeHousingRepository).findById("emp-1");
        verify(employeeHousingRepository).save(john);
    }

    @Test
    void deleteEmployee_deletesById() {
        employeeHousingService.deleteEmployee("emp-1");

        verify(employeeHousingRepository).deleteById("emp-1");
    }

    @Test
    void getEmployeesByHouseId_returnsRoommateResponses() {
        when(employeeHousingRepository.findByHouseId("100")).thenReturn(Arrays.asList(john, mary));

        List<RoommateResponse> result = employeeHousingService.getEmployeesByHouseId(100L);

        assertEquals(2, result.size());
        assertEquals("emp-1", result.get(0).getId());
        assertEquals("user-1", result.get(0).getUserId());
        assertEquals("100", result.get(0).getHouseId());
        assertEquals("Mary", result.get(1).getFirstName());
        verify(employeeHousingRepository).findByHouseId("100");
    }

    @Test
    void getRoommates_whenEmployeeHasNoHouse_returnsEmptyList() {
        john.setHouseId(null);
        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));

        List<RoommateResponse> result = employeeHousingService.getRoommates("emp-1");

        assertTrue(result.isEmpty());
        verify(employeeHousingRepository).findById("emp-1");
        verify(employeeHousingRepository, never()).findByHouseIdAndIdNot(anyString(), anyString());
    }

    @Test
    void getRoommates_whenEmployeeHasHouse_returnsOtherEmployeesInSameHouse() {
        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));
        when(employeeHousingRepository.findByHouseIdAndIdNot("100", "emp-1"))
                .thenReturn(Collections.singletonList(mary));

        List<RoommateResponse> result = employeeHousingService.getRoommates("emp-1");

        assertEquals(1, result.size());
        assertEquals("emp-2", result.get(0).getId());
        assertEquals("Mary", result.get(0).getFirstName());
        verify(employeeHousingRepository).findByHouseIdAndIdNot("100", "emp-1");
    }

    @Test
    void assignEmployeeToHouse_updatesHouseIdAndReturnsRoommateResponse() {
        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));
        when(employeeHousingRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RoommateResponse result = employeeHousingService.assignEmployeeToHouse("emp-1", 300L);

        assertEquals("emp-1", result.getId());
        assertEquals("300", result.getHouseId());
        assertEquals("John", result.getFirstName());
        verify(employeeHousingRepository).save(john);
    }

    @Test
    void searchEmployees_usesKeywordForNamePreferredNameAndEmail() {
        when(employeeHousingRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        "john", "john", "john", "john"))
                .thenReturn(Collections.singletonList(john));

        List<Employee> result = employeeHousingService.searchEmployees("john");

        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
    }

    @Test
    void getEmployeeDocuments_whenNoDocuments_returnsEmptyList() {
        john.setPersonalDocument(null);
        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));

        List<EmployeeDocumentResponse> result = employeeHousingService.getEmployeeDocuments("emp-1");

        assertTrue(result.isEmpty());
        verifyNoInteractions(s3Service);
    }

    @Test
    void getEmployeeDocuments_whenDocumentsExist_mapsDocumentFields() {
        Date createDate = new Date(0L);
        PersonalDocumentDoc document = new PersonalDocumentDoc();
        document.setId("doc-1");
        document.setPath("visa.pdf");
        document.setTitle("Visa Document");
        document.setComment("Test document");
        document.setCreateDate(createDate);
        john.setPersonalDocument(Collections.singletonList(document));
        when(employeeHousingRepository.findById("emp-1")).thenReturn(Optional.of(john));

        List<EmployeeDocumentResponse> result = employeeHousingService.getEmployeeDocuments("emp-1");

        assertEquals(1, result.size());
        assertEquals("doc-1", result.get(0).getId());
        assertEquals("Visa Document", result.get(0).getTitle());
        assertEquals("Test document", result.get(0).getComment());
        assertEquals("visa.pdf", result.get(0).getPath());
        assertEquals(createDate.toString(), result.get(0).getCreateDate());
        verifyNoInteractions(s3Service);
    }
}
