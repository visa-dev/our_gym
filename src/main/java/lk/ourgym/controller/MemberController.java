

package lk.ourgym.controller;

import lk.ourgym.model.Member;
import lk.ourgym.repository.MemberRepository;
import lk.ourgym.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class MemberController {

    @Autowired
    private MemberRepository memberDao;
    @Autowired
    private MemberService memberService;

    // PAGE LOAD
    @RequestMapping("/member")
    public ModelAndView memberPage() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("member.html");
        return mav;
    }

    // GET ALL
    @GetMapping(value = "/member/alldata", produces = "application/json")
    public List<Member> getAllMembers() {
        return memberDao.findAll();
    }

    // GET BY ID
    @GetMapping(value = "/member/byid/{id}", produces = "application/json")
    public Member getMemberById(@PathVariable Long id) {
        return memberDao.getReferenceById(id);
    }

    // SAVE
    @PostMapping("/member/save")
    public String saveMember(@RequestBody Member member) {

        if (memberDao.getByNic(member.getNic()) != null) {
            return "NIC already exists!";
        }

        if (memberDao.getByMobile(member.getMobile()) != null) {
            return "Mobile already exists!";
        }

        if (member.getEmail() != null && memberDao.getByEmail(member.getEmail()) != null) {
            return "Email already exists!";
        }

        try {
            member.setAddeddatetime(LocalDateTime.now());
            memberService.save(member);
            return "OK";
        } catch (Exception e) {
            return "Save failed: " + e.getMessage();
        }
    }

    // UPDATE
    @PutMapping("/member/update")
    public String updateMember(@RequestBody Member member) {

        Member existing = memberDao.findById(member.getId()).orElse(null);

        if (existing == null) {
            return "Member not found!";
        }

        Member nicCheck = memberDao.getByNic(member.getNic());
        if (nicCheck != null && !nicCheck.equals(existing)) {
            return "NIC already exists!";
        }

        try {
            member.setUpdateddatetime(LocalDateTime.now());
            memberService.update(member.getId(), member);
            return "OK";
        } catch (Exception e) {
            return "Update failed: " + e.getMessage();
        }
    }

    // DELETE (SOFT)
    @DeleteMapping("/member/delete")
    public String deleteMember(@RequestBody Member member) {

        Member existing = memberDao.findById(member.getId()).orElse(null);

        if (existing == null) {
            return "Member not found!";
        }

        try {
            existing.setDeleteddatetime(LocalDateTime.now());
            existing.setStatus(Member.MemberStatus.INACTIVE);
            memberDao.save(existing);
            return "OK";
        } catch (Exception e) {
            return "Delete failed: " + e.getMessage();
        }
    }
}