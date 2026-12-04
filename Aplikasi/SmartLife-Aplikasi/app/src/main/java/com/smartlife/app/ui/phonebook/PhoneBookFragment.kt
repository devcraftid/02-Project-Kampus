package com.smartlife.app.ui.phonebook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.data.model.Contact
import com.smartlife.app.databinding.FragmentPhoneBookBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class PhoneBookFragment : Fragment() {

    private var _binding: FragmentPhoneBookBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PhoneBookViewModel by viewModels()
    private lateinit var adapter: PhoneBookAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhoneBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = PhoneBookAdapter(
            onEdit = { contact -> showAddEditSheet(contact) },
            onDelete = { contact ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Kontak")
                    .setMessage("Apakah Anda yakin ingin menghapus '${contact.name}'?")
                    .setPositiveButton("Hapus") { _, _ ->
                        viewModel.deleteContact(contact.id)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )
        binding.rvContacts.adapter = adapter

        viewModel.contacts.observe(viewLifecycleOwner) { contacts ->
            adapter.submitList(contacts)
            if (contacts.isEmpty()) {
                binding.tvEmpty.visible()
                binding.rvContacts.gone()
            } else {
                binding.tvEmpty.gone()
                binding.rvContacts.visible()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            if (it) binding.progressBar.visible() else binding.progressBar.gone()
        }

        binding.fabAdd.setOnClickListener {
            showAddEditSheet(null)
        }

        viewModel.loadContacts()
    }

    private fun showAddEditSheet(contact: Contact?) {
        AddEditContactBottomSheet(contact) { saved ->
            if (contact == null) viewModel.addContact(saved)
            else viewModel.updateContact(saved)
        }.show(childFragmentManager, "AddEditContact")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
