package com.example.TaskManagementSys.repository;
import com.example.TaskManagementSys.model.Task;
import com.example.TaskManagementSys.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>{
    List<Task> findByStatus(TaskStatus status);

    List<Task> findByUserId(Long userId);

    List<Task> findByUserIdAndStatus(Long userId, TaskStatus status);

    boolean existsByUserId(Long userId);

    @Query("""
            select t from Task t
            where (:status is null or t.status = :status)
              and (:userId is null or t.user.id = :userId)
              and (:afterId is null or t.id < :afterId)
            order by t.id desc
            """)
    List<Task> findPage(
            @Param("status") TaskStatus status,
            @Param("userId") Long userId,
            @Param("afterId") Long afterId,
            Pageable pageable);
}
