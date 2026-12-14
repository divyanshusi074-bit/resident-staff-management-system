
package com.example.demo.service;

import com.example.demo.entity.Resident;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ResidentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResidentServiceTest {

    @Mock
    private ResidentRepository residentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ResidentService residentService;


    // 1. Save resident with password
    @Test
    void saveResidentShouldEncodePassword() {

        Resident resident = new Resident();
        resident.setName("Rahul");
        resident.setPassword("rahul123");

        when(passwordEncoder.encode("rahul123"))
                .thenReturn("encodedPassword");

        when(residentRepository.save(resident))
                .thenReturn(resident);

        Resident result = residentService.saveResident(resident);

        assertNotNull(result);
        assertEquals("encodedPassword", result.getPassword());

        verify(passwordEncoder).encode("rahul123");
        verify(residentRepository).save(resident);
    }


    // 2. Save resident with blank password
    @Test
    void saveResidentShouldNotEncodeBlankPassword() {

        Resident resident = new Resident();
        resident.setPassword(" ");

        when(residentRepository.save(resident))
                .thenReturn(resident);

        Resident result = residentService.saveResident(resident);

        assertNotNull(result);

        verify(passwordEncoder, never()).encode(anyString());
        verify(residentRepository).save(resident);
    }


    // 3. Get all residents
    @Test
    void getAllResidentsShouldReturnList() {

        List<Resident> residents = List.of(
                new Resident(),
                new Resident()
        );

        when(residentRepository.findAll())
                .thenReturn(residents);

        List<Resident> result = residentService.getAllResidents();

        assertEquals(2, result.size());

        verify(residentRepository).findAll();
    }


    // 4. Get resident by ID
    @Test
    void getResidentByIdShouldReturnResident() {

        Resident resident = new Resident();

        when(residentRepository.findById(1L))
                .thenReturn(Optional.of(resident));

        Resident result = residentService.getResidentById(1L);

        assertNotNull(result);

        verify(residentRepository).findById(1L);
    }


    // 5. Get resident with null ID
    @Test
    void getResidentByIdShouldThrowExceptionForNullId() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> residentService.getResidentById(null)
        );

        verifyNoInteractions(residentRepository);
    }


    // 6. Get resident with invalid ID
    @Test
    void getResidentByIdShouldThrowExceptionWhenNotFound() {

        when(residentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> residentService.getResidentById(99L)
        );

        verify(residentRepository).findById(99L);
    }


    // 7. Update resident with new password
    @Test
    void updateResidentShouldUpdateDetailsAndPassword() {

        Resident existingResident = new Resident();
        existingResident.setId(1L);
        existingResident.setName("Old Name");
        existingResident.setEmail("old@gmail.com");
        existingResident.setPhone("1234567890");
        existingResident.setFlatNumber("A101");
        existingResident.setPassword("oldPassword");

        Resident updatedResident = new Resident();
        updatedResident.setId(1L);
        updatedResident.setName("New Name");
        updatedResident.setEmail("new@gmail.com");
        updatedResident.setPhone("9876543210");
        updatedResident.setFlatNumber("B202");
        updatedResident.setPassword("newPassword");

        when(residentRepository.findById(1L))
                .thenReturn(Optional.of(existingResident));

        when(passwordEncoder.encode("newPassword"))
                .thenReturn("encodedNewPassword");

        when(residentRepository.save(existingResident))
                .thenReturn(existingResident);

        Resident result =
                residentService.updateResident(updatedResident);

        assertEquals("New Name", result.getName());
        assertEquals("new@gmail.com", result.getEmail());
        assertEquals("9876543210", result.getPhone());
        assertEquals("B202", result.getFlatNumber());
        assertEquals("encodedNewPassword", result.getPassword());

        verify(residentRepository).save(existingResident);
        verify(passwordEncoder).encode("newPassword");
    }


    // 8. Update resident with blank password
    @Test
    void updateResidentShouldKeepOldPasswordWhenBlank() {

        Resident existingResident = new Resident();
        existingResident.setId(1L);
        existingResident.setPassword("oldEncodedPassword");

        Resident updatedResident = new Resident();
        updatedResident.setId(1L);
        updatedResident.setName("Updated Name");
        updatedResident.setPassword(" ");

        when(residentRepository.findById(1L))
                .thenReturn(Optional.of(existingResident));

        when(residentRepository.save(existingResident))
                .thenReturn(existingResident);

        Resident result =
                residentService.updateResident(updatedResident);

        assertEquals("oldEncodedPassword", result.getPassword());

        verify(passwordEncoder, never()).encode(anyString());
        verify(residentRepository).save(existingResident);
    }


    // 9. Update resident with null ID
    @Test
    void updateResidentShouldThrowExceptionForNullId() {

        Resident resident = new Resident();

        assertThrows(
                ResourceNotFoundException.class,
                () -> residentService.updateResident(resident)
        );

        verifyNoInteractions(residentRepository);
    }


    // 10. Delete resident
    @Test
    void deleteResidentShouldDeleteExistingResident() {

        Resident resident = new Resident();

        when(residentRepository.findById(1L))
                .thenReturn(Optional.of(resident));

        residentService.deleteResident(1L);

        verify(residentRepository).findById(1L);
        verify(residentRepository).delete(resident);
    }


    // 11. Delete resident with null ID
    @Test
    void deleteResidentShouldThrowExceptionForNullId() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> residentService.deleteResident(null)
        );

        verifyNoInteractions(residentRepository);
    }


    // 12. Delete all residents
    @Test
    void deleteAllResidentsShouldDeleteAll() {

        residentService.deleteAllResidents();

        verify(residentRepository).deleteAll();
    }


    // 13. Search resident by name
    @Test
    void searchByNameShouldReturnResidents() {

        List<Resident> residents = List.of(new Resident());

        when(residentRepository.findByNameContainingIgnoreCase("Rahul"))
                .thenReturn(residents);

        List<Resident> result =
                residentService.searchByName("Rahul");

        assertEquals(1, result.size());

        verify(residentRepository)
                .findByNameContainingIgnoreCase("Rahul");
    }


    // 14. Get paginated residents
    @Test
    void getResidentsShouldReturnPaginatedResults() {

        Pageable pageable = PageRequest.of(0, 5);

        List<Resident> residents = List.of(new Resident());

        Page<Resident> page = new PageImpl<>(residents);

        when(residentRepository.findAll(pageable))
                .thenReturn(page);

        Page<Resident> result =
                residentService.getResidents(null, pageable);

        assertEquals(1, result.getTotalElements());

        verify(residentRepository).findAll(pageable);
    }


    // 15. Search paginated residents by keyword
    @Test
    void getResidentsShouldSearchByKeyword() {

        Pageable pageable = PageRequest.of(0, 5);

        Page<Resident> page =
                new PageImpl<>(List.of(new Resident()));

        when(residentRepository.searchResidents("Rahul", pageable))
                .thenReturn(page);

        Page<Resident> result =
                residentService.getResidents(" Rahul ", pageable);

        assertEquals(1, result.getTotalElements());

        verify(residentRepository)
                .searchResidents("Rahul", pageable);
    }


    // 16. Check duplicate email for new resident
    @Test
    void isEmailAlreadyUsedShouldCheckEmailForNewResident() {

        when(residentRepository.existsByEmailIgnoreCase("test@gmail.com"))
                .thenReturn(true);

        boolean result =
                residentService.isEmailAlreadyUsed("test@gmail.com", null);

        assertTrue(result);

        verify(residentRepository)
                .existsByEmailIgnoreCase("test@gmail.com");
    }


    // 17. Check duplicate email excluding current resident
    @Test
    void isEmailAlreadyUsedShouldExcludeCurrentResident() {

        when(residentRepository
                .existsByEmailIgnoreCaseAndIdNot("test@gmail.com", 1L))
                .thenReturn(false);

        boolean result =
                residentService.isEmailAlreadyUsed("test@gmail.com", 1L);

        assertFalse(result);

        verify(residentRepository)
                .existsByEmailIgnoreCaseAndIdNot("test@gmail.com", 1L);
    }


    // 18. Check blank email
    @Test
    void isEmailAlreadyUsedShouldReturnFalseForBlankEmail() {

        boolean result =
                residentService.isEmailAlreadyUsed(" ", null);

        assertFalse(result);

        verifyNoInteractions(residentRepository);
    }


    // 19. Check whether email exists
    @Test
    void emailExistsShouldReturnTrue() {

        when(residentRepository.existsByEmailIgnoreCase("test@gmail.com"))
                .thenReturn(true);

        boolean result =
                residentService.emailExists("test@gmail.com");

        assertTrue(result);

        verify(residentRepository)
                .existsByEmailIgnoreCase("test@gmail.com");
    }
}
