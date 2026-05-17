package com.dheeraj_ananthkumar.bookingservice.repository;

import com.dheeraj_ananthkumar.bookingservice.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
