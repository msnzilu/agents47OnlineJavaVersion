package com.agentsonline.agentsOnline.users.repository;

import com.agentsonline.agentsOnline.users.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Permission Repository
 *
 * Provides data access methods for Permission entity
 *
 * Django equivalent: Permission.objects (custom manager methods)
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    // ═══════════════════════════════════════════════════════════════
    // BASIC QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find permission by name
     * Django: Permission.objects.get(codename='add_agent')
     */
    Optional<Permission> findByName(String name);

    /**
     * Check if permission exists by name
     * Django: Permission.objects.filter(codename='add_agent').exists()
     */
    boolean existsByName(String name);

    /**
     * Find all active permissions
     * Django: Permission.objects.filter(is_active=True)
     */
    List<Permission> findByIsActiveTrue();

    /**
     * Find system permissions
     */
    List<Permission> findByIsSystemTrue();

    /**
     * Find permissions by category
     * Django: Permission.objects.filter(content_type__app_label='agents')
     */
    List<Permission> findByCategory(String category);

    /**
     * Find active permissions by category
     */
    List<Permission> findByCategoryAndIsActiveTrue(String category);

    // ═══════════════════════════════════════════════════════════════
    // ROLE-RELATED QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find permissions by role ID
     * Django: role.permissions.all()
     */
    @Query("SELECT p FROM Permission p " +
            "JOIN p.roles r " +
            "WHERE r.id = :roleId")
    List<Permission> findByRoleId(@Param("roleId") Long roleId);

    /**
     * Find permissions by role name
     */
    @Query("SELECT p FROM Permission p " +
            "JOIN p.roles r " +
            "WHERE r.name = :roleName")
    List<Permission> findByRoleName(@Param("roleName") String roleName);

    /**
     * Find permissions NOT assigned to a role
     */
    @Query("SELECT p FROM Permission p " +
            "WHERE p.id NOT IN " +
            "(SELECT perm.id FROM Role r JOIN r.permissions perm WHERE r.id = :roleId)")
    List<Permission> findPermissionsNotInRole(@Param("roleId") Long roleId);

    /**
     * Count roles that have this permission
     */
    @Query("SELECT COUNT(r) FROM Role r " +
            "JOIN r.permissions p " +
            "WHERE p.id = :permissionId")
    long countRolesByPermissionId(@Param("permissionId") Long permissionId);

    // ═══════════════════════════════════════════════════════════════
    // SEARCH QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Search permissions by name or description
     * Django: Permission.objects.filter(
     *     Q(codename__icontains=query) | Q(name__icontains=query)
     * )
     */
    @Query("SELECT p FROM Permission p " +
            "WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Permission> searchByNameOrDescription(@Param("query") String query);

    /**
     * Find permissions with names in list
     */
    List<Permission> findByNameIn(Set<String> names);

    /**
     * Find permissions by name pattern (starts with)
     * Example: "agents." returns all agent permissions
     */
    @Query("SELECT p FROM Permission p " +
            "WHERE p.name LIKE CONCAT(:prefix, '%')")
    List<Permission> findByNameStartingWith(@Param("prefix") String prefix);

    // ═══════════════════════════════════════════════════════════════
    // CATEGORY QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Get all unique categories
     * Django: Permission.objects.values_list('content_type__app_label', flat=True).distinct()
     */
    @Query("SELECT DISTINCT p.category FROM Permission p " +
            "WHERE p.category IS NOT NULL " +
            "ORDER BY p.category")
    List<String> findAllCategories();

    /**
     * Count permissions by category
     */
    @Query("SELECT p.category, COUNT(p) FROM Permission p " +
            "GROUP BY p.category " +
            "ORDER BY COUNT(p) DESC")
    List<Object[]> countByCategory();

    // ═══════════════════════════════════════════════════════════════
    // STATISTICS QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Get permission statistics (count of roles per permission)
     */
    @Query("SELECT p.name, COUNT(r) FROM Permission p " +
            "LEFT JOIN p.roles r " +
            "GROUP BY p.id, p.name " +
            "ORDER BY COUNT(r) DESC")
    List<Object[]> getPermissionStatistics();

    /**
     * Find permissions not assigned to any role
     */
    @Query("SELECT p FROM Permission p " +
            "WHERE p.roles IS EMPTY " +
            "AND p.isSystem = false")
    List<Permission> findUnusedNonSystemPermissions();

    /**
     * Find most used permissions
     */
    @Query("SELECT p FROM Permission p " +
            "LEFT JOIN p.roles r " +
            "GROUP BY p " +
            "ORDER BY COUNT(r) DESC")
    List<Permission> findMostUsedPermissions();

    // ═══════════════════════════════════════════════════════════════
    // DELETE QUERIES
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find deletable permissions (non-system, not assigned)
     */
    @Query("SELECT p FROM Permission p " +
            "WHERE p.isSystem = false " +
            "AND p.roles IS EMPTY")
    List<Permission> findDeletablePermissions();

    /**
     * Check if permission can be deleted
     */
    @Query("SELECT CASE WHEN COUNT(r) = 0 AND p.isSystem = false " +
            "THEN true ELSE false END " +
            "FROM Permission p " +
            "LEFT JOIN p.roles r " +
            "WHERE p.id = :permissionId " +
            "GROUP BY p.id, p.isSystem")
    Boolean canDeletePermission(@Param("permissionId") Long permissionId);

    // ═══════════════════════════════════════════════════════════════
    // BULK OPERATIONS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Find all permissions by IDs
     */
    List<Permission> findAllByIdIn(Set<Long> ids);

    /**
     * Find active permissions by IDs
     */
    @Query("SELECT p FROM Permission p " +
            "WHERE p.id IN :ids AND p.isActive = true")
    List<Permission> findActivePermissionsByIds(@Param("ids") Set<Long> ids);
}