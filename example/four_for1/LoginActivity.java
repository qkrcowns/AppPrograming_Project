package com.example.four_for1;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText editId, editPassword;
    Button btnAction, btnSwitchMode;
    TextView titleText;
    boolean isLoginMode = true;

    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.loginactivity);

        db = openOrCreateDatabase("UserDB", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS users (id TEXT PRIMARY KEY, password TEXT);");

        editId = findViewById(R.id.edit_id);
        editPassword = findViewById(R.id.edit_password);
        btnAction = findViewById(R.id.btn_action);
        btnSwitchMode = findViewById(R.id.btn_switch_mode);
        titleText = findViewById(R.id.title_text);

        btnAction.setOnClickListener(v -> {
            String id = editId.getText().toString();
            String pw = editPassword.getText().toString();

            if (id.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "아이디와 비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isLoginMode) {

                // 로그인 모드
                Cursor cursor = db.rawQuery("SELECT * FROM users WHERE id=? AND password=?", new String[]{id, pw});
                if (cursor.moveToFirst()) {
                    Toast.makeText(this, "로그인 성공", Toast.LENGTH_SHORT).show();

                    // 성공시 정보 저장
                    getSharedPreferences("user_prefs", MODE_PRIVATE)
                            .edit()
                            .putString("user_id", id)
                            .apply();

                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("user_id", id);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "로그인 실패", Toast.LENGTH_SHORT).show();
                }
                cursor.close();
            } else {

                // 회원가입 모드
                Cursor cursor = db.rawQuery("SELECT * FROM users WHERE id=?", new String[]{id});
                if (cursor.moveToFirst()) {
                    Toast.makeText(this, "이미 존재하는 아이디입니다.", Toast.LENGTH_SHORT).show();
                } else {
                    ContentValues values = new ContentValues();
                    values.put("id", id);
                    values.put("password", pw);
                    db.insert("users", null, values);
                    Toast.makeText(this, "회원가입 완료!", Toast.LENGTH_SHORT).show();
                    isLoginMode = true;
                    updateMode();
                }
                cursor.close();
            }
        });

        btnSwitchMode.setOnClickListener(v -> {     // 모드 확인하며 모드 변경 호출
            isLoginMode = !isLoginMode;
            updateMode();
        });

        updateMode();
    }

    private void updateMode() {     // 버튼 텍스트 변경
        if (isLoginMode) {
            titleText.setText("로그인");
            btnAction.setText("로그인");
            btnSwitchMode.setText("회원가입하기");
        } else {
            titleText.setText("회원가입");
            btnAction.setText("회원가입 완료");
            btnSwitchMode.setText("로그인으로 돌아가기");
        }
    }
}