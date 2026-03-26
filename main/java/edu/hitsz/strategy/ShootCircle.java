package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

import java.util.LinkedList;
import java.util.List;

public class ShootCircle implements bulletStrategy{
    public List<BaseBullet> changeShoot(AbstractAircraft aircraft) {
        int direction = -1;
        int shootNum = 9;
        int radius = 80;
        int power = 60;
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction * 2;
        int speedX = 0;
        int speedY = aircraft.getSpeedY() + direction * 10;
        BaseBullet bullet;
        BaseBullet bullet_1;
        for (int i = -(shootNum-1)/2; i <= (shootNum-1)/2; i++) {
            int bulletPosition = (int)(radius - Math.sqrt(radius*radius-361*i*i));
            bullet = new HeroBullet(x+i*19, y-bulletPosition+radius, speedX+i, 2+speedY-Math.abs(i), power);
            bullet_1 = new HeroBullet(x+i*19, y+bulletPosition-radius, speedX+i, -6+speedY+Math.abs(i), power);
            res.add(bullet);
            res.add(bullet_1);
        }
        return res;
    }
}
