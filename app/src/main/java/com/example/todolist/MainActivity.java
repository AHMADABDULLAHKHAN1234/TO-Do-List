package com.example.todolist;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ExtendedFloatingActionButton fab;
    private LinearLayout emptyState;
    private ArrayList<Task> taskList;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fab);
        emptyState = findViewById(R.id.emptyState);

        taskList = new ArrayList<>();
        
        adapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onDeleteClick(int position) {
                removeTask(position);
            }

            @Override
            public void onStatusChange(int position, boolean isCompleted) {
                // Future DB updates
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Add Swipe to Delete functionality
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                removeTask(viewHolder.getAdapterPosition());
            }
        }).attachToRecyclerView(recyclerView);

        updateEmptyState();

        fab.setOnClickListener(v -> showAddTaskDialog());
    }

    private void removeTask(int position) {
        if (position >= 0 && position < taskList.size()) {
            taskList.remove(position);
            adapter.notifyItemRemoved(position);
            adapter.notifyItemRangeChanged(position, taskList.size() - position);
            updateEmptyState();
        }
    }

    private void showAddTaskDialog() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_add_task, null);
        bottomSheetDialog.setContentView(view);

        TextInputEditText taskEditText = view.findViewById(R.id.taskEditText);
        MaterialButton saveBtn = view.findViewById(R.id.saveBtn);
        ChipGroup priorityChipGroup = view.findViewById(R.id.priorityChipGroup);

        saveBtn.setOnClickListener(v -> {
            String text = taskEditText.getText() != null ? taskEditText.getText().toString().trim() : "";
            if (!text.isEmpty()) {
                int priority = 0; // Default Low
                int checkedId = priorityChipGroup.getCheckedChipId();
                if (checkedId == R.id.chipMedium) priority = 1;
                else if (checkedId == R.id.chipHigh) priority = 2;

                taskList.add(new Task(text, false, priority));
                adapter.notifyItemInserted(taskList.size() - 1);
                recyclerView.scrollToPosition(taskList.size() - 1);
                updateEmptyState();
                bottomSheetDialog.dismiss();
            } else {
                Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show();
            }
        });

        bottomSheetDialog.show();
    }

    private void updateEmptyState() {
        if (taskList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}
