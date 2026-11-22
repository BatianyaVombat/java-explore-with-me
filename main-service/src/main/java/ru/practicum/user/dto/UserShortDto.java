package ru.practicum.user.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Builder
@Getter
@Setter
public class UserShortDto {
    private Long id;
    private String name;
}
