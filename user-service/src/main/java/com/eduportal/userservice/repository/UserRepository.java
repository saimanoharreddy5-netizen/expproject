package com.eduportal.userservice.repository;

import com.eduportal.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/*
 * TEACHING: JpaRepository<User, Long>
 * - User: the entity type
 * - Long: the primary key type
 *
 * Spring Data JPA auto-implements this interface at runtime.
 * Built-in methods: save(), findById(), findAll(), deleteById(), count(), etc.
 *
 * Custom queries use method name conventions:
 *   findBy + FieldName = generates "WHERE field = ?"
 *   existsBy + FieldName = generates "SELECT COUNT(*) > 0 WHERE field = ?"
 *   countBy + FieldName = COUNT query
 *
 * For complex queries, use @Query with JPQL (Java Persistence Query Language).
 * JPQL is object-oriented - uses entity/field names, NOT table/column names.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data generates: SELECT * FROM users WHERE email = ?
    Optional<User> findByEmail(String email);

    // SELECT COUNT(*) > 0 FROM users WHERE email = ?
    boolean existsByEmail(String email);

    // Custom JPQL - JOIN FETCH loads roles in one query (prevents N+1)
    // Without JOIN FETCH: loads user, then separate query for roles = 2 queries
    // With JOIN FETCH: loads user + roles in single JOIN query = 1 query
    @Query("SELECT u FROM User u JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(String email);
}
