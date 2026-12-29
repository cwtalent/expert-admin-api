package com.expert.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@TableName("voting_session_rounds")
@Data
public class VotingSessionRound {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("session_guid")
    private String sessionGuid;
    
    @TableField("round_number")
    private Integer roundNumber;
    
    @TableField("award_level")
    private String awardLevel;
    
    @TableField("status")
    private String status = "active";
    
    @TableField("started_at")
    private LocalDateTime startedAt;
    
    @TableField("ended_at")
    private LocalDateTime endedAt;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
