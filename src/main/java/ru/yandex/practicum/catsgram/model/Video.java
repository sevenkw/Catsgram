package ru.yandex.practicum.catsgram.model;

import lombok.Data;

@Data
public class Video {
    private Long id;
    private long postId;
    private String originalFileName;
    private String filePath;
}
