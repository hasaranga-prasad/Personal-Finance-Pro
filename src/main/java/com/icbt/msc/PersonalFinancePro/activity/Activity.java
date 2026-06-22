package com.icbt.msc.PersonalFinancePro.activity;

import com.icbt.msc.PersonalFinancePro.activityType.ActivityType;
import com.icbt.msc.PersonalFinancePro.category.Category;
import com.icbt.msc.PersonalFinancePro.subCategory.SubCategory;
import com.icbt.msc.PersonalFinancePro.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private LocalDate activityDate;
    @Column(nullable = false)
    private Double amount;
    private LocalDate updatedDate;
    private LocalDate createdDate;
    @ManyToOne
    @JoinColumn(name = "category_id", referencedColumnName = "id", nullable = false)
    private Category category;
    @ManyToOne
    @JoinColumn(name = "sub_category_id", referencedColumnName = "id", nullable = false)
    private SubCategory subCategory;
    @ManyToOne
    @JoinColumn(name = "activity_type_id", referencedColumnName = "id", nullable = false)
    private ActivityType activityType;
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;
}

