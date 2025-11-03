package com.agentsonline.agentsOnline.users.repository;

import com.agentsonline.agentsOnline.users.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Role Repository
 *
 * Provides data access methods for Role entity
 * Includes optimized queries with JOIN FETCH to avoid N+1 problems
 *
 * Django equivalent: Role.objects (custom manager methods)
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // ═══════════════════════════════════════════════════════════════
    // BASIC QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find role by name
     * Django: Role.objects.get(name='ADMIN')
     */
    Optional<Role> findByName(String name);

    /**
     * Check if role exists by name
     * Django: Role.objects.filter(name='ADMIN').exists()
     */
    boolean existsByName(String name);

    /**
     * Find all active roles
     * Django: Role.objects.filter(is_active=True)
     */
    List<Role> findByIsActiveTrue();

    /**
     * Find system roles
     * Django: Role.objects.filter(is_system=True)
     */
    List<Role> findByIsSystemTrue();

    /**
     * Find non-system roles (can be deleted)
     * Django: Role.objects.filter(is_system=False)
     */
    List<Role> findByIsSystemFalse();

    // ═══════════════════════════════════════════════════════════════
    // OPTIMIZED QUERIES WITH JOIN FETCH
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find role by name with permissions loaded
     * Prevents N+1 query problem when accessing permissions
     * Django: Role.objects.prefetch_related('permissions').get(name='ADMIN')
     */
    @Query("SELECT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "WHERE r.name = :name")
    Optional<Role> findByNameWithPermissions(@Param("name") String name);

    /**
     * Find role by ID with permissions loaded
     * Django: Role.objects.prefetch_related('permissions').get(id=1)
     */
    @Query("SELECT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "WHERE r.id = :id")
    Optional<Role> findByIdWithPermissions(@Param("id") Long id);

    /**
     * Find all roles with permissions loaded
     * Django: Role.objects.prefetch_related('permissions').all()
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "ORDER BY r.name")
    List<Role> findAllWithPermissions();

    /**
     * Find all active roles with permissions
     * Django: Role.objects.filter(is_active=True).prefetch_related('permissions')
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "WHERE r.isActive = true " +
            "ORDER BY r.name")
    List<Role> findActiveRolesWithPermissions();

    // ═══════════════════════════════════════════════════════════════
    // PERMISSION-RELATED QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find roles that have a specific permission
     * Django: Role.objects.filter(permissions__name='agents.add_agent')
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "JOIN r.permissions p " +
            "WHERE p.name = :permissionName")
    List<Role> findByPermissionName(@Param("permissionName") String permissionName);

    /**
     * Find roles by multiple permission names
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "JOIN r.permissions p " +
            "WHERE p.name IN :permissionNames")
    List<Role> findByPermissionNameIn(@Param("permissionNames") Set<String> permissionNames);

    /**
     * Count roles with a specific permission
     */
    @Query("SELECT COUNT(DISTINCT r) FROM Role r " +
            "JOIN r.permissions p " +
            "WHERE p.name = :permissionName")
    long countByPermissionName(@Param("permissionName") String permissionName);

    // ═══════════════════════════════════════════════════════════════
    // USER-RELATED QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Count users who have this role
     * Django: role.user_set.count()
     */
    @Query("SELECT COUNT(u) FROM User u " +
            "JOIN u.roles r " +
            "WHERE r.id = :roleId")
    long countUsersByRoleId(@Param("roleId") Long roleId);

    /**
     * Find roles assigned to a specific user
     * Django: user.groups.all()
     */
    @Query("SELECT r FROM Role r " +
            "JOIN r.users u " +
            "WHERE u.id = :userId")
    List<Role> findByUserId(@Param("userId") Long userId);

    /**
     * Find roles by user email
     */
    @Query("SELECT r FROM Role r " +
            "JOIN r.users u " +
            "WHERE u.email = :email")
    List<Role> findByUserEmail(@Param("email") String email);

    // ═══════════════════════════════════════════════════════════════
    // SEARCH QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Search roles by name (case-insensitive)
     * Django: Role.objects.filter(name__icontains=query)
     */
    @Query("SELECT r FROM Role r " +
            "WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(r.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Role> searchByNameOrDescription(@Param("query") String query);

    /**
     * Find roles with names in list
     */
    List<Role> findByNameIn(Set<String> names);

    // ═══════════════════════════════════════════════════════════════
    // STATISTICS QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Get role statistics (count of users per role)
     */
    @Query("SELECT r.name, COUNT(u) FROM Role r " +
            "LEFT JOIN r.users u " +
            "GROUP BY r.id, r.name " +
            "ORDER BY COUNT(u) DESC")
    List<Object[]> getRoleStatistics();

    /**
     * Find roles without any users
     */
    @Query("SELECT r FROM Role r " +
            "WHERE r.users IS EMPTY " +
            "AND r.isSystem = false")
    List<Role> findUnusedNonSystemRoles();

    /**
     * Find roles without any permissions
     */
    @Query("SELECT r FROM Role r " +
            "WHERE r.permissions IS EMPTY")
    List<Role> findRolesWithoutPermissions();

    // ═══════════════════════════════════════════════════════════════
    // DELETE QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find deletable roles (non-system, no users)
     * Django: Role.objects.filter(is_system=False, user_set__isnull=True)
     */
    @Query("SELECT r FROM Role r " +
            "WHERE r.isSystem = false " +
            "AND r.users IS EMPTY")
    List<Role> findDeletableRoles();

    /**
     * Custom delete check
     * Returns true if role can be safely deleted
     */
    @Query("SELECT CASE WHEN COUNT(u) = 0 AND r.isSystem = false " +
            "THEN true ELSE false END " +
            "FROM Role r " +
            "LEFT JOIN r.users u " +
            "WHERE r.id = :roleId " +
            "GROUP BY r.id, r.isSystem")
    Boolean canDeleteRole(@Param("roleId") Long roleId);

    // ═══════════════════════════════════════════════════════════════
    // BULK OPERATIONS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find all roles by IDs with permissions
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "WHERE r.id IN :ids")
    List<Role> findAllByIdWithPermissions(@Param("ids") Set<Long> ids);
}