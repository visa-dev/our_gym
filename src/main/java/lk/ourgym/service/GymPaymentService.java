package lk.ourgym.service;

import lk.ourgym.model.GymPayment;
import lk.ourgym.model.GymRegistration;
import lk.ourgym.model.Member;
import lk.ourgym.repository.GymPaymentRepository;
import lk.ourgym.repository.GymRegistrationRepository;
import lk.ourgym.repository.MemberRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GymPaymentService {

    private final GymPaymentRepository paymentRepo;
    private final MemberRepository memberRepo;
    private final GymRegistrationRepository regRepo;

    public GymPaymentService(
            GymPaymentRepository paymentRepo,
            MemberRepository memberRepo,
            GymRegistrationRepository regRepo
    ) {
        this.paymentRepo = paymentRepo;
        this.memberRepo = memberRepo;
        this.regRepo = regRepo;
    }

    // ================= GET ALL =================
    public List<GymPayment> getAll() {
        return paymentRepo.findAll();
    }

    // ================= PREVENT DUPLICATE [PAYMENTS =================
    public boolean isAlreadyPaid(Long regId) {
        return paymentRepo.existsByRegistration_Id(regId);
    }

    // ================= SAVE =================
    public String save(GymPayment payment) {

        Member member = memberRepo.findById(payment.getMember().getId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        GymRegistration reg = regRepo.findById(payment.getRegistration().getId())
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        // PREVENT DUPLICATE PAYMENT
        boolean exists = paymentRepo.existsByRegistration_Id(reg.getId());

        if (exists) {
            return "This registration is already paid";
        }


        // set values
        payment.setMember(member);
        payment.setRegistration(reg);
        payment.setTotalAmount(reg.getFee()); // always from registration
        payment.setCreatedDate(LocalDateTime.now());

        paymentRepo.save(payment);

        // UPDATE REGISTRATION STATUS TO ACTIVE
        reg.setStatus(GymRegistration.Status.ACTIVE);
        regRepo.save(reg);

        // UPDATE MEMBER STATUS TO ACTIVE
        member.setStatus(Member.MemberStatus.ACTIVE);
        memberRepo.save(member);


        return "OK";
    }
    @Scheduled(cron = "0 0 0 * * ?") // runs daily at midnight
    public void updateExpiredRegistrations() {

        List<GymRegistration> list = regRepo.findAll();

        LocalDate today = LocalDate.now();

        for (GymRegistration r : list) {

            if (r.getEndDate() != null && r.getEndDate().isBefore(today)) {

                if (r.getStatus() != GymRegistration.Status.INACTIVE) {

                    r.setStatus(GymRegistration.Status.INACTIVE);
                    regRepo.save(r);

                    // UPDATE MEMBER STATUS
                    Member member = r.getMember();

                    boolean hasActiveRegistrations = regRepo.findAll()
                            .stream()
                            .anyMatch(reg ->
                                    reg.getMember().getId().equals(member.getId())
                                            && reg.getStatus() == GymRegistration.Status.ACTIVE
                            );

                    if (!hasActiveRegistrations) {

                        member.setStatus(Member.MemberStatus.INACTIVE);

                        memberRepo.save(member);
                    }
                }
            }
        }
    }
    // ================= DELETE =================
    public String delete(GymPayment payment) {

        if (payment.getId() == null) {
            return "ID required";
        }

        paymentRepo.deleteById(payment.getId());
        return "OK";
    }


}