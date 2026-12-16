package com.example.edu_kt_hw_16.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.edu_kt_hw_16.R
import com.example.edu_kt_hw_16.data.Animal
import com.example.edu_kt_hw_16.data.AnimalKind
import com.example.edu_kt_hw_16.databinding.ItemAnimalBinding

class AnimalAdapter(
    private val listener: Listener,
) : ListAdapter<Animal, RecyclerView.ViewHolder>(AnimalDiffCallback) {

    interface Listener {
        fun onEditClick(animal: Animal)
        fun onDeleteClick(animal: Animal)
    }

    override fun getItemViewType(position: Int): Int =
        when (getItem(position).kind) {
            AnimalKind.PREDATOR -> TYPE_PREDATOR
            AnimalKind.HERBIVORE -> TYPE_HERBIVORE
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_PREDATOR, TYPE_HERBIVORE ->
                AnimalViewHolder(ItemAnimalBinding.inflate(inflater, parent, false))
            else -> error("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        (holder as AnimalViewHolder).bind(getItem(position))
    }

    private inner class AnimalViewHolder(
        private val binding: ItemAnimalBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(animal: Animal) {
            val context = binding.root.context
            binding.animalName.text = animal.name
            binding.animalKind.text = animal.kind.title(context)

            val backgroundRes: Int
            val textColorRes: Int
            val accentColorRes: Int
            when (animal.kind) {
                AnimalKind.PREDATOR -> {
                    backgroundRes = R.color.predator_surface
                    textColorRes = R.color.predator_text_primary
                    accentColorRes = R.color.predator_accent
                }

                AnimalKind.HERBIVORE -> {
                    backgroundRes = R.color.herbivore_surface
                    textColorRes = R.color.nature_text_primary
                    accentColorRes = R.color.herbivore_accent
                }
            }

            binding.root.setCardBackgroundColor(ContextCompat.getColor(context, backgroundRes))
            binding.animalName.setTextColor(ContextCompat.getColor(context, textColorRes))
            binding.animalKind.setTextColor(ContextCompat.getColor(context, accentColorRes))
            binding.editButton.iconTint =
                ColorStateList.valueOf(ContextCompat.getColor(context, accentColorRes))

            binding.editButton.setOnClickListener { listener.onEditClick(animal) }
            binding.deleteButton.setOnClickListener { listener.onDeleteClick(animal) }
        }
    }

    private companion object {
        const val TYPE_PREDATOR = 0
        const val TYPE_HERBIVORE = 1
    }
}

private object AnimalDiffCallback : DiffUtil.ItemCallback<Animal>() {
    override fun areItemsTheSame(oldItem: Animal, newItem: Animal): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Animal, newItem: Animal): Boolean =
        oldItem == newItem
}
