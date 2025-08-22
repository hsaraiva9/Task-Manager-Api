package com.techchallenge.Barricade.repo;

import com.techchallenge.Barricade.model.Task;
import com.techchallenge.Barricade.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    List<Task> findAllByUser_Id(UUID userId);
    Page<Task> findAllByUser_Id(UUID userId, Pageable pageable);
    Page<Task> findAllByUser_IdAndStatus(UUID userId, TaskStatus status, Pageable pageable);
    Optional<Task> findByIdAndUser_Id(UUID taskId, UUID userId);
    Page<Task> findAllByStatus(TaskStatus status, Pageable pageable);
}
