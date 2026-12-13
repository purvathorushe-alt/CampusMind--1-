package com.campusmind.repository;

import com.campusmind.entity.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AcademicNoteRepository extends JpaRepository<AcademicNote, Long> {
    Optional<AcademicNote> findByIdAndStudent(Long id, Student student);
    long countByStudent(Student student);

    @Query("""
        select n from AcademicNote n
        where n.student = :student
          and (:topic = '' or n.topic = :topic)
          and (lower(n.title) like lower(concat('%', :q, '%'))
               or lower(n.content) like lower(concat('%', :q, '%')))
        order by n.createdAt desc
        """)
    List<AcademicNote> search(@Param("student") Student student, @Param("q") String q, @Param("topic") String topic);

    @Query("select distinct n.topic from AcademicNote n where n.student = :student order by n.topic")
    List<String> topics(@Param("student") Student student);
}
