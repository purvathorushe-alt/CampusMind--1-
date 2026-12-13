package com.campusmind.controller;

import com.campusmind.entity.Student;
import com.campusmind.repository.*;
import com.campusmind.service.StudentService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final StudentService students;
    private final ResearchEntryRepository entries;
    private final ResearchPaperRepository papers;
    private final AcademicNoteRepository notes;

    public DashboardController(StudentService students, ResearchEntryRepository entries,
                               ResearchPaperRepository papers, AcademicNoteRepository notes) {
        this.students = students;
        this.entries = entries;
        this.papers = papers;
        this.notes = notes;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        Student student = students.current(principal);
        model.addAttribute("name", student.getName());
        model.addAttribute("questionCount", entries.countByStudent(student));
        model.addAttribute("paperCount", papers.countByStudent(student));
        model.addAttribute("noteCount", notes.countByStudent(student));
        return "dashboard";
    }
}
