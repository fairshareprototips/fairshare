package com.turiba.fairshare.service;

import com.turiba.fairshare.service.BalanceService.MemberBalance;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Smallest set of transfers that zeroes all member balances (M8).
 *
 * Greedy algorithm:
 *   - Split members into creditors (balance > 0) and debtors (balance < 0).
 *   - Sort each list by absolute balance, descending.
 *   - Repeatedly take the largest creditor and the largest debtor; the
 *     transfer = min(|debtor|, creditor). Reduce both balances and recurse.
 *
 * For 3-flatmate households the result is at most 2 transfers — exactly
 * the screen-8 mock-up shown in the prototype.
 */
@Service
public class SettleUpService {

    public record Transfer(String from, String to, BigDecimal amount) {}

    public List<Transfer> propose(List<MemberBalance> members) {
        Deque<MemberBalance> creditors = new ArrayDeque<>(members.stream()
            .filter(m -> m.balanceEur().signum() > 0)
            .sorted(Comparator.comparing(MemberBalance::balanceEur).reversed())
            .toList());
        Deque<MemberBalance> debtors = new ArrayDeque<>(members.stream()
            .filter(m -> m.balanceEur().signum() < 0)
            .sorted(Comparator.comparing(MemberBalance::balanceEur))
            .toList());

        List<Transfer> result = new ArrayList<>();
        Map<Long, BigDecimal> remaining = new HashMap<>();
        for (MemberBalance m : members) remaining.put(m.user().getId(), m.balanceEur());

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            MemberBalance c = creditors.peek();
            MemberBalance d = debtors.peek();
            BigDecimal cAvail = remaining.get(c.user().getId());
            BigDecimal dAvail = remaining.get(d.user().getId()).negate();
            BigDecimal x = cAvail.min(dAvail).setScale(2, RoundingMode.HALF_UP);
            if (x.signum() <= 0) break;

            result.add(new Transfer(d.user().getDisplayName(), c.user().getDisplayName(), x));

            remaining.put(c.user().getId(), cAvail.subtract(x));
            remaining.put(d.user().getId(), remaining.get(d.user().getId()).add(x));
            if (remaining.get(c.user().getId()).signum() <= 0) creditors.poll();
            if (remaining.get(d.user().getId()).signum() >= 0) debtors.poll();
        }
        return result;
    }
}
