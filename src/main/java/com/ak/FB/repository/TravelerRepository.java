package com.ak.FB.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ak.FB.model.Traveler;

@Repository
public interface TravelerRepository extends JpaRepository<Traveler, Long>{

    @Query("select t from Traveler t where email = :email and member_id = :member_id")
    Traveler findByEmailAndMemberId(String email, Long member_id);
    
}
