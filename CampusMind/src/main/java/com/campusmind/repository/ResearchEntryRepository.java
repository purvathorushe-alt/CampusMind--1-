package com.campusmind.repository;

import com.campusmind.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ResearchEntryRepository extends JpaRepository<ResearchEntry, Long> {
    List<ResearchEntry> findByStudentOrderByCreatedAtDesc(Student student);
    List<ResearchEntry> findByStudentAndConversationIdOrderByIdAsc(Student student, String conversationId);
    Optional<ResearchEntry> findByIdAndStudent(Long id, Student student);
    long countByStudent(Student student);
}
