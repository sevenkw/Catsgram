package ru.yandex.practicum.catsgram.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.catsgram.model.Video;
import ru.yandex.practicum.catsgram.model.VideoData;
import ru.yandex.practicum.catsgram.service.VideoService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class VideoController {
    private final VideoService videoService;

    @GetMapping("/{postId}/video")
    public List<Video> getVideo (@PathVariable Long postId) {
        return videoService.getVideoPost(postId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/{postId}/video")
    public List<Video> addVideo (@PathVariable Long postId,
                                 @RequestParam("video") List<MultipartFile> video) {
        return videoService.addVideo(postId, video);
    }

    @GetMapping(value = "/images/{videoId}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> downloadImage(@PathVariable Long videoId) {
        VideoData videoData = videoService.getVideoData(videoId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.inline().build());
        return new ResponseEntity<>(videoData.getData(), headers, HttpStatus.OK);
    }


}
