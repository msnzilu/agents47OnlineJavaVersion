package com.agentsonline.agentsOnline.users.repository;

import com.agentsonline.agentsOnline.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * User Repository
 *
 * Django equivalent: User.objects.* methods
 *
 * WHY OPTIONAL<User>?
 * - Java 8+ way to handle "might not exist"
 * - Better than returning null (prevents NullPointerException)
 * - Django equivalent: User.objects.get() raises DoesNotExist
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ═══════════════════════════════════════════════════════════════
    // AUTHENTICATION QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find user by email (for login)
     * Django: User.objects.get(email=email)
     */
    Optional<User> findByEmail(String email);

    /**
     * Find by username
     * Django: User.objects.get(username=username)
     */
    Optional<User> findByUsername(String username);

    /**
     * Find by email or username (flexible login)
     * Django: User.objects.filter(Q(email=identifier) | Q(username=identifier))
     */
    Optional<User> findByEmailOrUsername(String email, String username);

    /**
     * Check if email exists
     * Django: User.objects.filter(email=email).exists()
     */
    boolean existsByEmail(String email);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    // ═══════════════════════════════════════════════════════════════
    // PASSWORD RESET QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find by reset token
     * Django: User.objects.get(reset_token=token)
     */
    Optional<User> findByResetToken(String resetToken);

    /**
     * Find by valid reset token (not expired)
     * Django: User.objects.filter(reset_token=token, reset_token_expiry__gt=now())
     */
    @Query("SELECT u FROM User u WHERE u.resetToken = :token " +
            "AND u.resetTokenExpiry > :now")
    Optional<User> findByValidResetToken(@Param("token") String token,
                                         @Param("now") Instant now);

    // ═══════════════════════════════════════════════════════════════
    // EMAIL VERIFICATION QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find by verification token
     */
    Optional<User> findByVerificationToken(String verificationToken);

    /**
     * Find unverified users
     * Django: User.objects.filter(email_verified=False)
     */
    List<User> findByEmailVerifiedFalse();

    // ═══════════════════════════════════════════════════════════════
    // ADMIN QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find all active users
     * Django: User.objects.filter(is_active=True)
     */
    List<User> findByIsActiveTrue();

    /**
     * Find staff users
     * Django: User.objects.filter(is_staff=True)
     */
    List<User> findByIsStaffTrue();

    /**
     * Find users by role
     * Django: User.objects.filter(groups__name='ADMIN')
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    /**
     * Count active users
     * Django: User.objects.filter(is_active=True).count()
     */
    long countByIsActiveTrue();

    /**
     * Find users registered after date
     * Django: User.objects.filter(date_joined__gte=date)
     */
    List<User> findByDateJoinedAfter(Instant date);
}