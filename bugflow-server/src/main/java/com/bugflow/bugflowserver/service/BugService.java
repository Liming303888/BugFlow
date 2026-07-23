package com.bugflow.bugflowserver.service;

import com.bugflow.bugflowserver.entity.Bug;
import com.bugflow.bugflowserver.repository.BugRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.bugflow.bugflowserver.repository.UserRepository;
import com.bugflow.bugflowserver.entity.User;
import com.bugflow.bugflowserver.entity.BugStatus;
import java.util.List;//查询所有bug要求导入
import com.bugflow.bugflowserver.exception.BusinessException;
import com.bugflow.bugflowserver.exception.NotFoundException;

@Service
public class BugService {
    private final BugRepository bugRepository;
    private final UserRepository userRepository;

    public BugService(
            BugRepository bugRepository,
            UserRepository userRepository) {

        this.bugRepository = bugRepository;
        this.userRepository = userRepository;

    }

    // 添加Bug
    public Bug save(Bug bug){

        // 创建人
        if(bug.getCreatorId()!=null){

            User creator = userRepository
                    .findById(bug.getCreatorId())
                    .orElse(null);

            if(creator!=null){

                bug.setCreator(creator.getUsername());

            }

        }

        // 处理人
        if(bug.getHandlerId()!=null){

            User handler = userRepository
                    .findById(bug.getHandlerId())
                    .orElse(null);

            if(handler!=null){

                bug.setHandler(handler.getUsername());

            }

        }

        return bugRepository.save(bug);

    }
    // 查询全部Bug
    public List<Bug> findAll(){

        return bugRepository.findAll();

    }

    // 根据状态查询Bug
    public List<Bug> findByStatus(BugStatus status){

        return bugRepository.findByStatus(status);

    }
    // 分页查询Bug
    public Page<Bug> findPage(int page, int size){

        Pageable pageable = PageRequest.of(page, size);

        return bugRepository.findAll(pageable);

    }
    // 根据状态分页查询Bug
    public Page<Bug> findPageByStatus(
            String status,
            int page,
            int size
    ){

        Pageable pageable = PageRequest.of(page,size);

        BugStatus bugStatus = BugStatus.valueOf(status);

        return bugRepository.findByStatus(
                bugStatus,
                pageable
        );
    }
    // 根据优先级查询Bug
    public List<Bug> findByPriority(String priority){

        return bugRepository.findByPriority(priority);

    }
    // 根据标题搜索Bug
    public List<Bug> searchByTitle(String keyword){

        return bugRepository.findByTitleContaining(keyword);

    }
    // 根据id查询Bug
    public Bug findById(Long id){

        return bugRepository.findById(id)
                .orElseThrow(
                        () -> new NotFoundException("Bug不存在")
                );

    }
    // 修改Bug
    public Bug update(Long id, Bug bug){

        Bug oldBug = bugRepository.findById(id).orElse(null);

        if(oldBug != null){

            oldBug.setTitle(bug.getTitle());
            oldBug.setDescription(bug.getDescription());
            oldBug.setPriority(bug.getPriority());
            oldBug.setStatus(bug.getStatus());
            oldBug.setCreator(bug.getCreator());
            oldBug.setHandler(bug.getHandler());
            oldBug.setType(bug.getType());

            return bugRepository.save(oldBug);
        }

        return null;
    }

    // 修改Bug状态
    public Bug updateStatus(Long id, BugStatus status){

        Bug bug = bugRepository.findById(id)
                .orElse(null);

        if(bug != null){

            BugStatus oldStatus = bug.getStatus();

            // 状态流转判断
            if(!canChangeStatus(oldStatus,status)){

                throw new BusinessException(
                        "状态流转错误"
                );

            }

            bug.setStatus(status);

            return bugRepository.save(bug);

        }

        return null;
    }

    private boolean canChangeStatus(
            BugStatus oldStatus,
            BugStatus newStatus
    ){

        if(oldStatus == null){
            return true;
        }

        switch(oldStatus){

            case 待处理:

                return newStatus == BugStatus.处理中;

            case 处理中:

                return newStatus == BugStatus.已解决;

            case 已解决:

                return newStatus == BugStatus.关闭
                        || newStatus == BugStatus.重新打开;

            case 关闭:

                return false;

            case 重新打开:

                return newStatus == BugStatus.处理中;

            default:

                return false;

        }

    }
    // 删除Bug
    public void delete(Long id){

        Bug bug = bugRepository.findById(id)
                .orElseThrow(
                        () -> new NotFoundException("Bug不存在")
                );

        bugRepository.delete(bug);

    }
}