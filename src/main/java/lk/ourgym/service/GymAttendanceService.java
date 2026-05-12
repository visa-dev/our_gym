package lk.ourgym.service;

import lk.ourgym.model.*;
import lk.ourgym.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GymAttendanceService {

    private final GymAttendanceRepository repo;
    private final MemberRepository memberRepo;
    private final UserRepository userRepo;

    public GymAttendanceService(GymAttendanceRepository repo,
                                MemberRepository memberRepo,
                                UserRepository userRepo) {
        this.repo = repo;
        this.memberRepo = memberRepo;
        this.userRepo = userRepo;
    }

    // ================= CHECK IN =================
    public String checkIn(GymAttendance att) {

        Member member = memberRepo.findById(att.getMember().getId())
                .orElseThrow(() -> new RuntimeException("Member not found"));


        // PREVENT DUPLICATE CHECK-IN
        boolean exists = repo.existsByMember_IdAndDate(member.getId(), LocalDate.now());

        if (exists) {
            return "Already checked in today";
        }

        att.setMember(member);

        att.setDate(LocalDate.now());
        att.setCheckIn(LocalDateTime.now());
        att.setStatus("IN");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepo.getByUsername(username);

        att.setCheckedBy(user);

        repo.save(att);

        return "OK";
    }

    // ================= CHECK OUT =================
    public String checkOut(Long id) {

        GymAttendance att = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));

        att.setCheckOut(LocalDateTime.now());
        att.setStatus("COMPLETED");

        repo.save(att);

        return "OK";
    }

    // ================= GET ALL =================
    public List<GymAttendance> getAll() {
        return repo.findAll();
    }

    // ================= GET BY MEMBER =================
    public List<GymAttendance> getByMember(Long memberId) {
        return repo.findByMember_Id(memberId);
    }

    // ================= GET LATEST =================
    public GymAttendance getLatest(Long memberId) {
        return repo.findTopByMember_IdOrderByIdDesc(memberId);
    }
}
