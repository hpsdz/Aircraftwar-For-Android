package edu.hitsz.factory;

import edu.hitsz.prop.BaseProp;
import edu.hitsz.prop.Bullet;
import edu.hitsz.prop.BulletPlus;

public class BulletPlusFactory {
    public static BaseProp createProp (int locationX, int locationY, int speedX, int speedY) {

        return new BulletPlus(locationX, locationY, speedX, speedY);

    }
}