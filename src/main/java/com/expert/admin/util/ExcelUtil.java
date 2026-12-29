package com.expert.admin.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.apache.poi.xssf.usermodel.XSSFDataValidationConstraint;
import org.apache.poi.xssf.usermodel.XSSFDataValidationHelper;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelUtil {
    
    /**
     * 生成项目导入模板
     * @param projectTypeNames 项目类型名称列表
     */
    public static Resource generateProjectTemplate(List<String> projectTypeNames) throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("项目导入模板");
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {
            "项目类型", "排序号", "项目名称", "申报人姓名", "申报部门", "主要完成人员", 
            "主管总工", "初评专家1", "初评等级1", "初评专家2", "初评等级2", "状态"
        };
        
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 创建示例数据行
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue(projectTypeNames.isEmpty() ? "科技进步奖" : projectTypeNames.get(0));
        exampleRow.createCell(1).setCellValue(1); // 排序号
        exampleRow.createCell(2).setCellValue("示例项目名称");
        exampleRow.createCell(3).setCellValue("张三");
        exampleRow.createCell(4).setCellValue("技术部");
        exampleRow.createCell(5).setCellValue("李四,王五");
        exampleRow.createCell(6).setCellValue("赵六");
        exampleRow.createCell(7).setCellValue("专家A");
        exampleRow.createCell(8).setCellValue("一等");
        exampleRow.createCell(9).setCellValue("专家B");
        exampleRow.createCell(10).setCellValue("二等");
        exampleRow.createCell(11).setCellValue("已批准");
        
        // 创建数据验证（下拉框）
        XSSFDataValidationHelper validationHelper = new XSSFDataValidationHelper(sheet);
        
        // 项目类型下拉框（第0列，从第2行开始，最多1000行）
        if (!projectTypeNames.isEmpty()) {
            String[] projectTypeArray = projectTypeNames.toArray(new String[0]);
            XSSFDataValidationConstraint projectTypeConstraint = 
                (XSSFDataValidationConstraint) validationHelper.createExplicitListConstraint(projectTypeArray);
            CellRangeAddressList projectTypeAddressList = new CellRangeAddressList(1, 1000, 0, 0);
            XSSFDataValidation projectTypeValidation = 
                (XSSFDataValidation) validationHelper.createValidation(projectTypeConstraint, projectTypeAddressList);
            projectTypeValidation.setSuppressDropDownArrow(true);
            projectTypeValidation.setShowErrorBox(true);
            sheet.addValidationData(projectTypeValidation);
        }
        
        // 状态下拉框（第11列，因为增加了排序号列）
        String[] statusOptions = {"草稿", "已提交", "已批准", "已拒绝"};
        XSSFDataValidationConstraint statusConstraint = 
            (XSSFDataValidationConstraint) validationHelper.createExplicitListConstraint(statusOptions);
        CellRangeAddressList statusAddressList = new CellRangeAddressList(1, 1000, 11, 11);
        XSSFDataValidation statusValidation = 
            (XSSFDataValidation) validationHelper.createValidation(statusConstraint, statusAddressList);
        statusValidation.setSuppressDropDownArrow(true);
        statusValidation.setShowErrorBox(true);
        sheet.addValidationData(statusValidation);
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return new ByteArrayResource(outputStream.toByteArray());
    }
    
    /**
     * 生成专家导入模板
     */
    public static Resource generateExpertTemplate() throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("专家导入模板");
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"姓名", "手机号", "是否启用"};
        
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 创建示例数据行
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("张三");
        exampleRow.createCell(1).setCellValue("13800138000"); // 手机号可以为空
        exampleRow.createCell(2).setCellValue("是");
        
        // 创建数据验证（下拉框）
        XSSFDataValidationHelper validationHelper = new XSSFDataValidationHelper(sheet);
        
        // 是否启用下拉框（第2列）
        String[] enableOptions = {"是", "否"};
        XSSFDataValidationConstraint enableConstraint = 
            (XSSFDataValidationConstraint) validationHelper.createExplicitListConstraint(enableOptions);
        CellRangeAddressList enableAddressList = new CellRangeAddressList(1, 1000, 2, 2);
        XSSFDataValidation enableValidation = 
            (XSSFDataValidation) validationHelper.createValidation(enableConstraint, enableAddressList);
        enableValidation.setSuppressDropDownArrow(true);
        enableValidation.setShowErrorBox(true);
        sheet.addValidationData(enableValidation);
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return new ByteArrayResource(outputStream.toByteArray());
    }
    
    /**
     * 从classpath读取模板文件
     * @param templateFileName 模板文件名（如：优秀咨询奖.xlsx）
     * @return Workbook对象
     */
    public static Workbook readTemplateFromClasspath(String templateFileName) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/" + templateFileName);
        if (!resource.exists()) {
            throw new IOException("模板文件不存在: " + templateFileName);
        }
        try (InputStream inputStream = resource.getInputStream()) {
            return new XSSFWorkbook(inputStream);
        }
    }
    
    /**
     * 填充第一轮投票数据到Excel
     * 模板结构：
     * - 第一列（A列，索引0）：序号（模板已有）
     * - 第二列（B列，索引1）：成果名称（模板已有）
     * - 第三列（C列，索引2）：申报部门（模板已有）
     * - 第四列（D列，索引3）：一等（需要填充，如果投一等，打"√"）
     * - 第五列（E列，索引4）：二等（需要填充，如果投二等，打"√"）
     * - 第六列（F列，索引5）：三等（需要填充，如果投三等，打"√"）
     * - 第七、第八列：初评等级（模板已有）
     * @param workbook 模板工作簿
     * @param votes 该专家的投票列表，Map结构：{projectId: Integer, projectName: String, awardLevel: String}
     * @param projects 所有项目列表，用于匹配项目名称
     */
    public static void fillFirstRoundVoteData(Workbook workbook, List<Map<String, Object>> votes, List<Map<String, Object>> projects) {
        Sheet sheet = workbook.getSheetAt(0); // 使用第一张工作表
        
        // 从第5行开始遍历（索引4）
        int startRow = 4;
        
        // 创建投票数据的映射，以项目名称为key（去除首尾空格，统一处理）
        Map<String, String> voteMapByProjectName = new HashMap<>();
        for (Map<String, Object> vote : votes) {
            String projectName = (String) vote.getOrDefault("projectName", "");
            String awardLevel = (String) vote.getOrDefault("awardLevel", "");
            if (!projectName.isEmpty() && !awardLevel.isEmpty()) {
                // 去除首尾空格，统一转换为字符串进行比较
                String normalizedName = projectName.trim().replaceAll("\\s+", " ");
                voteMapByProjectName.put(normalizedName, awardLevel);
            }
        }
        
        // 遍历模板中的数据行，从第4行开始
        int rowIndex = startRow;
        while (true) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                // 如果行不存在，说明已经遍历完所有数据行
                break;
            }
            
            // 先清空第四、五、六列（一等、二等、三等），避免之前的数据残留
            Cell cell3 = row.getCell(3); // D列，一等
            if (cell3 != null) {
                cell3.setCellValue("");
            }
            Cell cell4 = row.getCell(4); // E列，二等
            if (cell4 != null) {
                cell4.setCellValue("");
            }
            Cell cell5 = row.getCell(5); // F列，三等
            if (cell5 != null) {
                cell5.setCellValue("");
            }
            
            // 读取第二列（B列，索引1）的成果名称
            Cell nameCell = row.getCell(1);
            if (nameCell == null) {
                // 如果成果名称为空，说明数据行已结束
                break;
            }
            
            String projectName = "";
            try {
                if (nameCell.getCellType() == CellType.STRING) {
                    projectName = nameCell.getStringCellValue();
                } else if (nameCell.getCellType() == CellType.NUMERIC) {
                    projectName = String.valueOf((long) nameCell.getNumericCellValue());
                } else if (nameCell.getCellType() == CellType.FORMULA) {
                    // 处理公式单元格
                    try {
                        projectName = nameCell.getStringCellValue();
                    } catch (Exception e) {
                        projectName = String.valueOf(nameCell.getNumericCellValue());
                    }
                }
            } catch (Exception e) {
                // 如果读取失败，跳过这一行
                rowIndex++;
                continue;
            }
            
            // 如果成果名称为空，说明数据行已结束
            if (projectName == null || projectName.trim().isEmpty()) {
                break;
            }
            
            // 标准化项目名称（去除首尾空格，统一空格处理）
            String normalizedTemplateName = projectName.trim().replaceAll("\\s+", " ");
            
            // 根据成果名称查找对应的投票记录（精确匹配和模糊匹配）
            String awardLevel = voteMapByProjectName.get(normalizedTemplateName);
            
            // 如果精确匹配失败，尝试模糊匹配（去除所有空格）
            if (awardLevel == null) {
                String templateNameNoSpace = normalizedTemplateName.replaceAll("\\s", "");
                for (Map.Entry<String, String> entry : voteMapByProjectName.entrySet()) {
                    String voteNameNoSpace = entry.getKey().replaceAll("\\s", "");
                    if (templateNameNoSpace.equals(voteNameNoSpace)) {
                        awardLevel = entry.getValue();
                        break;
                    }
                }
            }
            
            if (awardLevel != null) {
                // 根据等级在对应列打"√"
                Cell targetCell = null;
                if ("一等".equals(awardLevel)) {
                    targetCell = row.getCell(3); // D列，索引3
                    if (targetCell == null) {
                        targetCell = row.createCell(3);
                    }
                } else if ("二等".equals(awardLevel)) {
                    targetCell = row.getCell(4); // E列，索引4
                    if (targetCell == null) {
                        targetCell = row.createCell(4);
                    }
                } else if ("三等".equals(awardLevel)) {
                    targetCell = row.getCell(5); // F列，索引5
                    if (targetCell == null) {
                        targetCell = row.createCell(5);
                    }
                }
                
                if (targetCell != null) {
                    targetCell.setCellValue("√");
                }
            }
            
            rowIndex++;
        }
    }
    
    /**
     * 填充多轮投票数据到Excel
     * 模板结构（第二张工作表）：
     * - 标题行包含占位符："X等"、"第Y轮"、"N选M"
     * - 项目从第5行开始（索引4）
     * - 第一列（A列，索引0）：序号（需要填充）
     * - 第二列（B列，索引1）：成果名称（需要填充）
     * - 第三列（C列，索引2）：申报部门（需要填充）
     * - 第四、五、六列（D-E-F列，索引3-5）：同意授奖（合并列，需要填充，如果专家投了同意票，打"√"）
     * - 第七、第八列：初评等级（模板已有）
     * @param workbook 模板工作簿
     * @param templateSheet 第二张工作表（多轮投票模板）
     * @param awardLevel 等级（如"一等"、"二等"、"三等"）
     * @param roundNumber 轮次号（如2、3）
     * @param selectionInfo 选择信息（如"7选3"）
     * @param votes 该专家在该轮的投票列表，Map结构：{projectId: Integer, projectName: String}
     * @param projects 该轮的所有候选项目列表，Map结构：{id: Integer, projectName: String, applicantDepartment: String, sortOrder: Integer}
     */
    public static void fillMultiRoundVoteData(Workbook workbook, Sheet templateSheet, String awardLevel, 
            Integer roundNumber, String selectionInfo, List<Map<String, Object>> votes, List<Map<String, Object>> projects, String projectTypeName) {
        // 拷贝第二张工作表
        Sheet newSheet = workbook.cloneSheet(workbook.getSheetIndex(templateSheet));
        int newSheetIndex = workbook.getSheetIndex(newSheet);
        workbook.setSheetName(newSheetIndex, awardLevel + "第" + roundNumber + "轮");
        
        // 替换标题中的占位符
        // 遍历所有行，查找并替换"X等"、"第Y轮"、"N选M"
        for (int i = 0; i <= 3; i++) { // 通常标题在前几行
            Row row = newSheet.getRow(i);
            if (row != null) {
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j);
                    if (cell != null && cell.getCellType() == CellType.STRING) {
                        String cellValue = cell.getStringCellValue();
                        if (cellValue != null) {
                            // 替换"X等"为实际等级
                            cellValue = cellValue.replace("X等", awardLevel);
                            // 替换"第Y轮"为实际轮次
                            cellValue = cellValue.replace("第Y轮", "第" + roundNumber + "轮");
                            // 替换"N选M"为实际选择信息
                            cellValue = cellValue.replace("N选M", selectionInfo);
                            cell.setCellValue(cellValue);
                        }
                    }
                }
            }
        }
        
        // 创建投票项目的映射，以项目ID为key
        Map<Integer, Boolean> votedProjectMap = new HashMap<>();
        for (Map<String, Object> vote : votes) {
            Integer projectId = (Integer) vote.getOrDefault("projectId", null);
            if (projectId != null) {
                votedProjectMap.put(projectId, true);
            }
        }
        
        // 从第5行开始填充项目数据（索引4）
        int startRow = 4;
        int currentRowIndex = startRow;
        
        // 按sortOrder排序项目
        projects.sort((a, b) -> {
            Integer sortOrderA = (Integer) a.getOrDefault("sortOrder", 0);
            Integer sortOrderB = (Integer) b.getOrDefault("sortOrder", 0);
            return sortOrderA.compareTo(sortOrderB);
        });
        
        // 获取最后一行（说明文字所在行，用于插入新行时保护它）
        // 在插入新行之前，最后一行是在第6行（索引5），使用可变变量以便动态更新
        int lastRowNum = 5; // 第6行的索引
        
        // 判断是否是科技进步奖（有两个初评等级）
        boolean isScienceProgressAward = "科技进步奖".equals(projectTypeName);
        
        // 填充项目数据
        for (int i = 0; i < projects.size(); i++) {
            Map<String, Object> project = projects.get(i);
            Row row;
            
            if (i == 0) {
                // 第一个项目：使用第5行（如果不存在则创建）
                row = newSheet.getRow(currentRowIndex);
                if (row == null) {
                    row = newSheet.createRow(currentRowIndex);
                }
            } else {
                // 从第二个项目开始，拷贝第5行的格式，插入到最后一行之前
                Row templateRow = newSheet.getRow(startRow);
                if (templateRow != null) {
                    // 先收集模板行的合并区域信息（在shiftRows之前）
                    List<CellRangeAddress> templateMergedRegions = new ArrayList<>();
                    for (int j = 0; j < newSheet.getNumMergedRegions(); j++) {
                        CellRangeAddress mergedRegion = newSheet.getMergedRegion(j);
                        if (mergedRegion.getFirstRow() == startRow && 
                            mergedRegion.getLastRow() == startRow) {
                            // 保存模板行的合并区域信息
                            templateMergedRegions.add(mergedRegion);
                        }
                    }
                    
                    // 使用shiftRows在currentRowIndex位置插入新行
                    // 将currentRowIndex到lastRowNum的所有行向下移动1行
                    // 这样说明文字行也会向下移动，不会被覆盖
                    // 检查参数有效性：startRow必须 <= endRow
                    if (currentRowIndex <= lastRowNum) {
                        newSheet.shiftRows(currentRowIndex, lastRowNum, 1, true, false);
                        // 插入新行后，说明文字行向下移动了1行，更新lastRowNum
                        lastRowNum++;
                    }
                    
                    // 创建新行（在currentRowIndex位置）
                    row = newSheet.createRow(currentRowIndex);
                    
                    // 拷贝行高
                    row.setHeight(templateRow.getHeight());
                    
                    // 拷贝单元格样式和值
                    int lastCellNum = templateRow.getLastCellNum();
                    for (int j = 0; j < lastCellNum; j++) {
                        Cell templateCell = templateRow.getCell(j);
                        Cell newCell = row.createCell(j);
                        
                        if (templateCell != null) {
                            // 复制单元格样式（如果存在）
                            CellStyle templateStyle = templateCell.getCellStyle();
                            if (templateStyle != null) {
                                newCell.setCellStyle(templateStyle);
                            }
                            
                            // 复制单元格类型和值
                            CellType cellType = templateCell.getCellType();
                            if (cellType == CellType.STRING) {
                                newCell.setCellValue(templateCell.getStringCellValue());
                            } else if (cellType == CellType.NUMERIC) {
                                newCell.setCellValue(templateCell.getNumericCellValue());
                            } else if (cellType == CellType.BOOLEAN) {
                                newCell.setCellValue(templateCell.getBooleanCellValue());
                            } else if (cellType == CellType.FORMULA) {
                                newCell.setCellFormula(templateCell.getCellFormula());
                            } else if (cellType == CellType.BLANK) {
                                newCell.setBlank();
                            }
                        } else {
                            // 即使模板单元格为空，也创建单元格以保持列结构
                            // 单元格已创建，保持空白即可
                        }
                    }
                    
                    // 复制合并区域（基于之前收集的模板合并区域）
                    for (CellRangeAddress templateMergedRegion : templateMergedRegions) {
                        // 为当前行创建新的合并区域
                        CellRangeAddress newMergedRegion = new CellRangeAddress(
                            currentRowIndex, currentRowIndex, 
                            templateMergedRegion.getFirstColumn(), 
                            templateMergedRegion.getLastColumn());
                        try {
                            newSheet.addMergedRegion(newMergedRegion);
                        } catch (IllegalStateException e) {
                            // 如果已存在或重叠，忽略
                        }
                    }
                } else {
                    row = newSheet.createRow(currentRowIndex);
                }
            }
            
            // 填充序号（A列，索引0）- 使用项目的sortOrder
            Cell cell0 = row.getCell(0);
            if (cell0 == null) {
                cell0 = row.createCell(0);
            }
            Integer sortOrder = (Integer) project.getOrDefault("sortOrder", 0);
            cell0.setCellValue(sortOrder);
            
            // 填充成果名称（B列，索引1）
            Cell cell1 = row.getCell(1);
            if (cell1 == null) {
                cell1 = row.createCell(1);
            }
            String projectName = (String) project.getOrDefault("projectName", "");
            cell1.setCellValue(projectName);
            
            // 填充申报部门（C列，索引2）
            Cell cell2 = row.getCell(2);
            if (cell2 == null) {
                cell2 = row.createCell(2);
            }
            String department = (String) project.getOrDefault("applicantDepartment", "");
            cell2.setCellValue(department);
            
            // 填充同意授奖（D-E-F列，索引3-5，合并列）
            // 检查该专家是否对该项目投了同意票
            Integer projectId = (Integer) project.getOrDefault("id", null);
            boolean isVoted = projectId != null && votedProjectMap.containsKey(projectId);
            
            // 检查当前行是否已有合并区域（模板中可能已有）
            boolean hasMergedRegion = false;
            for (int j = 0; j < newSheet.getNumMergedRegions(); j++) {
                CellRangeAddress mergedRegion = newSheet.getMergedRegion(j);
                if (mergedRegion.getFirstRow() == currentRowIndex && 
                    mergedRegion.getFirstColumn() <= 3 && 
                    mergedRegion.getLastColumn() >= 5) {
                    // 当前行已有包含D-E-F列的合并区域
                    hasMergedRegion = true;
                    break;
                }
            }
            
            // 如果没有合并区域，且不是第一行，尝试从模板行复制合并区域
            if (!hasMergedRegion && i > 0) {
                Row templateRow = newSheet.getRow(startRow);
                if (templateRow != null) {
                    // 查找模板行的合并区域（包含D-E-F列的）
                    for (int j = 0; j < newSheet.getNumMergedRegions(); j++) {
                        CellRangeAddress mergedRegion = newSheet.getMergedRegion(j);
                        if (mergedRegion.getFirstRow() == startRow && 
                            mergedRegion.getFirstColumn() <= 3 && 
                            mergedRegion.getLastColumn() >= 5) {
                            // 为当前行创建类似的合并区域
                            int firstCol = mergedRegion.getFirstColumn();
                            int lastCol = mergedRegion.getLastColumn();
                            CellRangeAddress newMergedRegion = new CellRangeAddress(
                                currentRowIndex, currentRowIndex, firstCol, lastCol);
                            
                            // 检查是否已存在相同的合并区域
                            boolean exists = false;
                            for (int k = 0; k < newSheet.getNumMergedRegions(); k++) {
                                CellRangeAddress existing = newSheet.getMergedRegion(k);
                                if (existing.getFirstRow() == newMergedRegion.getFirstRow() &&
                                    existing.getLastRow() == newMergedRegion.getLastRow() &&
                                    existing.getFirstColumn() == newMergedRegion.getFirstColumn() &&
                                    existing.getLastColumn() == newMergedRegion.getLastColumn()) {
                                    exists = true;
                                    break;
                                }
                            }
                            
                            if (!exists) {
                                try {
                                    newSheet.addMergedRegion(newMergedRegion);
                                } catch (IllegalStateException e) {
                                    // 如果添加失败（可能因为重叠），忽略错误，直接使用现有区域
                                }
                            }
                            break;
                        }
                    }
                }
            }
            
            // 在D列（索引3）填充"√"或留空
            Cell cell3 = row.getCell(3);
            if (cell3 == null) {
                cell3 = row.createCell(3);
            }
            if (isVoted) {
                cell3.setCellValue("√");
            } else {
                cell3.setCellValue("");
            }
            
            // 填充初评等级（第7列和第8列，索引6和7）
            // 科技进步奖：第7列和第8列都要填充（preliminaryLevel1和preliminaryLevel2）
            // 其他类型：第7列和第8列合并了，也要填充（preliminaryLevel1）
            String preliminaryLevel1 = (String) project.getOrDefault("preliminaryLevel1", null);
            String preliminaryLevel2 = (String) project.getOrDefault("preliminaryLevel2", null);
            
            Cell cell6 = row.getCell(6); // 第7列，索引6
            if (cell6 == null) {
                cell6 = row.createCell(6);
            }
            if (preliminaryLevel1 != null && !preliminaryLevel1.isEmpty()) {
                cell6.setCellValue(preliminaryLevel1);
            } else {
                cell6.setCellValue("");
            }
            
            Cell cell7 = row.getCell(7); // 第8列，索引7
            if (cell7 == null) {
                cell7 = row.createCell(7);
            }
            if (isScienceProgressAward) {
                // 科技进步奖：填充preliminaryLevel2
                if (preliminaryLevel2 != null && !preliminaryLevel2.isEmpty()) {
                    cell7.setCellValue(preliminaryLevel2);
                } else {
                    cell7.setCellValue("");
                }
            } else {
                // 其他类型：如果第7列和第8列合并了，第8列可以不填或填相同的值
                // 这里先不填，因为合并单元格会自动显示第7列的值
                cell7.setCellValue("");
            }
            
            currentRowIndex++;
        }
    }
}
