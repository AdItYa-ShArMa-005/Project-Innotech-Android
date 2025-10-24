package com.example.triagesystem.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triagesystem.R
import com.example.triagesystem.models.Room

class RoomAdapter(
    private val onRoomClick: ((Room) -> Unit)? = null
) : ListAdapter<Room, RoomAdapter.RoomViewHolder>(RoomDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RoomViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.roomCard)
        private val roomNumberText: TextView = itemView.findViewById(R.id.tvRoomNumber)
        private val patientNameText: TextView = itemView.findViewById(R.id.tvPatientName)
        private val statusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)

        fun bind(room: Room) {
            roomNumberText.text = "🚪 ${room.roomNumber}"

            if (room.isAvailable()) {
                patientNameText.text = "No patient assigned"
                patientNameText.setTextColor(Color.GRAY)
                statusBadge.text = "AVAILABLE"
                statusBadge.setBackgroundColor(Color.parseColor("#66BB6A"))
                cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
            } else {
                patientNameText.text = room.assignedPatientName ?: "Unknown Patient"
                patientNameText.setTextColor(Color.BLACK)
                statusBadge.text = "OCCUPIED"
                statusBadge.setBackgroundColor(Color.parseColor("#EF5350"))
                cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"))
            }

            statusBadge.setTextColor(Color.WHITE)

            // Click listener
            onRoomClick?.let { clickListener ->
                itemView.setOnClickListener { clickListener(room) }
            }
        }
    }

    class RoomDiffCallback : DiffUtil.ItemCallback<Room>() {
        override fun areItemsTheSame(oldItem: Room, newItem: Room): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Room, newItem: Room): Boolean {
            return oldItem == newItem
        }
    }
}