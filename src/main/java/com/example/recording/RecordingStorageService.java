package com.example.recording;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 录制文件存储服务
 */
@Service
public class RecordingStorageService {

    private static final Logger log = LoggerFactory.getLogger(RecordingStorageService.class);
    private static final String FILE_PREFIX = "record_";
    private static final String FILE_SUFFIX = ".json";

    private final RecordingProperties properties;
    private final ObjectMapper objectMapper;

    public RecordingStorageService(RecordingProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try {
            Path recordDir = Paths.get(properties.getRecordDir());
            if (!Files.exists(recordDir)) {
                Files.createDirectories(recordDir);
                log.info("Created recording directory: {}", recordDir.toAbsolutePath());
            }
            Path replayDir = Paths.get(properties.getReplayDir());
            if (!Files.exists(replayDir)) {
                Files.createDirectories(replayDir);
                log.info("Created replay directory: {}", replayDir.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to create recording directories", e);
        }
    }

    public void saveRecording(RecordingRecord record) {
        try {
            String filename = FILE_PREFIX + System.currentTimeMillis() + "_" + record.getTraceId() + FILE_SUFFIX;
            Path filePath = Paths.get(properties.getRecordDir(), filename);
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(record);
            Files.write(filePath, json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException e) {
            log.error("Failed to save recording: {}", e.getMessage());
            throw new RuntimeException("Failed to save recording", e);
        }
    }

    public RecordingRecord loadRecording(String filename) throws IOException {
        // 防止路径遍历攻击
        if (filename == null || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new IOException("Invalid filename: " + filename);
        }
        Path filePath = Paths.get(properties.getRecordDir(), filename);
        if (!Files.exists(filePath)) {
            throw new IOException("Recording file not found: " + filename);
        }
        String json = new String(Files.readAllBytes(filePath), java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readValue(json, RecordingRecord.class);
    }

    public List<String> listRecordings() {
        try {
            Path recordDir = Paths.get(properties.getRecordDir());
            if (!Files.exists(recordDir)) {
                return Collections.emptyList();
            }
            try (Stream<Path> paths = Files.list(recordDir)) {
                return paths
                        .filter(p -> p.toString().endsWith(FILE_SUFFIX))
                        .map(Path::getFileName)
                        .map(Path::toString)
                        .sorted(Comparator.reverseOrder())
                        .collect(Collectors.toList());
            }
        } catch (IOException e) {
            log.error("Failed to list recordings", e);
            return Collections.emptyList();
        }
    }

    public boolean deleteRecording(String filename) {
        try {
            Path filePath = Paths.get(properties.getRecordDir(), filename);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Failed to delete recording: {}", filename, e);
            return false;
        }
    }
}
