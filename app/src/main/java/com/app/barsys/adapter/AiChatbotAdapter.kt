package com.app.barsys.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.ChatBotMessageModel
import com.app.barsys.databinding.ItemAssistantChatMultiviewBinding
import com.app.barsys.databinding.ItemAssistantChatViewBinding
import com.app.barsys.databinding.ItemUserChatViewBinding
import com.bumptech.glide.Glide

class AiChatbotAdapter(private val messages: MutableList<ChatBotMessageModel>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 0
        private const val VIEW_TYPE_ASSISTANT_TEXT = 1
        //  private const val VIEW_TYPE_ASSISTANT_MULTIVIEW = 2
    }

    override fun getItemViewType(position: Int): Int {
        val message = messages[position]
        return when {
            message.isUser -> VIEW_TYPE_USER
            //     message.type == MessageType.MULTIVIEW_CHAT -> VIEW_TYPE_ASSISTANT_MULTIVIEW
            else -> VIEW_TYPE_ASSISTANT_TEXT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_USER -> {
                val binding = ItemUserChatViewBinding.inflate(inflater, parent, false)
                UserViewHolder(binding)
            }

            /*  VIEW_TYPE_ASSISTANT_MULTIVIEW -> {
                  val binding = ItemAssistantChatMultiviewBinding.inflate(inflater, parent, false)
                  AssistantImageViewHolder(binding)
              }*/
            else -> {
                val binding = ItemAssistantChatViewBinding.inflate(inflater, parent, false)
                AssistantTextViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is UserViewHolder -> holder.bind(message)
            is AssistantTextViewHolder -> holder.bind(message)
            //   is AssistantMultiviewHolder -> holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatBotMessageModel) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    // ViewHolders
    class UserViewHolder(private val binding: ItemUserChatViewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatBotMessageModel) {

            if (message.imageUrl != null) {
                binding.imgUserUpload.visibility = View.VISIBLE

                Glide.with(binding.imgUserUpload.context).load(message.imageUrl)
                    .into(binding.imgUserUpload)
            } else {
                binding.imgUserUpload.visibility = View.GONE

            }
            if (message.content.isNotEmpty()){
                binding.tvUserMessage.visibility=View.VISIBLE
                binding.tvUserMessage.text = message.content

            }
        }
    }

    class AssistantTextViewHolder(private val binding: ItemAssistantChatViewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatBotMessageModel) {
            binding.tvAssistantMessage.text = message.content
        }
    }

    class AssistantMultiviewHolder(private val binding: ItemAssistantChatMultiviewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatBotMessageModel) {

        }
    }
}
