package edu.hitsz.dao;

import java.util.List;

public interface ScoreDao {
    void findUser(String username);
    List<Score> getAllScores();
    void doAdd(Score score);
    void doDelete(String username);
}
