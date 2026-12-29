package com.expert.admin.controller;

import com.expert.admin.service.VoteExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/voting-sessions")
public class VoteExportController {
    
    @Autowired
    private VoteExportService voteExportService;
    
    /**
     * 导出所有专家的投票情况
     * @param sessionGuid 投票会话GUID
     * @return ZIP文件，包含所有专家的Excel文件
     */
    @GetMapping("/{sessionGuid}/export-expert-votes")
    public ResponseEntity<Resource> exportExpertVotes(@PathVariable String sessionGuid) {
        try {
            Resource resource = voteExportService.exportExpertVotes(sessionGuid);
            String filename = resource.getFilename();
            if (filename == null) {
                filename = "expert_votes.zip";
            }
            
            // Use RFC 5987 for filename* to handle Unicode characters
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
                    .replace("+", "%20");
            
            // Set Content-Disposition header: use ASCII filename for 'filename' and RFC 5987 for 'filename*'
            String contentDisposition = String.format("attachment; filename=\"%s\"; filename*=UTF-8''%s",
                    "expert_votes.zip", encodedFilename);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("导出专家投票情况失败: " + e.getMessage(), e);
        }
    }
}
