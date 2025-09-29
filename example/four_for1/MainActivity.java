package com.example.four_for1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnStudyGoals, btnGrades, btnCertificates, btnActivities, btnSpecSummary;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mainactivity);

        // 로그인 유지
        userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("user_id", null);

        // 로그인을 안한 상태로 메인 가면
        if (userId == null) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();   // 튕김
            return;
        }

        btnStudyGoals = (Button) findViewById(R.id.btn_study_goals);
        btnCertificates = (Button) findViewById(R.id.btn_certificates);
        btnGrades = (Button) findViewById(R.id.btn_grades);
        btnActivities = (Button) findViewById(R.id.btn_activities);
        btnSpecSummary = (Button) findViewById(R.id.btn_spec_summary);

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        userId = prefs.getString("user_id", null);

        // 공부 목표 설정
        btnStudyGoals.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Activity1.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });


        // 자격증 관리
        btnCertificates.setOnClickListener(v -> {
            Log.d("MainActivity", "Sending userId to Activity2: " + userId);
            Intent intent = new Intent(MainActivity.this, Activity2.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // 과목/학점 입력 및 계산
        btnGrades.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Activity3.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });


        // 대외활동/공모전/대회 경력
        btnActivities.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Activity4.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        //스펙 종합 정리
        btnSpecSummary.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Activity5.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }
}