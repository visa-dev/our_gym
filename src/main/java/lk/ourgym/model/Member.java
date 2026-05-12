package lk.ourgym.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "member")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstname;
    private String lastname;
    private String nic;
    private String mobile;
    private String email;
    private String address;


    private LocalDate membership_start_date;
    private LocalDate membership_end_date;

    private LocalDateTime addeddatetime;
    private LocalDateTime updateddatetime;
    private LocalDateTime deleteddatetime;

    @Column(unique = true)
    private String memberCode;

    @ManyToOne
    @JoinColumn(name = "gym_membership_id")
    private GymMembership gymMembership;

    @ManyToOne
    @JoinColumn(name = "class_membership_id")
    private ClassMembership classMembership;

    @Enumerated(EnumType.STRING)
    private MemberStatus status;

    public long getDuration() {
        return 0;
    }

    public enum MemberStatus {
        NEW, ACTIVE, INACTIVE
    }
}