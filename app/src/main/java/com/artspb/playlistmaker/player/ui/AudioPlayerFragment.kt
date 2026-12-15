package com.artspb.playlistmaker.player.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.artspb.playlistmaker.R
import com.artspb.playlistmaker.databinding.FragmentAudioPlayerBinding
import com.artspb.playlistmaker.medialibrary.ui.showPlaylistSnackbar
import com.artspb.playlistmaker.player.service.MusicService
import com.artspb.playlistmaker.player.ui.models.AddTrackToPlaylistState
import com.artspb.playlistmaker.util.NetworkBroadcastReceiver
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Мой фрагмент экрана «Аудиоплеер» (слой UI).
 *
 * Почему я сделал именно так:
 * 1. Фрагмент привязывается к `MusicService` в `onViewCreated()` через `bindService()` и отвязывается
 *    в `onDestroyView()` через `unbindService()`, поэтому при сворачивании приложения трек продолжает играть.
 * 2. При уходе экрана в фон (`onStop`) проверяю разрешение `POST_NOTIFICATIONS` и сообщаю ViewModel,
 *    чтобы при активном воспроизведении показалось foreground-уведомление. При возврате (`onStart`)
 *    уведомление скрывается.
 */
class AudioPlayerFragment : Fragment() {

    private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

    private var _binding: FragmentAudioPlayerBinding? = null
    private val binding get() = _binding!!

    // Получаем аргументы через SafeArgs
    private val args: AudioPlayerFragmentArgs by navArgs()

    private val viewModel by viewModel<MediaViewModel> {
        parametersOf(args.track)
    }

    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>

    private val networkBroadcastReceiver = NetworkBroadcastReceiver()

    private var isServiceBound = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicService.MusicServiceBinder
            viewModel.setAudioPlayerControl(binder.getService())
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            viewModel.removeAudioPlayerControl()
        }
    }

    private val playlistAdapter by lazy {
        PlaylistBottomSheetAdapter { playlist ->
            viewModel.onPlaylistClicked(playlist)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAudioPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requestNotificationPermissionIfNeeded()
        bindMusicService()

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        setupBottomSheet()

        viewModel.trackInfo.observe(viewLifecycleOwner) { currentTrack ->
            binding.trackNameTextView.text = currentTrack.trackName
            binding.artistNameTextView.text = currentTrack.artistName
            binding.durationValue.text = dateFormat.format(currentTrack.trackTimeMillis)
            binding.genreValue.text = currentTrack.primaryGenreName
            binding.countryValue.text = currentTrack.country

            val hasAlbum = !currentTrack.collectionName.isNullOrEmpty()
            binding.albumGroup.isVisible = hasAlbum
            if (hasAlbum) {
                binding.albumValue.text = currentTrack.collectionName
            }

            if (!currentTrack.releaseDate.isNullOrEmpty() && currentTrack.releaseDate.length >= 4) {
                binding.yearValue.text = currentTrack.releaseDate.substring(0, 4)
            } else {
                binding.yearValue.text = ""
            }

            val cornerRadius = resources.getDimensionPixelSize(R.dimen.player_cover_corner_radius)
            Glide.with(this)
                .load(currentTrack.getCoverArtwork())
                .placeholder(R.drawable.ic_placeholder)
                .centerCrop()
                .transform(RoundedCorners(cornerRadius))
                .into(binding.coverImageView)
        }

        binding.playButton.setOnClickListener {
            viewModel.onPlayButtonClicked()
        }

        viewModel.playerState.observe(viewLifecycleOwner) { state ->
            binding.playButton.isEnabled = state.isPlayButtonEnabled
            binding.playButton.setPlayingState(state.isPlaying)
            binding.playButton.contentDescription = getString(
                if (state.isPlaying) {
                    R.string.player_pause_button_description
                } else {
                    R.string.player_play_button_description
                }
            )
            binding.playbackTimeTextView.text = state.progress
        }

        binding.favoriteButton.setOnClickListener {
            viewModel.onFavoriteClicked()
        }

        viewModel.isFavorite.observe(viewLifecycleOwner) { isFavorite ->
            binding.favoriteButton.setImageResource(
                if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )
        }
    }

    private fun setupBottomSheet() {
        binding.playlistsBottomSheetRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.playlistsBottomSheetRecyclerView.adapter = playlistAdapter

        bottomSheetBehavior = BottomSheetBehavior.from(binding.playlistsBottomSheet).apply {
            state = BottomSheetBehavior.STATE_HIDDEN
        }

        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                _binding?.overlay?.isVisible = newState != BottomSheetBehavior.STATE_HIDDEN
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                _binding?.overlay?.alpha = ((slideOffset + 1f) / 2f).coerceIn(0f, 1f)
            }
        })

        binding.overlay.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        binding.addButton.setOnClickListener {
            viewModel.loadPlaylists()
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }

        binding.newPlaylistBottomSheetButton.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            val action = AudioPlayerFragmentDirections.actionAudioPlayerFragmentToCreatePlaylistFragment()
            findNavController().navigate(action)
        }

        viewModel.playlists.observe(viewLifecycleOwner) { playlists ->
            playlistAdapter.playlists.clear()
            playlistAdapter.playlists.addAll(playlists)
            playlistAdapter.notifyDataSetChanged()
        }

        viewModel.addTrackState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AddTrackToPlaylistState.Added -> {
                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                    showPlaylistSnackbar(
                        binding.root,
                        getString(R.string.track_added_to_playlist, state.playlistName)
                    )
                }
                is AddTrackToPlaylistState.AlreadyExists -> {
                    showPlaylistSnackbar(
                        binding.root,
                        getString(R.string.track_already_in_playlist, state.playlistName)
                    )
                }
            }
        }
    }

    private fun bindMusicService() {
        val intent = Intent(requireContext(), MusicService::class.java).apply {
            putExtra(MusicService.EXTRA_SONG_URL, args.track.previewUrl.orEmpty())
            putExtra(MusicService.EXTRA_ARTIST_NAME, args.track.artistName)
            putExtra(MusicService.EXTRA_TRACK_NAME, args.track.trackName)
        }
        isServiceBound = requireContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun unbindMusicService() {
        if (isServiceBound) {
            viewModel.removeAudioPlayerControl()
            requireContext().unbindService(serviceConnection)
            isServiceBound = false
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasNotificationPermission()) {
            return
        }
        if (wasNotificationPermissionAsked) return
        wasNotificationPermissionAsked = true

        if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.notification_permission_title)
                .setMessage(R.string.notification_permission_rationale)
                .setNegativeButton(R.string.cancel_button) { dialog, _ ->
                    dialog.dismiss()
                }
                .setPositiveButton(R.string.allow_button) { _, _ ->
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                .show()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun hasNotificationPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onStart() {
        super.onStart()
        viewModel.hideNotification()
    }

    override fun onResume() {
        super.onResume()
        ContextCompat.registerReceiver(
            requireContext(),
            networkBroadcastReceiver,
            IntentFilter(NetworkBroadcastReceiver.ACTION_CONNECTIVITY_CHANGE),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onPause() {
        super.onPause()
        requireContext().unregisterReceiver(networkBroadcastReceiver)
    }

    override fun onStop() {
        super.onStop()
        if (!isRemoving && !requireActivity().isChangingConfigurations && hasNotificationPermission()) {
            viewModel.showNotificationIfPlaying()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        unbindMusicService()
        _binding = null
    }

    companion object {
        private var wasNotificationPermissionAsked = false
    }
}
