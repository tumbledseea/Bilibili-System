package com.bilibili_review.backbone.service;

import com.bilibili_review.backbone.model.LDAResult;
import com.bilibili_review.backbone.repository.CommentRepository;
import com.bilibili_review.backbone.entity.Comment;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LDAService {
    private static final Logger logger = LoggerFactory.getLogger(LDAService.class);

    @Value("${python.executable.path}")
    private String pythonPath;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public void setPythonPath(String pythonPath) {
        this.pythonPath = pythonPath;
    }

    private String findPythonScript() {
        // 尝试多个可能的路径
        String[] possiblePaths = {
            "src/main/python/lda_model.py",
            "backbone/src/main/python/lda_model.py",
            "../src/main/python/lda_model.py",
            "python/lda_model.py"
        };

        String workingDir = System.getProperty("user.dir");
        logger.info("Current working directory: {}", workingDir);

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                logger.info("Found Python script at: {}", file.getAbsolutePath());
                return file.getAbsolutePath();
            }
            logger.debug("Tried path: {} - not found", path);
        }

        // 如果上述路径都不存在，尝试从类路径中查找
        try {
            File file = ResourceUtils.getFile("classpath:python/lda_model.py");
            if (file.exists()) {
                logger.info("Found Python script in classpath: {}", file.getAbsolutePath());
                return file.getAbsolutePath();
            }
        } catch (FileNotFoundException e) {
            logger.debug("Script not found in classpath", e);
        }

        throw new RuntimeException("Could not find lda_model.py script in any of the expected locations");
    }

    public LDAResult analyzeLDA(int numTopics) {
        File inputFile = null;
        File outputFile = null;
        
        try {
            // 验证 Python 可执行文件路径
            File pythonExecutable = new File(pythonPath);
            if (!pythonExecutable.exists() || !pythonExecutable.canExecute()) {
                logger.error("Python executable not found or not executable at: {}", pythonPath);
                throw new RuntimeException("Python executable not found or not executable at: " + pythonPath);
            }
            logger.info("Found Python executable at: {}", pythonPath);

            // 获取评论数据
            List<String> comments = commentRepository.findAll().stream()
                    .map(Comment::getCommentContent)
                    .collect(Collectors.toList());

            if (comments.isEmpty()) {
                logger.warn("No comments found for analysis");
                throw new RuntimeException("No comments available for analysis");
            }

            logger.info("Retrieved {} comments for LDA analysis", comments.size());

            // 创建临时文件
            inputFile = File.createTempFile("lda_input_", ".json");
            outputFile = File.createTempFile("lda_output_", ".json");
            
            // 写入输入数据
            objectMapper.writeValue(inputFile, comments);
            logger.info("Written input data to temporary file: {}", inputFile.getAbsolutePath());

            // 获取Python脚本路径
            String scriptPath = findPythonScript();
            logger.info("Using Python executable: {}", pythonPath);
            logger.info("Using Python script at: {}", scriptPath);

            // 构建Python命令
            ProcessBuilder pb = new ProcessBuilder(
                pythonPath,
                scriptPath,
                String.valueOf(numTopics),
                inputFile.getAbsolutePath(),
                outputFile.getAbsolutePath()
            );
            
            // 设置工作目录为脚本所在目录
            File scriptDir = new File(scriptPath).getParentFile();
            pb.directory(scriptDir);
            logger.info("Working directory set to: {}", scriptDir.getAbsolutePath());
            
            // 重定向错误流
            pb.redirectErrorStream(true);
            
            // 启动Python进程
            logger.info("Starting Python process with {} topics", numTopics);
            Process process = pb.start();

            // 读取Python进程的输出
            StringBuilder processOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    processOutput.append(line).append("\n");
                    logger.info("Python output: {}", line);
                }
            }

            // 等待Python进程完成
            int exitCode = process.waitFor();
            logger.info("Python process completed with exit code: {}", exitCode);
            
            if (exitCode != 0) {
                logger.error("Python process failed with output: {}", processOutput.toString());
                throw new RuntimeException("Python script failed with exit code: " + exitCode + "\nOutput: " + processOutput.toString());
            }

            // 检查输出文件是否存在和大小
            if (!outputFile.exists() || outputFile.length() == 0) {
                throw new RuntimeException("Output file is empty or does not exist");
            }

            // 从输出文件读取结果
            logger.info("Reading results from output file: {}", outputFile.getAbsolutePath());
            LDAResult result = objectMapper.readValue(outputFile, LDAResult.class);
            logger.info("Successfully parsed LDA results");
            
            return result;

        } catch (Exception e) {
            logger.error("Failed to analyze LDA", e);
            throw new RuntimeException("Failed to analyze LDA: " + e.getMessage(), e);
        } finally {
            // 清理临时文件
            if (inputFile != null && inputFile.exists()) {
                inputFile.delete();
                logger.info("Deleted input file: {}", inputFile.getAbsolutePath());
            }
            if (outputFile != null && outputFile.exists()) {
                outputFile.delete();
                logger.info("Deleted output file: {}", outputFile.getAbsolutePath());
            }
        }
    }
} 