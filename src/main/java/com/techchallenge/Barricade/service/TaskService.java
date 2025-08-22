package com.techchallenge.Barricade.service;


import com.techchallenge.Barricade.dto.TaskDto;
import com.techchallenge.Barricade.model.Task;
import com.techchallenge.Barricade.model.TaskStatus;
import com.techchallenge.Barricade.exceptions.ApiValidationException;
import com.techchallenge.Barricade.repo.TaskRepository;
import com.techchallenge.Barricade.repo.UserRepository;
import com.techchallenge.Barricade.springbootsecurity.UserUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {
    private final TaskRepository tasksRepo;
    private final UserRepository userRepo;

    private final UserUtils userUtils;

    public TaskService(TaskRepository tasksRepo, UserService userService, UserRepository userRepo, UserUtils userUtils) {
        this.tasksRepo = tasksRepo;
        this.userRepo = userRepo;
        this.userUtils = userUtils;
    }

    @Transactional(readOnly = true)
    public Task get(UUID taskId) {
        return tasksRepo.findByIdAndUser_Id(taskId, userUtils.getAuthUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    @Transactional(readOnly = true)
    public List<Task> listByUser(UUID userId) {
        if (!userRepo.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return tasksRepo.findAllByUser_Id(userId);
    }

    @Transactional(readOnly = true)
    public List<Task> listMyTasks() {
        return tasksRepo.findAllByUser_Id(userUtils.getAuthUser().getId());
    }

    @Transactional
    public void delete(UUID taskId) {
        Task task = tasksRepo.findByIdAndUser_Id(taskId, userUtils.getAuthUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        tasksRepo.delete(task);
    }

    @Transactional
    public Task updateTask(UUID taskId, TaskDto body) {
        Task task = tasksRepo.findByIdAndUser_Id(taskId, userUtils.getAuthUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        if(body.getTitle() != null){
            if(body.getTitle().length() > 140){
                throw new ApiValidationException("title", "Title must be 1–140 characters");
            }
            task.setTitle(body.getTitle());
        }
        if(body.getDescription() != null){
            task.setDescription(body.getDescription());
        }

        if (body.getStatus() != null && !task.getStatus().equals(body.getStatus())) {
            final TaskStatus current = task.getStatus();
            final TaskStatus desired = body.getStatus();

            if (!isAllowedTransition(current, desired)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status transition: " + current + " → " + desired);
            }
            task.setStatus(desired);
        }

        return tasksRepo.save(task);
    }

    @Transactional
    public Task createTask(TaskDto body) {
        String title = body.getTitle() == null ? "" : body.getTitle().trim();
        if (title.isEmpty() || title.length() > 140) {
            throw new ApiValidationException("title", "Title must be 1–140 characters");
        }

        Task task = new Task();
        task.setUser(userUtils.currentUser());
        task.setTitle(title);
        task.setDescription(body.getDescription());
        task.setStatus(TaskStatus.TODO);

        return tasksRepo.save(task);
    }

    //NO AUTH
    @Transactional(readOnly = true)
    public Page<Task> publicSearch(UUID userId, TaskStatus status, Pageable pageable) {
        if (userId == null) {
            return (status == null) ? tasksRepo.findAll(pageable) : tasksRepo.findAllByStatus(status, pageable);
        }

        if (!userRepo.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        if (status == null) {
            return tasksRepo.findAllByUser_Id(userId, pageable);
        }

        return tasksRepo.findAllByUser_IdAndStatus(userId, status, pageable);
    }

    private boolean isAllowedTransition(TaskStatus from, TaskStatus to) {
        return (from == TaskStatus.TODO && to == TaskStatus.IN_PROGRESS)
                || (from == TaskStatus.IN_PROGRESS && to == TaskStatus.DONE);
    }
}