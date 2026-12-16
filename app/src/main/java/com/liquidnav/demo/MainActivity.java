package com.liquidnav.demo;

import android.app.Activity;
import android.os.Bundle;
import android.view.ViewGroup;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LiquidNavView liquidNavView = new LiquidNavView(this);
        setContentView(
                liquidNavView,
                new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
    }
}
