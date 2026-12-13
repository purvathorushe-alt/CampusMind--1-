
package com.campusmind.controller;

import com.campusmind.ai.AiException;
import com.campusmind.entity.*;
import com.campusmind.repository.*;
import com.campusmind.service.*;

import java.io.IOException;
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/papers")
public class PaperController {

    private final StudentService students;
    private final PaperService paperService;
    private final ResearchPaperRepository papers;
    private final PaperAnalysisRepository analyses;
    private final MarkdownService markdown;

    public PaperController(StudentService students,
                           PaperService paperService,
                           ResearchPaperRepository papers,
                           PaperAnalysisRepository analyses,
                           MarkdownService markdown) {

        this.students = students;
        this.paperService = paperService;
        this.papers = papers;
        this.analyses = analyses;
        this.markdown = markdown;
    }

    @GetMapping
    public String list(Principal principal, Model model) {
        model.addAttribute("papers",
                papers.findByStudentOrderByUploadedAtDesc(students.current(principal)));

        return "paper-analysis";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam(required = false) MultipartFile file,
                         Principal principal,
                         RedirectAttributes redirect) {

        try {
            ResearchPaper paper = paperService.analyse(students.current(principal), file);

            return "redirect:/papers/" + paper.getId();

        } catch (IllegalArgumentException | AiException e) {

            redirect.addFlashAttribute("error", e.getMessage());

        } catch (IOException e) {

            redirect.addFlashAttribute("error",
                    "The file could not be read. Please upload it again.");
        }

        return "redirect:/papers";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id,
                       Principal principal,
                       Model model) {

        ResearchPaper paper = owned(id, principal);

        PaperAnalysis analysis = analyses.findByPaper(paper).orElse(null);

        model.addAttribute("paper", paper);
        model.addAttribute("analysis", analysis);

        if (analysis != null) {
            String analysisHtml = markdown.toHtml(analysis.getContent());
            model.addAttribute("analysisHtml", analysisHtml);
        }

        return "paper-view";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         Principal principal,
                         RedirectAttributes redirect) {

        paperService.delete(owned(id, principal));

        redirect.addFlashAttribute("success", "Paper analysis deleted.");

        return "redirect:/history";
    }

    /** Returns the paper only if it belongs to the logged-in student. */
    private ResearchPaper owned(Long id, Principal principal) {

        return papers.findByIdAndStudent(id, students.current(principal))
                .orElseThrow(NotFoundException::new);
    }
}
