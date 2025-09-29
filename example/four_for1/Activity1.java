package com.example.four_for1;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class Activity1 extends AppCompatActivity {

    EditText edtGoal, edtGoalPeriod;
    RadioGroup radioGroup;
    Button btnSave, btnDelete;
    ListView listGoals;
    ArrayAdapter<String> adapter;
    ArrayList<String> goalList = new ArrayList<>();
    ArrayList<Integer> goalIds = new ArrayList<>();
    SQLiteDatabase db;
    String userId;
    int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity1);

        // UI 연결
        edtGoal = findViewById(R.id.edt_goal);
        edtGoalPeriod = findViewById(R.id.edt_goal_period);
        radioGroup = findViewById(R.id.radio_group_status);
        btnSave = findViewById(R.id.btn_save_goal);
        btnDelete = findViewById(R.id.btn_delete_goal);
        listGoals = findViewById(R.id.list_goals);

        // 유저 아이디 받기
        userId = getIntent().getStringExtra("user_id");

        // DB 열기
        db = openOrCreateDatabase("UserDB", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS study_goals (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, goal TEXT, period TEXT, status TEXT)");

        // 어댑터 설정
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, goalList);
        listGoals.setAdapter(adapter);
        listGoals.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        loadGoalsFromDB();

        // 리스트 항목 선택 시
        listGoals.setOnItemClickListener((parent, view, position, id) -> selectedPosition = position);

        // 저장
        btnSave.setOnClickListener(v -> {
            String goal = edtGoal.getText().toString().trim();
            String period = edtGoalPeriod.getText().toString().trim();
            String status = getSelectedStatus();

            if (goal.isEmpty() || period.isEmpty() || status == null) {
                Toast.makeText(this, "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("goal", goal);
            values.put("period", period);
            values.put("status", status);
            long newId = db.insert("study_goals", null, values);

            goalList.add(goal + " (" + period + ") - " + status);
            goalIds.add((int) newId);
            adapter.notifyDataSetChanged();

            edtGoal.setText("");
            edtGoalPeriod.setText("");
            radioGroup.clearCheck();
        });

        // 삭제
        btnDelete.setOnClickListener(v -> {
            if (selectedPosition >= 0 && selectedPosition < goalList.size()) {
                int goalId = goalIds.get(selectedPosition);
                db.delete("study_goals", "id=?", new String[]{String.valueOf(goalId)});
                goalList.remove(selectedPosition);
                goalIds.remove(selectedPosition);
                adapter.notifyDataSetChanged();
                listGoals.clearChoices();
                selectedPosition = -1;
            } else {
                Toast.makeText(this, "삭제할 목표를 선택하세요.", Toast.LENGTH_SHORT).show();
            }
        });

        Button j_btn_activity = (Button) findViewById(R.id.btn_main1);
        j_btn_activity.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Intent intent = new Intent(Activity1.this, MainActivity.class);
                startActivity(intent);
            }
        });

        edtGoalPeriod.setOnClickListener(v -> showDatePicker());

        // 한 영 전환 사이드바
        edtGoal.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.showSoftInput(edtGoal, InputMethodManager.SHOW_IMPLICIT);

    }

    private void loadGoalsFromDB() {
        goalList.clear();
        goalIds.clear();
        Cursor cursor = db.rawQuery("SELECT id, goal, period, status FROM study_goals WHERE user_id=?", new String[]{userId});
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String goal = cursor.getString(1);
            String period = cursor.getString(2);
            String status = cursor.getString(3);
            goalList.add(goal + " (" + period + ") - " + status);
            goalIds.add(id);
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private String getSelectedStatus() {
        int checkedId = radioGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.radio_planned) return "진행예정";
        if (checkedId == R.id.radio_in_progress) return "진행중";
        if (checkedId == R.id.radio_completed) return "완료";
        return null;
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, y, m, d) -> edtGoalPeriod.setText(y + "-" + String.format("%02d", m + 1) + "-" + String.format("%02d", d)),
                year, month, day);
        datePickerDialog.show();
    }
}
