package com.esd.academicerp.security;

/**
 * Application roles (RBAC).
 * <ul>
 *   <li>ADMIN - an employee of the "Admin" department; can admit students and view all students.</li>
 *   <li>USER  - the Normal User: an admitted student; can view only their own profile.</li>
 * </ul>
 * Spring Security stores them as authorities "ROLE_ADMIN" / "ROLE_USER".
 */
public enum Role {
    ADMIN,
    USER;

    public String authority() {
        return "ROLE_" + name();
    }
}
