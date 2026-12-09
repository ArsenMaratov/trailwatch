package io.github.arsenmaratov.trailwatch.repository;

import io.github.arsenmaratov.trailwatch.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByHikerId(Long hikerId);
}
