package lk.ourgym.controller;

import lk.ourgym.model.GymMembership;
import lk.ourgym.service.GymMembershipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@RestController
public class GymMembershipController {

    @Autowired
    private GymMembershipService service;

    @RequestMapping("/gymmembership")
    public ModelAndView gymPage() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("gymmembership.html");
        return mav;
    }

    @GetMapping("/gymmembership/alldata")
    public List<GymMembership> getAll() {
        return service.getAll();
    }

    @PostMapping("/gymmembership/save")
    public String save(@RequestBody GymMembership g) {
        service.save(g);
        return "OK";
    }

    @PutMapping("/gymmembership/update")   //
    public String update(@RequestBody GymMembership g) {
        service.update(g);
        return "OK";
    }

    @DeleteMapping("/gymmembership/delete")  //
    public String delete(@RequestBody GymMembership g) {
        service.delete(g.getId());
        return "OK";
    }
}