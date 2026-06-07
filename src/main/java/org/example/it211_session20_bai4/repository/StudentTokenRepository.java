package org.example.it211_session20_bai4.repository;

import org.example.it211_session20_bai4.mdel.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByRefreshToken(String refreshToken);
    Optional<StudentToken> findByAccessToken(String accessToken);

    @Query("select t from StudentToken t inner join Student s on t.student.id = s.id where s.id = :studentId and (t.isExpired = false or t.isRevoked = false)")
    List<StudentToken> findAllValidTokensByStudent(@Param("studentId") Long studentId);
}