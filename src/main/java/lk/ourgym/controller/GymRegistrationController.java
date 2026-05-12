package lk.ourgym.controller;

import lk.ourgym.model.GymRegistration;
import lk.ourgym.model.Member;
import lk.ourgym.service.GymRegistrationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@RestController
public class GymRegistrationController {

    private final GymRegistrationService service;

    public GymRegistrationController(GymRegistrationService service) {
        this.service = service;
    }

    // ================= PAGE LOAD =================
    @RequestMapping("/gymregistration")
    public ModelAndView gymRegistrationPage() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("gymregistration.html");
        return mav;
    }

    // ================= GET ALL =================
    @GetMapping(value = "/gymregistration/alldata", produces = "application/json")
    public List<GymRegistration> getAll() {
        return service.getAll();
    }

    @GetMapping("/gymregistration/byMember/{id}")
    public List<GymRegistration> getByMember(@PathVariable Long id) {
        return service.getAll().stream()
                .filter(r -> r.getMember().getId().equals(id))
                .toList();
    }

    // ================= GET REGISTERED MEMBERS =================
    @GetMapping("/gymregistration/registered-members")
    public List<Member> getRegisteredMembers() {
        return service.getRegisteredMembers();
    }

    // ================= SAVE =================
    @PostMapping("/gymregistration/save")
    public String save(@RequestBody GymRegistration reg) {
        return service.save(reg);
    }

    // ================= UPDATE =================
    @PutMapping("/gymregistration/update")
    public String update(@RequestBody GymRegistration reg) {
        return service.update(reg);
    }

    // ================= DELETE =================
    @DeleteMapping("/gymregistration/delete")
    public String delete(@RequestBody GymRegistration reg) {
        return service.delete(reg);
    }
}