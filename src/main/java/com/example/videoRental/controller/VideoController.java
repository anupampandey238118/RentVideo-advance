package com.example.videoRental.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.videoRental.entity.Video;
import com.example.videoRental.service.VideoService;

import jakarta.validation.Valid;

public class VideoController {
    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    // Private endpoint – any authenticated user
    @GetMapping("/api/videos")
    public ResponseEntity<List<Video>> listAvailable() {
        return ResponseEntity.ok(videoService.listAvailable());
    }

    // Admin-only endpoints under /api/admin/videos/** (secured by SecurityConfig)

    @PostMapping("/api/admin/videos")
    public ResponseEntity<Video> create(@Valid @RequestBody Video video) {
    // assume all videos available unless explicitly set
        if (video.getTitle() == null || video.getTitle().isBlank())
        return ResponseEntity.badRequest().build();
        if (video.getDirector() == null || video.getDirector().isBlank())
        return ResponseEntity.badRequest().build();
        if (video.getGenre() == null || video.getGenre().isBlank())
        return ResponseEntity.badRequest().build();
        Video saved = videoService.create(video);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }


    @PutMapping("/api/admin/videos/{id}")
    public ResponseEntity<Video> update(@PathVariable Long id, @Valid @RequestBody Video video) {
        Video updated = videoService.update(id, video);
        return ResponseEntity.ok(updated);
    }


    @DeleteMapping("/api/admin/videos/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        videoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
