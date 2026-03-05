package ru.yandex.practicum.catsgram.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.catsgram.model.Post;
import ru.yandex.practicum.catsgram.exception.ParameterNotValidException;
import ru.yandex.practicum.catsgram.service.PostService;
import ru.yandex.practicum.catsgram.service.SortOrder;

import java.util.Collection;
import java.util.Optional;

@RestController
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;

    @Autowired
    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping()
    public Collection<Post> findAll(@RequestParam Long size,
                                    @RequestParam String sort,
                                    @RequestParam Long from
    ) {
        SortOrder sortOrder = SortOrder.from(sort);
        if (sortOrder == null) {
            throw new ParameterNotValidException("sort",
                    "Некорректное значение сортировки. Получено: " + sort + ", допустимо: asc или desc");
        }

        if (size <= 0) {
            throw new ParameterNotValidException("size",
                    "Некорректный размер выборки. Размер должен быть больше нуля");
        }

        if (from < 0) {
            throw new ParameterNotValidException("from",
                    "Некорректное начало выборки. Начало выборки не может быть меньше нуля");
        }

        return postService.findAll(size, sortOrder, from);
    }

    @GetMapping("/{id}")
    public Optional<Post> findById(@PathVariable Long id) {
        return postService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Post> create(@RequestBody Post post) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.create(post));
    }

    @PutMapping
    public Post update(@RequestBody Post post) {
        return postService.update(post);
    }
}
