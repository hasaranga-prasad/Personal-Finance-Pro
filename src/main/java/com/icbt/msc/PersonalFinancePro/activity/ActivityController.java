package com.icbt.msc.PersonalFinancePro.activity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityService service;
    @PostMapping("/create-activity")
    public ResponseEntity<ActivityResponseDTO> register(@RequestBody ActivityDTO activityDTO) {
        ActivityResponseDTO response = service.createActivity(activityDTO);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
    @PutMapping("/update-activity")
    public  ResponseEntity<ActivityResponseDTO>update(@RequestBody ActivityDTO activityDTO){
        return ResponseEntity.ok(service.updateActivity(activityDTO));
    }
    @PostMapping("/delete-activity")
    public  ResponseEntity<ActivityResponseDTO>delete(@RequestBody ActivityDTO activityDTO){
        return ResponseEntity.ok(service.deleteActivity(activityDTO));
    }
    @PostMapping("/all-activity")
    public  ResponseEntity<ActivityResponseDTO>getAll(@RequestBody ActivityDTO activityDTO){
        ActivityResponseDTO response = service.getAllActivities( activityDTO);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
    @PostMapping("/get-activity")
    public  ResponseEntity<ActivityResponseDTO>getActivity(@RequestBody ActivityDTO activityDTO){
        return ResponseEntity.ok(service.getActivity(activityDTO));
    }
}
