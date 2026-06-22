package com.icbt.msc.PersonalFinancePro.activity;

public interface ActivityService {
    public ActivityResponseDTO createActivity(ActivityDTO activityDTO);
    public ActivityResponseDTO updateActivity(ActivityDTO activityDTO);
    public ActivityResponseDTO deleteActivity(ActivityDTO activityDTO);
    public ActivityResponseDTO getActivity(ActivityDTO activityDTO);
    public ActivityResponseDTO getAllActivities(ActivityDTO activityDTO);
}
