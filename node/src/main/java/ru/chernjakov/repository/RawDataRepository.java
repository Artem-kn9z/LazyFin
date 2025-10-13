package ru.chernjakov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.chernjakov.entity.RawData;

public interface RawDataRepository extends JpaRepository<RawData, Long> {
}
