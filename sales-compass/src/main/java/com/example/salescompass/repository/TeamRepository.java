package com.example.salescompass.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.Team;

public interface TeamRepository extends JpaRepository<Team, Long> {

}