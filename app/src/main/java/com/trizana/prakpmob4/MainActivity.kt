package com.trizana.prakpmob4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.trizana.prakpmob4.databinding.ActivityMainBinding // Import ViewBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var db: WargaDatabase
    private lateinit var wargaDao: WargaDao
    private lateinit var appExecutors: AppExecutor

    private lateinit var wargaAdapter: WargaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        db = WargaDatabase.getDatabase(applicationContext)
        wargaDao = db.wargaDao()

        setupSpinner()

        setupRecyclerView()

        wargaDao.getAllWarga().observe(this, Observer { listWarga ->

            // Cek datanya kosong atau nggak
            if (listWarga.isEmpty()) {
                // Kalo KOSONG: Sembunyiin list, TAMPILIN teks
                binding.rvWarga.visibility = android.view.View.GONE
                binding.tvEmptyList.visibility = android.view.View.VISIBLE
            } else {
                // Kalo ADA ISI: TAMPILIN list, Sembunyiin teks
                binding.rvWarga.visibility = android.view.View.VISIBLE
                binding.tvEmptyList.visibility = android.view.View.GONE

                // Baru update data di adapter
                wargaAdapter.setData(listWarga)
            }
        })

        binding.btnSimpan.setOnClickListener {
            simpanData()
        }

        binding.btnReset.setOnClickListener {

            appExecutors.diskIO.execute {

                wargaDao.deleteAll()

                appExecutors.mainThread.execute {
                    clearForm()

                    android.widget.Toast.makeText(this, "Semua data berhasil dihapus!", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupSpinner() {
        ArrayAdapter.createFromResource(
            this,
            R.array.status_pernikahan_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerStatus.adapter = adapter
        }
    }

    private fun setupRecyclerView() {
        wargaAdapter = WargaAdapter()
        binding.rvWarga.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = wargaAdapter
        }
    }

    private fun simpanData() {
        val nama = binding.etNama.text.toString().trim()
        val nik = binding.etNik.text.toString().trim()
        val kabupaten = binding.etKabupaten.text.toString().trim()
        val kecamatan = binding.etKecamatan.text.toString().trim()
        val desa = binding.etDesa.text.toString().trim()
        val rt = binding.etRt.text.toString().trim()
        val rw = binding.etRw.text.toString().trim()

        val selectedJenKelId = binding.rgJenisKelamin.checkedRadioButtonId
        val jenisKelamin = if (selectedJenKelId != -1) {
            findViewById<RadioButton>(selectedJenKelId).text.toString()
        } else {
            ""
        }

        val statusPernikahan = binding.spinnerStatus.selectedItem.toString()

        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || jenisKelamin.isEmpty()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
            return // Stop, jangan simpen
        }

        // Buat objek Warga baru
        val newWarga = Warga(
            nama = nama,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = jenisKelamin,
            statusPernikahan = statusPernikahan
        )

        appExecutors.diskIO.execute {
            wargaDao.insert(newWarga)

            appExecutors.mainThread.execute {
                Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                clearForm()
            }
        }
    }

    private fun clearForm() {

        binding.etNama.text = null
        binding.etNik.text = null
        binding.etKabupaten.text = null
        binding.etKecamatan.text = null
        binding.etDesa.text = null
        binding.etRt.text = null
        binding.etRw.text = null

        binding.rgJenisKelamin.clearCheck()

        binding.spinnerStatus.setSelection(0)
    }
}