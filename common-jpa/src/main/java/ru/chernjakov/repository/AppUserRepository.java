package ru.chernjakov.repository;

import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.chernjakov.entity.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByTelegramUserId(Long id);

    @NonNull
    Optional<AppUser> findById(@NonNull Long id);

    Optional<AppUser> findByEmail(String email);
}
