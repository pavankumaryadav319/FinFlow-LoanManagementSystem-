package com.finflow.adminservice.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class DocumentEventListener {

    // Listens when a document is uploaded by applicant
    @RabbitListener(queues = RabbitMQConfig.DOCUMENT_UPLOADED_QUEUE)
    public void handleDocumentUploaded(Map<String, Object> event) {
        Long documentId    = Long.valueOf(event.get("documentId").toString());
        Long applicationId = Long.valueOf(event.get("applicationId").toString());
        String documentType = String.valueOf(event.get("documentType"));
        String uploaderEmail = String.valueOf(event.get("uploaderEmail"));

        log.info("RABBITMQ EVENT RECEIVED: Document uploaded");
        log.info("  documentId={} applicationId={} type={} by={}",
                documentId, applicationId, documentType, uploaderEmail);
        log.info("  Action: Admin should verify this document");

        // In a full system you would:
        // 1. Send email notification to admin
        // 2. Update application status to DOCS_PENDING
        // 3. Add to admin notification queue
    }

    // Listens when admin verifies or rejects a document
    @RabbitListener(queues = RabbitMQConfig.DOCUMENT_VERIFIED_QUEUE)
    public void handleDocumentVerified(Map<String, Object> event) {
        Long documentId    = Long.valueOf(event.get("documentId").toString());
        Long applicationId = Long.valueOf(event.get("applicationId").toString());
        String status      = String.valueOf(event.get("status"));
        String adminEmail  = String.valueOf(event.get("adminEmail"));

        log.info("RABBITMQ EVENT RECEIVED: Document verified");
        log.info("  documentId={} applicationId={} status={} by={}",
                documentId, applicationId, status, adminEmail);

        if ("VERIFIED".equals(status)) {
            log.info("  Action: Document approved — check if all docs verified for application {}",
                    applicationId);
        } else {
            log.info("  Action: Document rejected — applicant needs to re-upload for application {}",
                    applicationId);
        }
    }
}
