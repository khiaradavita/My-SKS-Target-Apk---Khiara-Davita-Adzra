package id.khiaradavita.myskstarget;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import id.khiaradavita.myskstarget.R;

import java.util.List;

public class SimulasiAdapter extends RecyclerView.Adapter<SimulasiAdapter.ViewHolder> {

    private List<MatkulSimulasi> list;
    private OnItemDeleteListener deleteListener;

    public interface OnItemDeleteListener {
        void onItemDelete(int position);
    }

    public SimulasiAdapter(List<MatkulSimulasi> list, OnItemDeleteListener deleteListener) {
        this.list = list;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MatkulSimulasi item = list.get(position);

        holder.tvNama.setText(item.getNama());
        holder.tvSks.setText(item.getSks() + " SKS");
        holder.tvGrade.setText(item.getGrade());

        // Menggunakan holder.getAdapterPosition() agar posisi hapus data selalu akurat real-time
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                int currentPos = holder.getAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    deleteListener.onItemDelete(currentPos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvSks, tvGrade;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tv_subject_name);
            tvSks = itemView.findViewById(R.id.tv_subject_sks);
            tvGrade = itemView.findViewById(R.id.tv_subject_grade);
            btnDelete = itemView.findViewById(R.id.btn_delete_subject);
        }
    }
}