package lk.ourgym.repository;

import lk.ourgym.model.GymRegistration;
import lk.ourgym.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GymRegistrationRepository extends JpaRepository<GymRegistration,Long> {

    List<GymRegistration> findByMember_Id(Long memberId);

    boolean existsByMember_IdAndStatusIn(Long memberId, List<GymRegistration.Status> statuses);

    @Query("SELECT DISTINCT gr.member FROM GymRegistration gr")
    List<Member> getRegisteredMembers();
}
