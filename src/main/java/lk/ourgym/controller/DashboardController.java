package lk.ourgym.controller;

import lk.ourgym.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController

    public class DashboardController {

        @Autowired
        private MemberRepository memberRepo; // ✅ FIX HERE

        @GetMapping("/dashboard/data")
        @ResponseBody
        public Map<String, Object> getDashboardData() {

            Map<String, Object> data = new HashMap<>();

            data.put("active", memberRepo.countActiveMembers());
            data.put("inactive", memberRepo.countInactiveMembers());
            data.put("newMembers", memberRepo.countNewMembers());
            data.put("thisMonth", memberRepo.countMembersThisMonth());

            return data;
        }
    }

