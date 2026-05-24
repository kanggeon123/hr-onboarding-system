package org.beaconfire.application.service;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.ApplicationWorkFlowResult;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.exception.ApplicationNotFoundException;
import org.beaconfire.application.feign.EmployeeClient;
import org.beaconfire.application.repository.ApplicationWorkFlowRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OnboardingService {

    private static final String EMPLOYEE_BASE_URL = "http://Employee/api/employees";

    private final EmployeeClient employeeClient;
    private final RestTemplate restTemplate;
    private final ApplicationWorkFlowRepository workFlowRepository;

    public OnboardingService(EmployeeClient employeeClient,
                             RestTemplate restTemplate,
                             ApplicationWorkFlowRepository workFlowRepository) {
        this.employeeClient = employeeClient;
        this.restTemplate = restTemplate;
        this.workFlowRepository = workFlowRepository;
    }

    public String submitOnboarding(Employee employee) {
        // save employee and return employeeId
        String employeeId = employeeClient.createEmployee(employee)
                .getData()
                .get("employeeId");

        // save workflow
        ApplicationWorkFlow workflow = new ApplicationWorkFlow();
        workflow.setEmployeeId(employeeId);
        workflow.setStatus(ApplicationStatus.PENDING);
        workflow.setApplicationType("Onboarding");
        workFlowRepository.save(workflow);

        return employeeId;
    }

    public ApplicationWorkFlowResult getApplicationStatus(String employeeId) {
        List<ApplicationWorkFlow> list = workFlowRepository.findByEmployeeId(employeeId);
        if (list.isEmpty()) {
            throw new ApplicationNotFoundException(employeeId);
        }
        ApplicationWorkFlow workflow = list.get(list.size() - 1);

        return new ApplicationWorkFlowResult(
                workflow.getEmployeeId(),
                workflow.getStatus().name(),
                workflow.getApplicationType(),
                workflow.getComment(),
                workflow.getCreateDate(),
                workflow.getLastModificationDate()
        );
    }

    public Employee getEmployee(String employeeId) {
        // get employee document from mongoDB
        return employeeClient.getEmployee(employeeId)
                .getData()
                .get("Employee");
    }

    public void reviseOnboarding(String employeeId, Employee patch) {
        // PATCH, RestTemplate, update MongoDB
        restTemplate.exchange(
                // /api/employees/{id}
                EMPLOYEE_BASE_URL + "/" + employeeId,
                HttpMethod.PATCH,
                new HttpEntity<>(patch),
                // return type
                new ParameterizedTypeReference<ApiResponse<Void>>() {}
        );

        // status: Pending
        List<ApplicationWorkFlow> list = workFlowRepository.findByEmployeeId(employeeId);
        if (list.isEmpty()) {
            throw new ApplicationNotFoundException(employeeId);
        }
        ApplicationWorkFlow workflow = list.get(list.size() - 1);
        workflow.setStatus(ApplicationStatus.PENDING);
        workFlowRepository.save(workflow);
    }
}
