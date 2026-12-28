package com.local.boothome;

import android.app.Activity;
import android.os.Bundle;

/** Invisible helper: run once by hand to enable the services and wake the app from the stopped state. */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        A11yUtil.log(this, "MainActivity started");
        A11yUtil.ensure(this);
        finish();
    }
}
