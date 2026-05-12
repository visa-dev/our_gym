package lk.ourgym.repository;

import lk.ourgym.model.ClassMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClassMasterRepository
        extends JpaRepository<ClassMaster, Long> {

    @Query("SELECT c FROM ClassMaster c WHERE c.generatedName = ?1")
    ClassMaster getByGeneratedName(String generatedName);

    @Query("SELECT MAX(c.id) FROM ClassMaster c")
    Long getMaxId();

}