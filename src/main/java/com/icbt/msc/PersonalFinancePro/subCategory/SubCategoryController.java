package com.icbt.msc.PersonalFinancePro.subCategory;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class SubCategoryController {
    private  final  SubCategoryServiceImpl service;
    @PostMapping("/sub-category-list")
    public ResponseEntity<SubCategoryResponseDTO> getSubCategoryByCategoryId(@RequestBody SubCategoryDTO subCategoryDTO) {
        SubCategoryResponseDTO responseDTO = service.getSubCategoryByCategoryId(subCategoryDTO);
        return ResponseEntity.status(responseDTO.getStatusCode()).body(responseDTO);
    }
}
