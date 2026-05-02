package com.turiba.fairshare.repo;

import com.turiba.fairshare.entity.Household;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HouseholdRepo extends JpaRepository<Household, Long> {
    Optional<Household> findByInviteCode(String inviteCode);
}
