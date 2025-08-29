package com.example.videoRental.service;

import java.util.List;

import org.springframework.stereotype.Service;
import com.example.videoRental.entity.Video;
import com.example.videoRental.exception.ResourceNotFoundException;
import com.example.videoRental.repository.VideoRepository;

@Service
public class VideoService {
    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public List<Video> listAvailable() {
        return videoRepository.findByAvailableTrue();
    }

    public Video create(Video v) { return videoRepository.save(v); }

    public Video update(Long id, Video updated) {
        Video existing = videoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
        existing.setTitle(updated.getTitle());
        existing.setDirector(updated.getDirector());
        existing.setGenre(updated.getGenre());
        existing.setAvailable(updated.isAvailable());
        return videoRepository.save(existing);
    }

    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found: " + id);
        }
        videoRepository.deleteById(id);
    }
}
