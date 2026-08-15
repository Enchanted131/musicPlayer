package com.enchanted.player.model;

import java.util.ArrayList;
import java.util.List;

public class PlayList {
    private List<Song> songs = new ArrayList<>();
    private int currentIndex = -1;

    public void addSong (Song song){
        songs.add(song);
    }

    public Song getNextSong(){
        if(songs.isEmpty())return null;
        currentIndex = (currentIndex + 1 )% songs.size();
        return songs.get(currentIndex);
    }

    public Song getPrevSong (){
        if (songs.isEmpty())return null;
        currentIndex = (currentIndex - 1 + songs.size()) % songs.size();
        return songs.get(currentIndex);

    }

    public List<Song> getAllSongs(){
        return songs;
    }

    public void pause(){}

    public void goon(){}
}
