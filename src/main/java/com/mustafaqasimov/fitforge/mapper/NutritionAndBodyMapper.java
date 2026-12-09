package com.mustafaqasimov.fitforge.mapper;

import com.mustafaqasimov.fitforge.dto.response.BodyWeightHistoryResponse;
import com.mustafaqasimov.fitforge.dto.response.DailyNutritionResponse;
import com.mustafaqasimov.fitforge.entity.entities.BodyWeightLog;
import com.mustafaqasimov.fitforge.entity.entities.DailyNutritionLog;
import com.mustafaqasimov.fitforge.entity.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface NutritionAndBodyMapper {

    BodyWeightHistoryResponse.BodyWeightEntry toBodyWeightEntry(BodyWeightLog log);

    List<BodyWeightHistoryResponse.BodyWeightEntry> toBodyWeightEntries(List<BodyWeightLog> logs);

    @Mapping(target = "date", source = "log.logDate")
    @Mapping(target = "calories", expression = "java((log.getProteinG() * 4) + (log.getCarbsG() * 4) + (log.getFatsG() * 9))")
    @Mapping(target = "targets", source = "user")
    DailyNutritionResponse toDailyNutritionResponse(DailyNutritionLog log, User user);
}
