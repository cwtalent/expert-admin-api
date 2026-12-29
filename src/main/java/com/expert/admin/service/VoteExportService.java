package com.expert.admin.service;

import com.expert.admin.entity.Project;
import com.expert.admin.entity.ProjectType;
import com.expert.admin.entity.Vote;
import com.expert.admin.entity.VotingSession;
import com.expert.admin.entity.VotingSessionRound;
import com.expert.admin.entity.VotingSessionRoundProject;
import com.expert.admin.mapper.ProjectMapper;
import com.expert.admin.mapper.ProjectTypeMapper;
import com.expert.admin.mapper.VoteMapper;
import com.expert.admin.mapper.VotingSessionMapper;
import com.expert.admin.mapper.VotingSessionRoundMapper;
import com.expert.admin.mapper.VotingSessionRoundProjectMapper;
import com.expert.admin.util.ExcelUtil;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Transactional
public class VoteExportService {

    @Autowired
    private VotingSessionMapper sessionMapper;
    
    @Autowired
    private ProjectTypeMapper projectTypeMapper;
    
    @Autowired
    private VoteMapper voteMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private VotingSessionRoundMapper roundMapper;
    
    @Autowired
    private VotingSessionRoundProjectMapper roundProjectMapper;

    /**
     * 导出所有专家的投票情况
     * @param sessionGuid 投票会话GUID
     * @return ZIP文件，包含所有专家的Excel文件
     */
    public Resource exportExpertVotes(String sessionGuid) throws IOException {
        // 1. 查询会话信息
        VotingSession session = sessionMapper.findBySessionGuid(sessionGuid);
        if (session == null) {
            throw new RuntimeException("投票会话不存在: " + sessionGuid);
        }

        // 2. 查询项目类型信息
        ProjectType projectType = projectTypeMapper.selectById(session.getProjectTypeId());
        if (projectType == null) {
            throw new RuntimeException("项目类型不存在: " + session.getProjectTypeId());
        }

        // 3. 获取所有参与投票的专家ID
        List<Vote> allVotesInSession = voteMapper.findBySessionGuid(sessionGuid);
        Set<Integer> distinctExpertIds = allVotesInSession.stream()
                .map(Vote::getExpertId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (distinctExpertIds.isEmpty()) {
            throw new RuntimeException("该会话没有专家参与投票");
        }

        // 4. 获取所有项目信息
        List<Project> allProjects = projectMapper.findByProjectTypeId(projectType.getId());
        Map<Integer, Project> projectMap = allProjects.stream()
                .collect(Collectors.toMap(Project::getId, p -> p));

        // 5. 准备存储生成的Excel文件和文件名
        List<byte[]> excelFiles = new ArrayList<>();
        List<String> fileNames = new ArrayList<>();
        int index = 1;

        // 6. 遍历每个专家，生成独立的Excel文件
        List<Integer> sortedExpertIds = new ArrayList<>(distinctExpertIds);
        Collections.sort(sortedExpertIds);
        
        for (Integer expertId : sortedExpertIds) {
            // 6.1 读取模板文件
            String templateFileName = projectType.getName() + ".xlsx";
            Workbook workbook = ExcelUtil.readTemplateFromClasspath(templateFileName);

            // 6.2 查询该专家的第一轮投票记录
            List<Vote> firstRoundVotes = voteMapper.findBySessionGuidAndExpertId(sessionGuid, expertId).stream()
                    .filter(vote -> vote.getRoundNumber() == null || vote.getRoundNumber() == 1)
                    .collect(Collectors.toList());

            // 6.3 填充第一轮投票数据
            if (!firstRoundVotes.isEmpty()) {
                // 准备第一轮投票数据
                List<Map<String, Object>> firstRoundVoteData = firstRoundVotes.stream()
                        .map(vote -> {
                            Map<String, Object> data = new HashMap<>();
                            Project project = projectMap.get(vote.getProjectId());
                            if (project != null) {
                                data.put("projectId", project.getId());
                                data.put("projectName", project.getProjectName());
                            } else {
                                data.put("projectId", vote.getProjectId());
                                data.put("projectName", "未知项目");
                            }
                            // 转换等级值：1st -> 一等, 2nd -> 二等, 3rd -> 三等, reject -> null（不填充）
                            String awardLevel = vote.getAwardLevel();
                            if (awardLevel != null) {
                                switch (awardLevel.toLowerCase()) {
                                    case "1st":
                                        data.put("awardLevel", "一等");
                                        break;
                                    case "2nd":
                                        data.put("awardLevel", "二等");
                                        break;
                                    case "3rd":
                                        data.put("awardLevel", "三等");
                                        break;
                                    case "reject":
                                        // reject 不填充，设置为 null
                                        data.put("awardLevel", null);
                                        break;
                                    default:
                                        // 如果已经是中文，直接使用
                                        if (awardLevel.contains("等")) {
                                            data.put("awardLevel", awardLevel);
                                        } else {
                                            data.put("awardLevel", null);
                                        }
                                        break;
                                }
                            } else {
                                data.put("awardLevel", null);
                            }
                            return data;
                        })
                        .filter(vote -> vote.get("awardLevel") != null) // 过滤掉 reject 和 null 的投票
                        .collect(Collectors.toList());

                // 准备项目列表（用于匹配）
                List<Map<String, Object>> projectList = allProjects.stream()
                        .map(project -> {
                            Map<String, Object> data = new HashMap<>();
                            data.put("id", project.getId());
                            data.put("projectName", project.getProjectName());
                            data.put("applicantDepartment", project.getApplicantDepartment());
                            data.put("sortOrder", project.getSortOrder() != null ? project.getSortOrder() : 0);
                            return data;
                        })
                        .collect(Collectors.toList());

                ExcelUtil.fillFirstRoundVoteData(workbook, firstRoundVoteData, projectList);
            }

            // 6.4 填充多轮投票数据
            Integer currentRoundNumber = session.getCurrentRoundNumber();
            if (currentRoundNumber != null && currentRoundNumber > 1) {
                // 获取第二张工作表作为模板
                Sheet templateSheet = workbook.getSheetAt(1);
                if (templateSheet != null) {
                    // 循环处理第2轮到currentRoundNumber轮
                    for (int roundNum = 2; roundNum <= currentRoundNumber; roundNum++) {
                        final int currentRound = roundNum; // 创建final变量用于lambda表达式
                        // 查询该轮的信息
                        VotingSessionRound round = roundMapper.findBySessionGuidAndRoundNumber(sessionGuid, currentRound);
                        if (round == null) {
                            continue;
                        }
                        
                        // 转换等级值
                        String awardLevel = round.getAwardLevel();
                        String awardLevelChinese = null;
                        if (awardLevel != null) {
                            switch (awardLevel.toLowerCase()) {
                                case "1st":
                                    awardLevelChinese = "一等";
                                    break;
                                case "2nd":
                                    awardLevelChinese = "二等";
                                    break;
                                case "3rd":
                                    awardLevelChinese = "三等";
                                    break;
                            }
                        }
                        
                        if (awardLevelChinese == null) {
                            continue; // 如果无法确定等级，跳过这一轮
                        }
                        
                        // 查询该轮的候选项目列表
                        List<VotingSessionRoundProject> roundProjects = roundProjectMapper.findByRoundId(round.getId());
                        if (roundProjects.isEmpty()) {
                            continue;
                        }
                        
                        // 计算该轮的M值：获取所有专家在该轮的投票情况，取最大值
                        List<Vote> allRoundVotes = voteMapper.findBySessionGuidAndRoundNumber(sessionGuid, currentRound);
                        // 按专家分组，统计每个专家的同意票数量（award_level不为null且不为reject）
                        Map<Integer, Long> expertVoteCounts = allRoundVotes.stream()
                                .filter(vote -> vote.getAwardLevel() != null && !"reject".equalsIgnoreCase(vote.getAwardLevel()))
                                .collect(Collectors.groupingBy(
                                        Vote::getExpertId,
                                        Collectors.counting()
                                ));
                        // 取最大值作为M值（该轮剩余名额）
                        int selectedCount = expertVoteCounts.values().stream()
                                .mapToInt(Long::intValue)
                                .max()
                                .orElse(0);
                        
                        // 准备候选项目数据
                        List<Map<String, Object>> candidateProjects = roundProjects.stream()
                                .map(rp -> {
                                    Map<String, Object> data = new HashMap<>();
                                    Project project = projectMap.get(rp.getProjectId());
                                    if (project != null) {
                                        data.put("id", project.getId());
                                        data.put("projectName", project.getProjectName());
                                        data.put("applicantDepartment", project.getApplicantDepartment());
                                        data.put("sortOrder", project.getSortOrder() != null ? project.getSortOrder() : 0);
                                        // 添加初评等级信息
                                        data.put("preliminaryLevel1", project.getPreliminaryLevel1());
                                        data.put("preliminaryLevel2", project.getPreliminaryLevel2());
                                    } else {
                                        data.put("id", rp.getProjectId());
                                        data.put("projectName", "未知项目");
                                        data.put("applicantDepartment", "");
                                        data.put("sortOrder", 0);
                                        data.put("preliminaryLevel1", null);
                                        data.put("preliminaryLevel2", null);
                                    }
                                    return data;
                                })
                                .collect(Collectors.toList());
                        
                        // 计算选择信息（如"7选3"）
                        int totalCount = candidateProjects.size();
                        // M值已经在循环外计算好了，使用selectedCount
                        String selectionInfo = totalCount + "选" + selectedCount;
                        
                        // 查询该专家在该轮的投票记录（award_level有值且不为reject表示同意）
                        List<Vote> roundVotes = voteMapper.findBySessionGuidAndExpertId(sessionGuid, expertId).stream()
                                .filter(vote -> {
                                    Integer voteRound = vote.getRoundNumber() != null ? vote.getRoundNumber() : 1;
                                    return voteRound == currentRound && 
                                           vote.getAwardLevel() != null && 
                                           !"reject".equalsIgnoreCase(vote.getAwardLevel());
                                })
                                .collect(Collectors.toList());
                        
                        // 准备投票数据
                        List<Map<String, Object>> roundVoteData = roundVotes.stream()
                                .map(vote -> {
                                    Map<String, Object> data = new HashMap<>();
                                    data.put("projectId", vote.getProjectId());
                                    Project project = projectMap.get(vote.getProjectId());
                                    if (project != null) {
                                        data.put("projectName", project.getProjectName());
                                    } else {
                                        data.put("projectName", "未知项目");
                                    }
                                    return data;
                                })
                                .collect(Collectors.toList());
                        
                        // 填充多轮投票数据
                        ExcelUtil.fillMultiRoundVoteData(workbook, templateSheet, awardLevelChinese, currentRound, 
                                selectionInfo, roundVoteData, candidateProjects, projectType.getName());
                    }
                    
                    // 删除原始的模板工作表（索引1）
                    workbook.removeSheetAt(1);
                }
            } else {
                // 如果没有多轮投票，直接删除第二张工作表（模板工作表）
                if (workbook.getNumberOfSheets() > 1) {
                    workbook.removeSheetAt(1);
                }
            }

            // 6.6 将工作簿转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            excelFiles.add(outputStream.toByteArray());

            // 生成文件名
            String fileName = projectType.getName() + "-选票-" + index + ".xlsx";
            fileNames.add(fileName);

            index++;
        }

        // 7. 将所有Excel文件打包成ZIP
        ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(zipOutputStream)) {
            for (int i = 0; i < excelFiles.size(); i++) {
                ZipEntry entry = new ZipEntry(fileNames.get(i));
                zos.putNextEntry(entry);
                zos.write(excelFiles.get(i));
                zos.closeEntry();
            }
        }

        // 8. 生成ZIP文件名：{项目类型名称}-评委投票情况-{日期时间}.zip
        String zipFileName = projectType.getName() + "-评委投票情况-" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".zip";

        return new ByteArrayResource(zipOutputStream.toByteArray()) {
            @Override
            public String getFilename() {
                return zipFileName;
            }
        };
    }
}
