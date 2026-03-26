package edu.hitsz.prop;

public class Bullet extends BaseProp {
    private int buff = 2;

    public Bullet(int locationX, int locationY, int speedX, int speedY, int buff) {
        super(locationX, locationY, speedX, speedY);
        this.buff = buff;
    }
    public int getBuff() { return buff; }
}
