package com.qrattendance.system.adapters;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.qrattendance.system.R;
import com.qrattendance.system.models.AttendanceRecord;

import java.util.List;

/**
 * AttendanceHistoryAdapter - RecyclerView adapter for displaying attendance records
 * Uses the item_attendance.xml layout with Material Design 3 styling
 */
public class AttendanceHistoryAdapter extends RecyclerView.Adapter<AttendanceHistoryAdapter.AttendanceViewHolder> {

    private final List<AttendanceRecord> recordList;
    private OnAttendanceClickListener clickListener;

    public interface OnAttendanceClickListener {
        void onAttendanceClick(AttendanceRecord record);
    }

    public AttendanceHistoryAdapter(List<AttendanceRecord> recordList) {
        this.recordList = recordList;
    }

    public void setOnAttendanceClickListener(OnAttendanceClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        AttendanceRecord record = recordList.get(position);
        holder.bind(record, clickListener);
    }

    @Override
    public int getItemCount() {
        return recordList.size();
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateText;
        private final TextView statusText;
        private final TextView timeInText;
        private final TextView studentInfoText;
        private final ImageView statusIcon;
        private final CardView cardView;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.attendanceDateText);
            statusText = itemView.findViewById(R.id.attendanceStatusText);
            timeInText = itemView.findViewById(R.id.attendanceTimeInText);
            studentInfoText = itemView.findViewById(R.id.attendanceStudentInfoText);
            statusIcon = itemView.findViewById(R.id.attendanceStatusIcon);
            cardView = itemView.findViewById(R.id.attendanceCardView);
        }

        public void bind(final AttendanceRecord record, final OnAttendanceClickListener listener) {
            // Format date for display
            String displayDate = formatDisplayDate(record.getDate());
            dateText.setText(displayDate);

            // Status with color coding
            String status = record.getStatus() != null ? record.getStatus() : "unknown";
            String displayStatus = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
            statusText.setText(displayStatus);

            // Color code the status and set icon
            int statusColor;
            int statusIconRes;
            switch (status.toLowerCase()) {
                case "present":
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.status_present);
                    statusIconRes = R.drawable.ic_check_circle;
                    break;
                case "late":
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.status_late);
                    statusIconRes = R.drawable.ic_schedule;
                    break;
                case "absent":
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.status_absent);
                    statusIconRes = R.drawable.ic_cancel;
                    break;
                default:
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.text_secondary);
                    statusIconRes = R.drawable.ic_schedule_small;
                    break;
            }
            statusText.setTextColor(statusColor);
            
            // Set status icon tint
            if (statusIcon != null) {
                statusIcon.setImageResource(statusIconRes);
                statusIcon.setColorFilter(statusColor, android.graphics.PorterDuff.Mode.SRC_IN);
            }

            // Time in
            timeInText.setText("Time In: " + (record.getTimeIn() != null ? record.getTimeIn() : "N/A"));

            // Student info (optional, for admin view)
            if (record.getStudentName() != null && !record.getStudentName().isEmpty()) {
                studentInfoText.setVisibility(View.VISIBLE);
                studentInfoText.setText(record.getStudentName() + " (" + record.getStudentId() + ")");
            } else {
                studentInfoText.setVisibility(View.GONE);
            }

            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAttendanceClick(record);
                }
            });
        }

        /**
         * Format a date from yyyy-MM-dd to a more readable format.
         */
        private String formatDisplayDate(String dateStr) {
            if (dateStr == null || dateStr.isEmpty()) return "N/A";
            try {
                java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
                java.util.Date date = inputFormat.parse(dateStr);
                java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault());
                return outputFormat.format(date);
            } catch (Exception e) {
                return dateStr;
            }
        }
    }
}