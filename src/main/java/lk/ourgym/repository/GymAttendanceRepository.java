package lk.ourgym.repository;

import lk.ourgym.model.GymAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface GymAttendanceRepository extends JpaRepository<GymAttendance, Long> {

    boolean existsByMember_IdAndDate(Long memberId, LocalDate date);

    List<GymAttendance> findByMember_Id(Long memberId);

    GymAttendance findTopByMember_IdOrderByIdDesc(Long memberId);

    List<GymAttendance> findByDate(LocalDate date);
}