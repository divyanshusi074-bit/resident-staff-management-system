
package com.example.demo.repository;

import com.example.demo.entity.Resident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResidentRepository extends JpaRepository<Resident, Long> {

    // Search residents by name
    List<Resident> findByNameContainingIgnoreCase(String name);

    // Search residents by email
    List<Resident> findByEmailContainingIgnoreCase(String email);

    // Search residents by flat number
    List<Resident> findByFlatNumberContainingIgnoreCase(String flatNumber);

    // Check whether an email already exists
    boolean existsByEmailIgnoreCase(String email);

    // Check duplicate email except current resident
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // Search by name, email or flat number with pagination
    @Query("""
            SELECT r FROM Resident r
            WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(r.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(r.flatNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Resident> searchResidents(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
