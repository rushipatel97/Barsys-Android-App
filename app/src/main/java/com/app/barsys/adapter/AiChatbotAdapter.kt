package com.app.barsys.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.AIChatBotResponse
import com.app.barsys.databinding.ItemAssistantChatMultiviewBinding
import com.app.barsys.databinding.ItemUserChatViewBinding
import com.bumptech.glide.Glide


class AiChatbotAdapter(
    private val context: Context,
    private val chatList: List<AIChatBotResponse>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIEW_TYPE_USER = 1
    private val VIEW_TYPE_BOT = 2

    override fun getItemViewType(position: Int): Int {
        return if (chatList[position].isUserMessage) VIEW_TYPE_USER else VIEW_TYPE_BOT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            val binding =
                ItemUserChatViewBinding.inflate(LayoutInflater.from(context), parent, false)
            UserMessageViewHolder(binding)
        } else {
            val binding = ItemAssistantChatMultiviewBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
            BotMessageViewHolder(binding)
        }
    }

    override fun getItemCount(): Int = chatList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = chatList[position]
        if (holder is UserMessageViewHolder) {
            holder.bind(message)
        } else if (holder is BotMessageViewHolder) {
            holder.bind(message)
        }
    }

    inner class UserMessageViewHolder(private val binding: ItemUserChatViewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: AIChatBotResponse) {
            println("Cocktail==> ${message.userMessage}")
            if (message.userMessage.isNotEmpty()) {
                binding.tvUserMessage.visibility = View.VISIBLE
                binding.tvUserMessage.text = message.userMessage
            }
            if (message.imageUrl.isNotEmpty()) {
                binding.imgUserUpload.visibility = View.VISIBLE
                Glide.with(binding.imgUserUpload.context)
                    .load(message.imageUrl)
                    .into(binding.imgUserUpload)
            } else {
                binding.imgUserUpload.visibility = View.GONE
            }
        }
    }

    inner class BotMessageViewHolder(private val binding: ItemAssistantChatMultiviewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(message: AIChatBotResponse) {
            binding.tvCocktailIdeasHdr.text = "Cocktail Ideas Based on Available Ingredients"
            val cocktailAdapter = AIChatBotCocktailAdapter(message.actions) { cocktailName ->
                println("You selected: $cocktailName")
            }
            binding.rvCocktailList.adapter = cocktailAdapter
        }
    }
}
/*
class AiChatbotAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    companion object {
        private const val VIEW_TYPE_USER = 0
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_USER -> {
                val binding = ItemUserChatViewBinding.inflate(inflater, parent, false)
                UserViewHolder(binding)
            }
            else -> {
                val binding = ItemAssistantChatMultiviewBinding.inflate(inflater, parent, false)
                AssistantMultiviewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is UserViewHolder -> message.AIChatBotResponse?.let { holder.bind(it) }
            is AssistantMultiviewHolder -> holder.bind(message.actions)
        }
    }

    override fun getItemCount(): Int = messages.size

    // ViewHolders
    class UserViewHolder(private val binding: ItemUserChatViewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: AIChatBotResponse) {

            if (message.imageUrl != null) {
                binding.imgUserUpload.visibility = View.VISIBLE

                Glide.with(binding.imgUserUpload.context).load(message.imageUrl)
                    .into(binding.imgUserUpload)
            } else {
                binding.imgUserUpload.visibility = View.GONE

            }
            if (message.userMessage.isNotEmpty()){
                binding.tvUserMessage.visibility=View.VISIBLE
                binding.tvUserMessage.text = message.userMessage
            }
        }
    }
    class AssistantMultiviewHolder(private val binding: ItemAssistantChatMultiviewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ArrayList<CocktailAction>) {

        }
    }
}
*/

