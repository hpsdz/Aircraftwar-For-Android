package edu.hitsz.factory;

import edu.hitsz.prop.BaseProp;
import edu.hitsz.prop.Blood;
import edu.hitsz.prop.Bomb;
import edu.hitsz.prop.Bullet;

public class BombFactory {
    public static BaseProp createProp (int locationX, int locationY, int speedX, int speedY) {

        return new Bomb(locationX, locationY, speedX, speedY, 100);
    }
}
