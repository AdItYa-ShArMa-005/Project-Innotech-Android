package com.example.triagesystem.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.triagesystem.databinding.FragmentRegisterBinding
import com.example.triagesystem.models.Patient
import com.example.triagesystem.models.Vitals
import com.example.triagesystem.utils.PriorityCalculator
import com.example.triagesystem.viewmodel.PatientViewModel

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PatientViewModel by activityViewModels()
    private val selectedSymptoms = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSymptomCheckboxes()
        setupObservers()

        binding.btnRegister.setOnClickListener {
            registerPatient()
        }
    }

    private fun setupSymptomCheckboxes() {
        // Chest Pain
        binding.cbChestPain.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedSymptoms.add("chest_pain")
            else selectedSymptoms.remove("chest_pain")
        }

        // Difficulty Breathing
        binding.cbBreathing.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedSymptoms.add("difficulty_breathing")
            else selectedSymptoms.remove("difficulty_breathing")
        }

        // Severe Bleeding
        binding.cbBleeding.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedSymptoms.add("severe_bleeding")
            else selectedSymptoms.remove("severe_bleeding")
        }

        // Unconscious
        binding.cbUnconscious.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedSymptoms.add("unconscious")
            else selectedSymptoms.remove("unconscious")
        }

        // High Fever
        binding.cbFever.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedSymptoms.add("high_fever")
            else selectedSymptoms.remove("high_fever")
        }

        // Severe Pain
        binding.cbPain.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedSymptoms.add("severe_pain")
            else selectedSymptoms.remove("severe_pain")
        }
    }

    private fun registerPatient() {
        // Validate inputs
        val name = binding.etName.text.toString().trim()
        val ageStr = binding.etAge.text.toString().trim()
        val contact = binding.etContact.text.toString().trim()
        val complaint = binding.etComplaint.text.toString().trim()

        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return
        }

        if (ageStr.isEmpty()) {
            binding.etAge.error = "Age is required"
            return
        }

        val age = ageStr.toIntOrNull()
        if (age == null || age < 0 || age > 120) {
            binding.etAge.error = "Invalid age"
            return
        }

        if (contact.isEmpty() || contact.length != 10) {
            binding.etContact.error = "Invalid contact (10 digits required)"
            return
        }

        if (complaint.isEmpty()) {
            binding.etComplaint.error = "Complaint is required"
            return
        }

        // Collect vitals
        val vitals = Vitals(
            bloodPressure = binding.etBP.text.toString().trim(),
            pulse = binding.etPulse.text.toString().toIntOrNull() ?: 0,
            temperature = binding.etTemperature.text.toString().toDoubleOrNull() ?: 0.0,
            respiratoryRate = 0,
            oxygenSaturation = 0
        )

        // Calculate priority
        val priority = PriorityCalculator.calculatePriority(selectedSymptoms, vitals)

        // Create patient object
        val patient = Patient(
            name = name,
            age = age,
            contact = contact,
            complaint = complaint,
            priority = priority,
            vitals = vitals,
            symptoms = selectedSymptoms.toList()
        )

        // Register patient
        viewModel.addPatient(patient)
    }

    private fun setupObservers() {
        viewModel.successMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                clearForm()
                viewModel.clearSuccessMessage()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), "Error: $it", Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.btnRegister.isEnabled = !isLoading
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun clearForm() {
        binding.etName.text?.clear()
        binding.etAge.text?.clear()
        binding.etContact.text?.clear()
        binding.etComplaint.text?.clear()
        binding.etBP.text?.clear()
        binding.etPulse.text?.clear()
        binding.etTemperature.text?.clear()

        binding.cbChestPain.isChecked = false
        binding.cbBreathing.isChecked = false
        binding.cbBleeding.isChecked = false
        binding.cbUnconscious.isChecked = false
        binding.cbFever.isChecked = false
        binding.cbPain.isChecked = false

        selectedSymptoms.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}