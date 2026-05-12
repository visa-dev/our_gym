
package lk.ourgym.repository;

import lk.ourgym.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    @Query("SELECT m FROM Member m WHERE m.nic = ?1")
    Member getByNic(String nic);

    @Query("SELECT m FROM Member m WHERE m.mobile = ?1")
    Member getByMobile(String mobile);

    @Query("SELECT m FROM Member m WHERE m.email = ?1")
    Member getByEmail(String email);

//    @Query("SELECT m FROM Member m WHERE m.status = 'ACTIVE'")
//    List<Member> findAllActiveMembers();

    @Query("SELECT COUNT(m) FROM Member m WHERE m.status = lk.ourgym.model.Member.MemberStatus.ACTIVE AND m.deleteddatetime IS NULL")
    Long countActiveMembers();

    @Query("SELECT COUNT(m) FROM Member m WHERE m.status = lk.ourgym.model.Member.MemberStatus.INACTIVE AND m.deleteddatetime IS NULL")
    Long countInactiveMembers();

    @Query("SELECT COUNT(m) FROM Member m WHERE m.status = lk.ourgym.model.Member.MemberStatus.NEW AND m.deleteddatetime IS NULL")
    Long countNewMembers();
    @Query("SELECT COUNT(m) FROM Member m WHERE MONTH(m.addeddatetime) = MONTH(CURRENT_DATE) AND YEAR(m.addeddatetime) = YEAR(CURRENT_DATE)")
    Long countMembersThisMonth();

    @Query("SELECT m FROM Member m WHERE m.firstname LIKE %?1% OR m.lastname LIKE %?1%")
    List<Member> searchMembers(String keyword);

    @Query("SELECT MAX(m.id) FROM Member m")
    Long getMaxId();
}