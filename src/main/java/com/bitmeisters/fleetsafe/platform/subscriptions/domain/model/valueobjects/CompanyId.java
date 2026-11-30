package com.bitmeisters.fleetsafe.platform.subscriptions.domain.model.valueobjects;

import java.util.UUID;

/**
 * Identity of the company that holds a subscription, owned by Identity and Access.
 */
public record CompanyId(UUID value) {

    public CompanyId {
        if (value == null) {
            throw new IllegalArgumentException("subscription.error.company-id.required");
        }
    }
}
