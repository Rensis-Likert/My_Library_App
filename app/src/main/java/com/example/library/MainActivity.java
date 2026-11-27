package com.example.bookshelf;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private BookAdapter adapter;
    private TextView tvTotalBooks;
    private TextInputEditText etSearch;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        tvTotalBooks = findViewById(R.id.tvTotalBooks);
        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerViewBooks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        ExtendedFloatingActionButton fabAddBook = findViewById(R.id.fabAddBook);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookAdapter(this, new ArrayList<>(), new BookAdapter.OnBookActionListener() {
            @Override
            public void onEditBook(Book book) {
                showBookBottomSheet(book);
            }

            @Override
            public void onDeleteBook(Book book) {
                confirmAndDeleteBook(book);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAddBook.setOnClickListener(v -> showBookBottomSheet(null));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshBooks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        refreshBooks();
    }

    private void refreshBooks() {
        String query = etSearch.getText() != null ? etSearch.getText().toString() : "";
        List<Book> books = dbHelper.getBooks(query);
        adapter.updateData(books);

        int totalCount = dbHelper.getTotalBookCount();
        tvTotalBooks.setText("Total: " + totalCount);

        if (books.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void showBookBottomSheet(@Nullable Book existingBook) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_book, null);
        dialog.setContentView(sheetView);

        TextView tvSheetTitle = sheetView.findViewById(R.id.tvSheetTitle);
        TextInputLayout tilTitle = sheetView.findViewById(R.id.tilTitle);
        TextInputLayout tilAuthor = sheetView.findViewById(R.id.tilAuthor);
        TextInputLayout tilYear = sheetView.findViewById(R.id.tilYear);

        TextInputEditText etTitle = sheetView.findViewById(R.id.etTitle);
        TextInputEditText etAuthor = sheetView.findViewById(R.id.etAuthor);
        TextInputEditText etYear = sheetView.findViewById(R.id.etYear);
        SwitchMaterial switchAvailable = sheetView.findViewById(R.id.switchAvailable);
        MaterialButton btnSaveBook = sheetView.findViewById(R.id.btnSaveBook);

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        tilYear.setHint("Publication Year (1000 - " + currentYear + ")");

        if (existingBook != null) {
            tvSheetTitle.setText("Update Book");
            btnSaveBook.setText("Update Book");
            etTitle.setText(existingBook.getTitle());
            etAuthor.setText(existingBook.getAuthor());
            etYear.setText(String.valueOf(existingBook.getYearPublished()));
            switchAvailable.setChecked(existingBook.isAvailable());
        }

        btnSaveBook.setOnClickListener(v -> {
            tilTitle.setError(null);
            tilAuthor.setError(null);
            tilYear.setError(null);

            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String author = etAuthor.getText() != null ? etAuthor.getText().toString().trim() : "";
            String yearStr = etYear.getText() != null ? etYear.getText().toString().trim() : "";
            boolean isAvailable = switchAvailable.isChecked();

            boolean isValid = true;

            if (title.isEmpty()) {
                tilTitle.setError("Title cannot be empty");
                isValid = false;
            }
            if (author.isEmpty()) {
                tilAuthor.setError("Author cannot be empty");
                isValid = false;
            }
            if (yearStr.isEmpty()) {
                tilYear.setError("Publication year cannot be empty");
                isValid = false;
            }

            int year = 0;
            if (!yearStr.isEmpty()) {
                try {
                    year = Integer.parseInt(yearStr);
                    if (year < 1000 || year > currentYear) {
                        tilYear.setError("Year must be between 1000 and " + currentYear);
                        isValid = false;
                    }
                } catch (NumberFormatException e) {
                    tilYear.setError("Enter a valid year");
                    isValid = false;
                }
            }

            if (!isValid) return;

            if (existingBook == null) {
                dbHelper.addBook(title, author, year, isAvailable);
                Snackbar.make(recyclerView, "Added \"" + title + "\"", Snackbar.LENGTH_SHORT).show();
            } else {
                dbHelper.updateBook(existingBook.getId(), title, author, year, isAvailable);
                Snackbar.make(recyclerView, "Updated \"" + title + "\"", Snackbar.LENGTH_SHORT).show();
            }

            refreshBooks();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void confirmAndDeleteBook(Book book) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Book")
                .setMessage("Are you sure you want to remove \"" + book.getTitle() + "\" from your library?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBook(book.getId());
                    refreshBooks();
                    Snackbar.make(recyclerView, "Book deleted", Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }
}