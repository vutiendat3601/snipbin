package vn.io.vutiendat3601.snipbin.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record CreatePasteRequest(
    @NotBlank(message = "Field 'body' must not be blank.") String body,
    @Min(value = 1800, message = "Field 'ttlSeconds' must be bigger than 1800") Integer ttlSeconds,
    @Length(min = 8, max = 32, message = "Field 'alias' must be in range [8, 32]") String alias) {}
