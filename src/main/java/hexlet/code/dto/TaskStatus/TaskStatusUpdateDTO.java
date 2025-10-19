package hexlet.code.dto.TaskStatus;

import org.openapitools.jackson.nullable.JsonNullable;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TaskStatusUpdateDTO {
    @Size(min = 1)
    private JsonNullable<String> name;

    @Size(min = 1)
    private JsonNullable<String> slug;
}
