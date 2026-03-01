package com.curechain.entity;

/**
 * Fine-grained permissions used for method-level security via @PreAuthorize.
 *
 * Naming convention: <ROLE>:<ACTION>
 * These are mapped to roles in the Role enum via getPermissions().
 */
public enum Permission {

    // ── Patient Permissions ──────────────────────────────────
    /** Patient can upload new medical records to IPFS */
    PATIENT_UPLOAD_RECORD,
    /** Patient can view their own medical records */
    PATIENT_VIEW_RECORDS,
    /** Patient can approve or deny a doctor's access request */
    PATIENT_APPROVE_ACCESS,

    // ── Doctor Permissions ───────────────────────────────────
    /** Doctor can request access to a patient's records */
    DOCTOR_REQUEST_ACCESS,
    /** Doctor can read records for which they have been granted access */
    DOCTOR_VIEW_RECORDS,

    // ── Admin Permissions ────────────────────────────────────
    /** Admin can view all users in the system */
    ADMIN_VIEW_USERS,
    /** Admin can disable or delete any user */
    ADMIN_MANAGE_USERS,
    /** Admin can view all medical records in the system */
    ADMIN_VIEW_ALL_RECORDS,
    /** Admin can view full audit logs */
    ADMIN_VIEW_AUDIT_LOGS
}
