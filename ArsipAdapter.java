package id.khiaradavita.myskstarget;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // FIX: Diubah ke ImageButton agar sesuai dengan XML kamu
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import id.khiaradavita.myskstarget.R;

import java.util.ArrayList;
import java.util.List;

public class ArsipAdapter extends RecyclerView.Adapter<ArsipAdapter.ViewHolder> {

    private List<ArsipNilai> listAsli;
    private List<ArsipNilai> listFilter;
    private OnActionClickListener listener;

    // Interface untuk mendeteksi aksi edit dan hapus dari MainActivity
    public interface OnActionClickListener {
        void onEditClick(ArsipNilai item, int positionInAsli);
        void onDeleteClick(ArsipNilai item, int positionInAsli);
    }

    public ArsipAdapter(List<ArsipNilai> listAsli, OnActionClickListener listener) {
        this.listAsli = listAsli;
        this.listFilter = new ArrayList<>(listAsli); // 🌟 Balikin ke sini agar fitur filter aman
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ArsipNilai item = listFilter.get(position);

        holder.tvNama.setText(item.getNamaMatkul());
        holder.tvSks.setText(item.getSks() + " SKS");
        holder.tvLetter.setText(item.getNilaiHuruf());
        holder.tvSemester.setText("Semester " + item.getSemester());

        // Cari posisi indeks item yang sebenarnya di listAsli
        int positionInAsli = listAsli.indexOf(item);

        // Aksi Tombol Edit
        if (holder.btnEdit != null) {
            holder.btnEdit.setOnClickListener(v -> {
                if (listener != null && positionInAsli != -1) {
                    listener.onEditClick(item, positionInAsli);
                }
            });
        }

        // Aksi Tombol Hapus
        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null && positionInAsli != -1) {
                    listener.onDeleteClick(item, positionInAsli);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return listFilter.size();
    }

    public void filter(String query) {
        listFilter.clear();
        if (query.isEmpty()) {
            listFilter.addAll(listAsli);
        } else {
            String textCari = query.toLowerCase().trim();
            for (ArsipNilai item : listAsli) {
                String stringSemester = String.valueOf(item.getSemester());
                if (item.getNamaMatkul().toLowerCase().contains(textCari) ||
                        stringSemester.contains(textCari)) {
                    listFilter.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void updateData(List<ArsipNilai> newList) {
        this.listAsli = newList;
        this.listFilter = new ArrayList<>(newList); // Menyuplai ulang 16 data baru ke list yang dibaca RecyclerView
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvSks, tvSemester, tvLetter;
        ImageButton btnEdit, btnDelete; // FIX: Menggunakan tipe ImageButton

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tv_grade_subject_name);
            tvSks = itemView.findViewById(R.id.tv_grade_sks);
            tvSemester = itemView.findViewById(R.id.tv_grade_semester);
            tvLetter = itemView.findViewById(R.id.tv_grade_letter);

            // Mengambil ID tombol aksi murni dari item_grade.xml kamu
            btnEdit = itemView.findViewById(R.id.btn_edit_grade);
            btnDelete = itemView.findViewById(R.id.btn_delete_grade);
        }
    }
}