
package com.campusmind.controller;

import com.campusmind.ai.AiException;
import com.campusmind.entity.*;
import com.campusmind.repository.ResearchEntryRepository;
import com.campusmind.service.*;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ResearchController {

    private final StudentService students;
    private final ResearchService research;
    private final ResearchEntryRepository entries;
    private final MarkdownService markdown;

    public ResearchController(StudentService students,
                              ResearchService research,
                              ResearchEntryRepository entries,
                              MarkdownService markdown) {

        this.students = students;
        this.research = research;
        this.entries = entries;
        this.markdown = markdown;
    }

    @GetMapping("/research")
    public String page(
            @RequestParam(name = "c", defaultValue = "") String conversationId,
            Principal principal,
            Model model) {

        List<ResearchEntry> thread = conversationId.isBlank()
                ? List.of()
                : entries.findByStudentAndConversationIdOrderByIdAsc(
                        students.current(principal), conversationId);

        if (!conversationId.isBlank() && thread.isEmpty()) {
            throw new NotFoundException();
        }

        // Convert Markdown into safe HTML before sending it to Thymeleaf.
        List<String> threadHtml = thread.stream()
                .map(e -> markdown.toHtml(e.getAnswer()))
                .toList();

        model.addAttribute("thread", thread);
        model.addAttribute("threadHtml", threadHtml);
        model.addAttribute("conversationId", conversationId);

        return "research";
    }

    @PostMapping("/research/ask")
    public String ask(
            @RequestParam(defaultValue = "") String conversationId,
            @RequestParam(defaultValue = "explain") String mode,
            @RequestParam(defaultValue = "") String question,
            Principal principal,
            RedirectAttributes redirect) {

        String clean = question.strip();
        String error;

        if (clean.length() < 3 || clean.length() > 2000) {

            error = "Write a question between 3 and 2000 characters.";

        } else {

            try {

                Student student = students.current(principal);

                ResearchEntry saved = research.ask(
                        student, conversationId, mode, clean);

                redirect.addAttribute("c", saved.getConversationId());

                return "redirect:/research";

            } catch (AiException e) {

                error = e.getMessage();
            }
        }

        redirect.addFlashAttribute("error", error);
        redirect.addFlashAttribute("draft", question);

        if (!conversationId.isBlank()) {
            redirect.addAttribute("c", conversationId);
        }

        return "redirect:/research";
    }
}
