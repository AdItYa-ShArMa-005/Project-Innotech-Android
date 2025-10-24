package com.example.triagesystem.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.triagesystem.databinding.FragmentHomeBinding
import com.example.triagesystem.viewmodel.PatientViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PatientViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()

        // Refresh button
        binding.btnRefresh.setOnClickListener {
            viewModel.loadStatistics()
        }
    }

    private fun setupObservers() {
        // Observe statistics
        viewModel.statistics.observe(viewLifecycleOwner) { stats ->
            binding.tvTotalPatients.text = stats.totalPatients.toString()
            binding.tvCriticalCount.text = stats.criticalCount.toString()
            binding.tvUrgentCount.text = stats.urgentCount.toString()
            binding.tvNormalCount.text = stats.normalCount.toString()
            binding.tvAvgWaitTime.text = "${stats.averageWaitTime} mins"
            binding.tvRoomsOccupied.text = stats.roomsOccupied.toString()
            binding.tvRoomsAvailable.text = stats.roomsAvailable.toString()
        }

        // Observe loading state
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}