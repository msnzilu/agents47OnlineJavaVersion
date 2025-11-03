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
 * Permission Entity
 *
 * Django equivalent: Permission model (auth.models.Permission)
 * Represents granular permissions that can be assigned to roles
 *
 * Phase 1: Foundation & Authentication
 *
 * Permission Naming Convention (Django-style):
 * Format: <app>.<action>_<model>
 *
 * Examples:
 * - agents.add_agent
 * - agents.view_agent
 * - agents.change_agent
 * - agents.delete_agent
 * - conversations.view_conversation
 * - conversations.delete_conversation
 * - users.manage_users
 */
@Entity
@Table(name = "users_permission",
        indexes = {
                @Index(name = "idx_permission_name", columnList = "name"),
                @Index(name = "idx_permission_category", columnList = "category")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_permission_name", columnNames = "name")
        })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Permission {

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
     * Permission name (codename)
     * Django: permission.codename
     *
     * Format: <app>.<action>_<model>
     * Examples: agents.add_agent, users.manage_users
     */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /**
     * Human-readable description
     * Django: permission.name (confusingly, Django's 'name' is the description)
     */
    @Column(length = 500)
    private String description;

    /**
     * Permission category (app label)
     * Django: permission.content_type.app_label
     *
     * Examples: agents, conversations, users, system
     */
    @Column(length = 50)
    private String category;

    /**
     * Display name for UI
     * Example: "Add Agent", "Manage Users"
     */
    @Column(name = "display_name", length = 100)
    private String displayName;

    // ═══════════════════════════════════════════════════════════════
    // STATUS FLAGS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Is this permission active?
     * Inactive permissions are not granted even if assigned
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Is this a system permission that cannot be deleted?
     */
    @Column(name = "is_system", nullable = false)
    @Builder.Default
    private Boolean isSystem = false;

    // ═══════════════════════════════════════════════════════════════
    // TIMESTAMPS
    // ═══════════════════════════════════════════════════════════════

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    // ═══════════════════════════════════════════════════════════════
    // RELATIONSHIPS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Roles that have this permission
     * Django: reverse relation through role.permissions
     */
    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    // ═══════════════════════════════════════════════════════════════
    // LIFECYCLE CALLBACKS
    // ═══════════════════════════════════════════════════════════════

    @PrePersist
    protected void onCreate() {
        // Auto-extract category from name if not provided
        if (category == null && name != null && name.contains(".")) {
            this.category = extractCategory(name);
        }

        // Auto-generate display name if not provided
        if (displayName == null && name != null) {
            this.displayName = formatDisplayName(name);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // BUSINESS METHODS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Get count of roles with this permission
     * Django: permission.group_set.count()
     */
    public int getRoleCount() {
        return roles != null ? roles.size() : 0;
    }

    /**
     * Check if permission can be deleted
     * System permissions and permissions assigned to roles cannot be deleted
     */
    public boolean canDelete() {
        return !isSystem && (roles == null || roles.isEmpty());
    }

    /**
     * Activate permission
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Deactivate permission
     */
    public void deactivate() {
        this.isActive = false;
    }

    // ═══════════════════════════════════════════════════════════════
    // UTILITY METHODS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Extract category from permission name
     * Example: "agents.add_agent" -> "agents"
     */
    private String extractCategory(String permissionName) {
        if (permissionName == null || !permissionName.contains(".")) {
            return "system";
        }
        return permissionName.substring(0, permissionName.indexOf("."));
    }

    /**
     * Format permission name to display name
     * Example: "agents.add_agent" -> "Add Agent"
     *          "users.manage_users" -> "Manage Users"
     */
    private String formatDisplayName(String permissionName) {
        if (permissionName == null) {
            return null;
        }

        // Extract action_model part after the dot
        String action = permissionName.contains(".")
                ? permissionName.substring(permissionName.indexOf(".") + 1)
                : permissionName;

        // Convert underscores to spaces and title case
        String[] words = action.split("_");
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
        return "Permission(id=" + id + ", name=" + name + ")";
    }

    // ═══════════════════════════════════════════════════════════════
    // STATIC PERMISSION CONSTANTS
    // ═══════════════════════════════════════════════════════════════

    // Agent Permissions
    public static final String AGENT_VIEW = "agents.view_agent";
    public static final String AGENT_ADD = "agents.add_agent";
    public static final String AGENT_CHANGE = "agents.change_agent";
    public static final String AGENT_DELETE = "agents.delete_agent";

    // Conversation Permissions
    public static final String CONVERSATION_VIEW = "conversations.view_conversation";
    public static final String CONVERSATION_ADD = "conversations.add_conversation";
    public static final String CONVERSATION_DELETE = "conversations.delete_conversation";

    // User Management Permissions
    public static final String USER_VIEW = "users.view_user";
    public static final String USER_MANAGE = "users.manage_users";
    public static final String USER_DELETE = "users.delete_user";

    // Role & Permission Management
    public static final String ROLE_MANAGE = "users.manage_roles";
    public static final String PERMISSION_MANAGE = "users.manage_permissions";

    // System Permissions
    public static final String SYSTEM_ADMIN = "system.admin_access";
    public static final String SYSTEM_SETTINGS = "system.manage_settings";

    /**
     * Check if a permission is a system permission
     */
    public static boolean isSystemPermission(String permissionName) {
        return permissionName != null &&
                (permissionName.equals(SYSTEM_ADMIN) ||
                        permissionName.equals(SYSTEM_SETTINGS));
    }

    /**
     * Get all standard CRUD permissions for a model
     */
    public static String[] getCrudPermissions(String app, String model) {
        return new String[]{
                app + ".view_" + model,
                app + ".add_" + model,
                app + ".change_" + model,
                app + ".delete_" + model
        };
    }
}