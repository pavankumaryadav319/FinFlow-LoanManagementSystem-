package com.finflow.applicationservice;

import com.finflow.applicationservice.dto.ApplicationDto;
import com.finflow.applicationservice.entity.LoanApplication;
import com.finflow.applicationservice.repository.LoanApplicationRepository;
import com.finflow.applicationservice.security.JwtUtil;
import com.finflow.applicationservice.service.LoanApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanApplicationServiceTest {

    @Mock private LoanApplicationRepository repository;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks private LoanApplicationService service;

    private static final String MOCK_TOKEN = "mock.jwt.token";

    private LoanApplication sampleApp;

    @BeforeEach
    void setUp() {
        sampleApp = new LoanApplication();
        sampleApp.setId(1L);
        sampleApp.setApplicantId(10L);
        sampleApp.setApplicantEmail("user@finflow.com");
        sampleApp.setFirstName("Alice");
        sampleApp.setLastName("Smith");
        sampleApp.setLoanAmount(new BigDecimal("500000"));
        sampleApp.setTenureMonths(60);
        sampleApp.setLoanType("HOME");
        sampleApp.setStatus(LoanApplication.ApplicationStatus.DRAFT);
    }

    @Test
    void createApplication_shouldSaveAndReturn() {
        ApplicationDto.CreateApplicationRequest req = ApplicationDto.CreateApplicationRequest.builder()
                .firstName("Alice").lastName("Smith")
                .loanAmount(new BigDecimal("500000")).tenureMonths(60)
                .build();

        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(10L);
        when(jwtUtil.extractEmail(MOCK_TOKEN)).thenReturn("user@finflow.com");
        when(repository.save(any())).thenReturn(sampleApp);

        ApplicationDto.ApplicationResponse response = service.createApplication(req, MOCK_TOKEN);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("DRAFT", response.getStatus());
        verify(repository, times(1)).save(any());
    }

    @Test
    void submitApplication_shouldChangeStatusToSubmitted() {
        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(10L);
        when(jwtUtil.extractRole(MOCK_TOKEN)).thenReturn("APPLICANT");
        when(repository.findById(1L)).thenReturn(Optional.of(sampleApp));

        LoanApplication submitted = new LoanApplication();
        submitted.setId(1L);
        submitted.setApplicantId(10L);
        submitted.setStatus(LoanApplication.ApplicationStatus.SUBMITTED);
        when(repository.save(any())).thenReturn(submitted);

        ApplicationDto.ApplicationResponse response = service.submitApplication(1L, MOCK_TOKEN);

        assertEquals("SUBMITTED", response.getStatus());
    }

    @Test
    void submitApplication_shouldThrowIfNotDraft() {
        sampleApp.setStatus(LoanApplication.ApplicationStatus.SUBMITTED);

        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(10L);
        when(jwtUtil.extractRole(MOCK_TOKEN)).thenReturn("APPLICANT");
        when(repository.findById(1L)).thenReturn(Optional.of(sampleApp));

        assertThrows(RuntimeException.class, () -> service.submitApplication(1L, MOCK_TOKEN));
    }

    @Test
    void getMyApplications_shouldReturnListForUser() {
        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(10L);
        when(repository.findByApplicantIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(sampleApp));

        List<ApplicationDto.ApplicationResponse> result = service.getMyApplications(MOCK_TOKEN);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void getAllApplications_shouldReturnAll() {
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(sampleApp, sampleApp));

        List<ApplicationDto.ApplicationResponse> result = service.getAllApplications();

        assertEquals(2, result.size());
    }
}
