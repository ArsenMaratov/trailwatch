package io.github.arsenmaratov.trailwatch.repository;

import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HikerRepository extends JpaRepository<Hiker, Long> {
    Optional<Hiker> findByInviteCode(String inviteCode);

    // newest hiker for this chat (in dev mode one chat can have several hiker rows)
    Optional<Hiker> findFirstByTelegramChatIdOrderByIdDesc(long telegramChatId);
}
