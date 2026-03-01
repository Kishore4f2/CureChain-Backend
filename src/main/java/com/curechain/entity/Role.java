package com.curechain.entity;

import java.util.Set;

/**
 * Role enum with associated fine-grained permissions.
 * Spring Security will expose both the role (e.g., ROLE_PATIENT) and
 * all associated permissions as GrantedAuthority entries, allowing
 * both hasRole() and hasAuthority() to be used in @PreAuthorize.
 */
public enum Role {

    ROLE_PATIENT(Set.of(
            Permission.PATIENT_UPLOAD_RECORD,
            Permission.PATIENT_VIEW_RECORDS,
            Permission.PATIENT_APPROVE_ACCESS)),

    ROLE_DOCTOR(Set.of(
            Permission.DOCTOR_REQUEST_ACCESS,
            Permission.DOCTOR_VIEW_RECORDS)),

    ROLE_ADMIN(Set.of(// Admins have all permissions
            Permission.PATIENT_UPLOAD_RECORD,
            Permission.PATIENT_VIEW_RECORDS,
            Permission.PATIENT_APPROVE_ACCESS,
            Permission.DOCTOR_REQUEST_ACCESS,
            Permission.DOCTOR_VIEW_RECORDS,
            Permission.ADMIN_VIEW_USERS,
            Permission.ADMIN_MANAGE_USERS,
            Permission.ADMIN_VIEW_ALL_RECORDS,
            Permission.ADMIN_VIEW_AUDIT_LOGS));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }
}
