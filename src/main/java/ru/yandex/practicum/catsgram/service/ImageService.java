package ru.yandex.practicum.catsgram.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.ImageFileException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.Image;
import ru.yandex.practicum.catsgram.model.ImageData;
import ru.yandex.practicum.catsgram.model.Post;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ImageService {
    private final Map<Long, Image> images = new HashMap<>();
    private final String imageDirectory = "/Users/aroslavanferov/Desktop/photos";
    private final PostService postService;

    public List<Image> getPostImages(long postId) {
        List<Image> postImages = new ArrayList<>();
        for (var image : images.values()) {
            if (image.getPostId() == postId) {
                postImages.add(image);
            }
        }
        return postImages;
    }

    public List<Image> saveImages(long postId, List<MultipartFile> images) {
        List<Image> postImages = new ArrayList<>();
        for (var file : images) {
            postImages.add(saveImage(postId, file));
        }
        return postImages;
    }

    // сохранение файла изображения
    private Path saveFile(MultipartFile file, Post post) {
        try {
            String uniqueFileName =
                    String.format("%d.%s", Instant.now().toEpochMilli(),
                            StringUtils.getFilenameExtension(file.getOriginalFilename()));

            Path uploadPath = Paths.get(imageDirectory, String.valueOf(post.getAuthorId()),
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

    private Image saveImage(long postId, MultipartFile file) {
        Post post = postService.findById(postId)
                .orElseThrow(() -> new ConditionsNotMetException("Указанный пост не найден"));

        Path filePath = saveFile(file, post); // здесь путь к сохр файлу

        long imageId = getNextId();

        Image image = new Image();
        image.setId(imageId);
        image.setFilePath(filePath.toString());
        image.setPostId(postId);
        image.setOriginalFileName(file.getOriginalFilename());

        images.put(imageId, image);
        return image;
    }

    private long getNextId() {
        long currentMaxId = images.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }


    // загружаем данные указанного изображения с диска
    public ImageData getImageData(long imageId) {
        if (!images.containsKey(imageId)) { // Если мапа не содержит по ключу(id) изобр.
            throw new NotFoundException("Изображение с id = " + imageId + " не найдено");
        }

        Image image = images.get(imageId); // получаю изображение из мапы если оно есть
        // загрузка файла с диска
        byte[] data = loadFile(image); // вызываю метод для получения байтового представления изображения
        String originalFileName = image.getOriginalFileName();

        return new ImageData(data, originalFileName); // возвращаю в виде байтов и оригинального названия
    }

    private byte[] loadFile(Image image) {
        Path path = Paths.get(image.getFilePath()); // получаем путь изображения
        if (Files.exists(path)) { // Если на устройстве есть данное изобр
            try {
                return Files.readAllBytes(path); //пробуем прочитать все байты и вернуть их
            } catch (IOException e) {
                throw new ImageFileException("Ошибка чтения файла.  Id: " + image.getId()
                        + ", name: " + image.getOriginalFileName());
            }
        } else {
            throw new ImageFileException("Файл не найден. Id: " + image.getId()
                    + ", name: " + image.getOriginalFileName());
        }
    }

}
