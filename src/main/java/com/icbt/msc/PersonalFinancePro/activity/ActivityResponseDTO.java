package com.icbt.msc.PersonalFinancePro.activity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@Component
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityResponseDTO {

    private Integer id;
    private Object data;
    private LocalDate activityDate;
    private Double amount;
    private LocalDate updatedDate;
    private LocalDate createdDate;
    private CategoryDTO category;
    private SubCategoryDTO subCategory;
    private ActivityTypeDTO activityType;
    private UserDTO user;
    private Integer statusCode;
    private String message;
   @Getter
   @Setter
   @AllArgsConstructor
   @NoArgsConstructor
    public static class CategoryDTO {
        private Integer id;
        private String categoryName;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SubCategoryDTO {
        private Integer id;
        private String subCategoryName;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ActivityTypeDTO {
        private Integer id;
        private String activityName;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserDTO {
        private Integer id;
        private String name;
        private String email;
    }
}
