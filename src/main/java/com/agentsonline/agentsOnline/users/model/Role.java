package com.agentsonline.agentsOnline.users.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Role Entity
 *
 * Django equivalent: Group model (auth.models.Group)
 * Represents user roles/groups with associated permissions
 *
 * Phase 1: Foundation & Authentication
 *
 * Examples:
 * - ADMIN: Full system access
 * - USER: Standard user access
 * - MODERATOR: Content moderation access
 * - VIEWER: Read-only access
 */
@Entity
@Table(name = "users_role",
        indexes = {
                @Index(name = "idx_role_name", columnList = "name")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_role_name", columnNames = "name")
        })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Role {

    // ═══════════════════════════════════════════════════════════════
    // PRIMARY KEY
    // ═══════════════════════════════════════════════════════════════

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ═══════════════════════════════════════════════════════════════
    // BASIC FIELDS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Role name (e.g., ADMIN, USER, MODERATOR)
     * Django: group.name
     *
     * Convention: Use UPPERCASE for role names
     */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    /**
     * Human-readable description of the role
     * Django: Not in default Group model (custom extension)
     */
    @Column(length = 500)
    private String description;

    /**
     * Display name for UI
     * Example: "Administrator", "Standard User", "Content Moderator"
     */
    @Column(name = "display_name", length = 100)
    private String displayName;

    // ═══════════════════════════════════════════════════════════════
    // STATUS FLAGS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Is this role active/enabled?
     * Inactive roles cannot be assigned to users
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Is this a system role that cannot be deleted?
     * System roles: ADMIN, USER
     */
    @Column(name = "is_system", nullable = false)
    @Builder.Default
    private Boolean isSystem = false;

    // ═══════════════════════════════════════════════════════════════
    // TIMESTAMPS
    // ═══════════════════════════════════════════════════════════════

    /**
     * When role was created
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * When role was last updated
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    // ═══════════════════════════════════════════════════════════════
    // RELATIONSHIPS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Permissions assigned to this role
     * Django: group.permissions.all()
     *
     * LAZY fetch to avoid performance issues with User.roles EAGER fetch
     * Load explicitly when needed with JOIN FETCH queries
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "users_role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    @ToString.Exclude
    private Set<Permission> permissions = new HashSet<>();

    /**
     * Users who have this role
     * Django: reverse relation through user.groups
     *
     * Note: Bidirectional mapping defined in User entity
     * mappedBy refers to the 'roles' field in User class
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private Set<User> users = new HashSet<>();

    // ═══════════════════════════════════════════════════════════════
    // LIFECYCLE CALLBACKS
    // ═══════════════════════════════════════════════════════════════

    @PrePersist
    protected void onCreate() {
        // Auto-generate display name if not provided
        if (displayName == null && name != null) {
            this.displayName = formatDisplayName(name);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // BUSINESS METHODS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Add permission to role
     * Django: role.permissions.add(permission)
     */
    public void addPermission(Permission permission) {
        if (permission != null) {
            this.permissions.add(permission);
        }
    }

    /**
     * Remove permission from role
     * Django: role.permissions.remove(permission)
     */
    public void removePermission(Permission permission) {
        if (permission != null) {
            this.permissions.remove(permission);
        }
    }

    /**
     * Add multiple permissions at once
     * Django: role.permissions.add(*permissions)
     */
    public void addPermissions(Set<Permission> permissions) {
        if (permissions != null) {
            this.permissions.addAll(permissions);
        }
    }

    /**
     * Clear all permissions
     * Django: role.permissions.clear()
     */
    public void clearPermissions() {
        this.permissions.clear();
    }

    /**
     * Check if role has specific permission
     * Django: permission in role.permissions.all()
     */
    public boolean hasPermission(String permissionName) {
        if (permissionName == null) {
            return false;
        }
        return permissions.stream()
                .anyMatch(p -> permissionName.equals(p.getName()));
    }

    /**
     * Check if role has permission by ID
     */
    public boolean hasPermission(Long permissionId) {
        if (permissionId == null) {
            return false;
        }
        return permissions.stream()
                .anyMatch(p -> permissionId.equals(p.getId()));
    }

    /**
     * Get count of users with this role
     * Django: role.user_set.count()
     *
     * Note: This only works if users collection is loaded
     * For accurate count, use: roleRepository.countUsersByRoleId(roleId)
     */
    public int getUserCount() {
        return users != null ? users.size() : 0;
    }

    /**
     * Get count of permissions
     * Django: role.permissions.count()
     */
    public int getPermissionCount() {
        return permissions != null ? permissions.size() : 0;
    }

    /**
     * Check if role can be deleted
     * System roles and roles with users cannot be deleted
     */
    public boolean canDelete() {
        return !isSystem && (users == null || users.isEmpty());
    }

    /**
     * Activate role
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Deactivate role
     */
    public void deactivate() {
        this.isActive = false;
    }

    // ═══════════════════════════════════════════════════════════════
    // UTILITY METHODS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Format role name to display name
     * Example: "ADMIN" -> "Administrator"
     *          "CONTENT_MODERATOR" -> "Content Moderator"
     */
    private String formatDisplayName(String roleName) {
        if (roleName == null) {
            return null;
        }

        // Convert underscores to spaces and title case
        String[] words = roleName.toLowerCase().split("_");
        StringBuilder displayName = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                displayName.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return displayName.toString().trim();
    }

    /**
     * String representation
     * Django: def __str__(self): return self.name
     */
    @Override
    public String toString() {
        return "Role(id=" + id + ", name=" + name + ", active=" + isActive + ")";
    }

    // ═══════════════════════════════════════════════════════════════
    // STATIC ROLE CONSTANTS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Standard system role names
     * Use these constants throughout the application
     */
    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";
    public static final String MODERATOR = "MODERATOR";
    public static final String VIEWER = "VIEWER";

    /**
     * Check if a role name is a system role
     */
    public static boolean isSystemRole(String roleName) {
        return ADMIN.equals(roleName) || USER.equals(roleName);
    }
}