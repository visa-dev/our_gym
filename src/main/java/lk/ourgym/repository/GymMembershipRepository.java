package lk.ourgym.repository;

import lk.ourgym.model.GymMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GymMembershipRepository extends JpaRepository<GymMembership, Long> {

    @Query("SELECT g FROM GymMembership g WHERE g.deleteddatetime IS NULL")
    List<GymMembership> findAllActive();
}