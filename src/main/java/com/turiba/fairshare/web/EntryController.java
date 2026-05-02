package com.turiba.fairshare.web;

import com.turiba.fairshare.entity.AppUser;
import com.turiba.fairshare.entity.Entry;
import com.turiba.fairshare.entity.Household;
import com.turiba.fairshare.repo.EntryRepo;
import com.turiba.fairshare.repo.HouseholdRepo;
import com.turiba.fairshare.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequestMapping("/entry")
public class EntryController {

    private final EntryRepo entryRepo;
    private final HouseholdRepo householdRepo;
    private final UserService userService;

    public EntryController(EntryRepo e, HouseholdRepo h, UserService u) {
        this.entryRepo = e; this.householdRepo = h; this.userService = u;
    }

    @GetMapping("/money/new")
    public String addMoneyForm(@RequestParam Long household, Model model) {
        model.addAttribute("household", householdRepo.findById(household).orElseThrow());
        return "add-money";
    }

    @PostMapping("/money")
    public String addMoney(@RequestParam Long household,
                           @RequestParam BigDecimal amount,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) String note,
                           @RequestParam(required = false) String date,
                           Principal principal) {
        Entry e = new Entry();
        e.setType(Entry.Type.MONEY);
        e.setHousehold(householdRepo.findById(household).orElseThrow());
        e.setUser(userService.byEmail(principal.getName()));
        e.setAmountEur(amount);
        e.setCategory(category);
        e.setNote(note);
        e.setEntryDate(date == null || date.isBlank() ? LocalDate.now() : LocalDate.parse(date));
        entryRepo.save(e);
        return "redirect:/dashboard?household=" + household;
    }

    @GetMapping("/time/new")
    public String addTimeForm(@RequestParam Long household, Model model) {
        Household h = householdRepo.findById(household).orElseThrow();
        model.addAttribute("household", h);
        model.addAttribute("rate", h.getHourlyRateEur());
        return "add-time";
    }

    @PostMapping("/time")
    public String addTime(@RequestParam Long household,
                          @RequestParam BigDecimal hours,
                          @RequestParam(required = false) String task,
                          @RequestParam(required = false) String note,
                          @RequestParam(required = false) String date,
                          Principal principal) {
        Entry e = new Entry();
        e.setType(Entry.Type.TIME);
        e.setHousehold(householdRepo.findById(household).orElseThrow());
        e.setUser(userService.byEmail(principal.getName()));
        e.setHours(hours);
        e.setCategory(task); // we reuse the category column for the task description
        e.setNote(note);
        e.setEntryDate(date == null || date.isBlank() ? LocalDate.now() : LocalDate.parse(date));
        entryRepo.save(e);
        return "redirect:/dashboard?household=" + household;
    }

    @GetMapping("/ledger")
    public String ledger(@RequestParam Long household, Model model) {
        Household h = householdRepo.findById(household).orElseThrow();
        YearMonth ym = YearMonth.now();
        var entries = entryRepo.betweenDates(h, ym.atDay(1), ym.atEndOfMonth());
        model.addAttribute("household", h);
        model.addAttribute("entries", entries);
        model.addAttribute("rate", h.getHourlyRateEur());
        return "ledger";
    }
}
