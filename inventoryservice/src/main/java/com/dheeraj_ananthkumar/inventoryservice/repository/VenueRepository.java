package com.dheeraj_ananthkumar.inventoryservice.repository;

import com.dheeraj_ananthkumar.inventoryservice.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
}
