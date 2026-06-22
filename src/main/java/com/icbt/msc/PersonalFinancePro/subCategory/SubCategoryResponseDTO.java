package com.icbt.msc.PersonalFinancePro.subCategory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubCategoryResponseDTO {
    private Integer statusCode;
    private String message;
    private List<CustomSubCategory> subCategoryList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomSubCategory {
        private Integer id;
        private String subCategoryName;
    }
}
