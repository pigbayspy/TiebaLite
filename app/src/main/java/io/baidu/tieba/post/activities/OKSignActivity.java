package io.baidu.tieba.post.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.baidu.tieba.post.utils.TiebaUtil;

public class OKSignActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TiebaUtil.startSign(this);
        finish();
    }
}