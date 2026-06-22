package com.icbt.msc.PersonalFinancePro.subCategory;

import com.icbt.msc.PersonalFinancePro.category.Category;
import com.icbt.msc.PersonalFinancePro.category.CategoryRepo;
import com.icbt.msc.PersonalFinancePro.category.CategoryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubCategoryServiceImpl implements SubCategoryService {

    private final CategoryRepo categoryRepo;
    private final SubCategoryRepo subCategoryRepo;

    @Override
    public SubCategoryResponseDTO getSubCategoryByCategoryId(SubCategoryDTO subCategoryDTO) {
        if (subCategoryDTO.getCategoryId() == null) {
            return SubCategoryResponseDTO.builder()
                    .message("Category ID cannot be null.")
                    .statusCode(400)
                    .build();
        }



        try {
            List<SubCategory> subCategories = subCategoryRepo.findSubCategoriesByCategoryId(subCategoryDTO.getCategoryId());

            if (subCategories.isEmpty()) {
                return SubCategoryResponseDTO.builder()
                        .message("No SubCategories found for the Category.")
                        .statusCode(404)
                        .build();
            }

            List<SubCategoryResponseDTO.CustomSubCategory> subCategoryDTOList = subCategories.stream()
                    .map(subCategory -> SubCategoryResponseDTO.CustomSubCategory.builder()
                            .id(subCategory.getId())
                            .subCategoryName(subCategory.getSubCategoryName())
                            .build())
                    .collect(Collectors.toList());

            return SubCategoryResponseDTO.builder()
                    .subCategoryList(subCategoryDTOList)
                    .message("SubCategories fetched successfully.")
                    .statusCode(200)
                    .build();

        } catch (DataAccessException e) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid input: " + e.getMessage());
        } catch (Exception e) {
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred: " + e.getMessage());
        }
    }
    private SubCategoryResponseDTO buildErrorResponse(HttpStatus status, String errorMessage) {
        return SubCategoryResponseDTO.builder()
                .statusCode(status.value())
                .message(errorMessage)
                .build();
    }
}
