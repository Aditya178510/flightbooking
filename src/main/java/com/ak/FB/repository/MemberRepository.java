package com.ak.FB.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ak.FB.model.Member;

@Repository
public interface MemberRepository extends JpaRepository<Member,Long> {

    public Member findByEmail(String email);
    
}
