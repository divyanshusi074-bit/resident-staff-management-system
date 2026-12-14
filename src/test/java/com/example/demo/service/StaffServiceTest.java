package com.example.demo.service;

import com.example.demo.entity.Staff;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StaffRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

    @ExtendWith(MockitoExtension.class)
    class StaffServiceTest {

        @Mock
        private StaffRepository staffRepository;

        @InjectMocks
        private StaffService staffService;

        // 1. Save staff
        @Test
        void saveStaffShouldReturnSavedStaff() {

            Staff staff = new Staff();
            staff.setName("Rahul");
            staff.setEmail("rahul@gmail.com");

            when(staffRepository.save(staff)).thenReturn(staff);

            Staff result = staffService.saveStaff(staff);

            assertNotNull(result);
            assertEquals("Rahul", result.getName());

            verify(staffRepository).save(staff);
        }

        // 2. Get all staff
        @Test
        void getAllStaffShouldReturnList() {

            List<Staff> staffList = List.of(
                    new Staff(),
                    new Staff()
            );

            when(staffRepository.findAll()).thenReturn(staffList);

            List<Staff> result = staffService.getAllStaff();

            assertEquals(2, result.size());

            verify(staffRepository).findAll();
        }

        // 3. Get staff by ID
        @Test
        void getStaffByIdShouldReturnStaff() {

            Staff staff = new Staff();
            staff.setId(1L);

            when(staffRepository.findById(1L))
                    .thenReturn(Optional.of(staff));

            Optional<Staff> result = staffService.getStaffById(1L);

            assertTrue(result.isPresent());
            assertEquals(1L, result.get().getId());

            verify(staffRepository).findById(1L);
        }

        // 4. Get staff with null ID
        @Test
        void getStaffByIdShouldThrowExceptionForNullId() {

            assertThrows(
                    ResourceNotFoundException.class,
                    () -> staffService.getStaffById(null)
            );

            verifyNoInteractions(staffRepository);
        }

        // 5. Get staff with invalid ID
        @Test
        void getStaffByIdShouldThrowExceptionWhenNotFound() {

            when(staffRepository.findById(99L))
                    .thenReturn(Optional.empty());

            assertThrows(
                    ResourceNotFoundException.class,
                    () -> staffService.getStaffById(99L)
            );

            verify(staffRepository).findById(99L);
        }

        // 6. Update staff
        @Test
        void updateStaffShouldUpdateDetails() {

            Staff existingStaff = new Staff();
            existingStaff.setId(1L);
            existingStaff.setName("Old Name");
            existingStaff.setEmail("old@gmail.com");

            Staff updatedStaff = new Staff();
            updatedStaff.setId(1L);
            updatedStaff.setName("Rahul");
            updatedStaff.setEmail("rahul@gmail.com");
            updatedStaff.setPhone("9876543210");
            updatedStaff.setRole("Manager");
            updatedStaff.setDepartment("IT");
            updatedStaff.setSalary(new BigDecimal("50000"));

            when(staffRepository.findById(1L))
                    .thenReturn(Optional.of(existingStaff));

            when(staffRepository.save(existingStaff))
                    .thenReturn(existingStaff);

            Staff result = staffService.updateStaff(updatedStaff);

            assertEquals("Rahul", result.getName());
            assertEquals("rahul@gmail.com", result.getEmail());
            assertEquals("9876543210", result.getPhone());
            assertEquals("Manager", result.getRole());
            assertEquals("IT", result.getDepartment());
            assertEquals(new BigDecimal("50000"), result.getSalary());

            verify(staffRepository).save(existingStaff);
        }

        // 7. Update staff with null ID
        @Test
        void updateStaffShouldThrowExceptionForNullId() {

            Staff staff = new Staff();

            assertThrows(
                    ResourceNotFoundException.class,
                    () -> staffService.updateStaff(staff)
            );

            verifyNoInteractions(staffRepository);
        }

        // 8. Update staff when not found
        @Test
        void updateStaffShouldThrowExceptionWhenNotFound() {

            Staff staff = new Staff();
            staff.setId(99L);

            when(staffRepository.findById(99L))
                    .thenReturn(Optional.empty());

            assertThrows(
                    ResourceNotFoundException.class,
                    () -> staffService.updateStaff(staff)
            );

            verify(staffRepository).findById(99L);
        }

        // 9. Delete staff
        @Test
        void deleteStaffShouldDeleteExistingStaff() {

            Staff staff = new Staff();

            when(staffRepository.findById(1L))
                    .thenReturn(Optional.of(staff));

            staffService.deleteStaff(1L);

            verify(staffRepository).delete(staff);
        }

        // 10. Delete staff with null ID
        @Test
        void deleteStaffShouldThrowExceptionForNullId() {

            assertThrows(
                    ResourceNotFoundException.class,
                    () -> staffService.deleteStaff(null)
            );

            verifyNoInteractions(staffRepository);
        }

        // 11. Delete all staff
        @Test
        void deleteAllStaffShouldDeleteAll() {

            staffService.deleteAllStaff();

            verify(staffRepository).deleteAll();
        }

        // 12. Search staff by name
        @Test
        void searchByNameShouldReturnStaff() {

            List<Staff> staffList = List.of(new Staff());

            when(staffRepository.findByNameContainingIgnoreCase("Rahul"))
                    .thenReturn(staffList);

            List<Staff> result = staffService.searchByName("Rahul");

            assertEquals(1, result.size());

            verify(staffRepository)
                    .findByNameContainingIgnoreCase("Rahul");
        }

        // 13. Search staff by email
        @Test
        void searchByEmailShouldReturnStaff() {

            when(staffRepository.findByEmailContainingIgnoreCase("rahul"))
                    .thenReturn(List.of(new Staff()));

            List<Staff> result = staffService.searchByEmail("rahul");

            assertEquals(1, result.size());
        }

        // 14. Search staff by role
        @Test
        void searchByRoleShouldReturnStaff() {

            when(staffRepository.findByRoleContainingIgnoreCase("Manager"))
                    .thenReturn(List.of(new Staff()));

            List<Staff> result = staffService.searchByRole("Manager");

            assertEquals(1, result.size());
        }

        // 15. Search staff by department
        @Test
        void searchByDepartmentShouldReturnStaff() {

            when(staffRepository.findByDepartmentContainingIgnoreCase("IT"))
                    .thenReturn(List.of(new Staff()));

            List<Staff> result = staffService.searchByDepartment("IT");

            assertEquals(1, result.size());
        }

        // 16. Search staff with blank keyword
        @Test
        void searchStaffShouldReturnAllForBlankKeyword() {

            when(staffRepository.findAll())
                    .thenReturn(List.of(new Staff(), new Staff()));

            List<Staff> result = staffService.searchStaff(" ");

            assertEquals(2, result.size());

            verify(staffRepository).findAll();
        }

        // 17. Get paginated staff
        @Test
        void getStaffShouldReturnPaginatedResults() {

            Pageable pageable = PageRequest.of(0, 5);

            Page<Staff> page =
                    new PageImpl<>(List.of(new Staff()));

            when(staffRepository.findAll(pageable))
                    .thenReturn(page);

            Page<Staff> result = staffService.getStaff(null, pageable);

            assertEquals(1, result.getTotalElements());

            verify(staffRepository).findAll(pageable);
        }

        // 18. Search paginated staff
        @Test
        void getStaffShouldSearchByKeyword() {

            Pageable pageable = PageRequest.of(0, 5);

            Page<Staff> page =
                    new PageImpl<>(List.of(new Staff()));

            when(staffRepository.searchStaff("Rahul", pageable))
                    .thenReturn(page);

            Page<Staff> result =
                    staffService.getStaff(" Rahul ", pageable);

            assertEquals(1, result.getTotalElements());

            verify(staffRepository).searchStaff("Rahul", pageable);
        }

        // 19. Check duplicate email for new staff
        @Test
        void isEmailAlreadyUsedShouldCheckNewStaffEmail() {

            when(staffRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                    .thenReturn(true);

            boolean result =
                    staffService.isEmailAlreadyUsed("rahul@gmail.com", null);

            assertTrue(result);
        }

        // 20. Check duplicate email excluding current staff
        @Test
        void isEmailAlreadyUsedShouldExcludeCurrentStaff() {

            when(staffRepository
                    .existsByEmailIgnoreCaseAndIdNot("rahul@gmail.com", 1L))
                    .thenReturn(false);

            boolean result =
                    staffService.isEmailAlreadyUsed("rahul@gmail.com", 1L);

            assertFalse(result);
        }

        // 21. Check blank email
        @Test
        void isEmailAlreadyUsedShouldReturnFalseForBlankEmail() {

            boolean result =
                    staffService.isEmailAlreadyUsed(" ", null);

            assertFalse(result);

            verifyNoInteractions(staffRepository);
        }

        // 22. Check whether email exists
        @Test
        void emailExistsShouldReturnTrue() {

            when(staffRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                    .thenReturn(true);

            boolean result = staffService.emailExists("rahul@gmail.com");

            assertTrue(result);

            verify(staffRepository)
                    .existsByEmailIgnoreCase("rahul@gmail.com");
        }
    }


