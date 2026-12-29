package com.expert.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.expert.admin.entity.VotingSessionRound;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface VotingSessionRoundMapper extends BaseMapper<VotingSessionRound> {
    
    VotingSessionRound findBySessionGuidAndRoundNumber(@Param("sessionGuid") String sessionGuid, @Param("roundNumber") Integer roundNumber);
    
    List<VotingSessionRound> findBySessionGuid(@Param("sessionGuid") String sessionGuid);
}
