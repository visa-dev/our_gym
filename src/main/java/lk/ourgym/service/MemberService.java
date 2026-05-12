package lk.ourgym.service;

import lk.ourgym.model.Member;
import lk.ourgym.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MemberService {

    @Autowired
    private MemberRepository memberRepository;

    private final MemberRepository repo;

    public MemberService(MemberRepository repo) {
        this.repo = repo;
    }

    public List<Member> getAll() {
        return repo.findAll();
    }

    public Member getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public String generateMemberCode() {

        Long maxId = memberRepository.getMaxId();

        long next = (maxId == null) ? 1 : maxId + 1;

        return "M" + String.format("%04d", next);
    }

    // ================= SAVE =================
    public Member save(Member member) {

        // ✅ DEFAULT STATUS
        if (member.getStatus() == null) {
            member.setStatus(Member.MemberStatus.NEW);
        }
        // ONLY for new member
        if (member.getId() == null) {
            member.setMemberCode(generateMemberCode());
        }

        member.setMembership_start_date(LocalDate.now());
        member.setMembership_end_date(null);

        member.setAddeddatetime(LocalDateTime.now());

        return repo.save(member);
    }

    // ================= UPDATE =================
    public Member update(Long id, Member member) {
        Member existing = getById(id);

        if (existing != null) {

            existing.setFirstname(member.getFirstname());
            existing.setLastname(member.getLastname());
            existing.setNic(member.getNic());
            existing.setMobile(member.getMobile());
            existing.setEmail(member.getEmail());
            existing.setAddress(member.getAddress());
            existing.setStatus(member.getStatus());

            // ❌ REMOVE membership dependency
            existing.setGymMembership(null);
            existing.setClassMembership(null);

            // ✅ UPDATE TIME
            existing.setUpdateddatetime(LocalDateTime.now());

            return repo.save(existing);
        }

        return null;
    }

    // ================= DELETE =================
    public void delete(Long id) {
        Member member = getById(id);

        if (member != null) {
            member.setDeleteddatetime(LocalDateTime.now());
            repo.save(member);
        }
    }

    // ================= SEARCH =================
    public List<Member> search(String keyword) {
        return repo.searchMembers(keyword);
    }
}