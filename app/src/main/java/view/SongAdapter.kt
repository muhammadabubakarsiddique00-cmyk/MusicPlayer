package com.example.musicplayer.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayer.databinding.ItemSongBinding
import com.example.musicplayer.model.Song

class SongAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Song) -> Unit
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    private var filteredSongs = songs.toMutableList()

    class SongViewHolder(val binding: ItemSongBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val binding = ItemSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SongViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = filteredSongs[position]

        holder.binding.txtSongName.text = song.title
        holder.binding.txtArtist.text = song.artist

        holder.binding.root.setOnClickListener {
            onSongClick(song)
        }
    }

    override fun getItemCount(): Int {
        return filteredSongs.size
    }

    fun filterSongs(query: String) {
        filteredSongs = if (query.isEmpty()) {
            songs.toMutableList()
        } else {
            songs.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.artist.contains(query, ignoreCase = true)}.toMutableList()
        }

        notifyDataSetChanged()
    }
}