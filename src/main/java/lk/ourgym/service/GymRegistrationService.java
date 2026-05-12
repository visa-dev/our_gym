package lk.ourgym.service;


import lk.ourgym.model.Employee;
import lk.ourgym.model.GymMembership;
import lk.ourgym.model.GymRegistration;
import lk.ourgym.model.Member;
import lk.ourgym.repository.EmployeeRepository;
import lk.ourgym.repository.GymMembershipRepository;
import lk.ourgym.repository.GymRegistrationRepository;
import lk.ourgym.repository.MemberRepository;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class GymRegistrationService {

    private final GymRegistrationRepository regRepo;
    private final MemberRepository memberRepo;
    private final GymMembershipRepository membershipRepo;
    private final EmployeeRepository employeeRepo;
    private final GymRegistrationRepository gymRepo;

    public GymRegistrationService(
            GymRegistrationRepository regRepo,
            MemberRepository memberRepo,
            GymMembershipRepository membershipRepo,
            EmployeeRepository trainerRepo, GymRegistrationRepository gymRepo
    ) {
        this.regRepo = regRepo;
        this.memberRepo = memberRepo;
        this.membershipRepo = membershipRepo;
        this.employeeRepo = trainerRepo;
        this.gymRepo = gymRepo;
    }

    // ================= GET ALL =================
    public List<GymRegistration> getAll() {
        return regRepo.findAll();
    }

    // ================= GET Registered Members Only =================
    public List<Member> getRegisteredMembers() {
        return gymRepo.getRegisteredMembers();
    }

    // ================= SAVE =================
    public String save(GymRegistration reg) {
        if (reg.getEndDate() != null && reg.getEndDate().isBefore(LocalDate.now())) {
            reg.setStatus(GymRegistration.Status.INACTIVE);
        }
        // VALIDATE MEMBER
        Member member = memberRepo.findById(reg.getMember().getId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // VALIDATE MEMBERSHIP
        GymMembership membership = membershipRepo.findById(reg.getMembership().getId())
                .orElseThrow(() -> new RuntimeException("Membership not found"));

        // =================  PREVENT DUPLICATE ACTIVE =================
        boolean exists = regRepo.existsByMember_IdAndStatusIn(
                member.getId(),
                List.of(
                        GymRegistration.Status.ACTIVE,
                        GymRegistration.Status.PENDING
                )
        );

        if (exists) {
            return "Member already has a pending or active membership";
        }

        // VALIDATE TRAINER (OPTIONAL)
        Employee trainer = null;

        if (reg.getEmployee() != null && reg.getEmployee().getId() != null) {
            trainer = employeeRepo.findById(reg.getEmployee().getId())
                    .orElseThrow(() -> new RuntimeException("Trainer not found"));
        }

        // SET RELATIONS (IMPORTANT)
        reg.setMember(member);
        reg.setMembership(membership);
        reg.setEmployee(trainer);

        // AUTO START DATE (if empty)
        if (reg.getStartDate() == null) {
            reg.setStartDate(LocalDate.now());
        }

        // AUTO END DATE
        if (reg.getMembership() != null && reg.getStartDate() != null) {
            reg.setEndDate(
                    reg.getStartDate().plusMonths(reg.getMembership().getDuration())
            );
        }

        // AUTO PRICE LOGIC
        double fee = membership.getPrice();
        if (trainer != null) {
            fee = fee * 2;
        }
        reg.setFee(fee);

        // STATUS LOGIC
        if (reg.getEndDate().isBefore(LocalDate.now())) {
            reg.setStatus(GymRegistration.Status.INACTIVE);
        } else if (reg.getStatus() == null) {
            reg.setStatus(GymRegistration.Status.PENDING);
        }

        regRepo.save(reg);
        return "OK";
    }

    // ================= UPDATE =================
    public String update(GymRegistration reg) {
        if (reg.getEndDate() != null && reg.getEndDate().isBefore(LocalDate.now())) {
            reg.setStatus(GymRegistration.Status.INACTIVE);
        }
        if (reg.getId() == null) {
            return "Registration ID not found";
        }

        GymRegistration existing = regRepo.findById(reg.getId())
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        // ================= GET MEMBER =================
        Member member = memberRepo.findById(reg.getMember().getId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        //prevent multiple member in multiple memberships
        boolean exists = regRepo.findByMember_Id(member.getId())
                .stream()
                .anyMatch(r ->
                        (r.getStatus() == GymRegistration.Status.ACTIVE ||
                                r.getStatus() == GymRegistration.Status.PENDING)
                                && !r.getId().equals(reg.getId())
                );

        if (exists) {
            return "Member already has a pending or active membership";
        }
       
        // UPDATE RELATIONS SAFELY
        member = memberRepo.findById(reg.getMember().getId()).orElseThrow();
        GymMembership membership = membershipRepo.findById(reg.getMembership().getId()).orElseThrow();

        Employee trainer = null;
        if (reg.getEmployee() != null && reg.getEmployee().getId() != null) {
            trainer = employeeRepo.findById(reg.getEmployee().getId())
                    .orElse(null);
        }

        existing.setMember(member);
        existing.setMembership(membership);
        existing.setEmployee(trainer);

        existing.setStartDate(reg.getStartDate());

        // RECALCULATE END DATE
        existing.setEndDate(
                reg.getStartDate().plusMonths(membership.getDuration())
        );

        // RECALCULATE FEE
        double fee = membership.getPrice();
        if (trainer != null) fee *= 2;

        existing.setFee(fee);

        // STATUS AUTO UPDATE
        if (existing.getEndDate().isBefore(LocalDate.now())) {
            existing.setStatus(GymRegistration.Status.INACTIVE);
        } else {
            existing.setStatus(reg.getStatus());
        }

        regRepo.save(existing);
        return "OK";
    }

    // ================= DELETE =================
    public String delete(GymRegistration reg) {

        if (reg.getId() == null) {
            return "ID required";
        }

        regRepo.deleteById(reg.getId());
        return "OK";
    }
}

