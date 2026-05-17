package com.dheeraj_ananthkumar.inventoryservice.repository;

import com.dheeraj_ananthkumar.inventoryservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
}
