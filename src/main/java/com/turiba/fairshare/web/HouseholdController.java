package com.turiba.fairshare.web;

import com.turiba.fairshare.entity.Household;
import com.turiba.fairshare.entity.Membership;
import com.turiba.fairshare.service.HouseholdService;
import com.turiba.fairshare.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
public class HouseholdController {

    private final HouseholdService householdService;
    private final UserService userService;

    public HouseholdController(HouseholdService h, UserService u) {
        this.householdService = h; this.userService = u;
    }

    @GetMapping("/setup")
    public String setupForm() { return "household-setup"; }

    @PostMapping("/setup/create")
    public String createHousehold(@RequestParam String name, Principal principal) {
        Household h = householdService.create(name, userService.byEmail(principal.getName()));
        return "redirect:/dashboard?created=" + h.getInviteCode();
    }

    @PostMapping("/setup/join")
    public String joinHousehold(@RequestParam String code, Principal principal, Model model) {
        try {
            householdService.join(code, userService.byEmail(principal.getName()));
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "household-setup";
        }
    }
}
