package lk.ourgym.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "gymregistration")
public class GymRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MEMBER
    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // MEMBERSHIP
    @ManyToOne
    @JoinColumn(name = "membership_id", nullable = false)
    private GymMembership membership;

    // TRAINER (optional)
    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    private Double fee;

    private LocalDate startDate;
    private LocalDate endDate;


    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status {
        PENDING,
        ACTIVE,
        INACTIVE
    }

    // ================= GETTERS =================

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public GymMembership getMembership() {
        return membership;
    }

    public Employee getEmployee() {
        return employee;
    }

    public Double getFee() {
        return fee;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }


    public Status getStatus() {
        return status;
    }

    // ================= SETTERS =================

    public void setId(Long id) {
        this.id = id;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public void setMembership(GymMembership membership) {
        this.membership = membership;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}