package com.eduportal.courseservice.repository;

import com.eduportal.courseservice.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/*
 * TEACHING: Pagination with Pageable.
 * Instead of findAll() which returns ALL rows (dangerous at scale),
 * we use Page<Course> findBy...(Pageable pageable).
 *
 * Caller passes: Pageable.ofSize(20).withPage(0) → first 20 records
 * Returned Page<T> contains: content (the data), totalElements, totalPages, etc.
 *
 * JOIN FETCH to solve N+1:
 * Without JOIN FETCH: SELECT courses → then for each course: SELECT modules
 * With JOIN FETCH: SELECT courses JOIN modules → single query with JOIN
 *
 * However, JOIN FETCH + Pagination doesn't work well together.
 * Hibernate warns: "HHH90003004: firstResult/maxResults specified with collection fetch"
 * Fix: Use @EntityGraph instead for paginated queries.
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Paginated list of published courses (for students browsing catalog)
    Page<Course> findByStatus(Course.CourseStatus status, Pageable pageable);

    // All courses by an instructor
    List<Course> findByInstructorId(Long instructorId);

    // Full course with modules and lessons (for detail view) - JOIN FETCH avoids N+1
    // Only JOIN FETCH one collection level at a time to avoid MultipleBagFetchException.
    // Lessons load lazily within the @Transactional service method (session is still open).
    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.modules WHERE c.id = :id")
    Optional<Course> findByIdWithModulesAndLessons(@Param("id") Long id);

    // Count courses in a category (used when trying to delete a category)
    long countByCategoryId(Long categoryId);
}
