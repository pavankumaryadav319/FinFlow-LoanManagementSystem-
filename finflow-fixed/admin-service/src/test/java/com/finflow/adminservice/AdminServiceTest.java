package com.finflow.adminservice;

import com.finflow.adminservice.dto.AdminDto;
import com.finflow.adminservice.entity.Decision;
import com.finflow.adminservice.repository.DecisionRepository;
import com.finflow.adminservice.security.JwtUtil;
import com.finflow.adminservice.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock private DecisionRepository decisionRepository;
    @Mock private JwtUtil jwtUtil;
    @Mock(name = "applicationWebClient") private WebClient applicationWebClient;
    @Mock(name = "documentWebClient")    private WebClient documentWebClient;
    @Mock(name = "authWebClient")        private WebClient authWebClient;

    @InjectMocks private AdminService adminService;

    private static final String MOCK_TOKEN = "mock.admin.jwt.token";
    private Decision sampleDecision;

    @BeforeEach
    void setUp() {
        sampleDecision = Decision.builder()
                .id(1L)
                .applicationId(10L)
                .adminId(99L)
                .adminEmail("admin@finflow.com")
                .decision(Decision.DecisionType.APPROVED)
                .remarks("All documents verified")
                .approvedAmount(new BigDecimal("2000000"))
                .approvedTenureMonths(240)
                .interestRate(new BigDecimal("8.5"))
                .monthlyEmi(new BigDecimal("17356.08"))
                .build();
    }

    @Test
    void makeDecision_shouldThrowWhenDecisionAlreadyExists() {
        AdminDto.DecisionRequest request = AdminDto.DecisionRequest.builder()
                .decision("APPROVED").remarks("Good profile")
                .approvedAmount(new BigDecimal("2000000"))
                .approvedTenureMonths(240)
                .interestRate(new BigDecimal("8.5"))
                .build();

        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(99L);
        when(jwtUtil.extractEmail(MOCK_TOKEN)).thenReturn("admin@finflow.com");
        when(decisionRepository.findByApplicationId(10L))
                .thenReturn(Optional.of(sampleDecision));

        assertThrows(RuntimeException.class,
                () -> adminService.makeDecision(10L, request, MOCK_TOKEN));
        verify(decisionRepository, never()).save(any());
    }

    @Test
    void getDecisionByApplication_shouldReturnDecision() {
        when(decisionRepository.findByApplicationId(10L))
                .thenReturn(Optional.of(sampleDecision));

        AdminDto.DecisionResponse response =
                adminService.getDecisionByApplication(10L);

        assertNotNull(response);
        assertEquals(10L, response.getApplicationId());
        assertEquals("APPROVED", response.getDecision());
        assertEquals(new BigDecimal("2000000"), response.getApprovedAmount());
    }

    @Test
    void getDecisionByApplication_shouldThrowWhenNotFound() {
        when(decisionRepository.findByApplicationId(999L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> adminService.getDecisionByApplication(999L));
    }

    @Test
    void getAllDecisions_shouldReturnAllDecisions() {
        when(decisionRepository.findAll())
                .thenReturn(List.of(sampleDecision, sampleDecision));

        List<AdminDto.DecisionResponse> result = adminService.getAllDecisions();

        assertEquals(2, result.size());
        verify(decisionRepository, times(1)).findAll();
    }

    @Test
    void emiCalculation_shouldBeCorrectForStandardValues() {
        // Test: 2,000,000 at 8.5% for 240 months
        // Expected EMI ~ 17,356
        AdminDto.DecisionRequest request = AdminDto.DecisionRequest.builder()
                .decision("APPROVED")
                .approvedAmount(new BigDecimal("2000000"))
                .approvedTenureMonths(240)
                .interestRate(new BigDecimal("8.5"))
                .build();

        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(99L);
        when(jwtUtil.extractEmail(MOCK_TOKEN)).thenReturn("admin@finflow.com");
        when(decisionRepository.findByApplicationId(10L)).thenReturn(Optional.empty());

        Decision savedDecision = Decision.builder()
                .id(1L).applicationId(10L).adminId(99L)
                .adminEmail("admin@finflow.com")
                .decision(Decision.DecisionType.APPROVED)
                .approvedAmount(new BigDecimal("2000000"))
                .approvedTenureMonths(240)
                .interestRate(new BigDecimal("8.5"))
                .monthlyEmi(new BigDecimal("17356.08"))
                .build();

        when(decisionRepository.save(any())).thenReturn(savedDecision);

        // Mock WebClient chain for status update call
        WebClient.RequestBodyUriSpec uriSpec = mock(WebClient.RequestBodyUriSpec.class);
        WebClient.RequestBodySpec bodySpec   = mock(WebClient.RequestBodySpec.class);
        WebClient.RequestHeadersSpec headersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec  = mock(WebClient.ResponseSpec.class);

        when(applicationWebClient.put()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(Object.class))).thenReturn(bodySpec);
        when(bodySpec.header(anyString(), anyString())).thenReturn(bodySpec);
        when(bodySpec.bodyValue(any())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Object.class))
                .thenReturn(reactor.core.publisher.Mono.just("OK"));

        AdminDto.DecisionResponse response =
                adminService.makeDecision(10L, request, MOCK_TOKEN);

        assertNotNull(response);
        assertEquals("APPROVED", response.getDecision());
        assertNotNull(response.getMonthlyEmi());
        // EMI should be around 17356
        assertTrue(response.getMonthlyEmi().compareTo(new BigDecimal("17000")) > 0);
        assertTrue(response.getMonthlyEmi().compareTo(new BigDecimal("18000")) < 0);
    }
}
