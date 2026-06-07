package org.example.it211_session20_bai4.mdel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class ProgressResponse {
    private int totalLessonsCompleted;
    private List<String> graduatedCourses;
}