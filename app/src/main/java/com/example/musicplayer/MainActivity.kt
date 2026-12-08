
package com.example.musicplayer

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.SeekBar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer.databinding.ActivityMainBinding
import com.example.musicplayer.model.Song
import com.example.musicplayer.service.MusicPlaybackService
import com.example.musicplayer.view.SongAdapter
import com.example.musicplayer.viewmodel.MusicViewModel
import com.google.common.util.concurrent.ListenableFuture

@UnstableApi
class MainActivity : AppCompatActivity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var isUserSeeking = false

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MusicViewModel by viewModels()
    private lateinit var songAdapter: SongAdapter

    private val playerListener = object : Player.Listener {

        override fun onMediaItemTransition(
            mediaItem: MediaItem?,
            reason: Int
        ) {
            updatePlayerUI()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlayerUI()
        }

        override fun onPlayWhenReadyChanged(
            playWhenReady: Boolean,
            reason: Int
        ) {
            updatePlayerUI()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            updatePlayerUI()
        }
    }

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                loadSongs()
            }
        }

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // Notification permission result
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkAudioPermission()
        connectToMusicService()
        setupPlayerControls()
        setupSeekBar()


        handler.post(updateProgress)
    }

    private fun connectToMusicService() {
        val sessionToken = SessionToken(
            this,
            ComponentName(this, MusicPlaybackService::class.java)
        )

        controllerFuture =
            MediaController.Builder(this, sessionToken).buildAsync()

        controllerFuture?.addListener({
            mediaController = controllerFuture?.get()

            mediaController?.addListener(playerListener)
            updatePlayerUI()

        }, ContextCompat.getMainExecutor(this))
    }

    private fun checkAudioPermission() {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            loadSongs()
        } else {
            permissionLauncher.launch(permission)
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            val permission = Manifest.permission.POST_NOTIFICATIONS

            if (ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

    private fun loadSongs() {
        val songs = viewModel.getSongs()

        songAdapter = SongAdapter(songs) { song ->
            playSong(song)
        }

        binding.recyclerSongs.layoutManager = LinearLayoutManager(this)
        binding.recyclerSongs.adapter = songAdapter

        // Empty state for the complete song list
        updateEmptyState()

        binding.etSearch.addTextChangedListener { text ->
            songAdapter.filterSongs(text.toString())

            // Empty state for search results
            updateEmptyState()
        }

        checkNotificationPermission()
    }

    private fun updateEmptyState() {
        val isEmpty = songAdapter.itemCount == 0

        binding.txtEmpty.visibility =
            if (isEmpty) View.VISIBLE else View.GONE

        binding.recyclerSongs.visibility =
            if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun playSong(song: Song) {
        val songs = viewModel.getSongs()

        val mediaItems = songs.map {
            MediaItem.Builder()
                .setUri(it.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(it.title)
                        .setArtist(it.artist)
                        .build()
                )
                .build()
        }

        val songIndex = songs.indexOf(song)

        mediaController?.setMediaItems(mediaItems, songIndex, 0)
        mediaController?.prepare()
        mediaController?.play()

        updatePlayerUI()
    }

    private fun setupPlayerControls() {

        binding.btnPlayPause.setOnClickListener {
            mediaController?.let { player ->
                if (player.playWhenReady) {
                    player.pause()
                } else {
                    player.play()
                }
                updatePlayerUI()
            }
        }

        binding.btnNext.setOnClickListener {
            mediaController?.seekToNext()
        }

        binding.btnPrevious.setOnClickListener {
            mediaController?.seekToPreviousMediaItem()        }

        binding.btnBackward.setOnClickListener {
            mediaController?.let { player ->
                val newPosition =
                    (player.currentPosition - 10_000L).coerceAtLeast(0L)

                player.seekTo(newPosition)
            }
        }

        binding.btnForward.setOnClickListener {
            mediaController?.let { player ->
                val newPosition = player.currentPosition + 10_000L
                val duration = player.duration

                if (duration != C.TIME_UNSET && duration > 0) {
                    player.seekTo(newPosition.coerceAtMost(duration))
                } else {
                    player.seekTo(newPosition)
                }
            }
        }
    }

    private fun updatePlayerUI() {
        val player = mediaController ?: return

        binding.txtCurrentSong.text =
            player.currentMediaItem?.mediaMetadata?.title ?: "No song playing"

        binding.btnPlayPause.text =
            if (player.playWhenReady) "Pause" else "Play"
    }

    private val handler = Handler(Looper.getMainLooper())

    private val updateProgress = object : Runnable {
        override fun run() {
            updateSeekBar()
            handler.postDelayed(this, 500)
        }
    }

    private fun setupSeekBar() {
        binding.seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {

                }

                override fun onStartTrackingTouch(seekBar: SeekBar) {
                    isUserSeeking = true
                }

                override fun onStopTrackingTouch(seekBar: SeekBar) {
                    mediaController?.seekTo(seekBar.progress.toLong())
                    isUserSeeking = false
                }
            }
        )
    }
    private fun updateSeekBar() {
        val player = mediaController

        if (player != null) {
            val duration = player.duration
            val currentPosition = player.currentPosition

            if (duration != C.TIME_UNSET && duration > 0) {

                binding.seekBar.max = duration.toInt()

                if (!isUserSeeking) {
                    binding.seekBar.progress = currentPosition.toInt()
                }

                binding.txtCurrentTime.text = formatTime(currentPosition)
                binding.txtTotalDuration.text = formatTime(duration)
            }
        }
    }

    private fun formatTime(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return String.format("%d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateProgress)

        mediaController?.removeListener(playerListener)

        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }

        mediaController = null
        controllerFuture = null

        super.onDestroy()
    }
}
