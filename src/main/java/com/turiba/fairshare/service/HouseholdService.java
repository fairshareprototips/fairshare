package com.turiba.fairshare.service;

import com.turiba.fairshare.entity.AppUser;
import com.turiba.fairshare.entity.Household;
import com.turiba.fairshare.entity.Membership;
import com.turiba.fairshare.repo.HouseholdRepo;
import com.turiba.fairshare.repo.MembershipRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
public class HouseholdService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no I,O,1,0
    private static final SecureRandom RND = new SecureRandom();

    private final HouseholdRepo householdRepo;
    private final MembershipRepo membershipRepo;

    public HouseholdService(HouseholdRepo h, MembershipRepo m) {
        this.householdRepo = h; this.membershipRepo = m;
    }

    @Transactional
    public Household create(String name, AppUser admin) {
        Household h = new Household();
        h.setName(name);
        h.setInviteCode(generateUniqueCode());
        householdRepo.save(h);
        Membership m = new Membership();
        m.setUser(admin); m.setHousehold(h); m.setAdmin(true);
        membershipRepo.save(m);
        return h;
    }

    @Transactional
    public Household join(String inviteCode, AppUser user) {
        Household h = householdRepo.findByInviteCode(inviteCode.trim().toUpperCase())
            .orElseThrow(() -> new IllegalArgumentException("Invite code not found."));
        if (membershipRepo.findByUserAndHousehold(user, h).isPresent()) return h;
        Membership m = new Membership();
        m.setUser(user); m.setHousehold(h); m.setAdmin(false);
        membershipRepo.save(m);
        return h;
    }

    public List<Membership> householdsOf(AppUser user) {
        return membershipRepo.findByUser(user);
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < 50; attempt++) {
            StringBuilder sb = new StringBuilder(5);
            for (int i = 0; i < 5; i++)
                sb.append(CODE_ALPHABET.charAt(RND.nextInt(CODE_ALPHABET.length())));
            String code = sb.toString();
            if (householdRepo.findByInviteCode(code).isEmpty()) return code;
        }
        throw new IllegalStateException("Could not generate a unique invite code.");
    }
}
