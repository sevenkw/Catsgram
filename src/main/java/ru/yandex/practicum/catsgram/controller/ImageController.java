package ru.yandex.practicum.catsgram.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.catsgram.model.Image;
import ru.yandex.practicum.catsgram.model.ImageData;
import ru.yandex.practicum.catsgram.service.ImageService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class ImageController {
    private final ImageService imageService;

    @GetMapping("/{postId}/images")
    public List<Image> getPostImages (@PathVariable long postId) {
        return imageService.getPostImages(postId);
    }

    @GetMapping(value = "/images/{imageId}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> downloadImage(@PathVariable long imageId) {
        ImageData imageData = imageService.getImageData(imageId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(imageData.getName())
                .build());

        return new ResponseEntity<>(imageData.getData(), headers, HttpStatus.OK);
    }



    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/{postId}/images")
    public List<Image> addPostImages(@PathVariable long postId,
                                     @RequestParam("images") List<MultipartFile> images) {

        return imageService.saveImages(postId, images);
    }

}
