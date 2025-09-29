package com.example.four_for1;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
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

public class Activity2 extends AppCompatActivity {

    EditText edtCertificate;
    Button btnAdd, btnDelete;
    ListView listCertificates;
    ArrayAdapter<String> adapter;
    ArrayList<String> certificateList = new ArrayList<>();

    SQLiteDatabase db;
    String userId;
    int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity2);

        edtCertificate = findViewById(R.id.edt_certificate);
        btnAdd = findViewById(R.id.btn_add_certificate);
        btnDelete = findViewById(R.id.btn_delete_certificate);
        listCertificates = findViewById(R.id.list_certificates);

        userId = getIntent().getStringExtra("user_id");

        db = openOrCreateDatabase("UserDB", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS certificates (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id TEXT, certificate TEXT)");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, certificateList);
        listCertificates.setAdapter(adapter);
        listCertificates.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        loadCertificatesFromDB();

        listCertificates.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
        });

        btnAdd.setOnClickListener(v -> {
            String certName = edtCertificate.getText().toString().trim();
            if (!certName.isEmpty()) {
                ContentValues values = new ContentValues();
                values.put("user_id", userId);
                values.put("certificate", certName);
                db.insert("certificates", null, values);

                certificateList.add(certName);
                adapter.notifyDataSetChanged();
                edtCertificate.setText("");
            } else {
                Toast.makeText(this, "자격증명을 입력하세요.", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (selectedPosition >= 0 && selectedPosition < certificateList.size()) {
                String certToDelete = certificateList.get(selectedPosition);
                db.delete("certificates", "user_id=? AND certificate=?", new String[]{userId, certToDelete});
                certificateList.remove(selectedPosition);
                adapter.notifyDataSetChanged();
                selectedPosition = -1;
                listCertificates.clearChoices();
            } else {
                Toast.makeText(this, "삭제할 자격증을 선택하세요.", Toast.LENGTH_SHORT).show();
            }
        });

        Button j_btn_activity = (Button) findViewById(R.id.btn_main2);
        j_btn_activity.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Intent intent = new Intent(Activity2.this, MainActivity.class);
                startActivity(intent);
            }
        });
        edtCertificate.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.showSoftInput(edtCertificate, InputMethodManager.SHOW_IMPLICIT);
    }
    public void onClicked_intent(View view){
        Intent intent = null;

        if (view.getId() == R.id.btn_web1){
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.korcham.net"));
        }
        if (view.getId() == R.id.btn_web2){
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.q-net.or.kr"));
        }
        if (view.getId() == R.id.btn_web3){
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.kca.kr"));
        }
        if(intent != null){
            startActivity(intent);
        }
    }

    private void openWeb(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    private void loadCertificatesFromDB() {
        certificateList.clear();
        Cursor cursor = db.rawQuery("SELECT certificate FROM certificates WHERE user_id=?", new String[]{userId});
        while (cursor.moveToNext()) {
            String cert = cursor.getString(0);
            certificateList.add(cert);
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}
