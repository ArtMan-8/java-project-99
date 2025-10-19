package hexlet.code.dto.User;

import org.openapitools.jackson.nullable.JsonNullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateDTO {
    @Email
    private JsonNullable<String> email;

    @Size(min = 1)
    private JsonNullable<String> firstName;

    @Size(min = 1)
    private JsonNullable<String> lastName;

    @Size(min = 3)
    private JsonNullable<String> password;
}
