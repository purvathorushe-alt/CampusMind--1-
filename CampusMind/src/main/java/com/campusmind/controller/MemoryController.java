
package com.campusmind.controller;

import com.campusmind.entity.*;
import com.campusmind.repository.*;
import com.campusmind.service.StudentService;
import com.campusmind.service.MarkdownService;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/memory")
public class MemoryController {

    private final StudentService students;
    private final AcademicNoteRepository notes;
    private final ResearchEntryRepository entries;
    private final MarkdownService markdown;

    public MemoryController(StudentService students,
                            AcademicNoteRepository notes,
                            ResearchEntryRepository entries,
                            MarkdownService markdown) {
        this.students = students;
        this.notes = notes;
        this.entries = entries;
        this.markdown = markdown;
    }

    @GetMapping
    public String page(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String topic,
                       Principal principal,
                       Model model) {

        Student student = students.current(principal);

        List<AcademicNote> noteList = notes.search(student, q.strip(), topic);

        List<String> noteHtml = noteList.stream()
                .map(n -> markdown.toHtml(n.getContent()))
                .toList();

        model.addAttribute("notes", noteList);
        model.addAttribute("noteHtml", noteHtml);

        model.addAttribute("topics", notes.topics(student));

        model.addAttribute("sessions",
                HistoryController.sessions(
                        entries.findByStudentOrderByCreatedAtDesc(student)
                ));

        model.addAttribute("q", q);
        model.addAttribute("topic", topic);

        return "academic-memory";
    }

    @PostMapping
    public String add(@RequestParam String title,
                      @RequestParam(defaultValue = "") String topic,
                      @RequestParam String content,
                      Principal principal,
                      RedirectAttributes redirect) {

        if (title.isBlank() || content.isBlank()
                || title.length() > 200 || content.length() > 20000) {

            redirect.addFlashAttribute("error",
                    "A note needs a title (up to 200 characters) and some text.");

        } else {
            save(students.current(principal), title, topic, content);
            redirect.addFlashAttribute("success", "Note saved.");
        }

        return "redirect:/memory";
    }

    @PostMapping("/from-answer/{id}")
    public String fromAnswer(@PathVariable Long id,
                             Principal principal,
                             RedirectAttributes redirect) {

        Student student = students.current(principal);

        ResearchEntry entry = entries.findByIdAndStudent(id, student)
                .orElseThrow(NotFoundException::new);

        String title = entry.getQuestion();

        save(student,
                title.length() > 200 ? title.substring(0, 200) : title,
                "Saved answers",
                entry.getAnswer());

        redirect.addFlashAttribute("success",
                "Answer saved to Academic Memory.");

        redirect.addAttribute("c", entry.getConversationId());

        return "redirect:/research";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         Principal principal,
                         RedirectAttributes redirect) {

        notes.delete(
                notes.findByIdAndStudent(id, students.current(principal))
                        .orElseThrow(NotFoundException::new)
        );

        redirect.addFlashAttribute("success", "Note deleted.");

        return "redirect:/memory";
    }

    private void save(Student student,
                      String title,
                      String topic,
                      String content) {

        String cleanTopic = topic.isBlank() ? "General" : topic.strip();

        if (cleanTopic.length() > 60) {
            cleanTopic = cleanTopic.substring(0, 60);
        }

        notes.save(new AcademicNote(
                student,
                title.strip(),
                cleanTopic,
                content.strip()
        ));
    }
}
