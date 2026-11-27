package com.example.bookshelf;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookActionListener {
        void onEditBook(Book book);
        void onDeleteBook(Book book);
    }

    private final Context context;
    private List<Book> books;
    private final OnBookActionListener listener;

    public BookAdapter(Context context, List<Book> books, OnBookActionListener listener) {
        this.context = context;
        this.books = books;
        this.listener = listener;
    }

    public void updateData(List<Book> updatedBooks) {
        this.books = updatedBooks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthorYear.setText(book.getAuthor() + " • " + book.getYearPublished());

        if (book.isAvailable()) {
            holder.tvBadge.setText("Available");
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_available_text));
            holder.tvBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_available_bg)));
        } else {
            holder.tvBadge.setText("Checked Out");
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_unavailable_text));
            holder.tvBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_unavailable_bg)));
        }

        holder.itemView.setOnClickListener(v -> listener.onEditBook(book));
        holder.btnEdit.setOnClickListener(v -> listener.onEditBook(book));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteBook(book));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthorYear, tvBadge;
        ImageButton btnEdit, btnDelete;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvBookTitle);
            tvAuthorYear = itemView.findViewById(R.id.tvBookAuthorYear);
            tvBadge = itemView.findViewById(R.id.tvAvailabilityBadge);
            btnEdit = itemView.findViewById(R.id.btnEditBook);
            btnDelete = itemView.findViewById(R.id.btnDeleteBook);
        }
    }
}