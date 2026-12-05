package com.example.studyapplication

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity: Fragment(R.layout.activity_history) {
    lateinit var viewModel: MainViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())
            .get(MainViewModel::class.java)

        val historyAdapter = ScrobbleAdapter()

        val list = view.findViewById<RecyclerView>(R.id.history_list)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = historyAdapter

        viewModel.tracks.observe(viewLifecycleOwner) { tracks ->
            run {
                val scrobbles: MutableList<Scrobble> = mutableListOf()
                for ((id, elem) in tracks.withIndex()) {
                    scrobbles += Scrobble(id, elem.getName(), elem.getArtist())
                }
                historyAdapter.submitList(scrobbles)
            }
        }
    }
}