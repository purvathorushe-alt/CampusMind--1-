package com.campusmind.repository;

import com.campusmind.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface PaperAnalysisRepository extends JpaRepository<PaperAnalysis, Long> {
    Optional<PaperAnalysis> findByPaper(ResearchPaper paper);
    void deleteByPaper(ResearchPaper paper);
}
