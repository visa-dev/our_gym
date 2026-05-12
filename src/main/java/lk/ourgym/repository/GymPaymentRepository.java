package lk.ourgym.repository;

import lk.ourgym.model.GymPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GymPaymentRepository extends JpaRepository<GymPayment, Long> {
    boolean existsByRegistration_Id(Long regId);
}