package lk.ourgym.controller;

import lk.ourgym.model.GymAttendance;
import lk.ourgym.service.GymAttendanceService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@RestController

public class GymAttendanceController {

    private final GymAttendanceService service;

    public GymAttendanceController(GymAttendanceService service) {
        this.service = service;
    }
    @RequestMapping("/gymattendance")
    public ModelAndView gymPage() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("gymattendance.html");
        return mav;
    }

    // CHECK IN
    @PostMapping("/gymattendance/checkin")
    public String checkIn(@RequestBody GymAttendance att) {
        return service.checkIn(att);
    }

    // CHECK OUT
    @PutMapping("/gymattendance/checkout/{id}")
    public String checkOut(@PathVariable Long id) {
        return service.checkOut(id);
    }

    // GET ALL
    @GetMapping("/gymattendance/alldata")
    public List<GymAttendance> getAll() {
        return service.getAll();
    }

    // GET BY MEMBER
    @GetMapping("/gymattendance/byMember/{id}")
    public List<GymAttendance> getByMember(@PathVariable Long id) {
        return service.getByMember(id);
    }

    // GET LATEST
    @GetMapping("/gymattendance/latest/{memberId}")
    public GymAttendance getLatest(@PathVariable Long memberId) {
        return service.getLatest(memberId);
    }
}