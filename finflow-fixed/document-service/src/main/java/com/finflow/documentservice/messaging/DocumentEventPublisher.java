package com.finflow.documentservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    // Published when applicant uploads a document
    public void publishDocumentUploaded(Long documentId, Long applicationId,
                                         String documentType, String uploaderEmail) {
        Map<String, Object> event = new HashMap<>();
        event.put("documentId",    documentId);
        event.put("applicationId", applicationId);
        event.put("documentType",  documentType);
        event.put("uploaderEmail", uploaderEmail);
        event.put("event",         "DOCUMENT_UPLOADED");

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DOCUMENT_EXCHANGE,
                RabbitMQConfig.DOCUMENT_UPLOADED_KEY,
                event
        );

        log.info("Published DOCUMENT_UPLOADED event for documentId={} applicationId={}",
                documentId, applicationId);
    }

    // Published when admin verifies or rejects a document
    public void publishDocumentVerified(Long documentId, Long applicationId,
                                         String status, String adminEmail) {
        Map<String, Object> event = new HashMap<>();
        event.put("documentId",    documentId);
        event.put("applicationId", applicationId);
        event.put("status",        status);
        event.put("adminEmail",    adminEmail);
        event.put("event",         "DOCUMENT_VERIFIED");

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DOCUMENT_EXCHANGE,
                RabbitMQConfig.DOCUMENT_VERIFIED_KEY,
                event
        );

        log.info("Published DOCUMENT_VERIFIED event for documentId={} status={}",
                documentId, status);
    }
}
