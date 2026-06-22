package com.icbt.msc.PersonalFinancePro.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryResponseDTO {
    private Integer statusCode;
    private String message;
    private List<CustomCategory> categoryList;

    @Data
    @AllArgsConstructor
    public static class CustomCategory {
        private Integer id;
        private String categoryName;
    }
}
