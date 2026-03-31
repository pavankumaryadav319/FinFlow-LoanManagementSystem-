package com.finflow.documentservice;

import com.finflow.documentservice.dto.DocumentDto;
import com.finflow.documentservice.entity.Document;
import com.finflow.documentservice.messaging.DocumentEventPublisher;
import com.finflow.documentservice.repository.DocumentRepository;
import com.finflow.documentservice.security.JwtUtil;
import com.finflow.documentservice.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock private DocumentRepository documentRepository;
    @Mock private JwtUtil jwtUtil;
    @Mock private DocumentEventPublisher eventPublisher;

    @InjectMocks private DocumentService documentService;

    private static final String MOCK_TOKEN = "mock.jwt.token";
    private Document sampleDoc;

    @BeforeEach
    void setUp() {
        sampleDoc = new Document();
        sampleDoc.setId(1L);
        sampleDoc.setApplicationId(10L);
        sampleDoc.setUploadedBy(5L);
        sampleDoc.setUploaderEmail("user@finflow.com");
        sampleDoc.setDocumentType("AADHAAR");
        sampleDoc.setOriginalFileName("aadhaar.pdf");
        sampleDoc.setStoredFileName("uuid_aadhaar.pdf");
        sampleDoc.setContentType("application/pdf");
        sampleDoc.setFileSize(102400L);
        sampleDoc.setStatus(Document.DocumentStatus.PENDING);
    }

    @Test
    void getDocumentsByApplication_shouldReturnList() {
        when(documentRepository.findByApplicationId(10L)).thenReturn(List.of(sampleDoc));

        List<DocumentDto.DocumentResponse> result =
                documentService.getDocumentsByApplication(10L);

        assertEquals(1, result.size());
        assertEquals("AADHAAR", result.get(0).getDocumentType());
        assertEquals("PENDING", result.get(0).getStatus());
        verify(documentRepository, times(1)).findByApplicationId(10L);
    }

    @Test
    void getMyDocuments_shouldReturnDocumentsForUser() {
        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(5L);
        when(documentRepository.findByUploadedBy(5L)).thenReturn(List.of(sampleDoc));

        List<DocumentDto.DocumentResponse> result =
                documentService.getMyDocuments(MOCK_TOKEN);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        verify(documentRepository, times(1)).findByUploadedBy(5L);
    }

    @Test
    void verifyDocument_shouldSetStatusToVerified() {
        DocumentDto.VerifyRequest request = new DocumentDto.VerifyRequest("VERIFIED", "Document is valid");

        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(99L);
        when(jwtUtil.extractEmail(MOCK_TOKEN)).thenReturn("admin@finflow.com");
        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDoc));

        Document verified = new Document();
        verified.setId(1L);
        verified.setApplicationId(10L);
        verified.setStatus(Document.DocumentStatus.VERIFIED);
        verified.setVerifiedBy(99L);
        verified.setVerifiedAt(LocalDateTime.now());
        when(documentRepository.save(any())).thenReturn(verified);

        DocumentDto.DocumentResponse response =
                documentService.verifyDocument(1L, request, MOCK_TOKEN);

        assertEquals("VERIFIED", response.getStatus());
        assertEquals(99L, response.getVerifiedBy());
        verify(documentRepository, times(1)).save(any());
    }

    @Test
    void verifyDocument_shouldSetStatusToRejected() {
        DocumentDto.VerifyRequest request = new DocumentDto.VerifyRequest("REJECTED", "Document is blurry");

        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(99L);
        when(jwtUtil.extractEmail(MOCK_TOKEN)).thenReturn("admin@finflow.com");
        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDoc));

        Document rejected = new Document();
        rejected.setId(1L);
        rejected.setApplicationId(10L);
        rejected.setStatus(Document.DocumentStatus.REJECTED);
        rejected.setVerifiedBy(99L);
        when(documentRepository.save(any())).thenReturn(rejected);

        DocumentDto.DocumentResponse response =
                documentService.verifyDocument(1L, request, MOCK_TOKEN);

        assertEquals("REJECTED", response.getStatus());
        verify(documentRepository, times(1)).save(any());
    }

    @Test
    void verifyDocument_shouldThrowWhenDocumentNotFound() {
        when(jwtUtil.extractUserId(MOCK_TOKEN)).thenReturn(99L);
        when(jwtUtil.extractEmail(MOCK_TOKEN)).thenReturn("admin@finflow.com");
        when(documentRepository.findById(999L)).thenReturn(Optional.empty());

        DocumentDto.VerifyRequest request = new DocumentDto.VerifyRequest("VERIFIED", "ok");

        assertThrows(RuntimeException.class,
                () -> documentService.verifyDocument(999L, request, MOCK_TOKEN));
    }

    @Test
    void getDocumentById_shouldReturnDocument() {
        when(documentRepository.findById(1L)).thenReturn(Optional.of(sampleDoc));

        DocumentDto.DocumentResponse result = documentService.getDocumentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("AADHAAR", result.getDocumentType());
    }

    @Test
    void getDocumentById_shouldThrowWhenNotFound() {
        when(documentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> documentService.getDocumentById(999L));
    }

    @Test
    void getAllDocuments_shouldReturnAllDocuments() {
        when(documentRepository.findAll()).thenReturn(List.of(sampleDoc, sampleDoc));

        List<DocumentDto.DocumentResponse> result = documentService.getAllDocuments();

        assertEquals(2, result.size());
        verify(documentRepository, times(1)).findAll();
    }
}
