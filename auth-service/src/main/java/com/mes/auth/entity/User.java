package com.mes.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_details")
@Getter
@Setter
public class User {

    @Id
    private Integer id;

    @Column(unique = true)
    private String username;

    @Column
    private String password;

    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "display_name")
    private String displayName;

    @Column
    private String department;

    @Column
    private String region;

    @Column(name = "organization_name")
    private String organizationName;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "client_id")
    private Long clientId; // FK to organization.id

    @Column(name = "inventory_access")
    private Boolean inventoryAccess;

    @Column(name = "digital_factory_access")
    private Boolean digitalFactoryAccess;

    @Column(name = "access_to_admin")
    private Boolean accessToAdmin;

    @Column(name = "role_type")
    private Integer roleType;

    @Column
    private Boolean theme;

    @Column(name = "password_changed")
    private Integer passwordChanged;

    // Helper methods for backward compatibility with JWT generation
    public boolean isAccessInventory() {
        return Boolean.TRUE.equals(inventoryAccess);
    }

    public boolean isAccessLogistics() {
        // Note: No logistics field in schema, defaulting to false
        return false;
    }

    public boolean isAccessDigitalFactory() {
        return Boolean.TRUE.equals(digitalFactoryAccess);
    }

    public String getRoleType() {
        return roleType != null ? roleType.toString() : null;
    }
}
