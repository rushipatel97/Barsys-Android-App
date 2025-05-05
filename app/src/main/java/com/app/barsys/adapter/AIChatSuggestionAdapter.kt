package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.ChatBotMessageModel
import com.app.barsys.R
import com.app.barsys.database.PlayListsTable
import com.app.barsys.databinding.ItemAssistantChatViewBinding
import com.app.barsys.databinding.ItemSuggestionAiChatBinding
import com.app.barsys.databinding.ItemUserChatViewBinding


class AIChatSuggestionAdapter(
    private val suggestions: List<String>,
    private val onSuggestionClick: (String) -> Unit
) : RecyclerView.Adapter<AIChatSuggestionAdapter.SuggestionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemSuggestionAiChatBinding.inflate(inflater, parent, false)
        return SuggestionViewHolder(binding,onSuggestionClick)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val message = suggestions[position]
        holder.bind(message)
    }

    override fun getItemCount(): Int {
        return suggestions.size
    }

    class SuggestionViewHolder(private val binding: ItemSuggestionAiChatBinding, private val clickListener: (String) -> Unit) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(message: String) {
            binding.tvSuggestion.text = message
            binding.root.setOnClickListener {
                clickListener(message)
            }}
    }
}
