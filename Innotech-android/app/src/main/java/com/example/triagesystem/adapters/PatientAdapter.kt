package com.example.triagesystem.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triagesystem.R
import com.example.triagesystem.models.Patient

class PatientAdapter(
    private val onViewDetails: (Patient) -> Unit,
    private val onAssignRoom: (Patient) -> Unit,
    private val onDischarge: (Patient) -> Unit
) : ListAdapter<Patient, PatientAdapter.PatientViewHolder>(PatientDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient, parent, false)
        return PatientViewHolder(view)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PatientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.patientCard)
        private val nameText: TextView = itemView.findViewById(R.id.tvPatientName)
        private val ageContactText: TextView = itemView.findViewById(R.id.tvAgeContact)
        private val complaintText: TextView = itemView.findViewById(R.id.tvComplaint)
        private val waitTimeText: TextView = itemView.findViewById(R.id.tvWaitTime)
        private val priorityBadge: TextView = itemView.findViewById(R.id.tvPriorityBadge)
        private val btnViewDetails: Button = itemView.findViewById(R.id.btnViewDetails)
        private val btnAssignRoom: Button = itemView.findViewById(R.id.btnAssignRoom)
        private val btnDischarge: Button = itemView.findViewById(R.id.btnDischarge)

        fun bind(patient: Patient) {
            nameText.text = "👤 ${patient.name}"
            ageContactText.text = "Age: ${patient.age} | Contact: ${patient.contact}"
            complaintText.text = "Complaint: ${patient.complaint}"
            waitTimeText.text = "Wait Time: ${patient.getWaitTime()}"

            // Set priority badge
            priorityBadge.text = patient.getPriorityText()
            priorityBadge.setBackgroundColor(patient.getPriorityColor())
            priorityBadge.setTextColor(Color.WHITE)

            // Set card border color based on priority
            cardView.setCardBackgroundColor(Color.WHITE)

            // Click listeners
            btnViewDetails.setOnClickListener { onViewDetails(patient) }
            btnAssignRoom.setOnClickListener { onAssignRoom(patient) }
            btnDischarge.setOnClickListener { onDischarge(patient) }
        }
    }

    class PatientDiffCallback : DiffUtil.ItemCallback<Patient>() {
        override fun areItemsTheSame(oldItem: Patient, newItem: Patient): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Patient, newItem: Patient): Boolean {
            return oldItem == newItem
        }
    }
}