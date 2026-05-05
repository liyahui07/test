package com.exam.entity;

import lombok.Data;
import org.json.JSONArray;

@Data
public class Question {
    private Integer id;
    private String questionTitle;
    private String answer;
    private String questionId;
    private String options;
    private String courseId;
    private String courseName;

}

