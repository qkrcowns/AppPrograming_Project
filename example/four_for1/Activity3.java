package com.example.four_for1;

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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class Activity3 extends AppCompatActivity {

    EditText edtSubject, edtGrade;
    Button btnSave, btnDelete;
    ListView listGrades;
    ArrayAdapter<String> adapter;
    ArrayList<String> gradeList = new ArrayList<>();

    SQLiteDatabase db;
    String userId;
    int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity3);

        edtSubject = findViewById(R.id.edt_subject);
        edtGrade = findViewById(R.id.edt_grade);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);
        listGrades = findViewById(R.id.list_grades);

        userId = getIntent().getStringExtra("user_id");


        db = openOrCreateDatabase("UserDB", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS grades (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, subject TEXT, grade TEXT)");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, gradeList);
        listGrades.setAdapter(adapter);
        listGrades.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        loadGradesFromDB();

        listGrades.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
        });

        btnSave.setOnClickListener(v -> {
            String subject = edtSubject.getText().toString().trim();
            String grade = edtGrade.getText().toString().trim();

            if (!subject.isEmpty() && !grade.isEmpty()) {
                ContentValues values = new ContentValues();
                values.put("user_id", userId);
                values.put("subject", subject);
                values.put("grade", grade);
                db.insert("grades", null, values);

                gradeList.add(subject + " - " + grade);
                adapter.notifyDataSetChanged();

                edtSubject.setText("");
                edtGrade.setText("");
            } else {
                Toast.makeText(this, "과목명과 학점을 입력해주세요", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (selectedPosition >= 0 && selectedPosition < gradeList.size()) {
                String selectedItem = gradeList.get(selectedPosition);
                String subjectToDelete = selectedItem.split(" - ")[0];

                db.delete("grades", "user_id=? AND subject=?", new String[]{userId, subjectToDelete});
                gradeList.remove(selectedPosition);
                adapter.notifyDataSetChanged();
                selectedPosition = -1;
                listGrades.clearChoices();
            } else {
                Toast.makeText(this, "삭제할 항목을 선택하세요.", Toast.LENGTH_SHORT).show();
            }
        });

        Button j_btn_activity = (Button) findViewById(R.id.btn_main3);
        j_btn_activity.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Intent intent = new Intent(Activity3.this, MainActivity.class);
                startActivity(intent);
            }
        });
        edtSubject.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.showSoftInput(edtSubject, InputMethodManager.SHOW_IMPLICIT);
    }

    private void loadGradesFromDB() {
        gradeList.clear();
        Cursor cursor = db.rawQuery("SELECT subject, grade FROM grades WHERE user_id=?", new String[]{userId});
        while (cursor.moveToNext()) {
            String subject = cursor.getString(0);
            String grade = cursor.getString(1);
            gradeList.add(subject + " - " + grade);
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}
