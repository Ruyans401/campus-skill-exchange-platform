package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.notification.NotificationResponse;
import com.skillexchange.backend.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificationMapper {

    NotificationResponse toResponse(Notification notification);
}
