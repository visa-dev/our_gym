package lk.ourgym.repository;

import lk.ourgym.model.ClassMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ClassMembershipRepository extends JpaRepository<ClassMembership, Integer> {

    @Query("SELECT c FROM ClassMembership c WHERE c.deleteddatetime IS NULL")
    List<ClassMembership> findAllActive();
}