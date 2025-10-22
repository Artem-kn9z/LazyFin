package ru.chernjakov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.chernjakov.entity.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    AppUser findAppUserByTelegramUserId(Long id);
}
