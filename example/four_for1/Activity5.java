package com.example.four_for1;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Activity5 extends AppCompatActivity {

    private TextView txtAvgGrade, txtGoals, txtCertificates, txtActivities;
    private Button btnMain;

    private String userId;

    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity5);

        txtAvgGrade = findViewById(R.id.txt_avg_grade);
        txtGoals = findViewById(R.id.txt_goals);
        txtCertificates = findViewById(R.id.txt_certificates);
        txtActivities = findViewById(R.id.txt_activities);
        btnMain = findViewById(R.id.btn_main5);

        userId = getIntent().getStringExtra("user_id");

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "userId가 없습니다.", Toast.LENGTH_SHORT).show();
            userId = "test_user";
        }

        db = openOrCreateDatabase("UserDB", MODE_PRIVATE, null);

        // 평균 학점 계산 및 표시
        calculateAndDisplayAverageGrade();

        // 공부 목표 불러와서 표시
        loadAndDisplayGoals();

        // 자격증 불러와서 표시
        loadAndDisplayCertificates();

        // 대외활동 불러와서 표시
        loadAndDisplayActivities();

        // 메인으로 돌아가기 버튼 클릭 리스너
        btnMain.setOnClickListener(v -> {
            Intent intent = new Intent(Activity5.this, MainActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
            finish();
        });
    }

    private void calculateAndDisplayAverageGrade() {
        Cursor cursor = db.rawQuery(
                "SELECT AVG(CAST(grade AS FLOAT)) FROM grades WHERE user_id=?",
                new String[]{userId});
        if (cursor.moveToFirst()) {
            double avgGrade = cursor.getDouble(0);
            if (cursor.isNull(0)) {
                txtAvgGrade.setText("평균 학점: 데이터 없음");
            } else {
                txtAvgGrade.setText(String.format("평균 학점: %.2f", avgGrade));
            }
        } else {
            txtAvgGrade.setText("평균 학점: 데이터 없음");
        }
        cursor.close();
    }

    private void loadAndDisplayGoals() {
        StringBuilder sb = new StringBuilder();
        Cursor cursor = db.rawQuery(
                "SELECT goal, period, status FROM study_goals WHERE user_id=?",
                new String[]{userId});
        if (cursor.getCount() == 0) {
            sb.append("목표가 없습니다.");
        } else {
            while (cursor.moveToNext()) {
                String goal = cursor.getString(0);
                String period = cursor.getString(1);
                String status = cursor.getString(2);
                sb.append("- ").append(goal).append(" (").append(period).append(") - ").append(status).append("\n");
            }
        }
        cursor.close();
        txtGoals.setText(sb.toString());
    }

    private void loadAndDisplayCertificates() {
        StringBuilder sb = new StringBuilder();
        Cursor cursor = db.rawQuery(
                "SELECT certificate FROM certificates WHERE user_id=?",
                new String[]{userId});
        if (cursor.getCount() == 0) {
            sb.append("자격증이 없습니다.");
        } else {
            while (cursor.moveToNext()) {
                String certificate = cursor.getString(0);
                sb.append("- ").append(certificate).append("\n");
            }
        }
        cursor.close();
        txtCertificates.setText(sb.toString());
    }

    private void loadAndDisplayActivities() {
        StringBuilder sb = new StringBuilder();
        Cursor cursor = db.rawQuery(
                "SELECT name, result FROM activities WHERE user_id=?",
                new String[]{userId});
        if (cursor.getCount() == 0) {
            sb.append("활동 내역이 없습니다.");
        } else {
            while (cursor.moveToNext()) {
                String name = cursor.getString(0);
                String result = cursor.getString(1);
                sb.append("- ").append(name).append(" : ").append(result).append("\n");
            }
        }
        cursor.close();
        txtActivities.setText(sb.toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}
