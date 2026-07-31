package dao;

import java.util.List;

import swgoh.comlink.Omicron;

public interface OmicronDAO {
	
	void insert(Omicron omicron);

    void deleteByPlayer(String playerId);

    List<Omicron> findByPlayer(String playerId);
    
    List<Omicron> findAll();

}