package com.icbt.msc.PersonalFinancePro.activity;

import com.icbt.msc.PersonalFinancePro.activityType.ActivityType;
import com.icbt.msc.PersonalFinancePro.activityType.ActivityTypeRepo;
import com.icbt.msc.PersonalFinancePro.category.Category;
import com.icbt.msc.PersonalFinancePro.category.CategoryRepo;
import com.icbt.msc.PersonalFinancePro.subCategory.SubCategory;
import com.icbt.msc.PersonalFinancePro.subCategory.SubCategoryRepo;
import com.icbt.msc.PersonalFinancePro.user.User;
import com.icbt.msc.PersonalFinancePro.user.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityServiceImpl.class);
    private final ActivityRepo activityRepository;
    private final UserRepo userRepository;
    private final CategoryRepo categoryRepository;
    private final SubCategoryRepo subCategoryRepository;
    private final ActivityTypeRepo activityTypeRepository;

    @Override
    @Transactional
    public ActivityResponseDTO createActivity(ActivityDTO activityDTO) {
        logger.info("Attempting to create activity for user: {}", activityDTO.getUserId());

        try {

            if (activityDTO.getUserId() == null || activityDTO.getUserId() <= 0) {
                logger.warn("User ID is missing.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("User ID cannot be null or empty")
                        .build();
            }
            if (activityDTO.getCategoryId() == null || activityDTO.getCategoryId() <= 0) {
                logger.warn("Category ID is missing.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Category ID cannot be null or empty")
                        .build();
            }
            if (activityDTO.getSubCategoryId() == null || activityDTO.getSubCategoryId() <= 0) {
                logger.warn("Sub-category ID is missing.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Sub-category ID cannot be null or empty")
                        .build();
            }
            if (activityDTO.getActivityTypeId() == null || activityDTO.getActivityTypeId() < 0) {
                logger.warn("Activity Type ID is missing.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity Type ID cannot be null or empty")
                        .build();
            }
            if (activityDTO.getActivityDate() == null) {
                logger.warn("Activity Date is missing.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity Date cannot be null")
                        .build();
            }
            if (activityDTO.getAmount() == null || activityDTO.getAmount() <= 0) {
                logger.warn("Amount is missing or invalid.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Amount must be greater than zero")
                        .build();
            }
            logger.debug("Validating user with ID: {}", activityDTO.getUserId());
            Optional<User> userOptional = userRepository.findById(activityDTO.getUserId());
            if (userOptional.isEmpty()) {
                logger.warn("User with ID {} not found.", activityDTO.getUserId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("User with ID " + activityDTO.getUserId() + " not found.")
                        .build();
            }


            logger.debug("Validating category with ID: {}", activityDTO.getCategoryId());
            Optional<Category> categoryOptional = categoryRepository.findById(activityDTO.getCategoryId());
            if (categoryOptional.isEmpty()) {
                logger.warn("Category with ID {} not found.", activityDTO.getCategoryId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Category with ID " + activityDTO.getCategoryId() + " not found.")
                        .build();
            }


            logger.debug("Validating sub-category with ID: {}", activityDTO.getSubCategoryId());
            Optional<SubCategory> subCategoryOptional = subCategoryRepository.findById(activityDTO.getSubCategoryId());
            if (subCategoryOptional.isEmpty()) {
                logger.warn("Sub-category with ID {} not found.", activityDTO.getSubCategoryId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Sub-category with ID " + activityDTO.getSubCategoryId() + " not found.")
                        .build();
            }


            logger.debug("Validating activity type with ID: {}", activityDTO.getActivityTypeId());
            Optional<ActivityType> activityTypeOptional = activityTypeRepository.findById(activityDTO.getActivityTypeId());
            if (activityTypeOptional.isEmpty()) {
                logger.warn("Activity Type with ID {} not found.", activityDTO.getActivityTypeId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity Type with ID " + activityDTO.getActivityTypeId() + " not found.")
                        .build();
            }

            ActivityType activityType = activityTypeOptional.get();
            Category category = categoryOptional.get();
            SubCategory subCategory = subCategoryOptional.get();


            if (!category.getActivityType().getId().equals(activityType.getId()) || !subCategory.getCategory().getId().equals(category.getId())) {
                logger.warn("Validation failed: Category type does not match activity type or sub-category does not belong to the category.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Either the category type does not match the activity type or the sub-category does not belong to the given category")
                        .build();
            }


            logger.debug("Creating activity for user: {}, category: {}, sub-category: {}, activity type: {}", activityDTO.getUserId(), activityDTO.getCategoryId(), activityDTO.getSubCategoryId(), activityDTO.getActivityTypeId());
            Activity activity = Activity.builder()
                    .activityDate(activityDTO.getActivityDate())
                    .amount(activityDTO.getAmount())
                    .category(category)
                    .subCategory(subCategory)
                    .activityType(activityType)
                    .user(userOptional.get())
                    .createdDate(LocalDate.now())
                    .build();


            logger.debug("Saving activity to the database...");
            activityRepository.save(activity);
            logger.info("Activity created successfully with ID: {}", activity.getId());

            return ActivityResponseDTO.builder()
                    .statusCode(201)
                    .message("Activity created successfully")
                    .build();

        } catch (Exception e) {

            logger.error("Error occurred while creating activity: ", e);
            return ActivityResponseDTO.builder()
                    .statusCode(500)
                    .message("An error occurred while creating the activity: " + e.getMessage())
                    .build();
        }
    }


    @Override
    @Transactional
    public ActivityResponseDTO updateActivity(ActivityDTO activityDTO) {
        try {

            if (activityDTO.getUserId() == null || activityDTO.getUserId() <= 0) {
                logger.warn("Invalid User ID: {}", activityDTO.getUserId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("User ID cannot be null or empty")
                        .build();
            }

            if (activityDTO.getCategoryId() == null || activityDTO.getCategoryId() <= 0) {
                logger.warn("Invalid Category ID: {}", activityDTO.getCategoryId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Category ID cannot be null or empty")
                        .build();
            }

            if (activityDTO.getSubCategoryId() == null || activityDTO.getSubCategoryId() <= 0) {
                logger.warn("Invalid Sub-category ID: {}", activityDTO.getSubCategoryId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Sub-category ID cannot be null or empty")
                        .build();
            }

            if (activityDTO.getActivityTypeId() == null || activityDTO.getActivityTypeId() <= 0) {
                logger.warn("Invalid Activity Type ID: {}", activityDTO.getActivityTypeId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity Type ID cannot be null or empty")
                        .build();
            }


            Optional<User> userOptional = userRepository.findById(activityDTO.getUserId());
            if (userOptional.isEmpty()) {
                logger.warn("User not found with ID: {}", activityDTO.getUserId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("User not found")
                        .build();
            }

            Optional<Category> categoryOptional = categoryRepository.findById(activityDTO.getCategoryId());
            if (categoryOptional.isEmpty()) {
                logger.warn("Category not found with ID: {}", activityDTO.getCategoryId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Category not found")
                        .build();
            }

            Optional<SubCategory> subCategoryOptional = subCategoryRepository.findById(activityDTO.getSubCategoryId());
            if (subCategoryOptional.isEmpty()) {
                logger.warn("Sub-category not found with ID: {}", activityDTO.getSubCategoryId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Sub-category not found")
                        .build();
            }

            Optional<ActivityType> activityTypeOptional = activityTypeRepository.findById(activityDTO.getActivityTypeId());
            if (activityTypeOptional.isEmpty()) {
                logger.warn("Activity Type not found with ID: {}", activityDTO.getActivityTypeId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity Type not found")
                        .build();
            }
            Category category = categoryOptional.get();
            SubCategory subCategory = subCategoryOptional.get();
            ActivityType activityType = activityTypeOptional.get();

            if (!category.getActivityType().getId().equals(activityType.getId()) || !subCategory.getCategory().getId().equals(category.getId())) {
                logger.warn("Validation failed: Category type does not match activity type or sub-category does not belong to the category.");
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Either the category type does not match the activity type or the sub-category does not belong to the given category")
                        .build();
            }
            Optional<Activity> activityOptional = activityRepository.findById(activityDTO.getActivityId());
            if (activityOptional.isEmpty()) {
                logger.warn("Activity not found with ID: {}", activityDTO.getActivityId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity not found")
                        .build();
            }
            Activity activity = activityOptional.get();
            activity.setAmount(activityDTO.getAmount());
            activity.setCategory(category);
            activity.setSubCategory(subCategory);
            activity.setActivityType(activityType);
            activity.setActivityDate(activityDTO.getActivityDate());
            activity.setUpdatedDate(LocalDate.now());
            activityRepository.save(activity);
            logger.info("Activity updated successfully with ID: {}", activity.getId());
            return ActivityResponseDTO.builder()
                    .statusCode(200)
                    .message("Activity updated successfully")
                    .build();

        } catch (Exception e) {
            logger.error("Error occurred during activity update: {}", e.getMessage(), e);
            return ActivityResponseDTO.builder()
                    .statusCode(500)
                    .message("An error occurred: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional
    public ActivityResponseDTO deleteActivity(ActivityDTO activityDTO) {
        try {
            if (activityDTO.getActivityId() == null || activityDTO.getActivityId() <= 0) {
                logger.warn("Invalid Activity ID: {}", activityDTO.getActivityId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Invalid Activity ID")
                        .build();
            }
            Optional<Activity> activityOptional = activityRepository.findById(activityDTO.getActivityId());
            if (activityOptional.isEmpty()) {
                logger.warn("Activity not found with ID: {}", activityDTO.getActivityId());
                return ActivityResponseDTO.builder()
                        .statusCode(400)
                        .message("Activity not found")
                        .build();
            }
            logger.info("Deleting Activity with ID: {}", activityDTO.getActivityId());
            activityRepository.deleteById(activityDTO.getActivityId());
            logger.info("Activity with ID: {} deleted successfully", activityDTO.getActivityId());

            return ActivityResponseDTO.builder()
                    .statusCode(200)
                    .message("Activity deleted successfully")
                    .build();

        } catch (Exception e) {
            logger.error("Error occurred while deleting activity with ID: {}: {}", activityDTO.getActivityId(), e.getMessage(), e);
            return ActivityResponseDTO.builder()
                    .statusCode(500)
                    .message("An error occurred: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ActivityResponseDTO getActivity(ActivityDTO activityDTO) {
        try {
            if (activityDTO.getActivityId() == null || activityDTO.getActivityId() <= 0) {
                logger.warn("Invalid Activity ID: {}", activityDTO.getActivityId());
                return buildResponse(400, "Invalid Activity ID", null);
            }

            Optional<Activity> activityOptional = activityRepository.findByIdAndUserId(activityDTO.getActivityId(), activityDTO.getUserId());
            if (activityOptional.isEmpty()) {
                logger.warn("Activity not found with use ID and Activity ID: {}", activityDTO.getActivityId());
                return buildResponse(404, "Activity not found", null);
            }

            Activity activity = activityOptional.get();
            logger.info("Activity retrieved successfully with ID: {}", activityDTO.getActivityId());

            ActivityResponseDTO activityResponseDTO = mapToActivityResponseDTO(activity);
            return buildResponse(200, "Activity retrieved successfully", activityResponseDTO);

        } catch (Exception e) {
            logger.error("Error occurred while retrieving activity with ID: {}: {}", activityDTO.getActivityId(), e.getMessage(), e);
            return buildResponse(500, "An error occurred: " + e.getMessage(), null);
        }
    }

    @Override
    public ActivityResponseDTO getAllActivities(ActivityDTO activityDTO) {
        try {
            List<Activity> activities = activityRepository.findAllByUserId(activityDTO.getUserId());
            if (activities.isEmpty()) {
                logger.warn("No activities found.");
                return buildResponse(404, "No activities found", null);
            }
            List<ActivityResponseDTO> activityResponseDTOList = activities.stream()
                    .map(this::mapToActivityResponseDTO)
                    .toList();

            logger.info("Activities retrieved successfully. Total activities: {}", activities.size());
            return buildResponse(200, "Activities retrieved successfully", activityResponseDTOList);

        } catch (Exception e) {
            logger.error("Error occurred while retrieving all activities: {}", e.getMessage(), e);
            return buildResponse(500, "An error occurred: " + e.getMessage(), null);
        }
    }

    private ActivityResponseDTO buildResponse(int statusCode, String message, Object data) {
        return ActivityResponseDTO.builder()
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .build();
    }


    private ActivityResponseDTO mapToActivityResponseDTO(Activity activity) {
        return ActivityResponseDTO.builder()
                .id(activity.getId())
                .activityDate(activity.getActivityDate())
                .amount(activity.getAmount())
                .updatedDate(activity.getUpdatedDate())
                .createdDate(activity.getCreatedDate())
                .category(new ActivityResponseDTO.CategoryDTO(activity.getCategory().getId(), activity.getCategory().getCategoryName()))
                .subCategory(new ActivityResponseDTO.SubCategoryDTO(activity.getSubCategory().getId(), activity.getSubCategory().getSubCategoryName()))
                .activityType(new ActivityResponseDTO.ActivityTypeDTO(activity.getActivityType().getId(), activity.getActivityType().getActivityName()))
                .user(new ActivityResponseDTO.UserDTO(activity.getUser().getId(), activity.getUser().fullName(), activity.getUser().getEmail()))
                .build();
    }

}
