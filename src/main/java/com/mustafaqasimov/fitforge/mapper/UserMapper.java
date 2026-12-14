package com.mustafaqasimov.fitforge.mapper;

import com.mustafaqasimov.fitforge.dto.response.UserProfileResponse;
import com.mustafaqasimov.fitforge.dto.response.UserResponse;
import com.mustafaqasimov.fitforge.entity.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toUserResponse(User user);

    @Mapping(target = "name", source = "userName")
    @Mapping(target = "dailyTargets", source = ".")
    UserProfileResponse toProfileResponse(User user);

    @Mapping(target = "calories", source = "targetCalories")
    @Mapping(target = "proteinG", source = "targetProteinG")
    @Mapping(target = "carbsG", source = "targetCarbsG")
    @Mapping(target = "fatsG", source = "targetFatsG")
    @Mapping(target = "waterMl", source = "targetWaterMl")
    UserProfileResponse.DailyTargets toDailyTargets(User user);
}
