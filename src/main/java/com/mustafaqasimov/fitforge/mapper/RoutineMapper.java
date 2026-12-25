package com.mustafaqasimov.fitforge.mapper;

import com.mustafaqasimov.fitforge.dto.response.ExerciseListResponse;
import com.mustafaqasimov.fitforge.dto.response.RoutineResponse;
import com.mustafaqasimov.fitforge.entity.entities.Exercise;
import com.mustafaqasimov.fitforge.entity.entities.Routine;
import com.mustafaqasimov.fitforge.entity.entities.RoutineExercise;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoutineMapper {

    ExerciseListResponse.ExerciseItem toExerciseItem(Exercise exercise);

    List<ExerciseListResponse.ExerciseItem> toExerciseItems(List<Exercise> exercises);

    RoutineResponse toRoutineResponse(Routine routine);

    @Mapping(target = "exerciseId", source = "exercise.id")
    @Mapping(target = "exerciseSlug", source = "exercise.slug")
    @Mapping(target = "exerciseName", source = "exercise.name")
    @Mapping(target = "muscleGroup", source = "exercise.muscleGroup")
    @Mapping(target = "equipment", source = "exercise.equipment")
    RoutineResponse.RoutineExerciseDetail toRoutineExerciseDetail(RoutineExercise routineExercise);
}
