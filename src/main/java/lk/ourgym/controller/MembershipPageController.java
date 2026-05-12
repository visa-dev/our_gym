package lk.ourgym.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MembershipPageController {

    @GetMapping("/membership")
    public String membershipPage() {
        return "gymmembership"; // html loading
    }
}