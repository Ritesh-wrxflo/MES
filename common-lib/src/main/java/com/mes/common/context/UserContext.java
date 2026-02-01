package com.mes.common.context;

import lombok.Getter;
import lombok.Setter;

/**
 * Thread-safe user context holder using ThreadLocal.
 * Stores access flags and role information from JWT token.
 */
@Getter
@Setter
public class UserContext {
    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    private String tenantId;
    private boolean accessInventory;
    private boolean accessLogistics;
    private boolean accessDigitalFactory;
    private String roleType;

    public static void set(UserContext context) {
        CONTEXT.set(context);
    }

    public static UserContext get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
