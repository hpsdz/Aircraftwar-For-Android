package edu.hitsz.dao;

public class Score {
    private int score = 0;
    private String username;

    public Score(int score, String username) {
        this.score = score;
        this.username = username;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score1) {
        this.score = score1;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username1) {
        this.username = username1;
    }
}
