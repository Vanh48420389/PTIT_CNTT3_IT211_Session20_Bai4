package org.example.it211_session20_bai4.mdel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CertRequest {
    private String studentName;
    private String courseTitle;
}