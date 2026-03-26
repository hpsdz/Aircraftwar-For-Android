package edu.hitsz.application;

import android.view.MotionEvent;
import android.view.View;
import edu.hitsz.aircraft.HeroAircraft;

/**
 * 英雄机控制类（Android 触屏版）
 * 监听触摸，控制英雄机的移动
 *
 * @author hitsz
 */
public class HeroController {
    private final Game game;
    private final HeroAircraft heroAircraft;

    // 最小时间间隔(ms)，用于节流触摸事件，避免过多更新
    private long lastTouchTime = 0;
    private static final long TOUCH_THRESHOLD_MS = 16; // ~60Hz

    public HeroController(Game game, HeroAircraft heroAircraft){
        this.game = game;
        this.heroAircraft = heroAircraft;

        // 使用 Android 的触摸监听器
        View.OnTouchListener touchListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getAction();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    long eventTime = event.getEventTime();
                    if (eventTime - lastTouchTime < TOUCH_THRESHOLD_MS) {
                        // 如果两次触摸事件过近，忽略以节流
                        return true;
                    }
                    lastTouchTime = eventTime;

                    float xf = event.getX();
                    float yf = event.getY();

                    // 边界检查：若 Game 的宽高尚未测量，回退到 Main 常量
                    int gw = game.getWidth() > 0 ? game.getWidth() : Main.WINDOW_WIDTH;
                    int gh = game.getHeight() > 0 ? game.getHeight() : Main.WINDOW_HEIGHT;

                    if (xf < 0 || xf > gw || yf < 0 || yf > gh) {
                        return true;
                    }

                    // 设置英雄机位置，使其跟随手指
                    heroAircraft.setLocation(xf, yf);

                    // accessibility
                    game.performClick();
                    return true;
                }
                return false;
            }
        };

        // 将触摸监听器绑定到 Game 视图
        game.setOnTouchListener(touchListener);
    }

}
