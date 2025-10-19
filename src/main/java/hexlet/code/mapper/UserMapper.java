package hexlet.code.mapper;

import hexlet.code.dto.User.UserCreateDTO;
import hexlet.code.dto.User.UserResponseDTO;
import hexlet.code.dto.User.UserUpdateDTO;
import hexlet.code.model.User;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Mapper(
    uses = {JsonNullableMapper.class, ReferenceMapper.class},
    componentModel = MappingConstants.ComponentModel.SPRING,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public abstract class UserMapper {

    @Autowired
    private PasswordEncoder passwordEncoder;

    public abstract UserResponseDTO toResponseDTO(User user);

    public abstract List<UserResponseDTO> toResponseDTOList(List<User> users);

    public abstract User toEntity(UserCreateDTO userCreateDTO);

    public abstract void updateEntity(UserUpdateDTO userUpdateDTO, @MappingTarget User user);

    @AfterMapping
    protected void afterCreate(UserCreateDTO dto, @MappingTarget User user) {
        if (dto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
    }

    @AfterMapping
    protected void afterUpdate(UserUpdateDTO dto, @MappingTarget User user) {
        if (dto.getPassword() != null && dto.getPassword().isPresent()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword().get()));
        }
    }
}
