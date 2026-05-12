package lk.ourgym.controller;

import lk.ourgym.model.ClassMaster;
import lk.ourgym.repository.ClassMasterRepository;
import lk.ourgym.service.ClassMasterService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.List;

@RestController

public class ClassMasterController {

    @Autowired
    private ClassMasterRepository classMasterDao;

    @Autowired
    private ClassMasterService classMasterService;

    // PAGE LOAD
    @RequestMapping("/classmaster")
    public ModelAndView classMasterPage() {

        ModelAndView mav = new ModelAndView();

        mav.setViewName("classmaster.html");

        return mav;

    }

    // GET ALL
    @GetMapping(value = "/classmaster/alldata",
            produces = "application/json")

    public List<ClassMaster> getAllClasses() {

        return classMasterDao.findAll();

    }

    // GET BY ID
    @GetMapping(value = "/classmaster/byid/{id}",
            produces = "application/json")

    public ClassMaster getClassById(@PathVariable Long id) {

        return classMasterDao.getReferenceById(id);

    }

    // SAVE
    @PostMapping("/classmaster/save")

    public String saveClass(
            @RequestBody ClassMaster classMaster) {

        if (classMasterDao.getByGeneratedName(
                classMaster.getGeneratedName()) != null) {

            return "Class already exists!";

        }

        try {

            classMaster.setAddeddatetime(
                    LocalDateTime.now());

            classMasterService.save(classMaster);

            return "OK";

        } catch (Exception e) {

            return "Save failed : " + e.getMessage();

        }

    }

    // UPDATE
    @PutMapping("/classmaster/update")

    public String updateClass(
            @RequestBody ClassMaster classMaster) {

        ClassMaster existing =
                classMasterDao.findById(
                                classMaster.getId())
                        .orElse(null);

        if (existing == null) {

            return "Class not found!";

        }

        ClassMaster nameCheck =
                classMasterDao.getByGeneratedName(
                        classMaster.getGeneratedName());

        if (nameCheck != null &&
                !nameCheck.equals(existing)) {

            return "Class already exists!";

        }

        try {

            classMaster.setUpdateddatetime(
                    LocalDateTime.now());

            classMasterService.update(
                    classMaster.getId(),
                    classMaster);

            return "OK";

        } catch (Exception e) {

            return "Update failed : "
                    + e.getMessage();

        }

    }

    // DELETE
    @DeleteMapping("/classmaster/delete")

    public String deleteClass(
            @RequestBody ClassMaster classMaster) {

        ClassMaster existing =
                classMasterDao.findById(
                                classMaster.getId())
                        .orElse(null);

        if (existing == null) {

            return "Class not found!";

        }

        try {

            existing.setDeleteddatetime(
                    LocalDateTime.now());

            existing.setStatus(
                    ClassMaster.ClassStatus.INACTIVE);

            classMasterDao.save(existing);

            return "OK";

        } catch (Exception e) {

            return "Delete failed : "
                    + e.getMessage();

        }

    }

}