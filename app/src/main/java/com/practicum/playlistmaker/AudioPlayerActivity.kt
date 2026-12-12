package com.practicum.playlistmaker

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.material.button.MaterialButton

class AudioPlayerActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var imageArtwork: ImageView
    private lateinit var tvTrackName: TextView
    private lateinit var tvArtistName: TextView
    private lateinit var btnAddToMediaLibrary: MaterialButton
    private lateinit var btnPlay: MaterialButton
    private lateinit var btnAddToFavorites: MaterialButton
    private lateinit var tvTrackTimeRemaining: TextView

    private lateinit var tvCollectionNameColumnLeft: TextView
    private lateinit var tvReleaseDateColumnLeft: TextView

    private lateinit var tvTrackTimeColumnRight: TextView
    private lateinit var tvCollectionNameColumnRight: TextView
    private lateinit var tvReleaseDateColumnRight: TextView
    private lateinit var tvPrimaryGenreNameColumnRight: TextView
    private lateinit var tvCountryColumnRight: TextView

    private lateinit var track: Track

    private var player = MediaPlayer()
    private var playerState = PlayerState.DEFAULT
    private val mainHandler = Handler(Looper.getMainLooper())

    private val countdownRunnable: Runnable = Runnable {
        tvTrackTimeRemaining.text = getCurrentPosition().toMmSs()
        mainHandler.postDelayed(countdownRunnable, 300L)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_audio_player)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupViews()
        setupListeners()

        initTrackFromIntent()
        renderTrack(track)

        initPlayer()
    }

    override fun onPause() {
        super.onPause()

        pausePlayer()
    }

    override fun onDestroy() {
        super.onDestroy()

        mainHandler.removeCallbacks(countdownRunnable)
        player.release()
    }

    private fun setupViews() {
        toolbar = findViewById(R.id.toolbar)
        imageArtwork = findViewById(R.id.image_artwork)
        tvTrackName = findViewById(R.id.tv_track_name)
        tvArtistName = findViewById(R.id.tv_artist_name)
        btnAddToMediaLibrary = findViewById(R.id.btn_add_to_media_library)
        btnPlay = findViewById(R.id.btn_play)
        btnAddToFavorites = findViewById(R.id.btn_add_to_favorites)
        tvTrackTimeRemaining = findViewById(R.id.tv_track_time_remaining)

        tvCollectionNameColumnLeft = findViewById(R.id.tv_collection_name_column_left)
        tvReleaseDateColumnLeft = findViewById(R.id.tv_release_date_column_left)

        tvTrackTimeColumnRight = findViewById(R.id.tv_track_time_column_right)
        tvCollectionNameColumnRight = findViewById(R.id.tv_collection_name_column_right)
        tvReleaseDateColumnRight = findViewById(R.id.tv_release_date_column_right)
        tvPrimaryGenreNameColumnRight = findViewById(R.id.tv_primary_genre_name_column_right)
        tvCountryColumnRight = findViewById(R.id.tv_country_column_right)
    }

    private fun setupListeners() {
        toolbar.setNavigationOnClickListener { finish() }

        btnPlay.setOnClickListener {
            when (playerState) {
                PlayerState.DEFAULT -> {}
                PlayerState.PREPARED, PlayerState.PAUSED -> startPlayer()
                PlayerState.PLAYING -> pausePlayer()
            }
        }
    }

    private fun initTrackFromIntent() {
        val trackJson = intent.getStringExtra(TRACK_KEY)
        track = App.gson.fromJson(trackJson, Track::class.java)
    }

    private fun renderTrack(model: Track) {
        Glide.with(this)
            .load(model.getArtworkUrl(512))
            .placeholder(R.drawable.placeholder_track)
            .transform(RoundedCorners(8f.toPx(this)))
            .into(imageArtwork)

        tvTrackName.text = model.trackName
        tvArtistName.text = model.artistName
        tvTrackTimeRemaining.text = "0:00"

        tvTrackTimeColumnRight.text = model.trackTime.toMmSs()

        if (model.collectionName.isNotBlank()) {
            tvCollectionNameColumnRight.text = model.collectionName

            tvCollectionNameColumnLeft.isVisible = true
            tvCollectionNameColumnRight.isVisible = true
        }

        if (model.releaseDate.isNotBlank()) {
            tvReleaseDateColumnRight.text = model.releaseDate.take(4)

            tvReleaseDateColumnLeft.isVisible = true
            tvReleaseDateColumnRight.isVisible = true
        }

        tvPrimaryGenreNameColumnRight.text = model.primaryGenreName
        tvCountryColumnRight.text = model.country
    }

    private fun initPlayer() {
        player.setDataSource(track.previewUrl)
        player.prepareAsync()
        player.setOnPreparedListener {
            btnPlay.isEnabled = true
            playerState = PlayerState.PREPARED
        }
        player.setOnCompletionListener {
            btnPlay.setIconResource(R.drawable.icon_play)
            playerState = PlayerState.PREPARED
        }
    }

    private fun startPlayer() {
        player.start()
        btnPlay.setIconResource(R.drawable.icon_pause)
        playerState = PlayerState.PLAYING

        countDown()
    }

    private fun pausePlayer() {
        player.pause()
        btnPlay.setIconResource(R.drawable.icon_play)
        playerState = PlayerState.PAUSED

        mainHandler.removeCallbacks(countdownRunnable)
    }

    private fun countDown() {
        mainHandler.post(countdownRunnable)
    }

    private fun getCurrentPosition() = player.currentPosition.toLong()

    companion object {
        private const val TRACK_KEY = "TRACK_KEY"
    }

    private enum class PlayerState {
        DEFAULT,
        PREPARED,
        PLAYING,
        PAUSED,
    }
}