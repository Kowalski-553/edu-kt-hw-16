package com.example.edu_kt_hw_16.ui

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.edu_kt_hw_16.R
import com.example.edu_kt_hw_16.data.Animal
import com.example.edu_kt_hw_16.data.AnimalDraft
import com.example.edu_kt_hw_16.data.AnimalKind
import com.example.edu_kt_hw_16.databinding.FragmentAnimalEditBinding
import com.example.edu_kt_hw_16.viewmodel.AnimalListViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * отдельный экран добавления иредактирования животного
 */
class AnimalEditFragment : Fragment(R.layout.fragment_animal_edit) {

    private var _binding: FragmentAnimalEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AnimalListViewModel by activityViewModels()

    private val kindOptions = AnimalKind.entries
    private var currentAnimal: Animal? = null
    private var selectedKind: AnimalKind? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAnimalEditBinding.bind(view)

        val animalId = arguments?.getString(ARG_ANIMAL_ID)
        currentAnimal = animalId?.let(viewModel::animal)
        if (animalId != null && currentAnimal == null) {
            parentFragmentManager.popBackStack()
            return
        }

        setupForm()
        bind(currentAnimal)
        restoreSelectedKind(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_KIND, selectedKind?.name)
    }

    override fun onDestroyView() {
        binding.kindMenu.setAdapter(null)
        _binding = null
        super.onDestroyView()
    }

    private fun setupForm() {
        val context = requireContext()
        binding.kindMenu.setAdapter(
            ArrayAdapter(
                context,
                R.layout.item_dropdown,
                kindOptions.map { kind -> kind.title(context) },
            )
        )
        binding.kindMenu.setOnItemClickListener { _, _, position, _ ->
            selectedKind = kindOptions[position]
            binding.kindLayout.error = null
        }
        binding.nameInput.doAfterTextChanged { binding.nameLayout.error = null }

        binding.cancelButton.setOnClickListener { closeEditor() }
        binding.saveButton.setOnClickListener { save() }
        binding.deleteButton.setOnClickListener { currentAnimal?.let(::confirmDelete) }
    }

    private fun bind(animal: Animal?) {
        selectedKind = animal?.kind
        binding.editTitle.setText(
            if (animal == null) R.string.new_animal_title else R.string.edit_animal_title
        )
        binding.nameInput.setText(animal?.name.orEmpty())
        animal?.kind?.let { kind ->
            binding.kindMenu.setText(kind.title(requireContext()), false)
        }
        binding.deleteButton.isVisible = animal != null
    }

    /** обработка поворота */
    private fun restoreSelectedKind(savedInstanceState: Bundle?) {
        val savedKind = savedInstanceState?.getString(KEY_SELECTED_KIND) ?: return
        selectedKind = AnimalKind.fromName(savedKind)
        selectedKind?.let { kind ->
            binding.kindMenu.setText(kind.title(requireContext()), false)
        }
    }

    private fun save() {
        val name = binding.nameInput.text?.toString()?.trim().orEmpty()
        val kind = selectedKind

        var isValid = true
        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.error_name_empty)
            isValid = false
        }
        if (kind == null) {
            binding.kindLayout.error = getString(R.string.error_kind_empty)
            isValid = false
        }
        if (!isValid || kind == null) return

        viewModel.saveAnimal(currentAnimal?.id, AnimalDraft(name = name, kind = kind))
        closeEditor()
    }

    private fun confirmDelete(animal: Animal) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_animal_title)
            .setMessage(getString(R.string.delete_animal_message, animal.name))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                viewModel.deleteAnimal(animal.id)
                closeEditor()
            }
            .show()
    }

    private fun closeEditor() {
        hideKeyboard()
        parentFragmentManager.popBackStack()
    }

    private fun hideKeyboard() {
        val manager = requireContext()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    companion object {
        private const val ARG_ANIMAL_ID = "animal_id"
        private const val KEY_SELECTED_KIND = "selected_kind"

        fun newInstance(animalId: String? = null): AnimalEditFragment =
            AnimalEditFragment().apply {
                arguments = Bundle().apply {
                    if (animalId != null) putString(ARG_ANIMAL_ID, animalId)
                }
            }
    }
}
