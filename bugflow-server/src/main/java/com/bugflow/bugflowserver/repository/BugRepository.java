package com.bugflow.bugflowserver.repository;//操作数据库
import java.util.List;//bug查询
import com.bugflow.bugflowserver.entity.Bug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;//分页查询Bug（带状态筛选）
import org.springframework.data.domain.Pageable;//分页查询Bug（带状态筛选）
import com.bugflow.bugflowserver.entity.BugStatus;

public interface BugRepository extends JpaRepository<Bug, Long> {
    List<Bug> findByStatus(BugStatus status);
    List<Bug> findByPriority(String priority);
    List<Bug> findByTitleContaining(String keyword);

    Page<Bug> findByStatus( BugStatus status, Pageable pageable);
}