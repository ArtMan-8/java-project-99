package hexlet.code.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import hexlet.code.dto.Task.TaskCreateDTO;
import hexlet.code.dto.Task.TaskFilterDTO;
import hexlet.code.dto.Task.TaskUpdateDTO;
import hexlet.code.util.TestDataFactory;
import hexlet.code.repository.TaskRepository;
import hexlet.code.service.TaskService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @BeforeEach
    void cleanup() {
        taskRepository.deleteAll();
    }

    @Test
    void shouldCreateAndGetTaskById() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Test Task");
        String createResponse = mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(createResponse)
                .isObject()
                .containsEntry("title", "Test Task")
                .containsEntry("content", "Test content")
                .containsEntry("status", "draft")
                .containsEntry("assignee_id", 1)
                .containsEntry("index", 1)
                .node("taskLabelIds").isArray().hasSize(2);

        Long taskId = objectMapper.readTree(createResponse).get("id").asLong();

        String getResponse = mockMvc.perform(get("/api/tasks/" + taskId)
                .with(jwt()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(getResponse)
                .isObject()
                .containsEntry("title", "Test Task")
                .containsEntry("content", "Test content")
                .containsEntry("status", "draft");
    }

    @Test
    void shouldGetAllTasks() throws Exception {
        var task1 = TestDataFactory.createValidTask("AllTasks #1");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task1)))
                .andExpect(status().isCreated());

        var task2 = TestDataFactory.createValidTask("AllTasks #2");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task2)))
                .andExpect(status().isCreated());

        var expected = taskService.getAllTasks(new TaskFilterDTO());

        String response = mockMvc.perform(get("/api/tasks")
                .with(jwt()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expectedJson = objectMapper.writeValueAsString(expected);
        assertThatJson(response).isEqualTo(expectedJson);
    }

    @Test
    void shouldUpdateTaskSuccessfully() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Test Task");
        String response = mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long taskId = objectMapper.readTree(response).get("id").asLong();

        TaskUpdateDTO updateTask = TestDataFactory.createValidTaskUpdate(
                "Updated Task", "Updated content", "to_review");

        String updateResponse = mockMvc.perform(put("/api/tasks/" + taskId)
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateTask)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(updateResponse)
                .isObject()
                .containsEntry("title", "Updated Task")
                .containsEntry("content", "Updated content")
                .containsEntry("status", "to_review")
                .node("taskLabelIds").isArray().hasSize(1);
    }

    @Test
    void shouldDeleteTaskSuccessfully() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Test Task");
        String response = mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long taskId = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/tasks/" + taskId)
                .with(jwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn400WhenCreatingTaskWithInvalidData() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Test Task");
        task.setTitle("");

        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenUpdatingTaskWithInvalidData() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Test Task");
        String createResponse = mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long taskId = objectMapper.readTree(createResponse).get("id").asLong();

        TaskUpdateDTO updateTask = TestDataFactory.createValidTaskUpdate(
                "Updated Task", "Updated content", "to_review");
        updateTask.setTitle(JsonNullable.of(""));

        mockMvc.perform(put("/api/tasks/" + taskId)
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateTask)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn401WhenAccessingWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isUnauthorized());

        TaskCreateDTO task = TestDataFactory.createValidTask("Test Task");
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isUnauthorized());

        TaskUpdateDTO updateTask = new TaskUpdateDTO();
        updateTask.setTitle(JsonNullable.of("Updated Task"));
        mockMvc.perform(put("/api/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateTask)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn404ForNonExistentTask() throws Exception {
        mockMvc.perform(get("/api/tasks/999")
                .with(jwt()))
                .andExpect(status().isNotFound());

        TaskUpdateDTO updateTask = new TaskUpdateDTO();
        updateTask.setTitle(JsonNullable.of("Updated Task"));

        mockMvc.perform(put("/api/tasks/999")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateTask)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateTaskWithLabels() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Task with Labels");
        task.setContent("Task description with labels");
        task.setTaskLabelIds(java.util.Set.of(1L, 2L, 3L));

        String response = mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(response)
                .isObject()
                .containsEntry("title", "Task with Labels")
                .containsEntry("content", "Task description with labels")
                .node("taskLabelIds").isArray().hasSize(3);

        assertThatJson(response)
                .node("taskLabelIds").isArray()
                .contains(1, 2, 3);
    }

    @Test
    void shouldUpdateTaskLabels() throws Exception {
        TaskCreateDTO task = TestDataFactory.createValidTask("Task for Label Update");
        task.setTaskLabelIds(java.util.Set.of(1L, 2L));

        String response = mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long taskId = objectMapper.readTree(response).get("id").asLong();

        TaskUpdateDTO updateTask = new TaskUpdateDTO();
        updateTask.setTaskLabelIds(JsonNullable.of(java.util.Set.of(2L, 3L, 4L)));

        String updateResponse = mockMvc.perform(put("/api/tasks/" + taskId)
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateTask)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(updateResponse)
                .isObject()
                .node("taskLabelIds").isArray().hasSize(3);

        assertThatJson(updateResponse)
                .node("taskLabelIds").isArray()
                .contains(2, 3, 4);
    }

    @Test
    void shouldFilterTasksByTitle() throws Exception {
        TaskCreateDTO task1 = TestDataFactory.createValidTask("Alpha Task");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task1)))
                .andExpect(status().isCreated());

        TaskCreateDTO task2 = TestDataFactory.createValidTask("Beta Task");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task2)))
                .andExpect(status().isCreated());

        String response = mockMvc.perform(get("/api/tasks?titleCont=Alpha")
                .with(jwt()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(response).isArray().hasSize(1);
        assertThatJson(response).node("[0].title").isString().isEqualTo("Alpha Task");
    }


    @Test
    void shouldFilterTasksByStatus() throws Exception {
        TaskCreateDTO task1 = TestDataFactory.createValidTask("Draft Task");
        task1.setStatus("draft");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task1)))
                .andExpect(status().isCreated());

        TaskCreateDTO task2 = TestDataFactory.createValidTask("Review Task");
        task2.setStatus("to_review");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task2)))
                .andExpect(status().isCreated());

        String response = mockMvc.perform(get("/api/tasks?status=draft")
                .with(jwt()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(response).isArray().hasSize(1);
        assertThatJson(response).node("[0].status").isString().isEqualTo("draft");
    }

    @Test
    void shouldFilterTasksByLabel() throws Exception {
        TaskCreateDTO task1 = TestDataFactory.createValidTask("Bug Task");
        task1.setTaskLabelIds(java.util.Set.of(1L));
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task1)))
                .andExpect(status().isCreated());

        TaskCreateDTO task2 = TestDataFactory.createValidTask("Feature Task");
        task2.setTaskLabelIds(java.util.Set.of(2L));
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task2)))
                .andExpect(status().isCreated());

        String response = mockMvc.perform(get("/api/tasks?labelId=1")
                .with(jwt()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(response).isArray().hasSize(1);
        assertThatJson(response).node("[0].title").isString().isEqualTo("Bug Task");
    }

    @Test
    void shouldFilterTasksByCombinedFilters() throws Exception {
        TaskCreateDTO task1 = TestDataFactory.createValidTask("Alpha Draft");
        task1.setStatus("draft");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task1)))
                .andExpect(status().isCreated());

        TaskCreateDTO task2 = TestDataFactory.createValidTask("Alpha Review");
        task2.setStatus("to_review");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task2)))
                .andExpect(status().isCreated());

        TaskCreateDTO task3 = TestDataFactory.createValidTask("Beta Draft");
        task3.setStatus("draft");
        mockMvc.perform(post("/api/tasks")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task3)))
                .andExpect(status().isCreated());

        String response = mockMvc.perform(get("/api/tasks?titleCont=Alpha&status=draft")
                .with(jwt()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThatJson(response).isArray().hasSize(1);
        assertThatJson(response).node("[0].title").isString().isEqualTo("Alpha Draft");
        assertThatJson(response).node("[0].status").isString().isEqualTo("draft");
    }
}
