package com.turiba.fairshare.service;

import com.turiba.fairshare.entity.AppUser;
import com.turiba.fairshare.entity.Entry;
import com.turiba.fairshare.entity.Household;
import com.turiba.fairshare.entity.Membership;
import com.turiba.fairshare.repo.EntryRepo;
import com.turiba.fairshare.repo.MembershipRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * Computes per-flatmate balance for a household over a time period.
 *
 * Algorithm (M7 — monthly balance):
 *   1. Sum each member's contribution = sum(money entries) + sum(time entries × hourly rate).
 *   2. Compute fair share = total / number of members.
 *   3. Each member's balance = contribution − fair share.
 *
 * The list of members comes from the Membership table, so even members who
 * didn't contribute anything still appear with a negative balance.
 */
@Service
public class BalanceService {

    private final EntryRepo entryRepo;
    private final MembershipRepo membershipRepo;

    public BalanceService(EntryRepo entryRepo, MembershipRepo membershipRepo) {
        this.entryRepo = entryRepo;
        this.membershipRepo = membershipRepo;
    }

    public record MemberBalance(AppUser user,
                                BigDecimal contributionEur,
                                BigDecimal balanceEur) {}

    public record BalanceReport(LocalDate from,
                                LocalDate to,
                                BigDecimal totalEur,
                                BigDecimal fairShareEur,
                                List<MemberBalance> members) {}

    public BalanceReport compute(Household h, LocalDate from, LocalDate to) {
        List<Membership> members = membershipRepo.findByHousehold(h);
        List<Entry> entries = entryRepo.betweenDates(h, from, to);

        Map<Long, BigDecimal> byUser = new LinkedHashMap<>();
        for (Membership m : members) byUser.put(m.getUser().getId(), BigDecimal.ZERO);

        BigDecimal hourlyRate = h.getHourlyRateEur();
        for (Entry e : entries) {
            BigDecimal contribution = (e.getType() == Entry.Type.MONEY)
                ? e.getAmountEur()
                : e.getHours().multiply(hourlyRate);
            byUser.merge(e.getUser().getId(), contribution, BigDecimal::add);
        }

        BigDecimal total = byUser.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        BigDecimal share = members.isEmpty()
            ? BigDecimal.ZERO
            : total.divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);

        List<MemberBalance> mb = new ArrayList<>();
        for (Membership m : members) {
            BigDecimal contributed = byUser.getOrDefault(m.getUser().getId(), BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
            BigDecimal balance = contributed.subtract(share)
                .setScale(2, RoundingMode.HALF_UP);
            mb.add(new MemberBalance(m.getUser(), contributed, balance));
        }
        return new BalanceReport(from, to, total, share, mb);
    }
}
