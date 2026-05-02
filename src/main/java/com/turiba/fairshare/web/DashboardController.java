package com.turiba.fairshare.web;

import com.turiba.fairshare.entity.AppUser;
import com.turiba.fairshare.entity.Household;
import com.turiba.fairshare.entity.Membership;
import com.turiba.fairshare.repo.HouseholdRepo;
import com.turiba.fairshare.service.BalanceService;
import com.turiba.fairshare.service.HouseholdService;
import com.turiba.fairshare.service.SettleUpService;
import com.turiba.fairshare.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Controller
public class DashboardController {

    private final UserService userService;
    private final HouseholdService householdService;
    private final HouseholdRepo householdRepo;
    private final BalanceService balanceService;
    private final SettleUpService settleUpService;

    public DashboardController(UserService u, HouseholdService h, HouseholdRepo hr,
                               BalanceService b, SettleUpService s) {
        this.userService = u; this.householdService = h; this.householdRepo = hr;
        this.balanceService = b; this.settleUpService = s;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal,
                            @RequestParam(required = false) Long household,
                            Model model) {
        AppUser me = userService.byEmail(principal.getName());
        List<Membership> memberships = householdService.householdsOf(me);
        if (memberships.isEmpty()) return "redirect:/setup";

        Household current = (household != null)
            ? householdRepo.findById(household).orElse(memberships.get(0).getHousehold())
            : memberships.get(0).getHousehold();

        YearMonth ym = YearMonth.now();
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        var report = balanceService.compute(current, from, to);
        var transfers = settleUpService.propose(report.members());

        // Pre-formatted month label (avoids depending on the Thymeleaf #temporals dialect).
        String monthLabel = from.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));

        model.addAttribute("me", me);
        model.addAttribute("memberships", memberships);
        model.addAttribute("household", current);
        model.addAttribute("report", report);
        model.addAttribute("transfers", transfers);
        model.addAttribute("monthLabel", monthLabel);
        return "dashboard";
    }
}
