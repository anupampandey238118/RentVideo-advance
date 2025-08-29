package com.example.videoRental.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.videoRental.entity.Video;

public interface VideoRepository extends JpaRepository<Video, Long>{
    List<Video> findByAvailableTrue();
}
