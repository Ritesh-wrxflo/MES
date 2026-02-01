package com.mes.common.tracing;

import brave.baggage.BaggageField;
import com.mes.common.context.TenantContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Ensures tenant_id is added as Micrometer Baggage for cross-service
 * propagation.
 * This allows tenant_id to be included in distributed traces and propagated via
 * HTTP headers.
 */
@Component
@RequiredArgsConstructor
public class TenantPropagationFilter extends OncePerRequestFilter {
    private final Tracer tracer;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String tenantId = TenantContext.getTenantId();

        if (tenantId != null && tracer.currentSpan() != null) {
            // Add tenant_id as baggage - it will propagate to downstream services
            BaggageField tenantIdField = BaggageField.getByName("tenant_id");
            if (tenantIdField != null) {
                tenantIdField.updateValue(tenantId);
            }
        }

        filterChain.doFilter(request, response);
    }
}
