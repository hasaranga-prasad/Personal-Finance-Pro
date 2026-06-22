package com.icbt.msc.PersonalFinancePro.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CategoryRepo extends JpaRepository<Category, Integer> {
    @Query("SELECT c FROM Category c WHERE c.activityType.id = :activityId")
    List<Category> findCategoriesByActivityId(@Param("activityId") Integer activityId);

}
