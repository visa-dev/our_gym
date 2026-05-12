package lk.ourgym.service;

import lk.ourgym.model.ClassMaster;
import lk.ourgym.repository.ClassMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional

public class ClassMasterService {

    @Autowired
    private ClassMasterRepository classMasterRepository;

    private final ClassMasterRepository repo;

    public ClassMasterService(ClassMasterRepository repo) {

        this.repo = repo;

    }

    // ================= GET ALL =================
    public List<ClassMaster> getAll() {

        return repo.findAll();

    }

    // ================= GET BY ID =================
    public ClassMaster getById(Long id) {

        return repo.findById(id).orElse(null);

    }

    // ================= SAVE =================
    public ClassMaster save(ClassMaster classMaster) {

        classMaster.setAddeddatetime(LocalDateTime.now());

        return repo.save(classMaster);

    }

    // ================= UPDATE =================
    public ClassMaster update(Long id,
                              ClassMaster classMaster) {

        ClassMaster existing = getById(id);

        if (existing != null) {

            existing.setClassType(
                    classMaster.getClassType());

            existing.setSession(
                    classMaster.getSession());

            existing.setGeneratedName(
                    classMaster.getGeneratedName());

            existing.setStatus(
                    classMaster.getStatus());

            existing.setUpdateddatetime(
                    LocalDateTime.now());

            return repo.save(existing);

        }

        return null;

    }

    // ================= DELETE =================
    public void delete(Long id) {

        ClassMaster classMaster = getById(id);

        if (classMaster != null) {

            classMaster.setDeleteddatetime(
                    LocalDateTime.now());

            classMaster.setStatus(
                    ClassMaster.ClassStatus.INACTIVE);

            repo.save(classMaster);

        }

    }

}