package com.hozdemir1968.ezanvakti.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hozdemir1968.ezanvakti.component.PreferencesManager
import com.hozdemir1968.ezanvakti.data.model.City
import com.hozdemir1968.ezanvakti.data.model.Country
import com.hozdemir1968.ezanvakti.data.model.Daily
import com.hozdemir1968.ezanvakti.data.model.PrayerTime
import com.hozdemir1968.ezanvakti.data.model.Town
import com.hozdemir1968.ezanvakti.data.model.TownInfo
import com.hozdemir1968.ezanvakti.data.repository.ApiResult
import com.hozdemir1968.ezanvakti.data.repository.PrayerTimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class PrayerTimeViewModel(
    private val repository: PrayerTimeRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {
    // States for countries
    private val _countries = MutableStateFlow<List<Country>>(emptyList())
    val countries: StateFlow<List<Country>> = _countries.asStateFlow()

    private val _selectedCountry = MutableStateFlow<Country?>(null)
    val selectedCountry: StateFlow<Country?> = _selectedCountry.asStateFlow()

    // States for cities
    private val _cities = MutableStateFlow<List<City>>(emptyList())
    val cities: StateFlow<List<City>> = _cities.asStateFlow()
    private val _selectedCity = MutableStateFlow<City?>(null)
    val selectedCity: StateFlow<City?> = _selectedCity.asStateFlow()
    // States for towns
    private val _towns = MutableStateFlow<List<Town>>(emptyList())
    val towns: StateFlow<List<Town>> = _towns.asStateFlow()
    private val _selectedTown = MutableStateFlow<Town?>(null)
    val selectedTown: StateFlow<Town?> = _selectedTown.asStateFlow()
    // States for prayer times
    private val _prayerTimes = MutableStateFlow<List<PrayerTime>>(emptyList())
    val prayerTimes: StateFlow<List<PrayerTime>> = _prayerTimes.asStateFlow()
    // Loading states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    // Saved town state
    private val _savedTownInfo = MutableStateFlow<TownInfo?>(null)
    val savedTownInfo: StateFlow<TownInfo?> = _savedTownInfo.asStateFlow()
    // Cache state
    private val _isFromCache = MutableStateFlow(false)
    val isFromCache: StateFlow<Boolean> = _isFromCache.asStateFlow()
    // Daily state
    private val _daily = MutableStateFlow<Daily?>(null)
    val daily: StateFlow<Daily?> = _daily.asStateFlow()

    init {
        checkSavedTown()
    }

    private fun checkSavedTown() {
        viewModelScope.launch {
            preferencesManager.selectedTownInfo.collect { townInfo ->
                _savedTownInfo.value = townInfo
                if (townInfo != null) {
                    loadPrayerTimesDaily(townInfo.townId)
                    _selectedTown.value = Town(
                        id = townInfo.townId,
                        code = townInfo.townCode,
                        name = townInfo.townName,
                        cityId = townInfo.cityId
                    )
                }
            }
        }
    }

    fun clearSavedTown() {
        viewModelScope.launch {
            preferencesManager.clearSelectedTown()
            _savedTownInfo.value = null
        }
    }

    fun loadCountries() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository.getCountries()) {
                is ApiResult.Success -> {
                    _countries.value = result.data
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun selectCountry(country: Country) {
        _selectedCountry.value = country
        _selectedCity.value = null
        _selectedTown.value = null
        _prayerTimes.value = emptyList()
        loadCities(country.id)
    }

    private fun loadCities(countryId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository.getCities(countryId)) {
                is ApiResult.Success -> {
                    _cities.value = result.data
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun selectCity(city: City) {
        _selectedCity.value = city
        _selectedTown.value = null
        _prayerTimes.value = emptyList()
        loadTowns(city.id)
    }

    private fun loadTowns(cityId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository.getTowns(cityId)) {
                is ApiResult.Success -> {
                    _towns.value = result.data
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun selectTown(town: Town, cityName: String, countryName: String) {
        _selectedTown.value = town
        viewModelScope.launch {
            preferencesManager.saveSelectedTown(
                townId = town.id,
                townCode = town.code,
                townName = town.name,
                cityId = town.cityId,
                cityName = cityName,
                countryName = countryName
            )
        }
        loadPrayerTimesDaily(town.id)
    }

    fun loadPrayerTimes(townId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _isFromCache.value = false
            when (val result = repository.getPrayerTimes(townId)) {
                is ApiResult.Success -> {
                    _prayerTimes.value = result.data
                    _isFromCache.value = result.data.firstOrNull()?.let {
                        it.gregorianDateShort != null
                    } ?: false
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun loadPrayerTimesDaily(townId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository.getPrayerTimes(townId)) {
                is ApiResult.Success -> {
                    _prayerTimes.value = result.data
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            when (val result = repository.getDaily()) {
                is ApiResult.Success -> {
                    _daily.value = result.data
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun loadDaily() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository.getDaily()) {
                is ApiResult.Success -> {
                    _daily.value = result.data
                }
                is ApiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            val townId = _selectedTown.value?.id
            if (townId != null) {
                repository.clearCache(townId)
            }
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
}
