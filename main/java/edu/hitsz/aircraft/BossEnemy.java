package edu.hitsz.aircraft;

import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.factory.BloodFactory;
import edu.hitsz.factory.BombFactory;
import edu.hitsz.factory.BulletFactory;
import edu.hitsz.prop.BaseProp;

import java.util.LinkedList;
import java.util.List;

public class BossEnemy extends AbstractEnemy{
    private int direction = 1;

    private int power = 1;

    private int shootNum = 9;

    private int radius = 80;

    public BossEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= Main.WINDOW_HEIGHT ) {
            vanish();
        }
    }

    @Override
    public List<BaseBullet> shoot() {
        List<BaseBullet> res = new LinkedList<>();
        int x = this.getLocationX();
        int y = this.getLocationY() + direction * 2;
        int speedX = 0;
        int speedY = this.getSpeedY() + direction * 10;
        BaseBullet bullet;
        BaseBullet bullet_1;
        for (int i = -(shootNum-1)/2; i <= (shootNum-1)/2; i++) {
            int bulletPosition = (int)(radius - Math.sqrt(radius*radius-361*i*i));
            bullet = new EnemyBullet(x+i*19, y-bulletPosition+radius, speedX+i, 12+speedY-Math.abs(i), power);
            bullet_1 = new EnemyBullet(x+i*19, y+bulletPosition-radius, speedX+i, 4+speedY+Math.abs(i), power);
            res.add(bullet);
            res.add(bullet_1);
        }
        return res;
    }

    public List<BaseProp> drop() {
        List<BaseProp> res = new LinkedList<>();
        int x = this.getLocationX();
        int y = this.getLocationY() + direction * 2;
        int speedX = 0;
        int speedY = this.getSpeedY() + direction * 4;
        BaseProp prop;
        for (int i=0; i<3; i++) {
            double r = Math.random(); // [0,1)
            if (r < 0.3) {
                // 30% 掉落血量道具
                prop = BloodFactory.createProp((int)(x+100*Math.random()), (int)(y+100*Math.random()), speedX, speedY+6);
            } else if (r < 0.6) {
                // 30% 掉落炸弹道具
                prop = BombFactory.createProp((int)(x+100*Math.random()), (int)(y+100*Math.random()), speedX, speedY+6);
            } else if (r < 0.9) {
                // 30% 掉落子弹道具
                prop = BulletFactory.createProp((int)(x+100*Math.random()), (int)(y+100*Math.random()), speedX, speedY+6);
            } else {
                // 10% 不掉落
                continue;
            }
            res.add(prop);
        }
        return res;
    }
}
