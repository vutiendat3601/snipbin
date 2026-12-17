package vn.io.vutiendat3601.snipbin.model.request;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

public record CreatePasteRequest(
    @NotBlank(message = "Field 'body' must not be blank.") String body,
    @Range(
            min = 1_800,
            max = 31_622_400,
            message = "Field 'ttlSeconds' must be in range [1800, 31622400]")
        Integer ttlSeconds,
    @Length(min = 8, max = 32, message = "Field 'alias' must be in range [8, 32]") String alias) {}
