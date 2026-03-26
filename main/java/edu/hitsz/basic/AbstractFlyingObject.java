package edu.hitsz.basic;

import edu.hitsz.aircraft.AbstractAircraft;

import edu.hitsz.application.Main;
import edu.hitsz.application.ImageManager;

/**
 * 可飞行对象的父类
 *
 * @author hitsz
 */
public abstract class AbstractFlyingObject {

    //locationX、locationY为图片中心位置坐标
    /**
     * x 轴坐标
     */
    protected int locationX;

    /**
     * y 轴坐标
     */
    protected int locationY;


    /**
     * x 轴移动速度
     */
    protected int speedX;

    /**
     * y 轴移动速度
     */
    protected int speedY;

    /**
     * 图片,
     * null 表示未设置
     */
    protected Object image = null; // platform-neutral placeholder

    /**
     * x 轴长度，根据图片尺寸获得
     * -1 表示未设置
     */
    protected int width = -1;

    /**
     * y 轴长度，根据图片尺寸获得
     * -1 表示未设置
     */
    protected int height = -1;


    /**
     * 有效（生存）标记，
     * 通常标记为 false的对象会在下次刷新时清除
     */
    protected boolean isValid = true;

    public AbstractFlyingObject() {
    }

    public AbstractFlyingObject(int locationX, int locationY, int speedX, int speedY) {
        this.locationX = locationX;
        this.locationY = locationY;
        this.speedX = speedX;
        this.speedY = speedY;
    }

    /**
     * 可飞行对象根据速度移动
     * 若飞行对象触碰到横向边界，横向速度反向
     */
    public void forward() {
        // apply global speed scale to movement per tick
        double scaledSpeedX = speedX * Main.SPEED_SCALE;
        double scaledSpeedY = speedY * Main.SPEED_SCALE;
        locationX += (int) Math.round(scaledSpeedX);
        locationY += (int) Math.round(scaledSpeedY);
        if (locationX <= 0 || locationX >= Main.WINDOW_WIDTH) {
            // 横向超出边界后反向（速度分量改变，也需考虑缩放）
            speedX = -speedX;
        }
    }

    /**
     * 碰撞检测，当对方坐标进入我方范围，判定我方击中<br>
     * 对方与我方覆盖区域有交叉即判定撞击。
     *  <br>
     * 非飞机对象区域：
     *  横向，[x - width/2, x + width/2]
     *  纵向，[y - height/2, y + height/2]
     *  <br>
     * 飞机对象区域：
     *  横向，[x - width/2, x + width/2]
     *  纵向，[y - height/4, y + height/4]
     *
     * @param flyingObject 撞击对方
     * @return true: 我方被击中; false 我方未被击中
     */
    public boolean crash(AbstractFlyingObject flyingObject) {
        // 缩放因子，用于控制 y轴方向区域范围
        int factor = this instanceof AbstractAircraft ? 2 : 1; //我方
        int fFactor = flyingObject instanceof AbstractAircraft ? 2 : 1;//对方

        //对方坐标、宽度、高度
        int x = flyingObject.getLocationX();
        int y = flyingObject.getLocationY();
        int fWidth = flyingObject.getWidth();
        int fHeight = flyingObject.getHeight();

        return x + (fWidth+this.getWidth())/2 > locationX
                && x - (fWidth+this.getWidth())/2 < locationX
                && y + ( fHeight/fFactor+this.getHeight()/factor )/2 > locationY
                && y - ( fHeight/fFactor+this.getHeight()/factor )/2 < locationY;
    }

    public int getLocationX() {
        return locationX;
    }

    public int getLocationY() {
        return locationY;
    }

    public void setLocation(double locationX, double locationY){
        this.locationX = (int) locationX;
        this.locationY = (int) locationY;
    }

    public int getSpeedY() {
        return speedY;
    }

    /**
     * 返回图片占用宽度（像素）
     * 若未设置图片或平台不支持原始图片类型，返回一个合理的默认值
     */
    public int getWidth() {
        if (width == -1){
            // Try to obtain image-based scaled width
            ImageManager.ImageInfo info = ImageManager.get(this);
            if (info != null) {
                return info.getScaledWidth();
            }
            // Provide a safe default size for Android environment
            width = (int)Math.round(40 * edu.hitsz.application.Main.SIZE_SCALE);
        }
        return width;
    }

    /**
     * 返回图片占用高度（像素）
     * 若未设置图片或平台不支持原始图片类型，返回一个合理的默认值
     */
    public int getHeight() {
        if (height == -1){
            ImageManager.ImageInfo info = ImageManager.get(this);
            if (info != null) {
                return info.getScaledHeight();
            }
            // Provide a safe default size for Android environment
            height = (int)Math.round(40 * edu.hitsz.application.Main.SIZE_SCALE);
        }
        return height;
    }
    public boolean notValid() {
        return !this.isValid;
    }

    /**
     * 标记消失，
     * isValid = false.
     * notValid() => true.
     */
    public void vanish() {
        isValid = false;
    }

}

