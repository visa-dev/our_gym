package lk.ourgym.service;

import jakarta.transaction.Transactional;
import lk.ourgym.model.GymMembership;
import lk.ourgym.repository.GymMembershipRepository;
import lk.ourgym.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class GymMembershipService {

    private final GymMembershipRepository repo;


    public GymMembershipService(GymMembershipRepository repo) {
        this.repo = repo;
    }

    public List<GymMembership> getAll() {
        return repo.findAllActive();
    }

    public GymMembership getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public GymMembership save(GymMembership g) {
        g.setAddeddatetime(LocalDateTime.now());

        if (g.getYear() == null) {
            g.setYear(LocalDate.now().getYear());
        }

        // append year
        g.setName(g.getName() + " - " + g.getYear());
        return repo.save(g);
    }

    public GymMembership update(GymMembership g) {
        g.setUpdateddatetime(LocalDateTime.now());

        return repo.save(g);
    }

    public void delete(Long id) {
        GymMembership g = getById(id);
        if (g != null) {
            g.setDeleteddatetime(LocalDateTime.now());
//            existing.setName(member.getName() + " - " + member.getYear());
            g.setStatus(false);
            repo.save(g);
        }
    }
}