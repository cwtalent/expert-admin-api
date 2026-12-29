package com.expert.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.expert.admin.entity.VotingSessionRoundProject;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface VotingSessionRoundProjectMapper extends BaseMapper<VotingSessionRoundProject> {
    
    List<VotingSessionRoundProject> findByRoundId(@Param("roundId") Integer roundId);
}
