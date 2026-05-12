package lk.ourgym.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_master")

@Data
@AllArgsConstructor
@NoArgsConstructor

@JsonInclude(JsonInclude.Include.NON_NULL)

public class ClassMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String classType;

    private String session;

    @Column(unique = true)
    private String generatedName;

    private LocalDateTime addeddatetime;

    private LocalDateTime updateddatetime;

    private LocalDateTime deleteddatetime;

    @Enumerated(EnumType.STRING)
    private ClassStatus status;

    public enum ClassStatus {

        ACTIVE, INACTIVE

    }

}