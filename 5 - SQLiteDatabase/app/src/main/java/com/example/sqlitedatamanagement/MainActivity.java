package com.example.sqlitedatamanagement;

import android.os.Bundle;
import android.database.Cursor;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    TextInputEditText etId, etName, etDepartment, etMarks;
    RecyclerView recyclerView;
    TextView tvEmptyState, tvRecordCount;
    DatabaseHelper db;
    StudentAdapter studentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        etId = findViewById(R.id.etId);
        etName = findViewById(R.id.etName);
        etDepartment = findViewById(R.id.etDepartment);
        etMarks = findViewById(R.id.etMarks);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvRecordCount = findViewById(R.id.tvRecordCount);

        setupRecyclerView();

        findViewById(R.id.btnInsert).setOnClickListener(v -> insert());
        findViewById(R.id.btnUpdate).setOnClickListener(v -> update());
        findViewById(R.id.btnDelete).setOnClickListener(v -> delete());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearForm());

        loadStudents();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentAdapter = new StudentAdapter(new ArrayList<>(), student -> {
            // When a student card is clicked, populate form for quick edit/delete
            etId.setText(String.valueOf(student.getId()));
            etName.setText(student.getName());
            etDepartment.setText(student.getDepartment());
            etMarks.setText(String.valueOf(student.getMarks()));
            showSnackbar("Loaded student #" + student.getId() + " for editing");
        });
        recyclerView.setAdapter(studentAdapter);
    }

    private void loadStudents() {
        List<Student> studentList = new ArrayList<>();
        Cursor c = db.viewData();

        if (c.moveToFirst()) {
            do {
                studentList.add(new Student(
                        c.getInt(0),
                        c.getString(1),
                        c.getString(2),
                        c.getDouble(3)
                ));
            } while (c.moveToNext());
        }
        c.close();

        studentAdapter.updateData(studentList);
        tvRecordCount.setText(studentList.size() + (studentList.size() == 1 ? " record" : " records"));

        if (studentList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private boolean validate() {
        if (isEmpty(etId) || isEmpty(etName) || isEmpty(etDepartment) || isEmpty(etMarks)) {
            showSnackbar("Please fill in all fields");
            return false;
        }
        return true;
    }

    private boolean isEmpty(TextInputEditText editText) {
        return editText.getText() == null || editText.getText().toString().trim().isEmpty();
    }

    private void insert() {
        if (!validate()) return;

        try {
            int id = Integer.parseInt(etId.getText().toString().trim());
            String name = etName.getText().toString().trim();
            String dept = etDepartment.getText().toString().trim();
            double marks = Double.parseDouble(etMarks.getText().toString().trim());

            boolean result = db.insertData(id, name, dept, marks);
            if (result) {
                showSnackbar("Student inserted successfully");
                loadStudents();
                clearForm();
            } else {
                showSnackbar("Error: Student ID already exists");
            }
        } catch (NumberFormatException e) {
            showSnackbar("Please enter valid numeric ID and marks");
        }
    }

    private void update() {
        if (!validate()) return;

        try {
            int id = Integer.parseInt(etId.getText().toString().trim());
            String name = etName.getText().toString().trim();
            String dept = etDepartment.getText().toString().trim();
            double marks = Double.parseDouble(etMarks.getText().toString().trim());

            boolean result = db.updateData(id, name, dept, marks);
            if (result) {
                showSnackbar("Student updated successfully");
                loadStudents();
                clearForm();
            } else {
                showSnackbar("Error: Student ID not found");
            }
        } catch (NumberFormatException e) {
            showSnackbar("Please enter valid numeric ID and marks");
        }
    }

    private void delete() {
        if (isEmpty(etId)) {
            showSnackbar("Enter or select a Student ID to delete");
            return;
        }

        try {
            int id = Integer.parseInt(etId.getText().toString().trim());
            boolean result = db.deleteData(id);
            if (result) {
                showSnackbar("Student deleted successfully");
                loadStudents();
                clearForm();
            } else {
                showSnackbar("Error: Student ID not found");
            }
        } catch (NumberFormatException e) {
            showSnackbar("Please enter a valid numeric ID");
        }
    }

    private void clearForm() {
        etId.setText("");
        etName.setText("");
        etDepartment.setText("");
        etMarks.setText("");
        etId.requestFocus();
    }

    private void showSnackbar(String message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show();
    }
}
