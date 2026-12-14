
package com.example.demo.controller;

import com.example.demo.entity.Resident;
import com.example.demo.service.ResidentService;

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
@RequestMapping("/residents")
public class ResidentController {

    private final ResidentService residentService;

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "name", "email", "phone", "flatNumber");

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    // Check login session
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("loggedInUser") != null;
    }

    // Load residents with pagination and sorting
    private void loadResidents(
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

        Page<Resident> residentPage =
                residentService.getResidents(keyword, pageable);

        // Handle page number if records have been deleted
        if (residentPage.getTotalPages() > 0
                && page >= residentPage.getTotalPages()) {

            page = residentPage.getTotalPages() - 1;

            pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(direction, sortBy)
            );

            residentPage =
                    residentService.getResidents(keyword, pageable);
        }

        model.addAttribute("residents", residentPage.getContent());
        model.addAttribute("residentPage", residentPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", residentPage.getTotalPages());
        model.addAttribute("totalItems", residentPage.getTotalElements());

        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
    }

    // List, search, pagination and sorting
    @GetMapping
    public String listResidents(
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

        loadResidents(
                keyword, page, size, sortBy, sortDir, model
        );

        model.addAttribute("resident", new Resident());
        model.addAttribute("editMode", false);

        return "residents";
    }

    // Add or update resident
    @PostMapping("/save")
    public String saveResident(
            @Valid @ModelAttribute("resident") Resident resident,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        // Validation errors
        if (result.hasErrors()) {

            loadResidents(null, 0, 5, "name", "asc", model);

            model.addAttribute("resident", resident);
            model.addAttribute(
                    "editMode",
                    resident.getId() != null
            );

            return "residents";
        }

        // Duplicate email check
        if (residentService.isEmailAlreadyUsed(
                resident.getEmail(), resident.getId())) {

            loadResidents(null, 0, 5, "name", "asc", model);

            model.addAttribute(
                    "emailError",
                    "This email is already registered. Please use another email."
            );

            model.addAttribute("resident", resident);
            model.addAttribute(
                    "editMode",
                    resident.getId() != null
            );

            return "residents";
        }

        // Add new resident
        if (resident.getId() == null) {

            residentService.saveResident(resident);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resident added successfully!"
            );

        } else {

            // Update existing resident
            residentService.updateResident(resident);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resident updated successfully!"
            );
        }

        return "redirect:/residents";
    }

    // Edit resident
    @GetMapping("/edit/{id}")
    public String editResident(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        Resident resident = residentService.getResidentById(id);

        loadResidents(null, 0, 5, "name", "asc", model);

        model.addAttribute("resident", resident);
        model.addAttribute("editMode", true);

        return "residents";
    }

    // View resident details
    @GetMapping("/view/{id}")
    public String viewResident(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        Resident resident = residentService.getResidentById(id);

        model.addAttribute("resident", resident);

        return "resident-details";
    }

    // Delete one resident
    @GetMapping("/delete/{id}")
    public String deleteResident(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        residentService.deleteResident(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Resident deleted successfully!"
        );

        return "redirect:/residents";
    }

    // Delete all residents
    @PostMapping("/delete-all")
    public String deleteAllResidents(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        residentService.deleteAllResidents();

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "All residents deleted successfully!"
        );

        return "redirect:/residents";
    }
}
