package com.icbt.msc.PersonalFinancePro.category;

import com.icbt.msc.PersonalFinancePro.activityType.ActivityType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String categoryName;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate createDate;

    @ManyToOne
    @JoinColumn(name = "activity_type_id", referencedColumnName = "id")
    private ActivityType activityType;
}
