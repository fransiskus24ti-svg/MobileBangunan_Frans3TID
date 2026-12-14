package com.example.FrnsMobile_Bangunan.projek

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.FrnsMobile_Bangunan.R

class ProfilDeveloperFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_profil_developer, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvStatusDev = view.findViewById<TextView>(R.id.tvStatusDev)
        tvStatusDev.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Status: Terbuka untuk kolaborasi proyek Android & UI/UX",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}