package hexlet.code.dto.Task;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.openapitools.jackson.nullable.JsonNullable;

import java.util.Set;

@Data
public class TaskUpdateDTO {
    private JsonNullable<Integer> index;

    @JsonProperty("assignee_id")
    private JsonNullable<Long> assigneeId;

    @Size(min = 1)
    private JsonNullable<String> title;

    private JsonNullable<String> content;

    @Size(min = 1)
    private JsonNullable<String> status;

    private JsonNullable<Set<Long>> taskLabelIds;
}
