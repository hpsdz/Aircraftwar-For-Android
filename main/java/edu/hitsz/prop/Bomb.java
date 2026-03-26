package edu.hitsz.prop;

public class Bomb extends BaseProp {
    private int power = 100;
    public Bomb(int locationX, int locationY, int speedX, int speedY, int power) {
        super(locationX, locationY, speedX, speedY);
        this.power = power;
    }
    public int getPower() {return power; }
}
