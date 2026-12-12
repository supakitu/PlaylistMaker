package com.practicum.playlistmaker

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SearchActivity : AppCompatActivity() {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val iTunesApiService = retrofit.create(ITunesApi::class.java)

    private val tracks = mutableListOf<Track>()
    private val searchHistory = SearchHistory()

    private var lastSearchQuery: String? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable { searchRequest() }
    private val clickRunnable = Runnable { isClickAllowed = true }
    private var isClickAllowed = true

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        searchHistory.fetchData()

        setupViews()
        setupListeners()
    }

    override fun onDestroy() {
        super.onDestroy()

        mainHandler.removeCallbacks(searchRunnable)
        mainHandler.removeCallbacks(clickRunnable)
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
            if (isClickAllowed) {
                isClickAllowed = false

                searchHistory.put(tracks[position])

                val trackJson = App.gson.toJson(tracks[position])
                val intent = Intent(context, AudioPlayerActivity::class.java)
                    .putExtra(TRACK_KEY, trackJson)

                context.startActivity(intent)
                mainHandler.postDelayed(clickRunnable, CLICK_DELAY)
            }
        }

        rvRecentTracks.adapter = RecentTracksAdapter(searchHistory.recentTracks) { tracks, position, context ->
            if (isClickAllowed) {
                isClickAllowed = false

                val trackJson = App.gson.toJson(tracks[position])
                val intent = Intent(context, AudioPlayerActivity::class.java)
                    .putExtra(TRACK_KEY, trackJson)

                context.startActivity(intent)
                mainHandler.postDelayed(clickRunnable, CLICK_DELAY)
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
            toggleRvTracksVisibility()
        }

        etSearch.requestFocus()

        etSearch.doOnTextChanged { text, _, _, _ ->
            btnClearText.isVisible = !text.isNullOrEmpty()
            toggleRvTracksVisibility()
            searchDebounce()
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
            val lastSearchQuery = lastSearchQuery

            if (lastSearchQuery != null) {
                searchTracks(lastSearchQuery)

                showProgressBar()
                hideOfflineState()
            }
        }

        btnClearHistory.setOnClickListener {
            App.sharedPrefs.edit {
                remove(PrefsKey.RECENT_TRACKS.name)
            }

            searchHistory.recentTracks.clear()
            hideRecentTracks()
        }
    }

    private fun searchDebounce() {
        mainHandler.removeCallbacks(searchRunnable)
        mainHandler.postDelayed(searchRunnable, SEARCH_QUERY_DELAY)
    }

    private fun searchRequest() {
        val query = etSearch.text.toString().trim()

        if (query.isNotBlank()) {
            searchTracks(query)
            lastSearchQuery = query

            hideRvTracks()
            hideEmptyState()
            hideOfflineState()

            showProgressBar()
        }
    }

    private fun toggleRvTracksVisibility() {
        if (searchHistory.recentTracks.isNotEmpty() && etSearch.hasFocus() && etSearch.text.isEmpty()) {
            hideRvTracks()
            hideEmptyState()
            hideOfflineState()

            showRecentTracks()
        } else {
            hideRecentTracks()
        }
    }

    private fun searchTracks(query: String) {
        val callback = object : Callback<TracksResponse> {
            override fun onResponse(call: Call<TracksResponse>, response: Response<TracksResponse>) {
                hideProgressBar()
                hideRecentTracks()

                val results = response.body()?.results

                if (!results.isNullOrEmpty()) {
                    tracks.clear()
                    tracks.addAll(results)

                    rvTracks.adapter?.notifyDataSetChanged()
                    showRvTracks()
                } else {
                    showEmptyState()
                }
            }

            override fun onFailure(call: Call<TracksResponse>, t: Throwable) {
                hideProgressBar()
                showOfflineState()
            }
        }

        iTunesApiService.search(query).enqueue(callback)
    }

    private fun showRvTracks() {
        rvTracks.scrollToPosition(0)
        rvTracks.isVisible = true
    }

    private fun hideRvTracks() {
        rvTracks.isVisible = false
    }

    private fun showProgressBar() {
        progressBar.isVisible = true
    }

    private fun hideProgressBar() {
        progressBar.isVisible = false
    }

    private fun showOfflineState() {
        placeholderNoInternet.isVisible = true
        btnUpdate.isVisible = true
    }

    private fun hideOfflineState() {
        placeholderNoInternet.isVisible = false
        btnUpdate.isVisible = false
    }

    private fun showEmptyState() {
        placeholderNothingFound.isVisible = true
    }

    private fun hideEmptyState() {
        placeholderNothingFound.isVisible = false
    }

    private fun showRecentTracks() {
        rvRecentTracks.adapter?.notifyDataSetChanged()

        tvRecentTracks.isVisible = true
        rvRecentTracks.isVisible = true
        btnClearHistory.isVisible = true
    }

    private fun hideRecentTracks() {
        tvRecentTracks.isVisible = false
        rvRecentTracks.isVisible = false
        btnClearHistory.isVisible = false
    }

    companion object {
        private const val SEARCH_QUERY_DELAY = 1000L
        private const val CLICK_DELAY = 1000L
        private const val TRACK_KEY = "TRACK_KEY"
    }
}