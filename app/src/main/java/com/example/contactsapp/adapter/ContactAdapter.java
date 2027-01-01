package com.example.contactsapp.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contactsapp.R;
import com.example.contactsapp.data.Contact;

import java.util.ArrayList;
import java.util.List;

// Adapter للـ RecyclerView يدعم عرض Linear وGrid
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    private static final int VIEW_TYPE_LINEAR = 0;
    private static final int VIEW_TYPE_GRID = 1;

    private List<Contact> contacts = new ArrayList<>();
    private boolean isGridMode = false;
    private final OnContactClickListener listener;

    public interface OnContactClickListener {
        void onContactClick(Contact contact);
    }

    public ContactAdapter(OnContactClickListener listener) {
        this.listener = listener;
    }

    public void setContacts(List<Contact> newContacts) {
        this.contacts = newContacts != null ? newContacts : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setGridMode(boolean isGridMode) {
        this.isGridMode = isGridMode;
        notifyDataSetChanged();
    }

    public Contact getContactAt(int position) {
        return contacts.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        return isGridMode ? VIEW_TYPE_GRID : VIEW_TYPE_LINEAR;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = (viewType == VIEW_TYPE_GRID)
                ? R.layout.item_contact_grid
                : R.layout.item_contact_linear;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.bind(contact, listener);
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvAvatar;
        private final TextView tvName;
        private final TextView tvPhone;
        private final TextView tvCategory;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvCategory = itemView.findViewById(R.id.tvCategory);
        }

        public void bind(Contact contact, OnContactClickListener listener) {
            String name = contact.getName();
            String initial = (name != null && !name.trim().isEmpty())
                    ? String.valueOf(name.trim().charAt(0)).toUpperCase()
                    : "?";

            tvAvatar.setText(initial);
            tvAvatar.setBackgroundTintList(ColorStateList.valueOf(contact.getAvatarColor()));
            tvName.setText(name);
            tvPhone.setText(contact.getPhone());
            tvCategory.setText(contact.getCategory());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onContactClick(contact);
                }
            });
        }
    }
}