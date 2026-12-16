package com.practicum.playlistmaker

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.RecyclerView

class SearchActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var btnClearText: ImageButton
    private lateinit var rvTracks: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnUpdate: Button
    private lateinit var placeholderNothingFound: TextView
    private lateinit var placeholderNoInternet: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvRecentTracks: TextView
    private lateinit var rvRecentTracks: RecyclerView
    private lateinit var btnClearHistory: Button

    private val iTunesService = ITunesService()
    private val tracks = mutableListOf<Track>()
    private val searchHistory = SearchHistory()

    private var lastSearchQuery: String? = null

    private val ui = UiManager()
    private val onClickDebouncer = OnClickDebouncer(500L)
    private val onSearchDebouncer = OnSearchDebouncer({ searchRequest() }, 800L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupViews()
        setupListeners()
    }

    override fun onDestroy() {
        super.onDestroy()

        onClickDebouncer.removeCallbacks()
        onSearchDebouncer.removeCallbacks()
    }

    private fun setupViews() {
        toolbar = findViewById(R.id.toolbar)
        btnClearText = findViewById(R.id.btn_clear_text)
        rvTracks = findViewById(R.id.rv_tracks)
        etSearch = findViewById(R.id.et_search)
        btnUpdate = findViewById(R.id.btn_update)
        placeholderNothingFound = findViewById(R.id.placeholder_nothing_found)
        placeholderNoInternet = findViewById(R.id.placeholder_no_internet)
        progressBar = findViewById(R.id.progress_bar)
        tvRecentTracks = findViewById(R.id.tv_recent_tracks)
        rvRecentTracks = findViewById(R.id.rv_recent_tracks)
        btnClearHistory = findViewById(R.id.btn_clear_history)

        rvTracks.adapter = TracksAdapter(tracks) { tracks, position, context ->
            onClickDebouncer.clickDebounce {
                searchHistory.put(tracks[position])

                val trackJson = gson.toJson(tracks[position])
                val intent = Intent(context, AudioPlayerActivity::class.java)
                    .putExtra(IntentKey.TRACK.name, trackJson)

                context.startActivity(intent)
            }
        }

        rvRecentTracks.adapter = RecentTracksAdapter(searchHistory.recentTracks) { tracks, position, context ->
            onClickDebouncer.clickDebounce {
                val trackJson = gson.toJson(tracks[position])
                val intent = Intent(context, AudioPlayerActivity::class.java)
                    .putExtra(IntentKey.TRACK.name, trackJson)

                context.startActivity(intent)
            }
        }
    }

    private fun setupListeners() {
        toolbar.setNavigationOnClickListener { finish() }

        btnClearText.setOnClickListener {
            etSearch.setText("")
            val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            inputMethodManager?.hideSoftInputFromWindow(toolbar.windowToken, 0)
        }

        etSearch.setOnFocusChangeListener { _, _ ->
            ui.toggleRvTracksVisibility()
        }

        etSearch.requestFocus()

        etSearch.doOnTextChanged { text, _, _, _ ->
            btnClearText.isVisible = !text.isNullOrEmpty()
            ui.toggleRvTracksVisibility()
            onSearchDebouncer.searchDebounce()
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                searchRequest()

                true
            } else {
                false
            }
        }

        btnUpdate.setOnClickListener {
            lastSearchQuery?.let {
                searchTracks(it)

                ui.showProgressBar()
                ui.hideOfflineState()
            }
        }

        btnClearHistory.setOnClickListener {
            sharedPrefs.edit {
                remove(PrefsKey.RECENT_TRACKS.name)
            }

            searchHistory.recentTracks.clear()
            ui.hideRecentTracks()
        }
    }

    private fun searchRequest() {
        val query = etSearch.text.toString().trim()

        if (query.isNotBlank()) {
            searchTracks(query)
            lastSearchQuery = query

            ui.hideRvTracks()
            ui.hideEmptyState()
            ui.hideOfflineState()

            ui.showProgressBar()
        }
    }

    private fun searchTracks(query: String) {
        iTunesService.searchTracks(
            query,
            onResponse = { response ->
                ui.hideProgressBar()
                ui.hideRecentTracks()

                val results = response.body()?.results

                if (!results.isNullOrEmpty()) {
                    tracks.clear()
                    tracks.addAll(results)

                    rvTracks.adapter?.notifyDataSetChanged()
                    ui.showRvTracks()
                } else {
                    ui.showEmptyState()
                }
            },
            onFailure = {
                ui.hideProgressBar()
                ui.showOfflineState()
            }
        )
    }

    private inner class UiManager {

        fun toggleRvTracksVisibility() {
            if (searchHistory.recentTracks.isNotEmpty() && etSearch.hasFocus() && etSearch.text.isEmpty()) {
                hideRvTracks()
                hideEmptyState()
                hideOfflineState()

                showRecentTracks()
            } else {
                hideRecentTracks()
            }
        }

        fun showRvTracks() {
            rvTracks.scrollToPosition(0)
            rvTracks.isVisible = true
        }

        fun hideRvTracks() {
            rvTracks.isVisible = false
        }

        fun showProgressBar() {
            progressBar.isVisible = true
        }

        fun hideProgressBar() {
            progressBar.isVisible = false
        }

        fun showOfflineState() {
            placeholderNoInternet.isVisible = true
            btnUpdate.isVisible = true
        }

        fun hideOfflineState() {
            placeholderNoInternet.isVisible = false
            btnUpdate.isVisible = false
        }

        fun showEmptyState() {
            placeholderNothingFound.isVisible = true
        }

        fun hideEmptyState() {
            placeholderNothingFound.isVisible = false
        }

        fun showRecentTracks() {
            rvRecentTracks.adapter?.notifyDataSetChanged()

            tvRecentTracks.isVisible = true
            rvRecentTracks.isVisible = true
            btnClearHistory.isVisible = true
        }

        fun hideRecentTracks() {
            tvRecentTracks.isVisible = false
            rvRecentTracks.isVisible = false
            btnClearHistory.isVisible = false
        }
    }
}