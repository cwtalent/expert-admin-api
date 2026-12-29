package com.expert.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@TableName("voting_session_round_projects")
@Data
public class VotingSessionRoundProject {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("round_id")
    private Integer roundId;
    
    @TableField("project_id")
    private Integer projectId;
    
    @TableField("sort_order")
    private Integer sortOrder = 0;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
}
