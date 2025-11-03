package com.agentsonline.agentsOnline.users.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Custom User Entity
 *
 * Django equivalent: CustomUser extending AbstractUser
 * Uses email as primary identifier for authentication (USERNAME_FIELD = 'email')
 *
 * Phase 1: Foundation & Authentication
 */
@Entity
@Table(name = "users_customuser",
        indexes = {
                @Index(name = "idx_email", columnList = "email"),
                @Index(name = "idx_created_at", columnList = "created_at")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_username", columnNames = "username")
        })
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    // ═══════════════════════════════════════════════════════════════
    // PRIMARY KEY
    // ═══════════════════════════════════════════════════════════════

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ═══════════════════════════════════════════════════════════════
    // AUTHENTICATION FIELDS (from AbstractUser)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Username - Required for createsuperuser compatibility
     * Django: username field from AbstractUser
     */
    @Column(nullable = false, unique = true, length = 150)
    private String username;

    /**
     * Email - Primary authentication identifier
     * Django: email = models.EmailField(unique=True)
     * Django: USERNAME_FIELD = 'email'
     */
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    /**
     * Password (BCrypt hashed)
     * Django: password field from AbstractUser (pbkdf2_sha256)
     */
    @Column(nullable = false)
    private String password;

    /**
     * First name
     * Django: first_name from AbstractUser
     */
    @Column(name = "first_name", length = 150)
    private String firstName;

    /**
     * Last name
     * Django: last_name from AbstractUser
     */
    @Column(name = "last_name", length = 150)
    private String lastName;

    // ═══════════════════════════════════════════════════════════════
    // ADDITIONAL PROFILE FIELDS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Phone number
     * Django: phone_number = models.CharField(max_length=20, blank=True, null=True)
     */
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    /**
     * Company name
     * Django: company = models.CharField(max_length=255, blank=True, null=True)
     */
    @Column(length = 255)
    private String company;

    /**
     * Job title
     * Django: job_title = models.CharField(max_length=255, blank=True, null=True)
     */
    @Column(name = "job_title", length = 255)
    private String jobTitle;

    // ═══════════════════════════════════════════════════════════════
    // PROFILE SETTINGS
    // ═══════════════════════════════════════════════════════════════

    /**
     * User's timezone
     * Django: timezone = models.CharField(max_length=50, default='UTC')
     */
    @Column(length = 50, nullable = false)
    @Builder.Default
    private String timezone = "UTC";

    // ═══════════════════════════════════════════════════════════════
    // EMAIL VERIFICATION
    // ═══════════════════════════════════════════════════════════════

    /**
     * Email verification status
     * Django: email_verified = models.BooleanField(default=False)
     */
    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    /**
     * Email verification token
     * Django: email_verification_token = models.CharField(max_length=255)
     */
    @Column(name = "email_verification_token", length = 255)
    private String emailVerificationToken;

    // ═══════════════════════════════════════════════════════════════
    // ACCOUNT STATUS FLAGS (from AbstractUser)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Is account active?
     * Django: is_active from AbstractUser
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Is staff user? (can access admin)
     * Django: is_staff from AbstractUser
     */
    @Column(name = "is_staff", nullable = false)
    @Builder.Default
    private Boolean isStaff = false;

    /**
     * Is superuser? (has all permissions)
     * Django: is_superuser from AbstractUser
     */
    @Column(name = "is_superuser", nullable = false)
    @Builder.Default
    private Boolean isSuperuser = false;

    // ═══════════════════════════════════════════════════════════════
    // TERMS ACCEPTANCE
    // ═══════════════════════════════════════════════════════════════

    /**
     * Terms and conditions accepted
     * Django: terms_accepted = models.BooleanField(default=False)
     */
    @Column(name = "terms_accepted", nullable = false)
    @Builder.Default
    private Boolean termsAccepted = false;

    /**
     * When terms were accepted
     * Django: terms_accepted_at = models.DateTimeField(blank=True, null=True)
     */
    @Column(name = "terms_accepted_at")
    private Instant termsAcceptedAt;

    // ═══════════════════════════════════════════════════════════════
    // TIMESTAMPS
    // ═══════════════════════════════════════════════════════════════

    /**
     * When user was created
     * Django: created_at = models.DateTimeField(auto_now_add=True)
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * When user was last updated
     * Django: updated_at = models.DateTimeField(auto_now=True)
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    /**
     * Last login timestamp
     * Django: last_login from AbstractUser
     */
    @Column(name = "last_login")
    private Instant lastLogin;

    /**
     * Date user joined
     * Django: date_joined from AbstractUser
     */
    @Column(name = "date_joined", nullable = false, updatable = false)
    private Instant dateJoined;

    // ═══════════════════════════════════════════════════════════════
    // RELATIONSHIPS
    // ═══════════════════════════════════════════════════════════════

    /**
     * User roles (groups in Django)
     * Django: AbstractUser has groups many-to-many
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();

    // Note: Agents relationship will be defined in Agent entity with @ManyToOne
    // Django: reverse relation through agent.user

    // ═══════════════════════════════════════════════════════════════
    // SPRING SECURITY UserDetails IMPLEMENTATION
    // ═══════════════════════════════════════════════════════════════

    /**
     * Get authorities for Spring Security
     * Django: user.get_all_permissions()
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // Add role-based authorities
        for (Role role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));

            // Add permissions from each role
            for (Permission permission : role.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(permission.getName()));
            }
        }

        return authorities;
    }

    /**
     * Get username for authentication
     * We use email (like Django's USERNAME_FIELD = 'email')
     */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Is account enabled?
     * Django: user.is_active
     */
    @Override
    public boolean isEnabled() {
        return isActive;
    }

    // ═══════════════════════════════════════════════════════════════
    // DJANGO MODEL METHODS (converted to Java)
    // ═══════════════════════════════════════════════════════════════

    /**
     * String representation
     * Django: def __str__(self): return self.email
     */
    public String toString() {
        return email;
    }

    /**
     * Get user's full name
     * Django: def get_full_name(self)
     */
    public String getFullName() {
        String fullName = String.format("%s %s",
                firstName != null ? firstName : "",
                lastName != null ? lastName : "").trim();
        return !fullName.isEmpty() ? fullName : email;
    }

    /**
     * Get display name for UI
     * Django: def get_display_name(self)
     */
    public String getDisplayName() {
        if (firstName != null && !firstName.isEmpty()) {
            return firstName;
        }
        // Extract username from email (before @)
        return email.split("@")[0];
    }

    /**
     * Update last login timestamp
     * Django: user.last_login = timezone.now()
     */
    public void updateLastLogin() {
        this.lastLogin = Instant.now();
    }

    /**
     * Accept terms and conditions
     */
    public void acceptTerms() {
        this.termsAccepted = true;
        this.termsAcceptedAt = Instant.now();
    }

    /**
     * Check if user has specific role
     * Django: user.groups.filter(name='ADMIN').exists()
     */
    public boolean hasRole(String roleName) {
        return roles.stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }

    /**
     * Check if user has permission
     * Django: user.has_perm('agents.add_agent')
     */
    public boolean hasPermission(String permissionName) {
        return roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(perm -> perm.getName().equals(permissionName));
    }

    /**
     * Add role to user
     */
    public void addRole(Role role) {
        this.roles.add(role);
    }

    /**
     * Remove role from user
     */
    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    // ═══════════════════════════════════════════════════════════════
    // DJANGO @property EQUIVALENTS
    // Note: These require database queries, so they should be in Service layer
    // For now, we'll add them as comments showing where they belong
    // ═══════════════════════════════════════════════════════════════

    /**
     * Get agent count
     * Django: @property def agent_count(self): return self.agents.count()
     *
     * NOTE: This should be implemented in UserService as:
     * public long getAgentCount(User user) {
     *     return agentRepository.countByUser(user);
     * }
     */

    /**
     * Get conversation count
     * Django: @property def conversation_count(self)
     *
     * NOTE: This should be implemented in UserService as:
     * public long getConversationCount(User user) {
     *     return conversationRepository.countByAgentUser(user);
     * }
     */
}