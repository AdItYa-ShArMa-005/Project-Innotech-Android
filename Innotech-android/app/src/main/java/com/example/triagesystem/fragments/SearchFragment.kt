package com.example.triagesystem.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.triagesystem.R
import com.example.triagesystem.adapters.PatientAdapter
import com.example.triagesystem.models.Patient
import com.example.triagesystem.viewmodel.PatientViewModel

class SearchFragment : Fragment() {

    private val viewModel: PatientViewModel by activityViewModels()
    private lateinit var searchAdapter: PatientAdapter

    private lateinit var etSearchQuery: EditText
    private lateinit var btnSearch: Button
    private lateinit var tvNoResults: TextView
    private lateinit var recyclerViewResults: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        etSearchQuery = view.findViewById(R.id.etSearchQuery)
        btnSearch = view.findViewById(R.id.btnSearch)
        tvNoResults = view.findViewById(R.id.tvNoResults)
        recyclerViewResults = view.findViewById(R.id.recyclerViewResults)

        setupRecyclerView()
        setupSearch()
        setupObservers()
    }

    private fun setupRecyclerView() {
        searchAdapter = PatientAdapter(
            onViewDetails = { patient -> showPatientDetails(patient) },
            onAssignRoom = { patient -> showRoomAssignment(patient) },
            onDischarge = { patient -> confirmDischarge(patient) }
        )

        recyclerViewResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }
    }

    private fun setupSearch() {
        btnSearch.setOnClickListener {
            val query = etSearchQuery.text.toString().trim()
            if (query.isNotEmpty()) {
                tvNoResults.visibility = View.GONE
                viewModel.searchPatients(query)
            } else {
                Toast.makeText(requireContext(), "Enter search query", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupObservers() {
        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            if (results.isEmpty()) {
                tvNoResults.visibility = View.VISIBLE
                recyclerViewResults.visibility = View.GONE
            } else {
                tvNoResults.visibility = View.GONE
                recyclerViewResults.visibility = View.VISIBLE
                searchAdapter.submitList(results)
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
            
            Symptoms: ${if (patient.symptoms.isEmpty()) "None" else patient.symptoms.joinToString(", ")}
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
            .setMessage("Are you sure you want to discharge ${patient.name}?\n\nThis will remove the patient from the system.")
            .setPositiveButton("Yes") { _, _ ->
                viewModel.dischargePatient(patient.id, patient.name, patient.assignedRoom)
            }
            .setNegativeButton("No", null)
            .show()
    }
}