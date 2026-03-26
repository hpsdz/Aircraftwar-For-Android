package edu.hitsz.application;


import edu.hitsz.aircraft.*;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.prop.Blood;
import edu.hitsz.prop.Bomb;
import edu.hitsz.prop.Bullet;
import edu.hitsz.prop.BulletPlus;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.content.res.Resources;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理图片信息（兼容 Android）
 * 使用 ImageInfo 包含 (width,height,bitmap)。
 */
public class ImageManager {

    private static final Map<String, ImageInfo> CLASSNAME_IMAGE_MAP = new HashMap<>();

    public static ImageInfo BACKGROUND_IMAGE;
    public static ImageInfo HERO_IMAGE;
    public static ImageInfo HERO_BULLET_IMAGE;
    public static ImageInfo ENEMY_BULLET_IMAGE;
    public static ImageInfo MOB_ENEMY_IMAGE;
    public static ImageInfo ELITE_ENEMY_IMAGE;
    public static ImageInfo BOSS_ENEMY_IMAGE;
    public static ImageInfo ELITE_PLUS_ENEMY_IMAGE;

    public static ImageInfo BLOOD_IMAGE;
    public static ImageInfo BOMB_IMAGE;
    public static ImageInfo BULLET_IMAGE;
    public static ImageInfo BULLET_PLUS_IMAGE;

    static {
        // Defaults - approximate sizes in pixels for drawing placeholders
        BACKGROUND_IMAGE = new ImageInfo(512, 768, null);
        HERO_IMAGE = new ImageInfo(80, 80, null);
        MOB_ENEMY_IMAGE = new ImageInfo(48, 48, null);
        ELITE_ENEMY_IMAGE = new ImageInfo(64, 64, null);
        BOSS_ENEMY_IMAGE = new ImageInfo(120, 120, null);
        HERO_BULLET_IMAGE = new ImageInfo(8, 16, null);
        ENEMY_BULLET_IMAGE = new ImageInfo(8, 16, null);
        ELITE_PLUS_ENEMY_IMAGE = new ImageInfo(72, 72, null);

        BLOOD_IMAGE = new ImageInfo(24, 24, null);
        BOMB_IMAGE = new ImageInfo(24, 24, null);
        BULLET_IMAGE = new ImageInfo(24, 24, null);
        BULLET_PLUS_IMAGE = new ImageInfo(24, 24, null);

        CLASSNAME_IMAGE_MAP.put(HeroAircraft.class.getName(), HERO_IMAGE);
        CLASSNAME_IMAGE_MAP.put(MobEnemy.class.getName(), MOB_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(EliteEnemy.class.getName(), ELITE_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(ElitePlusEnemy.class.getName(), ELITE_PLUS_ENEMY_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BossEnemy.class.getName(), BOSS_ENEMY_IMAGE);

        CLASSNAME_IMAGE_MAP.put(HeroBullet.class.getName(), HERO_BULLET_IMAGE);
        CLASSNAME_IMAGE_MAP.put(EnemyBullet.class.getName(), ENEMY_BULLET_IMAGE);

        CLASSNAME_IMAGE_MAP.put(Blood.class.getName(), BLOOD_IMAGE);
        CLASSNAME_IMAGE_MAP.put(Bomb.class.getName(), BOMB_IMAGE);
        CLASSNAME_IMAGE_MAP.put(Bullet.class.getName(), BULLET_IMAGE);
        CLASSNAME_IMAGE_MAP.put(BulletPlus.class.getName(), BULLET_PLUS_IMAGE);
    }

    /**
     * 初始化图片资源（在 Android 的 Activity/Context 中调用）
     * 期待 drawable 名称（可按需替换资源名）：
     * bg, hero, mob, elite, boss, elite_plus, bullet_hero, bullet_enemy,
     * prop_blood, prop_bomb, prop_bullet, prop_bullet_plus
     * 如果对应资源不存在，会继续使用默认占位大小（bitmap 为 null）。
     */
    public static void init(Context ctx){
        Resources res = ctx.getResources();
        String pkg = ctx.getPackageName();

        // compute SIZE_SCALE based on baseline 512x768
        int w = res.getDisplayMetrics().widthPixels;
        int h = res.getDisplayMetrics().heightPixels;
        double sizeScale = Math.min(w / 512.0, h / 768.0);
        edu.hitsz.application.Main.SIZE_SCALE = sizeScale;
        android.util.Log.i("ImageManager","Computed SIZE_SCALE="+sizeScale+" for screen="+w+"x"+h);

        logLoad(res, pkg, "bg", BACKGROUND_IMAGE);
        BACKGROUND_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "bg", BACKGROUND_IMAGE));

        logLoad(res, pkg, "hero", HERO_IMAGE);
        HERO_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "hero", HERO_IMAGE));

        logLoad(res, pkg, "mob", MOB_ENEMY_IMAGE);
        MOB_ENEMY_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "mob", MOB_ENEMY_IMAGE));

        logLoad(res, pkg, "elite", ELITE_ENEMY_IMAGE);
        ELITE_ENEMY_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "elite", ELITE_ENEMY_IMAGE));

        logLoad(res, pkg, "boss", BOSS_ENEMY_IMAGE);
        BOSS_ENEMY_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "boss", BOSS_ENEMY_IMAGE));

        // resource filename is 'eliteplus.png' in drawable
        logLoad(res, pkg, "eliteplus", ELITE_PLUS_ENEMY_IMAGE);
        ELITE_PLUS_ENEMY_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "eliteplus", ELITE_PLUS_ENEMY_IMAGE));

        logLoad(res, pkg, "bullet_hero", HERO_BULLET_IMAGE);
        HERO_BULLET_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "bullet_hero", HERO_BULLET_IMAGE));

        logLoad(res, pkg, "bullet_enemy", ENEMY_BULLET_IMAGE);
        ENEMY_BULLET_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "bullet_enemy", ENEMY_BULLET_IMAGE));

        logLoad(res, pkg, "prop_blood", BLOOD_IMAGE);
        BLOOD_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "prop_blood", BLOOD_IMAGE));

        logLoad(res, pkg, "prop_bomb", BOMB_IMAGE);
        BOMB_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "prop_bomb", BOMB_IMAGE));

        logLoad(res, pkg, "prop_bullet", BULLET_IMAGE);
        BULLET_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "prop_bullet", BULLET_IMAGE));

        // resource filename is 'prop_bulletplus.png'
        logLoad(res, pkg, "prop_bulletplus", BULLET_PLUS_IMAGE);
        BULLET_PLUS_IMAGE.setBitmap(loadBitmapIfExists(res, pkg, "prop_bulletplus", BULLET_PLUS_IMAGE));

        android.util.Log.i("ImageManager", "Image initialization completed.");
        android.util.Log.i("ImageManager", "Loaded images:");
        for (String key : CLASSNAME_IMAGE_MAP.keySet()) {
            ImageInfo info = CLASSNAME_IMAGE_MAP.get(key);
            if (info != null && info.getBitmap() != null) {
                android.util.Log.i("ImageManager", key + " => " + info.getBitmap().getWidth() + "x" + info.getBitmap().getHeight());
            }
        }
    }

    private static void logLoad(Resources res, String pkg, String name, ImageInfo fallback){
        try{
            int id = res.getIdentifier(name, "drawable", pkg);
            android.util.Log.i("ImageManager", "try load '" + name + "' id=" + id + " fallbackSize=" + fallback.getWidth() + "x" + fallback.getHeight());
        }catch(Exception e){
            android.util.Log.w("ImageManager", "logLoad error for " + name, e);
        }
    }

    private static Bitmap loadBitmapIfExists(Resources res, String pkg, String resName, ImageInfo fallback){
        int id = 0;
        try{
            id = res.getIdentifier(resName, "drawable", pkg);
            if (id == 0) {
                android.util.Log.w("ImageManager", "resource '"+resName+"' not found (id=0)");
                return fallback.bitmap;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            opts.inScaled = false;

            try {
                Bitmap bmp = BitmapFactory.decodeResource(res, id, opts);
                if (bmp != null) {
                    android.util.Log.i("ImageManager", "loaded '"+resName+"' id="+id+" size="+bmp.getWidth()+"x"+bmp.getHeight());
                    return bmp;
                } else {
                    android.util.Log.w("ImageManager", "decodeResource returned null for '"+resName+"' id="+id);
                }
            } catch (OutOfMemoryError oom) {
                android.util.Log.w("ImageManager", "OOM decoding '"+resName+"', will retry with inSampleSize", oom);
                // fall through to retry with sampling
            }

            // Retry with increasing inSampleSize to avoid OOM / memory pressure
            int[] samples = new int[]{2,4,8};
            for (int s : samples) {
                try {
                    BitmapFactory.Options opts2 = new BitmapFactory.Options();
                    opts2.inSampleSize = s;
                    opts2.inPreferredConfig = Bitmap.Config.ARGB_8888;
                    opts2.inScaled = false;
                    Bitmap bmp2 = BitmapFactory.decodeResource(res, id, opts2);
                    if (bmp2 != null) {
                        android.util.Log.i("ImageManager", "loaded '"+resName+"' id="+id+" with inSampleSize="+s+" size="+bmp2.getWidth()+"x"+bmp2.getHeight());
                        return bmp2;
                    } else {
                        android.util.Log.w("ImageManager", "decodeResource returned null for '"+resName+"' id="+id+" with inSampleSize="+s);
                    }
                } catch (OutOfMemoryError oom2) {
                    android.util.Log.w("ImageManager", "OOM retry inSampleSize="+s+" for '"+resName+"'", oom2);
                }
            }

        }catch(Exception e){
            android.util.Log.w("ImageManager", "loadBitmapIfExists error for "+resName+" id="+id, e);
        }
        return fallback.bitmap; // may be null
    }

    public static ImageInfo get(String className){
        return CLASSNAME_IMAGE_MAP.get(className);
    }

    public static ImageInfo get(Object obj){
        if (obj == null){
            return null;
        }
        return get(obj.getClass().getName());
    }

    // helper to obtain scaled width/height
    public static int scaledWidth(ImageInfo info){
        if (info == null) return 0;
        return (int) Math.round(info.getWidth() * edu.hitsz.application.Main.SIZE_SCALE);
    }
    public static int scaledHeight(ImageInfo info){
        if (info == null) return 0;
        return (int) Math.round(info.getHeight() * edu.hitsz.application.Main.SIZE_SCALE);
    }

    public static class ImageInfo {
        private int width;
        private int height;
        private Bitmap bitmap; // may be null
        public ImageInfo(int w, int h, Bitmap b){ this.width = w; this.height = h; this.bitmap = b; }
        public int getWidth(){
            if (bitmap != null){
                return bitmap.getWidth();
            }
            return width;
        }
        public int getHeight(){
            if (bitmap != null){
                return bitmap.getHeight();
            }
            return height;
        }
        public int getScaledWidth(){
            return (int)Math.round(getWidth() * edu.hitsz.application.Main.SIZE_SCALE);
        }
        public int getScaledHeight(){
            return (int)Math.round(getHeight() * edu.hitsz.application.Main.SIZE_SCALE);
        }
        public Bitmap getBitmap(){ return bitmap; }
        public void setBitmap(Bitmap b){
            if (b != null){
                this.bitmap = b;
                this.width = b.getWidth();
                this.height = b.getHeight();
            }
        }
    }

}
