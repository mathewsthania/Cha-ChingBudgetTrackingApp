package com.example.chaching2.fragments.home

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.chaching2.R
import com.example.chaching2.data.model.ChatMessage
import com.example.chaching2.databinding.FragmentAssistantBinding
import com.example.chaching2.fragments.overview.AddMonthlyBudgetFragment
import com.example.chaching2.fragments.transactions.AddTransactionFragment
import androidx.recyclerview.widget.LinearLayoutManager
import java.util.Locale
import androidx.fragment.app.DialogFragment
import com.example.chaching2.fragments.rewards.ChallengesFragment
import com.example.chaching2.fragments.rewards.RewardsDialogFragment
import com.example.chaching2.fragments.rewards.RewardsFragment

class AssistantDialogFragment : DialogFragment() {

    private lateinit var binding: FragmentAssistantBinding
    private lateinit var chatAdapter: ChatAdapter
    private val chatMessages = mutableListOf<ChatMessage>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(R.drawable.home_category_background_purple)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        chatAdapter = ChatAdapter(requireContext(), chatMessages)
        binding.chatRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.chatRecyclerView.adapter = chatAdapter

        showBotTypingAndRespond("Hi! How can I assist you?\nA - Add a transaction\nB - Add Monthly Budget\nC - View Monthly Challenges\nD - View Rewards\nE - Get saving tips")

        binding.sendButton.setOnClickListener {
            val userInput = binding.inputEditText.text.toString().trim()
            if (userInput.isNotEmpty()) {
                addUserMessage(userInput)
                handleUserInput(userInput.lowercase(Locale.ROOT))
                binding.inputEditText.text.clear()
            }
        }
    }

    private fun showBotTypingAndRespond(actualMessage: String) {
        val typingMessage = ChatMessage("Bot is typing...", isUser = false)
        chatMessages.add(typingMessage)
        val typingIndex = chatMessages.size - 1
        chatAdapter.notifyItemInserted(typingIndex)
        scrollToBottom()

        Handler(Looper.getMainLooper()).postDelayed({
            chatMessages[typingIndex] = ChatMessage(actualMessage, isUser = false)
            chatAdapter.notifyItemChanged(typingIndex)
            scrollToBottom()
        }, 1000)
    }

    private fun addUserMessage(text: String) {
        chatMessages.add(ChatMessage(text, isUser = true))
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        scrollToBottom()
    }

    private fun scrollToBottom() {
        binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
    }

    private fun handleUserInput(input: String) {
        when (input) {
            "a" -> {
                showBotTypingAndRespond("Opening the transaction screen...")
                Handler(Looper.getMainLooper()).postDelayed({
                    dismiss()
                    val transactionFragment = AddTransactionFragment()
                    requireActivity().supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, transactionFragment)
                        .addToBackStack(null)
                        .commit()
                }, 1200)
            }

            "b" -> {
                showBotTypingAndRespond("Opening the monthly budget screen...")
                Handler(Looper.getMainLooper()).postDelayed({
                    dismiss()
                    val budgetFragment = AddMonthlyBudgetFragment()
                    requireActivity().supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, budgetFragment)
                        .addToBackStack(null)
                        .commit()
                }, 1200)
            }
            "c" -> {
                showBotTypingAndRespond("Opening challenges screen...")
                Handler(Looper.getMainLooper()).postDelayed({
                    dismiss()
                    val challengeFragment = ChallengesFragment()
                    requireActivity().supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, challengeFragment)
                        .addToBackStack(null)
                        .commit()
                }, 1200)
            }
            "d" -> {
                showBotTypingAndRespond("Opening rewards screen...")
                Handler(Looper.getMainLooper()).postDelayed({
                    dismiss()
                    val rewardsFragment = RewardsFragment()
                    requireActivity().supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, rewardsFragment)
                        .addToBackStack(null)
                        .commit()
                }, 1200)
            }

            "e" -> {
                showBotTypingAndRespond("Tip: Try saving 10% of your income every month!")
            }

            else -> {
                showBotTypingAndRespond("Sorry, I didn't understand that. Please type A, B, or C.")
            }
        }
    }
}