package com.smartlife.app.ui.ai

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartlife.app.databinding.FragmentAiAssistantBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible
import java.util.Locale

class AiAssistantFragment : Fragment(), TextToSpeech.OnInitListener {

    private var _binding: FragmentAiAssistantBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AiViewModel by viewModels()
    private lateinit var adapter: ChatAdapter
    private var tts: TextToSpeech? = null

    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK && result.data != null) {
            val res = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = res?.get(0)
            if (!spokenText.isNullOrEmpty()) {
                binding.etMessage.setText(spokenText)
                sendMessage()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tts = TextToSpeech(requireContext(), this)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = ChatAdapter()
        binding.rvChat.adapter = adapter

        viewModel.messages.observe(viewLifecycleOwner) { msgs ->
            adapter.submitList(msgs) {
                if (msgs.isNotEmpty()) {
                    binding.rvChat.smoothScrollToPosition(msgs.size - 1)
                }
            }
            
            // Bacakan pesan terakhir jika dari AI
            val lastMsg = msgs.lastOrNull()
            if (lastMsg != null && !lastMsg.isFromUser) {
                speakOut(lastMsg.text)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            if (it) binding.progressBar.visible() else binding.progressBar.gone()
        }

        viewModel.error.observe(viewLifecycleOwner) {
            if (it != null) requireContext().toast(it)
        }

        binding.btnSend.setOnClickListener {
            sendMessage()
        }

        binding.btnVoice.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Silakan bicara...")
            try {
                speechLauncher.launch(intent)
            } catch (e: Exception) {
                requireContext().toast("Fitur suara tidak didukung di perangkat ini.")
            }
        }
    }

    private fun sendMessage() {
        val text = binding.etMessage.text.toString().trim()
        if (text.isNotEmpty()) {
            viewModel.sendMessage(text)
            binding.etMessage.text?.clear()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val locale = Locale("id", "ID")
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                requireContext().toast("Bahasa Indonesia tidak didukung untuk Text-to-Speech")
            }
        }
    }

    private fun speakOut(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    override fun onDestroyView() {
        if (tts != null) {
            tts!!.stop()
            tts!!.shutdown()
        }
        super.onDestroyView()
        _binding = null
    }
}
