package com.example.TaskManagementSys.repository;
import com.example.TaskManagementSys.model.Task;
import com.example.TaskManagementSys.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>{
    List<Task> findByStatus(TaskStatus status);

    List<Task> findByUserId(Long userId);

    List<Task> findByUserIdAndStatus(Long userId, TaskStatus status);

    boolean existsByUserId(Long userId);
}
