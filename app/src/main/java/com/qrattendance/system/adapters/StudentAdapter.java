package com.qrattendance.system.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.qrattendance.system.R;
import com.qrattendance.system.models.Student;

import java.util.List;

/**
 * StudentAdapter - RecyclerView adapter for displaying students
 * Uses the item_student.xml layout with Material Design 3 styling
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private final List<Student> studentList;
    private OnStudentClickListener clickListener;

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
        void onStudentLongClick(Student student);
        void onStudentQrClick(Student student);
    }

    public StudentAdapter(List<Student> studentList) {
        this.studentList = studentList;
    }

    public void setOnStudentClickListener(OnStudentClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student, clickListener);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final TextView studentNameText;
        private final TextView studentIdText;
        private final TextView gradeSectionText;
        private final TextView studentInitialText;
        private final ImageView viewStudentButton;
        private final ImageView editStudentButton;
        private final ImageView qrStudentButton;
        private final ImageView deleteStudentButton;
        private final CardView cardView;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            studentNameText = itemView.findViewById(R.id.studentNameText);
            studentIdText = itemView.findViewById(R.id.studentIdText);
            gradeSectionText = itemView.findViewById(R.id.gradeSectionText);
            studentInitialText = itemView.findViewById(R.id.studentInitialText);
            viewStudentButton = itemView.findViewById(R.id.viewStudentButton);
            editStudentButton = itemView.findViewById(R.id.editStudentButton);
            qrStudentButton = itemView.findViewById(R.id.qrStudentButton);
            deleteStudentButton = itemView.findViewById(R.id.deleteStudentButton);
            cardView = itemView.findViewById(R.id.studentCardView);
        }

        public void bind(final Student student, final OnStudentClickListener listener) {
            String fullName = student.getFullName() != null ? student.getFullName() : "N/A";
            studentNameText.setText(fullName);
            studentIdText.setText("ID: " + (student.getStudentId() != null ? student.getStudentId() : "N/A"));

            String gradeInfo = (student.getGradeLevel() != null ? student.getGradeLevel() : "N/A")
                    + " / " + (student.getSection() != null ? student.getSection() : "N/A");
            gradeSectionText.setText(gradeInfo);

            // Set initials
            String initials = getInitials(fullName);
            if (studentInitialText != null) {
                studentInitialText.setText(initials);
            }

            // Card click -> navigate to profile
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStudentClick(student);
                }
            });

            cardView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onStudentLongClick(student);
                    return true;
                }
                return false;
            });

            // Quick action buttons
            if (viewStudentButton != null) {
                viewStudentButton.setOnClickListener(v -> {
                    if (listener != null) listener.onStudentClick(student);
                });
            }

            if (qrStudentButton != null) {
                qrStudentButton.setOnClickListener(v -> {
                    // Navigate to QR activity directly
                    if (listener != null) listener.onStudentQrClick(student);
                });
            }

            if (deleteStudentButton != null) {
                deleteStudentButton.setOnClickListener(v -> {
                    if (listener != null) listener.onStudentLongClick(student);
                });
            }
        }

        /**
         * Get initials from a full name
         */
        private String getInitials(String fullName) {
            if (fullName == null || fullName.equals("N/A")) return "?";
            String[] parts = fullName.split(" ");
            StringBuilder initials = new StringBuilder();
            for (String part : parts) {
                if (!part.isEmpty()) {
                    initials.append(Character.toUpperCase(part.charAt(0)));
                }
            }
            return initials.length() > 2 ? initials.substring(0, 2) : initials.toString();
        }
    }
}