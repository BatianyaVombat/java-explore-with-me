package ru.practicum.event.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class LocationDto {
    @NotNull
    private Float lat; // Широта

    @NotNull
    private Float lon; // Долгота

}
