package hexlet.code.mapper;

import hexlet.code.dto.Task.TaskCreateDTO;
import hexlet.code.dto.Task.TaskResponseDTO;
import hexlet.code.dto.Task.TaskUpdateDTO;
import hexlet.code.exception.ResourceNotFoundException;
import hexlet.code.model.Label;
import hexlet.code.model.Task;
import hexlet.code.model.TaskStatus;
import hexlet.code.model.User;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskStatusRepository;
import hexlet.code.repository.UserRepository;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class TaskMapper {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskStatusRepository taskStatusRepository;

    @Autowired
    private LabelRepository labelRepository;

    @Mapping(source = "taskStatus.slug", target = "status")
    @Mapping(source = "assignee.id", target = "assigneeId")
    @Mapping(source = "labels", target = "taskLabelIds", qualifiedByName = "labelsToIds")
    public abstract TaskResponseDTO toResponseDTO(Task task);

    public abstract List<TaskResponseDTO> toResponseDTOList(List<Task> tasks);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "taskStatus", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "labels", ignore = true)
    public abstract Task toEntity(TaskCreateDTO taskCreateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "taskStatus", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "labels", ignore = true)
    public abstract void updateEntity(TaskUpdateDTO taskUpdateDTO, @MappingTarget Task task);

    @AfterMapping
    protected void afterCreate(TaskCreateDTO dto, @MappingTarget Task task) {
        Long assigneeId = dto.getAssigneeId();
        if (assigneeId != null) {
            User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + assigneeId));
            task.setAssignee(assignee);
        }

        String statusSlug = dto.getStatus();
        if (statusSlug != null) {
            TaskStatus status = taskStatusRepository.findBySlug(statusSlug)
                .orElseThrow(() -> new ResourceNotFoundException("TaskStatus not found with slug: " + statusSlug));
            task.setTaskStatus(status);
        }

        Set<Long> labelIds = dto.getTaskLabelIds();
        if (labelIds != null) {
            task.setLabels(resolveLabels(labelIds));
        }
    }

    @AfterMapping
    protected void afterUpdate(TaskUpdateDTO dto, @MappingTarget Task task) {
        Long assigneeId = dto.getAssigneeId();
        if (assigneeId != null) {
            User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + assigneeId));
            task.setAssignee(assignee);
        }

        String statusSlug = dto.getStatus();
        if (statusSlug != null) {
            TaskStatus status = taskStatusRepository.findBySlug(statusSlug)
                .orElseThrow(() -> new ResourceNotFoundException("TaskStatus not found with slug: " + statusSlug));
            task.setTaskStatus(status);
        }

        Set<Long> labelIds = dto.getTaskLabelIds();
        if (labelIds != null) {
            task.setLabels(resolveLabels(labelIds));
        }
    }

    private HashSet<Label> resolveLabels(Set<Long> labelIds) {
        if (labelIds == null || labelIds.isEmpty()) {
            return new HashSet<Label>();
        }
        return new HashSet<Label>(labelRepository.findByIdIn(labelIds));
    }

    @Named("labelsToIds")
    protected Set<Long> labelsToIds(Set<Label> labels) {
        if (labels == null) {
            return null;
        }

        return labels.stream()
            .map(Label::getId)
            .collect(Collectors.toSet());
    }
}
