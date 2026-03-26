package edu.hitsz;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import edu.hitsz.application.Game;
import edu.hitsz.application.HeroController;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.ImageManager;

public class MainActivity extends AppCompatActivity {

    private Game mGame;
    private OnBackPressedCallback mBackPressedCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 初始化图片资源（从 drawable 加载），确保在创建 Game 之前
        ImageManager.init(this);

        mGame = new Game(this);
        setContentView(mGame);

        // 绑定英雄机触摸控制器（确保放在 action() 之前，以便触摸事件即时生效）
        new HeroController(mGame, HeroAircraft.getInstance());

        // 启动游戏逻辑
        mGame.action();

        //注册返回键回调
        mBackPressedCallback = new OnBackPressedCallback(true) { // true = 初始启用回调
            @Override
            public void handleOnBackPressed() {
                //关闭当前Activity
                finish();
            }
        };
        //将回调注册到 Activity 的返回键分发器
        getOnBackPressedDispatcher().addCallback(this, mBackPressedCallback);
    }

}