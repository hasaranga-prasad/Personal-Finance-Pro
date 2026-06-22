package com.icbt.msc.PersonalFinancePro.taxConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class TaxConfigController {
    @Autowired
    private TaxConfigService taxConfigService;

    @GetMapping("/tax-slabs")
    public ResponseEntity<TaxConfigResponseDTO> getAllTaxSlabs() {
        TaxConfigResponseDTO response = taxConfigService.getAllTaxSlabs();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/get-tax-slab")
    public ResponseEntity<TaxConfigResponseDTO>getActivity(@RequestBody TaxConfigDTO taxConfigDTO){
        TaxConfigResponseDTO response =taxConfigService.getTaxSlabById(taxConfigDTO);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
    @PutMapping("/update-tax-slab")
    public ResponseEntity<TaxConfigResponseDTO> updateTaxSlab(@RequestBody TaxConfigDTO taxConfigDTO) {
        TaxConfigResponseDTO response = taxConfigService.updateTaxSlab(taxConfigDTO);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
