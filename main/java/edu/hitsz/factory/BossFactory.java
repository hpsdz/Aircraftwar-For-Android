package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.MobEnemy;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;
import edu.hitsz.aircraft.BossEnemy;


public class BossFactory {
    public static AbstractEnemy createEnemy() {
        double r = Math.random();
        if (r>0.5) {
            return new BossEnemy(
                    (int) ((0.5 * Math.random() + 0.25) * (Main.WINDOW_WIDTH - ImageManager.BOSS_ENEMY_IMAGE.getWidth())),
                    (int) ((3 + Math.random()) * Main.WINDOW_HEIGHT * 0.05),
                    4,
                    0,
                    1200
            );
        }
        else {
            return new BossEnemy(
                    (int) ((0.5 * Math.random() + 0.25) * (Main.WINDOW_WIDTH - ImageManager.BOSS_ENEMY_IMAGE.getWidth())),
                    (int) ((3 + Math.random()) * Main.WINDOW_HEIGHT * 0.05),
                    -4,
                    0,
                    1200
            );
        }
    }
}
