
package com.example.demo.repository;

import com.example.demo.entity.Staff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    // Search staff by name
    List<Staff> findByNameContainingIgnoreCase(String name);

    // Search staff by email
    List<Staff> findByEmailContainingIgnoreCase(String email);

    // Search staff by role
    List<Staff> findByRoleContainingIgnoreCase(String role);

    // Search staff by department
    List<Staff> findByDepartmentContainingIgnoreCase(String department);

    // Check whether email already exists
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // Search staff by name, email, role or department
    // Supports pagination and sorting
    @Query("""
            SELECT s FROM Staff s
            WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(s.role) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(s.department) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Staff> searchStaff(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
