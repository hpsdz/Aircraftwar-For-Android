package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

import java.util.LinkedList;
import java.util.List;

public class ShootFan implements bulletStrategy{
    public List<BaseBullet> changeShoot(AbstractAircraft aircraft) {
        int direction = -1;
        int shootNum = 7;
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction*2;
        int speedX = 0;
        int speedY = aircraft.getSpeedY() + direction*20; // 修改了子弹的飞行速度，改善手感
        BaseBullet bullet;
        for (int i = 0; i < shootNum; i++) {
            bullet = new HeroBullet(x + (i*2 - shootNum + 1) * 5, y, speedX+i-3, speedY, 60);
            res.add(bullet);
        }
        return res;

    }
}
