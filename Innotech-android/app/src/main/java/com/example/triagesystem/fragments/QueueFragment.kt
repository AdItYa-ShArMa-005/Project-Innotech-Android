package com.example.triagesystem.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.triagesystem.adapters.PatientAdapter
import com.example.triagesystem.databinding.FragmentQueueBinding
import com.example.triagesystem.models.Patient
import com.example.triagesystem.viewmodel.PatientViewModel

class QueueFragment : Fragment() {

    private var _binding: FragmentQueueBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PatientViewModel by activityViewModels()
    private lateinit var patientAdapter: PatientAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQueueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()

        // Swipe to refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadPatients()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun setupRecyclerView() {
        patientAdapter = PatientAdapter(
            onViewDetails = { patient -> showPatientDetails(patient) },
            onAssignRoom = { patient -> showRoomAssignment(patient) },
            onDischarge = { patient -> confirmDischarge(patient) }
        )

        binding.recyclerViewQueue.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = patientAdapter
        }
    }

    private fun setupObservers() {
        viewModel.patients.observe(viewLifecycleOwner) { patients ->
            if (patients.isEmpty()) {
                binding.tvEmptyQueue.visibility = View.VISIBLE
                binding.recyclerViewQueue.visibility = View.GONE
            } else {
                binding.tvEmptyQueue.visibility = View.GONE
                binding.recyclerViewQueue.visibility = View.VISIBLE
                patientAdapter.submitList(patients)
            }
        }

        viewModel.successMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearSuccessMessage()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), "Error: $it", Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun showPatientDetails(patient: Patient) {
        val details = """
            Patient Details
            
            Name: ${patient.name}
            Age: ${patient.age}
            Contact: ${patient.contact}
            Complaint: ${patient.complaint}
            Priority: ${patient.getPriorityText()}
            Status: ${patient.getStatusText()}
            Wait Time: ${patient.getWaitTime()}
            
            Vitals:
            - Blood Pressure: ${patient.vitals.bloodPressure.ifEmpty { "N/A" }}
            - Pulse: ${if (patient.vitals.pulse > 0) "${patient.vitals.pulse} bpm" else "N/A"}
            - Temperature: ${if (patient.vitals.temperature > 0) "${patient.vitals.temperature}°F" else "N/A"}
            
            Symptoms: ${patient.symptoms.joinIfEmpty("None")}
            Notes: ${patient.notes.ifEmpty { "None" }}
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("Patient Details")
            .setMessage(details)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showRoomAssignment(patient: Patient) {
        viewModel.loadAvailableRooms()

        viewModel.availableRooms.observe(viewLifecycleOwner) { rooms ->
            if (rooms.isEmpty()) {
                Toast.makeText(requireContext(), "No available rooms", Toast.LENGTH_SHORT).show()
                return@observe
            }

            val roomNumbers = rooms.map { it.roomNumber }.toTypedArray()

            AlertDialog.Builder(requireContext())
                .setTitle("Assign Room to ${patient.name}")
                .setItems(roomNumbers) { _, which ->
                    val selectedRoom = rooms[which]
                    viewModel.assignRoom(patient.id, selectedRoom.id, patient.name)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun confirmDischarge(patient: Patient) {
        AlertDialog.Builder(requireContext())
            .setTitle("Discharge Patient")
            .setMessage("Are you sure you want to discharge ${patient.name}?\n\nThis will remove the patient from the system and free up the assigned room.")
            .setPositiveButton("Yes") { _, _ ->
                viewModel.dischargePatient(patient.id, patient.name, patient.assignedRoom)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun List<String>.joinIfEmpty(default: String): String {
        return if (this.isEmpty()) default else this.joinToString(", ")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}