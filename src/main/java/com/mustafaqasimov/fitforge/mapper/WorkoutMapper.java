package com.mustafaqasimov.fitforge.mapper;

import com.mustafaqasimov.fitforge.dto.response.PersonalRecordResponse;
import com.mustafaqasimov.fitforge.dto.response.WorkoutSessionResponse;
import com.mustafaqasimov.fitforge.entity.entities.PersonalRecord;
import com.mustafaqasimov.fitforge.entity.entities.SessionExercise;
import com.mustafaqasimov.fitforge.entity.entities.WorkoutSession;
import com.mustafaqasimov.fitforge.entity.entities.WorkoutSet;
import com.mustafaqasimov.fitforge.enums.SessionStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WorkoutMapper {

    @Mapping(target = "routineId", source = "routine.id")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusToLower")
    WorkoutSessionResponse toSessionResponse(WorkoutSession session);

    @Mapping(target = "exerciseId", source = "exercise.id")
    @Mapping(target = "exerciseName", source = "exercise.name")
    @Mapping(target = "muscleGroup", source = "exercise.muscleGroup")
    @Mapping(target = "equipment", source = "exercise.equipment")
    WorkoutSessionResponse.SessionExerciseDto toSessionExerciseDto(SessionExercise sessionExercise);

    WorkoutSessionResponse.WorkoutSetDto toSetDto(WorkoutSet workoutSet);

    @Mapping(target = "exerciseId", source = "exercise.id")
    @Mapping(target = "exerciseName", source = "exercise.name")
    @Mapping(target = "muscleGroup", source = "exercise.muscleGroup")
    PersonalRecordResponse toPersonalRecordResponse(PersonalRecord record);

    List<PersonalRecordResponse> toPersonalRecordResponses(List<PersonalRecord> records);

    @Named("statusToLower")
    default String statusToLower(SessionStatus status) {
        return status != null ? status.name().toLowerCase() : null;
    }
}
