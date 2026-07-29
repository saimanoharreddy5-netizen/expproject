package com.eduportal.courseservice.repository;

import com.eduportal.courseservice.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {

    List<Module> findByCourseIdOrderByOrderIndexAsc(Long courseId);

    // Used to determine the next orderIndex when adding a new module
    long countByCourseId(Long courseId);
}
