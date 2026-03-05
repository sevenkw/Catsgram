package ru.yandex.practicum.catsgram.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.ImageFileException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.Post;
import ru.yandex.practicum.catsgram.model.Video;
import ru.yandex.practicum.catsgram.model.VideoData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VideoService {
    private final Map<Long, Video> videoMap = new HashMap<>();
    private final String videoDirectory = "/Users/aroslavanferov/Desktop/photos";
    private final PostService postService;


    public List<Video> getVideoPost(Long postId) {
        List<Video> result = new ArrayList<>();
        for (var video : videoMap.values()) {
            if (video.getPostId() == postId) {
                result.add(video);
            }
        }
        return result;
    }

    public List<Video> addVideo(Long postId, List<MultipartFile> videos) {
        List<Video> result = new ArrayList<>();
        for (var s : videos) {
            result.add(saveVideo(postId, s));
        }
        return result;
    }

    private Path saveFile(MultipartFile file, Post post) {
        try {
            String uniqueFileName =
                    String.format("%d.%s", Instant.now().toEpochMilli(),
                            StringUtils.getFilenameExtension(file.getOriginalFilename()));

            Path uploadPath = Paths.get(videoDirectory, String.valueOf(post.getAuthorId()),
                    post.getId().toString()); //catalog

            Path filePath = uploadPath.resolve(uniqueFileName); // + к сформированному каталогу уникальное имя

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            file.transferTo(filePath);
            return filePath;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Video saveVideo(Long postId, MultipartFile file) {
        Post post = postService.findById(postId)
                .orElseThrow(() -> new ConditionsNotMetException("Пост не найден"));

        Path videoPath = saveFile(file, post);

        Video video = new Video();
        video.setId(getNextId());
        video.setPostId(postId);
        video.setFilePath(videoPath.toString());
        video.setOriginalFileName(file.getOriginalFilename());

        videoMap.put(video.getId(), video);
        return video;
    }

    private long getNextId() {
        long currentMaxId = videoMap.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }

    private byte[] loadFile(Video video) {
        Path path = Paths.get(video.getFilePath());
        if (Files.exists(path)) {
            try {
                return Files.readAllBytes(path);
            } catch (IOException e) {
                throw new ImageFileException("Ошибка чтения файла.  Id: " + video.getId()
                        + ", name: " + video.getOriginalFileName());
            }
        } else {
            throw new ImageFileException("Файл не найден. Id: " + video.getId()
                    + ", name: " + video.getOriginalFileName());
        }
    }

    public VideoData getVideoData(long videoId) {
        if (!videoMap.containsKey(videoId)) {
            throw new NotFoundException("Не удалось найти видео");
        }
        Video video = videoMap.get(videoId);
        byte[] data = loadFile(video);
        String originalFileName = video.getOriginalFileName();

        return new VideoData(data, originalFileName);
    }
}
