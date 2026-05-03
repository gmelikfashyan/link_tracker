package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.api")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class ApiProperties {
    @Positive
    private int fixedRate;

    @PositiveOrZero
    private int pageSize;

    @PositiveOrZero
    private int startPage;

    @NotEmpty
    private String githubPrefix;

    @NotEmpty
    private String stackoverflowPrefix;
}
