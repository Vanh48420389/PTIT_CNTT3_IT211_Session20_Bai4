package org.example.it211_session20_bai4.mdel.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "student_tokens")
@Data
public class StudentToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500)
    private String accessToken;

    @Column(length = 500)
    private String refreshToken;

    private boolean isRevoked;
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;
}