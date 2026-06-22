package com.icbt.msc.PersonalFinancePro.category;

import com.icbt.msc.PersonalFinancePro.activity.ActivityResponseDTO;
import com.icbt.msc.PersonalFinancePro.subCategory.SubCategoryDTO;
import com.icbt.msc.PersonalFinancePro.subCategory.SubCategoryResponseDTO;

public interface CategoryService {
    CategoryResponseDTO getAllCategoryList(CategoryDTO categoryDTO);

}
