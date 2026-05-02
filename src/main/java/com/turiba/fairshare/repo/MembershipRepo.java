package com.turiba.fairshare.repo;

import com.turiba.fairshare.entity.AppUser;
import com.turiba.fairshare.entity.Household;
import com.turiba.fairshare.entity.Membership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipRepo extends JpaRepository<Membership, Long> {
    List<Membership> findByUser(AppUser user);
    List<Membership> findByHousehold(Household household);
    Optional<Membership> findByUserAndHousehold(AppUser user, Household household);
}
