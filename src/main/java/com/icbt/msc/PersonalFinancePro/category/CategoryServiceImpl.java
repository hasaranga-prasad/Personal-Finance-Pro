package com.icbt.msc.PersonalFinancePro.category;

import com.icbt.msc.PersonalFinancePro.subCategory.SubCategoryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepo categoryRepo;

    @Override
    public CategoryResponseDTO getAllCategoryList(CategoryDTO categoryDTO) {
        if(categoryDTO.getActivityTypeId() == null) {
            return CategoryResponseDTO.builder()
                    .statusCode(400)
                    .message("Activity Type ID cannot be null.")
                    .build();
        }

        try {
            List<Category> categories = categoryRepo.findCategoriesByActivityId(categoryDTO.getActivityTypeId());
            if (categories.isEmpty()) {
                return CategoryResponseDTO.builder()
                        .statusCode(404)
                        .message("No categories found for the given activity ID.")
                        .build();
            }
            List<CategoryResponseDTO.CustomCategory> categoryList = categories.stream()
                    .map(category -> new CategoryResponseDTO.CustomCategory(
                            category.getId(),
                            category.getCategoryName()
                    ))
                    .collect(Collectors.toList());
            return CategoryResponseDTO.builder()
                    .statusCode(200)
                    .message("Categories fetched successfully.")
                    .categoryList(categoryList)
                    .build();

        } catch (DataAccessException e) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid input: " + e.getMessage());
        } catch (Exception e) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred: " + e.getMessage());
        }
    }
    private CategoryResponseDTO buildErrorResponse(HttpStatus status, String errorMessage) {
        return CategoryResponseDTO.builder()
                .statusCode(status.value())
                .message(errorMessage)
                .build();
    }
}
