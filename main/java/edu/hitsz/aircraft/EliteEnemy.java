package edu.hitsz.aircraft;

import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.factory.*;
import edu.hitsz.prop.BaseProp;
import edu.hitsz.prop.Blood;
import edu.hitsz.prop.Bomb;
import edu.hitsz.prop.Bullet;

import java.util.LinkedList;
import java.util.List;

/**
 * 普通敌机
 * 不可射击
 *
 * @author hitsz
 */
public class EliteEnemy extends AbstractEnemy {

    private int shootNum = 1;

    private int power = 1;

    private int direction = 1;

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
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
        for (int i = 0; i < shootNum; i++) {
            bullet = new EnemyBullet(x + (i*2 - shootNum + 1) * 5, y, speedX, speedY, power);
            res.add(bullet);
        }
        return res;
    }

    public BaseProp drop() {
        int x = this.getLocationX();
        int y = this.getLocationY() + direction * 2;
        int speedX = 0;
        int speedY = this.getSpeedY() + direction * 4;
        BaseProp prop;

        double r = Math.random(); // [0,1)
        if (r < 0.2) {
            // 30% 掉落血量道具
            prop = BloodFactory.createProp(x, y, speedX, speedY);
        } else if (r < 0.4) {
            // 30% 掉落炸弹道具
            prop = BombFactory.createProp(x, y, speedX, speedY);
        } else if (r < 0.5) {
            // 30% 掉落子弹道具
            prop = BulletFactory.createProp(x, y, speedX, speedY);
        } else if (r < 0.99) {
            prop = BulletPlusFactory.createProp(x, y, speedX, speedY);
        }
        else {
            // 10% 不掉落
            prop = null;
        }

        return prop;
    }
}
