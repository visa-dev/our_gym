package lk.ourgym.controller;

import lk.ourgym.model.GymPayment;
import lk.ourgym.service.GymPaymentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@RestController
public class GymPaymentController {

    private final GymPaymentService service;

    public GymPaymentController(GymPaymentService service) {
        this.service = service;
    }

    // ================= PAGE LOAD =================
    @RequestMapping("/gympayment")
    public ModelAndView paymentPage() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("gympayment.html");
        return mav;
    }

    // ================= GET ALL =================
    @GetMapping(value = "/gympayment/alldata", produces = "application/json")
    public List<GymPayment> getAll() {
        return service.getAll();
    }

    @GetMapping("/gympayment/check/{regId}")
    public boolean checkPayment(@PathVariable Long regId) {
        return service.isAlreadyPaid(regId);
    }

    // ================= SAVE =================
    @PostMapping("/gympayment/save")
    public String save(@RequestBody GymPayment payment) {
        return service.save(payment);
    }

    // ================= DELETE =================
    @DeleteMapping("/gympayment/delete")
    public String delete(@RequestBody GymPayment payment) {
        return service.delete(payment);
    }
}