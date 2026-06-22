package com.icbt.msc.PersonalFinancePro.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepo extends JpaRepository<Activity, Integer> {
    Optional<Activity> findByIdAndUserId(Integer activityId, Integer userId);

    List<Activity> findAllByUserId(Integer userId);

    boolean existsByUserId(Integer userId);

    @Query(value = """
            SELECT
                act.user_id as userId, SUM(act.amount) AS totalAmount
            FROM activity AS act INNER JOIN sub_category AS s_cat 
                ON act.sub_category_id = s_cat.id
            WHERE
                (1 = 1)
                    AND act.user_id = :userId
                    AND act.activity_date BETWEEN :fromDate AND :toDate
                    AND act.activity_type_id = :activityTypeId
                    AND act.sub_category_id = :subCategoryId
                    AND s_cat.tax_mapping_id = :taxMappingId
            		GROUP BY act.user_id
            """, nativeQuery = true)
    Optional<ActivityAmount> calcTotalAmountByTaxMappingId(@Param("taxMappingId") Integer taxMappingId,
                                                 @Param("userId") Integer userId,
                                                 @Param("activityTypeId") Integer activityTypeId,
                                                 @Param("subCategoryId") Integer subCategoryId,
                                                 @Param("fromDate") String from,
                                                 @Param("toDate") String to);

    default Optional<ActivityAmount> calcIncomeByUserId(Integer taxMappingId, Integer userId, String fromDate, String toDate) {
        return calcTotalAmountByTaxMappingId(taxMappingId, userId, 1, 1, fromDate, toDate);
    }

    default Optional<ActivityAmount> calcExpenseByUserId(Integer taxMappingId, Integer userId, String fromDate, String toDate) {
        return calcTotalAmountByTaxMappingId(taxMappingId, userId, 2, 2, fromDate, toDate);
    }

    default Optional<ActivityAmount> calcTotalIncomeByUserId(Integer userId, String fromDate, String toDate) {
        return calcIncomeByUserId(1, userId, fromDate, toDate);
    }

    default Optional<ActivityAmount> calcTotalInterestByUserId(Integer userId, String fromDate, String toDate) {
        return calcIncomeByUserId(2, userId, fromDate, toDate);
    }

    default Optional<ActivityAmount> calcTotalOtherIncomeByUserId(Integer userId, String fromDate, String toDate) {
        return calcIncomeByUserId(3, userId, fromDate, toDate);
    }
}
