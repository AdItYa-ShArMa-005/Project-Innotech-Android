package com.example.triagesystem.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.triagesystem.models.Patient
import com.example.triagesystem.models.Room
import com.example.triagesystem.models.Statistics
import com.example.triagesystem.repository.TriageRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PatientViewModel : ViewModel() {

    private val repository = TriageRepository()

    // LiveData for UI
    private val _patients = MutableLiveData<List<Patient>>()
    val patients: LiveData<List<Patient>> = _patients

    private val _rooms = MutableLiveData<List<Room>>()
    val rooms: LiveData<List<Room>> = _rooms

    private val _statistics = MutableLiveData<Statistics>()
    val statistics: LiveData<Statistics> = _statistics

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _successMessage = MutableLiveData<String>()
    val successMessage: LiveData<String> = _successMessage

    private val _searchResults = MutableLiveData<List<Patient>>()
    val searchResults: LiveData<List<Patient>> = _searchResults

    private val _availableRooms = MutableLiveData<List<Room>>()
    val availableRooms: LiveData<List<Room>> = _availableRooms

    init {
        loadPatients()
        loadRooms()
        loadStatistics()
    }

    // ==================== PATIENT OPERATIONS ====================

    /**
     * Load all waiting patients with real-time updates
     */
    fun loadPatients() {
        viewModelScope.launch {
            repository.getAllWaitingPatients()
                .catch { e ->
                    _error.value = "Error loading patients: ${e.message}"
                }
                .collect { patientList ->
                    _patients.value = patientList
                }
        }
    }

    /**
     * Load patients by priority
     */
    fun loadPatientsByPriority(priority: String) {
        viewModelScope.launch {
            repository.getPatientsByPriority(priority)
                .catch { e ->
                    _error.value = "Error loading patients: ${e.message}"
                }
                .collect { patientList ->
                    _patients.value = patientList
                }
        }
    }

    /**
     * Add new patient
     */
    fun addPatient(patient: Patient) {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.addPatient(patient)

            result.onSuccess { patientId ->
                _successMessage.value = "Patient registered successfully! ID: $patientId"
                loadStatistics() // Refresh stats
            }.onFailure { e ->
                _error.value = "Failed to register patient: ${e.message}"
            }

            _loading.value = false
        }
    }

    /**
     * Search patients
     */
    fun searchPatients(query: String) {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.searchPatients(query)

            result.onSuccess { results ->
                _searchResults.value = results
            }.onFailure { e ->
                _error.value = "Search failed: ${e.message}"
            }

            _loading.value = false
        }
    }

    /**
     * Get patient by ID
     */
    fun getPatientById(patientId: String, callback: (Patient?) -> Unit) {
        viewModelScope.launch {
            val result = repository.getPatientById(patientId)
            result.onSuccess { patient ->
                callback(patient)
            }.onFailure {
                callback(null)
                _error.value = "Patient not found"
            }
        }
    }

    /**
     * Update patient
     */
    fun updatePatient(patientId: String, updates: Map<String, Any>) {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.updatePatient(patientId, updates)

            result.onSuccess {
                _successMessage.value = "Patient updated successfully"
            }.onFailure { e ->
                _error.value = "Update failed: ${e.message}"
            }

            _loading.value = false
        }
    }

    /**
     * Discharge patient
     */
    fun dischargePatient(patientId: String, patientName: String, roomId: String?) {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.dischargePatient(patientId, patientName, roomId)

            result.onSuccess {
                _successMessage.value = "$patientName discharged successfully"
                loadStatistics() // Refresh stats
            }.onFailure { e ->
                _error.value = "Discharge failed: ${e.message}"
            }

            _loading.value = false
        }
    }

    // ==================== ROOM OPERATIONS ====================

    /**
     * Load all rooms with real-time updates
     */
    fun loadRooms() {
        viewModelScope.launch {
            repository.getAllRooms()
                .catch { e ->
                    _error.value = "Error loading rooms: ${e.message}"
                }
                .collect { roomList ->
                    _rooms.value = roomList
                }
        }
    }

    /**
     * Load available rooms
     */
    fun loadAvailableRooms() {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.getAvailableRooms()

            result.onSuccess { rooms ->
                _availableRooms.value = rooms
            }.onFailure { e ->
                _error.value = "Error loading available rooms: ${e.message}"
            }

            _loading.value = false
        }
    }

    /**
     * Assign room to patient
     */
    fun assignRoom(patientId: String, roomId: String, patientName: String) {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.assignRoom(patientId, roomId, patientName)

            result.onSuccess {
                _successMessage.value = "Room assigned to $patientName"
                loadStatistics() // Refresh stats
            }.onFailure { e ->
                _error.value = "Room assignment failed: ${e.message}"
            }

            _loading.value = false
        }
    }

    /**
     * Initialize rooms
     */
    fun initializeRooms(count: Int) {
        viewModelScope.launch {
            _loading.value = true

            val result = repository.initializeRooms(count)

            result.onSuccess { successCount ->
                _successMessage.value = "$successCount rooms created successfully"
            }.onFailure { e ->
                _error.value = "Room initialization failed: ${e.message}"
            }

            _loading.value = false
        }
    }

    // ==================== STATISTICS ====================

    /**
     * Load current statistics
     */
    fun loadStatistics() {
        viewModelScope.launch {
            val result = repository.getStatistics()

            result.onSuccess { stats ->
                _statistics.value = stats
            }.onFailure { e ->
                _error.value = "Error loading statistics: ${e.message}"
            }
        }
    }

    // ==================== HELPERS ====================

    /**
     * Clear error message
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _successMessage.value = null
    }
}