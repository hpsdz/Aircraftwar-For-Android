package edu.hitsz.prop;

public class Blood extends BaseProp {
    private int recover = 20;

    public Blood(int locationX, int locationY, int speedX, int speedY, int recover) {
        super(locationX, locationY, speedX, speedY);
        this.recover = recover;
    }
    public int getRecover() { return recover; }
}
