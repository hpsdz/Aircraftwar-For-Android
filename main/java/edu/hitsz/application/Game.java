package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.util.Log;

import androidx.annotation.NonNull;

import edu.hitsz.aircraft.*;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.dao.Score;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreDaoImpl;
import edu.hitsz.factory.BossFactory;

import edu.hitsz.factory.ElitePlusFactory;
import edu.hitsz.prop.*;
import edu.hitsz.factory.MobFactory;
import edu.hitsz.factory.EliteFactory;

import edu.hitsz.strategy.ShootCircle;
import edu.hitsz.strategy.ShootFan;

import java.util.*;
import java.util.List;
import java.util.concurrent.*;

/**
 * 游戏主面板，游戏启动 (Android SurfaceView 迁移版)
 */
public class Game extends SurfaceView implements
        SurfaceHolder.Callback, Runnable {
    int screenWidth = 480, screenHeight = 800;
    boolean mbLoop = false; //控制绘画线程的标志位
    private SurfaceHolder mSurfaceHolder;
    private final Paint mPaint;

    private int backGroundTop = 0;

    /**
     * Scheduled 线程池，用于任务调度
     */
    private final ScheduledExecutorService executorService;

    /**
     * 时间间隔(ms)，控制刷新频率
     */
    private int timeInterval = 60;

    private final HeroAircraft heroAircraft = HeroAircraft.getInstance();
    private final List<AbstractAircraft> enemyAircrafts;
    private final List<BaseBullet> heroBullets;
    private final List<BaseBullet> enemyBullets;
    private final List<BaseProp> props;

    /**
     * 屏幕中出现的敌机最大数量
     */
    private int enemyMaxNumber = 8;

    /**
     * 当前得分
     */
    private int score = 0;
    /**
     * 当前时刻
     */
    private int time = 0;

    /**
     * 周期（ms)
     * 指示子弹的发射、敌机的产生频率
     */
    private int cycleDuration = 600;
    private int cycleTime = 0;

    private int bossNum;

    /**
     * 游戏结束标志
     */
    private boolean gameOverFlag = false;

    private ScoreDao DaoPattern = new ScoreDaoImpl();

    // Lock object for synchronizing drawing and state
    private final Object surfaceLock = new Object();

    public Game(Context context) {
        super(context);

        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        props = new LinkedList<>();

        // 使用标准库创建单线程调度器，避免外部依赖
        this.executorService = Executors.newSingleThreadScheduledExecutor();

        // 初始化画布与回调
        mPaint = new Paint();
        mSurfaceHolder = this.getHolder();
        mSurfaceHolder.addCallback(this);
        this.setFocusable(true);

        // 启动英雄机触摸/触控将由本View的 onTouchEvent 处理

    }

    /**
     * 游戏启动入口，执行游戏逻辑
     */
    public void action() {

        // 定时任务：绘制、对象产生、碰撞判定、击毁及结束判定
        Runnable task = () -> {

            time += timeInterval;

            // 周期性执行（控制频率）
            if (timeCountAndNewCycleJudge()) {
                Log.d("Game", "time=" + time);
                // 新敌机产生

                if (enemyAircrafts.size() < enemyMaxNumber) {
                    enemyAircrafts.add(MobFactory.createEnemy());
                }
                if (enemyAircrafts.size() < enemyMaxNumber) {
                    double r = Math.random();
                    if (r <= 0.2) {
                        enemyAircrafts.add(EliteFactory.createEnemy());
                    }
                }
                if (enemyAircrafts.size() < enemyMaxNumber) {
                    double r = Math.random();
                    if (r <= 0.1) {
                        enemyAircrafts.add(ElitePlusFactory.createEnemy());
                    }
                }

                if (score > (100 + bossNum * 500)) {
                    bossNum += 1;
                    enemyAircrafts.add(BossFactory.createEnemy());

                }

                // 飞机射出子弹
                shootAction();
            }

            // 子弹移动
            bulletsMoveAction();

            // 飞机移动
            aircraftsMoveAction();

            // 掉落物移动
            propMoveAction();

            // 撞击检测
            crashCheckAction();

            // 后处理
            postProcessAction();

            // 每个时刻重绘界面（在本线程使用 SurfaceHolder 绘制）
            synchronized (surfaceLock) {
                draw(); // 替换掉repaint
            }

            // 游戏结束检查英雄机是否存活
            if (heroAircraft.getHp() <= 0) {
                // 游戏结束
                executorService.shutdown();
                gameOverFlag = true;
                Log.i("Game", "Game Over!");

                // 保存分数（使用默认用户名）
                DaoPattern.doAdd(new Score(this.score, "Player"));
            }

        };

        executorService.scheduleWithFixedDelay(task, timeInterval, timeInterval, TimeUnit.MILLISECONDS);

    }

    //***********************
    //      Action 各部分
    //***********************

    private boolean timeCountAndNewCycleJudge() {
        cycleTime += timeInterval;
        if (cycleTime >= cycleDuration) {
            // 跨越到新的周期
            cycleTime %= cycleDuration;
            return true;
        } else {
            return false;
        }
    }

    private void shootAction() {
        // 敌机射击
        for (AbstractAircraft enemy : enemyAircrafts) {
            enemyBullets.addAll(enemy.shoot());
        }
        // 英雄射击
        heroBullets.addAll(heroAircraft.shoot());
    }

    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    private void propMoveAction() {
        for (BaseProp prop : props) {
            prop.forward();
        }
    }

    private void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }
    }


    private void crashCheckAction() {
        // 敌机子弹攻击英雄
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) {
                continue;
            }
            if (heroAircraft.crash(bullet) || bullet.crash(heroAircraft)) {
                heroAircraft.decreaseHp((bullet.getPower()));
                bullet.vanish();
            }
        }
        // 英雄子弹攻击敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    continue;
                }
                if (enemyAircraft.crash(bullet)) {
                    enemyAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (enemyAircraft.notValid()) {
                        score += 10;
                        if (enemyAircraft instanceof EliteEnemy) {
                            BaseProp prop = ((EliteEnemy) enemyAircraft).drop();
                            if (prop != null) {
                                props.add(prop);
                            }
                        } else if (enemyAircraft instanceof ElitePlusEnemy) {
                            BaseProp prop = ((ElitePlusEnemy) enemyAircraft).drop();
                            if (prop != null) {
                                props.add(prop);
                            }
                        } else if (enemyAircraft instanceof BossEnemy) {
                            props.addAll(((BossEnemy) enemyAircraft).drop());
                        }
                    }
                }
                if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                    enemyAircraft.vanish();
                    heroAircraft.decreaseHp(100);
                }
            }
        }

        // 我方获得道具，道具生效
        for (BaseProp prop : props) {
            if (prop.notValid()) {
                continue;
            }
            if (prop.crash(heroAircraft) || heroAircraft.crash(prop)) {
                if (prop instanceof Blood) {
                    heroAircraft.decreaseHp(-((Blood) prop).getRecover());
                    prop.vanish();
                }
                if (prop instanceof Bomb) {
                    for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                        if (enemyAircraft.notValid()) {
                            continue;
                        } else {
                            enemyAircraft.decreaseHp(120);
                            if (enemyAircraft.notValid()) {
                                score += 10;
                            }
                        }
                    }
                    prop.vanish();
                }
                if (prop instanceof edu.hitsz.prop.Bullet) {
                    heroAircraft.setStrategy(new ShootFan());
                    prop.vanish();
                }
                if (prop instanceof edu.hitsz.prop.BulletPlus) {
                    heroAircraft.setStrategy(new ShootCircle());
                    prop.vanish();
                }
            }
        }
    }

    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);
    }


    //***********************
    //      Draw Android Canvas
    //***********************

    public void draw() {
        if (mSurfaceHolder == null) return;
        Canvas c = null;
        try {
            c = mSurfaceHolder.lockCanvas();
            if (c == null) return;

            // 清屏
            c.drawColor(Color.BLACK);

            // 计算尺寸缩放因子（基于 512x768 基准分辨率）
            float sizeScale = Math.min((float)screenWidth / 512f, (float)screenHeight / 768f);

            // 背景滚动（图片优先，否则色带）
            ImageManager.ImageInfo bgInfo = ImageManager.BACKGROUND_IMAGE;
            if (bgInfo != null && bgInfo.getBitmap() != null) {
                Bitmap bg = bgInfo.getBitmap();
                // 将背景按屏幕尺寸拉伸以填充全屏，并使用两张拼接以实现垂直滚动
                RectF dst1 = new RectF(0, -backGroundTop, screenWidth, -backGroundTop + screenHeight);
                RectF dst2 = new RectF(0, -backGroundTop + screenHeight, screenWidth, -backGroundTop + 2 * screenHeight);
                c.drawBitmap(bg, null, dst1, null);
                c.drawBitmap(bg, null, dst2, null);
            } else {
                mPaint.setColor(Color.DKGRAY);
                c.drawRect(0, backGroundTop - screenHeight, screenWidth, backGroundTop, mPaint);
            }
            // 根据屏幕与速度缩放背景滚动速度
            int bgStep = Math.max(1, (int)Math.round(2 * edu.hitsz.application.Main.SPEED_SCALE));
            backGroundTop += bgStep;
            if (backGroundTop >= screenHeight) {
                backGroundTop = 0;
            }

            // 绘制子弹：先友方后敌方
            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setTextSize(36);

            ImageManager.ImageInfo heroBulletImg = ImageManager.HERO_BULLET_IMAGE;
            mPaint.setColor(Color.RED);
            for (BaseBullet b : heroBullets) {
                if (b.notValid()) continue;
                if (heroBulletImg != null && heroBulletImg.getBitmap() != null) {
                    Bitmap bmp = heroBulletImg.getBitmap();
                    float dw = Math.max(6f, heroBulletImg.getWidth() * sizeScale);
                    float dh = Math.max(6f, heroBulletImg.getHeight() * sizeScale);
                    RectF dst = new RectF(b.getLocationX() - dw/2f, b.getLocationY() - dh/2f, b.getLocationX() + dw/2f, b.getLocationY() + dh/2f);
                    c.drawBitmap(bmp, null, dst, null);
                } else {
                    c.drawCircle(b.getLocationX(), b.getLocationY(), 6 * sizeScale, mPaint);
                }
            }

            ImageManager.ImageInfo enemyBulletImg = ImageManager.ENEMY_BULLET_IMAGE;
            mPaint.setColor(Color.CYAN);
            for (BaseBullet b : enemyBullets) {
                if (b.notValid()) continue;
                if (enemyBulletImg != null && enemyBulletImg.getBitmap() != null) {
                    Bitmap bmp = enemyBulletImg.getBitmap();
                    float dw = Math.max(6f, enemyBulletImg.getWidth() * sizeScale);
                    float dh = Math.max(6f, enemyBulletImg.getHeight() * sizeScale);
                    RectF dst = new RectF(b.getLocationX() - dw/2f, b.getLocationY() - dh/2f, b.getLocationX() + dw/2f, b.getLocationY() + dh/2f);
                    c.drawBitmap(bmp, null, dst, null);
                } else {
                    c.drawCircle(b.getLocationX(), b.getLocationY(), 6 * sizeScale, mPaint);
                }
            }

            // 绘制敌机
            mPaint.setColor(Color.MAGENTA);
            for (AbstractAircraft e : enemyAircrafts) {
                if (e.notValid()) continue;
                ImageManager.ImageInfo ei = ImageManager.get(e);
                if (ei != null && ei.getBitmap() != null) {
                    Bitmap bmp = ei.getBitmap();
                    float dw = Math.max(20f, ei.getWidth() * sizeScale);
                    float dh = Math.max(20f, ei.getHeight() * sizeScale);
                    RectF dst = new RectF(e.getLocationX() - dw/2f, e.getLocationY() - dh/2f, e.getLocationX() + dw/2f, e.getLocationY() + dh/2f);
                    c.drawBitmap(bmp, null, dst, null);
                } else {
                    int w = Math.max(20, e.getWidth() / 2);
                    int h = Math.max(20, e.getHeight() / 2);
                    c.drawRect(e.getLocationX() - w, e.getLocationY() - h, e.getLocationX() + w, e.getLocationY() + h, mPaint);
                }
            }

            // 绘制道具
            mPaint.setColor(Color.YELLOW);
            for (BaseProp p : props) {
                if (p.notValid()) continue;
                ImageManager.ImageInfo pi = ImageManager.get(p);
                if (pi != null && pi.getBitmap() != null) {
                    Bitmap bmp = pi.getBitmap();
                    float dw = Math.max(12f, pi.getWidth() * sizeScale);
                    float dh = Math.max(12f, pi.getHeight() * sizeScale);
                    RectF dst = new RectF(p.getLocationX() - dw/2f, p.getLocationY() - dh/2f, p.getLocationX() + dw/2f, p.getLocationY() + dh/2f);
                    c.drawBitmap(bmp, null, dst, null);
                } else {
                    c.drawCircle(p.getLocationX(), p.getLocationY(), 10 * sizeScale, mPaint);
                }
            }

            // 绘制英雄机
            mPaint.setColor(Color.GREEN);
            ImageManager.ImageInfo hi = ImageManager.HERO_IMAGE;
            if (hi != null && hi.getBitmap() != null) {
                Bitmap bmp = hi.getBitmap();
                float dw = Math.max(24f, hi.getWidth() * sizeScale);
                float dh = Math.max(24f, hi.getHeight() * sizeScale);
                RectF dst = new RectF(heroAircraft.getLocationX() - dw/2f, heroAircraft.getLocationY() - dh/2f, heroAircraft.getLocationX() + dw/2f, heroAircraft.getLocationY() + dh/2f);
                c.drawBitmap(bmp, null, dst, null);
            } else {
                int hw = Math.max(24, heroAircraft.getWidth() / 2);
                int hh = Math.max(24, heroAircraft.getHeight() / 2);
                c.drawRect(heroAircraft.getLocationX() - hw, heroAircraft.getLocationY() - hh, heroAircraft.getLocationX() + hw, heroAircraft.getLocationY() + hh, mPaint);
            }

            // 绘制分数与生命
            mPaint.setColor(Color.WHITE);
            c.drawText("SCORE: " + this.score, 10, 40, mPaint);
            c.drawText("LIFE: " + this.heroAircraft.getHp(), 10, 80, mPaint);

        } catch (Exception ex) {
            Log.e("Game", "draw error", ex);
        } finally {
            if (c != null) {
                mSurfaceHolder.unlockCanvasAndPost(c);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // 移动英雄机到触摸位置
        if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
            heroAircraft.setLocation(event.getX(), event.getY());
            // accessibility: announce click
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
        screenWidth = width;
        screenHeight = height;
        // propagate to global Main constants so factories and bounds use real size
        edu.hitsz.application.Main.WINDOW_WIDTH = width;
        edu.hitsz.application.Main.WINDOW_HEIGHT = height;
        // Compute speed scale relative to baseline window height (use baseline 768)
        double base = 768.0;
        edu.hitsz.application.Main.SPEED_SCALE = height / base;
        // ensure hero spawned roughly at bottom center
        heroAircraft.setLocation(width / 2.0, height - ImageManager.HERO_IMAGE.getHeight() - 50);
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        mSurfaceHolder = holder;
        mbLoop = true;
        // 启动内部绘制线程（可选），但主逻辑通过 executorService 定时器驱动
        new Thread(this).start();
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        mbLoop = false;
        // 停掉调度器
        executorService.shutdownNow();
    }

    @Override
    public void run() {
        while (mbLoop) {
            synchronized (surfaceLock) {
                // 定期绘制，作为保险机制
                draw();
            }
            try {
                Thread.sleep(200);
            } catch (Exception e) {
                // ignore
            }
        }
    }
}
