package com.app.barsys.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.CocktailAction
import com.app.barsys.Recipe
import com.app.barsys.databinding.ItemCocktailBinding
import com.app.barsys.databinding.ItemSuggestionAiChatBinding

class AIChatBotCocktailAdapter(
        private val suggestions: ArrayList<CocktailAction>,
        private val onSuggestionClick: (String) -> Unit
    ) : RecyclerView.Adapter<AIChatBotCocktailAdapter.AIChatBotCocktailViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AIChatBotCocktailViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            val binding = ItemCocktailBinding.inflate(inflater, parent, false)
            return AIChatBotCocktailViewHolder(binding,onSuggestionClick)
        }

        override fun onBindViewHolder(holder: AIChatBotCocktailViewHolder, position: Int) {
            val message = suggestions[position].recipe
            holder.bind(message)
        }

        override fun getItemCount(): Int {
            return suggestions.size
        }

        class AIChatBotCocktailViewHolder(private val binding: ItemCocktailBinding, private val clickListener: (String) -> Unit) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(message: Recipe) {
                binding.cocktailName.text = message.name
                binding.cocktailIngredients.text = message.about
                binding.root.setOnClickListener {
                    clickListener(message.name)
                }}
        }
    }
