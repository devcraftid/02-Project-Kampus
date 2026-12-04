package com.smartlife.app.ui.more

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentMoreMenuBinding
import com.smartlife.app.ui.auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class MoreMenuFragment : Fragment() {

    private var _binding: FragmentMoreMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        binding.btnReminder.setOnClickListener {
            findNavController().navigate(R.id.reminderFragment)
        }

        binding.btnNotes.setOnClickListener {
            findNavController().navigate(R.id.notesFragment)
        }

        binding.btnHabit.setOnClickListener {
            findNavController().navigate(R.id.habitTrackerFragment)
        }

        binding.btnImportantData.setOnClickListener {
            findNavController().navigate(R.id.importantDataFragment)
        }

        binding.btnHealth.setOnClickListener {
            findNavController().navigate(R.id.healthDashboardFragment)
        }

        binding.btnPhonebook.setOnClickListener {
            findNavController().navigate(R.id.phoneBookFragment)
        }

        binding.btnLogout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Keluar")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
