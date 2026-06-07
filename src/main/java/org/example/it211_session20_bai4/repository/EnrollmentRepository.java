package org.example.it211_session20_bai4.repository;

import org.example.it211_session20_bai4.mdel.entity.Enrollment;
import org.example.it211_session20_bai4.mdel.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByStudent(Student student);
}