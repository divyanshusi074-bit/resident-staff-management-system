
package com.example.demo.controller;

import com.example.demo.entity.Staff;
import com.example.demo.service.StaffService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final StaffService staffService;

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "name", "email", "phone",
                    "role", "department", "salary");

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Check login session
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("loggedInUser") != null;
    }

    // Load staff with pagination and sorting
    private void loadStaff(
            String keyword,
            int page,
            int size,
            String sortBy,
            String sortDir,
            Model model) {

        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDir)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        Page<Staff> staffPage =
                staffService.getStaff(keyword, pageable);

        // Handle page number if records have been deleted
        if (staffPage.getTotalPages() > 0
                && page >= staffPage.getTotalPages()) {

            page = staffPage.getTotalPages() - 1;

            pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(direction, sortBy)
            );

            staffPage = staffService.getStaff(keyword, pageable);
        }

        model.addAttribute("staffList", staffPage.getContent());
        model.addAttribute("staffPage", staffPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", staffPage.getTotalPages());
        model.addAttribute("totalItems", staffPage.getTotalElements());

        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
    }

    // List, search, pagination and sorting
    @GetMapping
    public String listStaff(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            HttpSession session,
            Model model) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        page = Math.max(page, 0);

        if (size != 5 && size != 10 && size != 20) {
            size = 5;
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            sortBy = "name";
        }

        if (!"asc".equalsIgnoreCase(sortDir)
                && !"desc".equalsIgnoreCase(sortDir)) {
            sortDir = "asc";
        }

        loadStaff(keyword, page, size, sortBy, sortDir, model);

        model.addAttribute("staff", new Staff());
        model.addAttribute("editMode", false);

        return "staff";
    }

    // Add or update staff
    @PostMapping("/save")
    public String saveStaff(
            @Valid @ModelAttribute("staff") Staff staff,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        // Display validation errors
        if (result.hasErrors()) {

            loadStaff(null, 0, 5, "name", "asc", model);

            model.addAttribute("staff", staff);
            model.addAttribute(
                    "editMode",
                    staff.getId() != null
            );

            return "staff";
        }

        // Prevent duplicate email
        if (staffService.isEmailAlreadyUsed(
                staff.getEmail(), staff.getId())) {

            loadStaff(null, 0, 5, "name", "asc", model);

            model.addAttribute(
                    "emailError",
                    "This email is already registered. Please use another email."
            );

            model.addAttribute("staff", staff);
            model.addAttribute(
                    "editMode",
                    staff.getId() != null
            );

            return "staff";
        }

        // Add new staff
        if (staff.getId() == null) {

            staffService.saveStaff(staff);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Staff added successfully!"
            );

        } else {

            // Update existing staff
            staffService.updateStaff(staff);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Staff updated successfully!"
            );
        }

        return "redirect:/staff";
    }

    // Edit staff
    @GetMapping("/edit/{id}")
    public String editStaff(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        Staff staff = staffService.getStaffById(id).orElseThrow();

        loadStaff(null, 0, 5, "name", "asc", model);

        model.addAttribute("staff", staff);
        model.addAttribute("editMode", true);

        return "staff";
    }

    // View staff details
    @GetMapping("/view/{id}")
    public String viewStaff(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        Staff staff = staffService.getStaffById(id).orElseThrow();

        model.addAttribute("staff", staff);

        return "staff-details";
    }

    // Delete one staff record
    @GetMapping("/delete/{id}")
    public String deleteStaff(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        staffService.deleteStaff(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Staff member deleted successfully!"
        );

        return "redirect:/staff";
    }

    // Delete all staff records
    @PostMapping("/delete-all")
    public String deleteAllStaff(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        staffService.deleteAllStaff();

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "All staff records deleted successfully!"
        );

        return "redirect:/staff";
    }
}
