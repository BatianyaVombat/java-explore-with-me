package ru.practicum.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NewCategoryRequest {
    @NotBlank(message = "Название категории не может быть пустым")
    @Size(max = 50)
    private String name;
}
