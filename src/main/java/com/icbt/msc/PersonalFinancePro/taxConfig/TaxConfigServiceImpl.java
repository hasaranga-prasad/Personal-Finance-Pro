package com.icbt.msc.PersonalFinancePro.taxConfig;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaxConfigServiceImpl implements TaxConfigService {


    private final TaxConfigRepo taxConfigRepo;


    @Override
    public TaxConfigResponseDTO getAllTaxSlabs() {
        List<TaxConfig> taxConfigs;
        try {
            taxConfigs = taxConfigRepo.findAll();
        } catch (Exception e) {
            return TaxConfigResponseDTO.builder()
                    .statusCode(500)
                    .message("Error retrieving tax configurations: " + e.getMessage())
                    .data(Collections.emptyList())
                    .build();
        }

        if (taxConfigs.isEmpty()) {
            return TaxConfigResponseDTO.builder()
                    .statusCode(404)
                    .message("No tax slabs found.")
                    .data(Collections.emptyList())
                    .build();
        }

        List<TaxConfigDTO> taxSlabDTOs = taxConfigs.stream()
                .map(taxConfig -> new TaxConfigDTO(
                        taxConfig.getTaxConfigurationId(),
                        taxConfig.getLowerRange(),
                        taxConfig.getUpperRange(),
                        taxConfig.getTaxPercentage()
                ))
                .sorted(Comparator.comparing(TaxConfigDTO::getLowerRange))
                .collect(Collectors.toList());

        return TaxConfigResponseDTO.builder()
                .statusCode(200)
                .message("Success")
                .data(taxSlabDTOs)
                .build();
    }

    @Override
    public TaxConfigResponseDTO getTaxSlabById(TaxConfigDTO taxConfigDTO) {
        try {
            if (taxConfigDTO.getTaxConfigurationId() == null || taxConfigDTO.getTaxConfigurationId() <= 0) {

                return TaxConfigResponseDTO.builder()
                        .statusCode(400)
                        .message("Invalid or missing tax configuration ID. It must be a positive integer.")
                        .data(null)
                        .build();
            }
            Optional<TaxConfig> taxConfigOptional = taxConfigRepo.findByTaxConfigurationId(taxConfigDTO.getTaxConfigurationId());
            if (taxConfigOptional.isEmpty()) {

                return TaxConfigResponseDTO.builder()
                        .statusCode(404)
                        .message("Tax slab not found with id: " + taxConfigDTO.getTaxConfigurationId())
                        .data(null)
                        .build();
            }

            TaxConfig taxConfig= taxConfigOptional.get();
            return TaxConfigResponseDTO.builder()
                    .statusCode(200)
                    .message("Success")
                    .data(new TaxConfigDTO(
                            taxConfig.getTaxConfigurationId(),
                            taxConfig.getLowerRange(),
                            taxConfig.getUpperRange(),
                            taxConfig.getTaxPercentage()
                    ))
                    .build();

        } catch (Exception e) {

            return TaxConfigResponseDTO.builder()
                    .statusCode(500)
                    .message("Error retrieving tax slab: " + e.getMessage())
                    .data(null)
                    .build();
        }

    }


    @Override
    @Transactional
    public TaxConfigResponseDTO updateTaxSlab(TaxConfigDTO taxConfigDTO) {
        try {
            if (taxConfigDTO == null) {
                return TaxConfigResponseDTO.builder()
                        .statusCode(400)
                        .message("Request body is empty.")
                        .build();
            }
            if (taxConfigDTO.getTaxConfigurationId() == null || taxConfigDTO.getTaxConfigurationId() <= 0) {
                return TaxConfigResponseDTO.builder()
                        .statusCode(400)
                        .message("Invalid or missing tax configuration ID. It must be a positive integer.")
                        .build();
            }
            if (taxConfigDTO.getTaxPercentage() == null || taxConfigDTO.getTaxPercentage() < 0 || taxConfigDTO.getTaxPercentage() > 100) {
                return TaxConfigResponseDTO.builder()
                        .statusCode(400)
                        .message("Invalid or missing tax slab percentage. It must be a positive integer between 0 and 100.")
                        .build();
            }
            if (taxConfigDTO.getLowerRange() >= taxConfigDTO.getUpperRange()) {
                return TaxConfigResponseDTO.builder()
                        .statusCode(400)
                        .message("Invalid range: Lower range must be less than upper range.")
                        .build();
            }

            Optional<TaxConfig> existingTaxConfigOptional = taxConfigRepo.findById(taxConfigDTO.getTaxConfigurationId());
            if (existingTaxConfigOptional.isEmpty()) {
                return TaxConfigResponseDTO.builder()
                        .statusCode(404)
                        .message("Tax slab not found with id: " + taxConfigDTO.getTaxConfigurationId())
                        .build();
            }
            TaxConfig existingTaxConfig = existingTaxConfigOptional.get();


            boolean overlapFound = taxConfigRepo.findAll().stream()
                    .filter(taxConfig -> !taxConfig.getTaxConfigurationId().equals(taxConfigDTO.getTaxConfigurationId()))
                    .anyMatch(taxConfig ->
                            taxConfigDTO.getLowerRange() < taxConfig.getUpperRange() && taxConfigDTO.getUpperRange() > taxConfig.getLowerRange()
                    );

            if (overlapFound) {
                return TaxConfigResponseDTO.builder()
                        .statusCode(400)
                        .message("Tax slab range overlaps with an existing range.")
                        .build();
            }
            existingTaxConfig.setLowerRange(taxConfigDTO.getLowerRange());
            existingTaxConfig.setUpperRange(taxConfigDTO.getUpperRange());
            existingTaxConfig.setTaxPercentage(taxConfigDTO.getTaxPercentage());
            existingTaxConfig.setDateUpdated(LocalDateTime.now());
            taxConfigRepo.save(existingTaxConfig);

            return TaxConfigResponseDTO.builder()
                    .statusCode(200)
                    .message("Tax slab updated successfully")

                    .taxPercentage(existingTaxConfig.getTaxPercentage())
                    .lowerRange(existingTaxConfig.getLowerRange())
                    .upperRange(existingTaxConfig.getUpperRange())
                    .build();

        } catch (DataAccessException e) {
            return TaxConfigResponseDTO.builder()
                    .statusCode(500)
                    .message("Database error while updating tax slab: " + e.getMessage())
                    .build();
        } catch (IllegalArgumentException e) {
            return TaxConfigResponseDTO.builder()
                    .statusCode(400)
                    .message("Invalid argument provided: " + e.getMessage())
                    .build();
        } catch (RuntimeException e) {
            return TaxConfigResponseDTO.builder()
                    .statusCode(500)
                    .message("Unexpected error occurred: " + e.getMessage())
                    .build();
        }
    }





}
