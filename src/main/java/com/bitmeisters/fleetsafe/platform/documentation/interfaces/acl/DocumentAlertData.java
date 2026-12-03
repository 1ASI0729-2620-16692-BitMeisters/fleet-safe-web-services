package com.bitmeisters.fleetsafe.platform.documentation.interfaces.acl;

import java.time.LocalDate;
import java.util.UUID;

public record DocumentAlertData(UUID documentId, String documentType, String number, LocalDate expirationDate,
                                String status) {
}