package com.campusmind.controller;

import com.campusmind.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final StudentService students;

    public AuthController(StudentService students) {
        this.students = students;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/auth/login")
    public String login() {
        return "login";
    }

    @GetMapping("/auth/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/auth/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            students.register(form.getName(), form.getEmail(), form.getPassword());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "That email is already registered. Log in instead.");
            return "register";
        }
        redirect.addFlashAttribute("success", "Account created. You can log in now.");
        return "redirect:/auth/login";
    }
}
