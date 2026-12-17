package com.novastack.promptpulse.mcpserver.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.novastack.promptpulse.mcpserver.model.Engineer;

public interface EngineerRepository extends JpaRepository<Engineer, Long> {

    Optional<Engineer> findFirstByFullNameIgnoreCase(String fullName);
    Optional<Engineer> findFirstByFullNameContainingIgnoreCase(String part);
}