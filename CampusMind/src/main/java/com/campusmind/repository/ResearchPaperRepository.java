package com.campusmind.repository;

import com.campusmind.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ResearchPaperRepository extends JpaRepository<ResearchPaper, Long> {
    List<ResearchPaper> findByStudentOrderByUploadedAtDesc(Student student);
    Optional<ResearchPaper> findByIdAndStudent(Long id, Student student);
    long countByStudent(Student student);
}
