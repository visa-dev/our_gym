package lk.ourgym.controller;

import lk.ourgym.model.ClassMembership;
import lk.ourgym.service.ClassMembershipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ClassMembershipController {

    @Autowired
    private ClassMembershipService service;

    @GetMapping("/classmembership/alldata")
    public List<ClassMembership> getAll() {
        return service.getAll();
    }

    @PostMapping("/classmembership/save")
    public String save(@RequestBody ClassMembership c) {
        service.save(c);
        return "OK";
    }

    @PutMapping("/classmembership/update")
    public String update(@RequestBody ClassMembership c) {
        service.update(c);
        return "OK";
    }

    @DeleteMapping("/classmembership/delete")
    public String delete(@RequestBody ClassMembership c) {
        service.delete(c.getId());
        return "OK";
    }
}
