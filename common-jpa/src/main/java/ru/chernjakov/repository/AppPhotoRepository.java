package ru.chernjakov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.chernjakov.entity.AppPhoto;

public interface AppPhotoRepository extends JpaRepository<AppPhoto, Long> {
}
