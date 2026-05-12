package lk.ourgym.service;

import jakarta.transaction.Transactional;
import lk.ourgym.model.ClassMembership;
import lk.ourgym.repository.ClassMembershipRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ClassMembershipService {

    private final ClassMembershipRepository repo;

    public ClassMembershipService(ClassMembershipRepository repo) {
        this.repo = repo;
    }

    public List<ClassMembership> getAll() {
        return repo.findAllActive();
    }

    public ClassMembership getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public ClassMembership save(ClassMembership c) {
        c.setAddeddatetime(LocalDateTime.now());
        return repo.save(c);
    }

    public ClassMembership update(ClassMembership c) {
        c.setUpdateddatetime(LocalDateTime.now());
        return repo.save(c);
    }

    public void delete(Integer id) {
        ClassMembership c = getById(id);
        if (c != null) {
            c.setDeleteddatetime(LocalDateTime.now());
            c.setStatus(false);
            repo.save(c);
        }
    }
}