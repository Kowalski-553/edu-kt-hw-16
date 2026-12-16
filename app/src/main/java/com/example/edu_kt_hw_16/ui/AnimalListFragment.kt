package com.example.edu_kt_hw_16.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.edu_kt_hw_16.R
import com.example.edu_kt_hw_16.data.Animal
import com.example.edu_kt_hw_16.databinding.FragmentAnimalListBinding
import com.example.edu_kt_hw_16.viewmodel.AnimalListViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AnimalListFragment : Fragment(R.layout.fragment_animal_list) {

    private var _binding: FragmentAnimalListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AnimalListViewModel by activityViewModels()

    private lateinit var animalAdapter: AnimalAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAnimalListBinding.bind(view)

        animalAdapter = AnimalAdapter(object : AnimalAdapter.Listener {
            override fun onEditClick(animal: Animal) = openEditor(animal.id)
            override fun onDeleteClick(animal: Animal) = confirmDelete(animal)
        })

        with(binding.animalsRecyclerView) {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = animalAdapter
            itemAnimator = null
        }
        binding.addAnimalFab.setOnClickListener { openEditor(null) }

        viewModel.animals.observe(viewLifecycleOwner) { animals -> render(animals) }
        viewModel.message.observe(viewLifecycleOwner) { event ->
            event.consume()?.let { messageRes ->
                Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        binding.animalsRecyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun render(animals: List<Animal>) {
        binding.animalsRecyclerView.isVisible = animals.isNotEmpty()
        binding.emptyState.root.isVisible = animals.isEmpty()
        animalAdapter.submitList(animals)
    }

    private fun openEditor(animalId: String?) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, AnimalEditFragment.newInstance(animalId))
            .addToBackStack(BACK_STACK_EDITOR)
            .commit()
    }

    private fun confirmDelete(animal: Animal) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_animal_title)
            .setMessage(getString(R.string.delete_animal_message, animal.name))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> viewModel.deleteAnimal(animal.id) }
            .show()
    }

    private companion object {
        const val BACK_STACK_EDITOR = "animal_editor"
    }
}
