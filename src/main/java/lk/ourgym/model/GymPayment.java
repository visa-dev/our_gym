package lk.ourgym.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gympayment")
public class GymPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MEMBER
    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // REGISTRATION
    @ManyToOne
    @JoinColumn(name = "registration_id", nullable = false)
    private GymRegistration registration;

    private Double totalAmount;


    private String paymentType;

    private LocalDateTime createdDate;

    // ================= GETTERS =================

    public Long getId() { return id; }

    public Member getMember() { return member; }

    public GymRegistration getRegistration() { return registration; }

    public Double getTotalAmount() { return totalAmount; }



    public String getPaymentType() { return paymentType; }

    public LocalDateTime getCreatedDate() { return createdDate; }

    // ================= SETTERS =================

    public void setId(Long id) { this.id = id; }

    public void setMember(Member member) { this.member = member; }

    public void setRegistration(GymRegistration registration) { this.registration = registration; }

    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }



    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
}