package com.example.four_for1;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class Activity4 extends AppCompatActivity {

    EditText edtName, edtResult;
    Button btnAdd, btnDelete;
    ListView listActivities;
    ArrayAdapter<String> adapter;
    ArrayList<String> activityList = new ArrayList<>();
    int selectedPosition = -1;
    SQLiteDatabase db;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity4);

        edtName = findViewById(R.id.edt_activity_name);
        edtResult = findViewById(R.id.edt_activity_result);
        btnAdd = findViewById(R.id.btn_add_activity);
        btnDelete = findViewById(R.id.btn_delete_activity);
        listActivities = findViewById(R.id.list_activities);

        userId = getIntent().getStringExtra("user_id");

        db = openOrCreateDatabase("UserDB", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS activities (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, name TEXT, result TEXT)");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, activityList);
        listActivities.setAdapter(adapter);
        listActivities.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        loadActivitiesFromDB();

        listActivities.setOnItemClickListener((parent, view, position, id) -> selectedPosition = position);

        btnAdd.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String result = edtResult.getText().toString().trim();

            if (!name.isEmpty() && !result.isEmpty()) {
                ContentValues values = new ContentValues();
                values.put("user_id", userId);
                values.put("name", name);
                values.put("result", result);
                db.insert("activities", null, values);

                activityList.add(name + " - " + result);
                adapter.notifyDataSetChanged();

                edtName.setText("");
                edtResult.setText("");
            } else {
                Toast.makeText(this, "이름과 결과를 입력해주세요", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (selectedPosition >= 0 && selectedPosition < activityList.size()) {
                String selectedItem = activityList.get(selectedPosition);
                String nameToDelete = selectedItem.split(" - ")[0];

                db.delete("activities", "user_id=? AND name=?", new String[]{userId, nameToDelete});
                activityList.remove(selectedPosition);
                adapter.notifyDataSetChanged();
                selectedPosition = -1;
                listActivities.clearChoices();
            } else {
                Toast.makeText(this, "삭제할 항목을 선택하세요", Toast.LENGTH_SHORT).show();
            }
        });

        Button j_btn_activity = (Button) findViewById(R.id.btn_main4);
        j_btn_activity.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Intent intent = new Intent(Activity4.this, MainActivity.class);
                startActivity(intent);
            }
        });

        edtName.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.showSoftInput(edtName, InputMethodManager.SHOW_IMPLICIT);

        edtResult.requestFocus();
        InputMethodManager imn = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imn.showSoftInput(edtResult, InputMethodManager.SHOW_IMPLICIT);
    }

    private void loadActivitiesFromDB() {
        activityList.clear();
        Cursor cursor = db.rawQuery("SELECT name, result FROM activities WHERE user_id=?", new String[]{userId});
        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            String result = cursor.getString(1);
            activityList.add(name + " - " + result);
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}

