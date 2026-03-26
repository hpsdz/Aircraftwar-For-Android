package edu.hitsz.dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ScoreDaoImpl implements ScoreDao {
    private final List<Score> scores;
    private final Path storagePath;

    public ScoreDaoImpl() {
        this("scores.txt");
    }

    /**
     * 可注入文件名，方便测试
     */
    public ScoreDaoImpl(String filename) {
        this.storagePath = Paths.get(filename);
        this.scores = new ArrayList<>();
        loadFromFile();
    }

    /**
     * 从文件加载（若文件不存在则创建空文件）
     */
    private void loadFromFile() {
        try {
            if (Files.notExists(storagePath)) {
                Files.createFile(storagePath);
                return;
            }
            try (BufferedReader br = Files.newBufferedReader(storagePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    // 期望格式: username,score
                    String[] parts = line.split(",", 2);
                    if (parts.length < 2) continue;
                    String username = parts[0].trim();
                    String scoreStr = parts[1].trim();
                    try {
                        int score = Integer.parseInt(scoreStr);
                        scores.add(new Score(score, username));
                    } catch (NumberFormatException ignored) {
                        // 忽略格式错误的行
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot load scores from file: " + e.getMessage());
        }
    }

    /**
     * 将内存列表写回文件（覆盖写入）
     */
    private void saveToFile() {
        try (BufferedWriter bw = Files.newBufferedWriter(storagePath, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Score s : scores) {
                // 格式：username,score
                bw.write(s.getUsername() + "," + s.getScore());
                bw.newLine();
            }
            bw.flush();
        } catch (IOException e) {
            System.err.println("Cannot save scores to file: " + e.getMessage());
        }
    }

    @Override
    public synchronized void findUser(String username) {
        for (Score score : scores) {
            if (score.getUsername().equals(username)) {
                System.out.println("Find Score: Username [" + score.getUsername() +
                        "], Score [" + score.getScore() + "]");
                return;
            }
        }
        System.out.println("Cannot find user: " + username);
    }

    @Override
    public synchronized void doAdd(Score score) {
        scores.add(score);
        // 可选：避免重复用户名保留最高分，或允许多条记录。这里保留多条记录。
        System.out.println("Add new Score: Username [" + score.getUsername() +
                "], Score [" + score.getScore() + "]");
        saveToFile();
    }

    @Override
    public synchronized List<Score> getAllScores() {
        List<Score> copy = new ArrayList<>(scores);
        // 从高到低排序
        copy.sort(Comparator.comparingInt(Score::getScore).reversed());
        return copy;
    }

    @Override
    public synchronized void doDelete(String username) {
        for (int i = 0; i < scores.size(); i++) {
            Score score = scores.get(i);
            if (score.getUsername().equals(username)) {
                scores.remove(i);
                System.out.println("Delete Score: Username [" + score.getUsername() + "]");
                saveToFile();
                return;
            }
        }
        System.out.println("Cannot find this score to delete for user: " + username);
    }
}
