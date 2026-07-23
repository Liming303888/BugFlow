package com.bugflow.bugflowserver.controller;

import com.bugflow.bugflowserver.common.Result;
import com.bugflow.bugflowserver.entity.Bug;
import com.bugflow.bugflowserver.entity.BugStatus;
import com.bugflow.bugflowserver.service.BugService;
import com.bugflow.bugflowserver.utils.JwtUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bugs")
public class BugController {

    private final BugService bugService;

    private final JwtUtil jwtUtil;

    public BugController(
            BugService bugService,
            JwtUtil jwtUtil
    ){

        this.bugService = bugService;

        this.jwtUtil = jwtUtil;

    }

    // 查询全部Bug
    @GetMapping
    public Result<List<Bug>> getBugs(){

        return Result.success(
                bugService.findAll()
        );

    }

    // 新增Bug
    @PostMapping("/add")
    public Result<Bug> addBug(

            @RequestParam Long userId,

            @RequestHeader("token") String token,

            @RequestBody Bug bug

    ){

        // 获取角色
        String role =
                jwtUtil.getRole(token);

        // 权限判断
        if(
                !role.equals("测试人员")
                        &&
                        !role.equals("管理员")
        ){

            return Result.error(
                    "没有权限"
            );

        }

        // 设置创建人
        bug.setCreatorId(userId);

        return Result.success(
                bugService.save(bug)
        );

    }

    // 根据状态查询
    @GetMapping("/status/{status}")
    public List<Bug> getBugByStatus(

            @PathVariable BugStatus status

    ){

        return bugService.findByStatus(status);

    }

    // 分页查询
    @GetMapping("/page")
    public Page<Bug> getPage(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "5") int size

    ){

        return bugService.findPage(page,size);

    }

    // 根据状态分页查询
    @GetMapping("/page/status")
    public Page<Bug> getPageByStatus(

            @RequestParam String status,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "5") int size

    ){

        return bugService.findPageByStatus(
                status,
                page,
                size
        );

    }

    // 根据优先级查询
    @GetMapping("/priority/{priority}")
    public List<Bug> getBugByPriority(

            @PathVariable String priority

    ){

        return bugService.findByPriority(priority);

    }

    // 标题搜索
    @GetMapping("/search")
    public List<Bug> searchBug(

            @RequestParam String keyword

    ){

        return bugService.searchByTitle(keyword);

    }

    // 根据ID查询
    @GetMapping("/{id}")
    public Result<Bug> getBugById(

            @PathVariable Long id

    ){

        return Result.success(
                bugService.findById(id)
        );

    }

    // 修改Bug
    @PutMapping("/{id}")
    public Result<Bug> updateBug(

            @PathVariable Long id,

            @RequestHeader("token") String token,

            @RequestBody Bug bug

    ){

        String role =
                jwtUtil.getRole(token);

        if(
                !role.equals("开发人员")
                        &&
                        !role.equals("管理员")
        ){

            return Result.error(
                    "没有权限"
            );

        }

        return Result.success(
                bugService.update(id,bug)
        );

    }

    // 修改Bug状态
    @PutMapping("/status/{id}")
    public Result<Bug> updateStatus(

            @PathVariable Long id,

            @RequestHeader("token") String token,

            @RequestParam BugStatus status

    ){

        String role =
                jwtUtil.getRole(token);

        Bug currentBug = bugService.findById(id);

        if(!isStatusTransitionAllowed(
                role,
                currentBug.getStatus(),
                status
        )){

            return Result.error("没有权限");

        }

        Bug bug =
                bugService.updateStatus(
                        id,
                        status
                );

        if(bug == null){

            return Result.error(
                    "状态流转错误"
            );

        }

        return Result.success(
                bug
        );

    }

    private boolean isStatusTransitionAllowed(
            String role,
            BugStatus oldStatus,
            BugStatus newStatus
    ){

        if(role.equals("管理员")){

            return true;

        }

        if(role.equals("开发人员")){

            return (oldStatus == BugStatus.待处理
                            && newStatus == BugStatus.处理中)
                    || (oldStatus == BugStatus.处理中
                            && newStatus == BugStatus.已解决)
                    || (oldStatus == BugStatus.重新打开
                            && newStatus == BugStatus.处理中);

        }

        if(role.equals("测试人员")){

            return (oldStatus == BugStatus.已解决
                            && newStatus == BugStatus.关闭)
                    || (oldStatus == BugStatus.已解决
                            && newStatus == BugStatus.重新打开);

        }

        return false;

    }

    // 删除Bug
    @DeleteMapping("/{id}")
    public Result<String> deleteBug(

            @PathVariable Long id,

            @RequestHeader("token") String token

    ){

        String role =
                jwtUtil.getRole(token);

        if(
                !role.equals("管理员")
        ){

            return Result.error(
                    "没有权限"
            );

        }

        bugService.delete(id);

        return Result.success(
                "删除成功"
        );

    }

}