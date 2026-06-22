package com.icbt.msc.PersonalFinancePro.category;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    @PostMapping("/get-category-list")
    public ResponseEntity<CategoryResponseDTO> getAllCategoryList(@RequestBody CategoryDTO categoryDTO){
       CategoryResponseDTO  response = categoryService.getAllCategoryList(categoryDTO);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

}
