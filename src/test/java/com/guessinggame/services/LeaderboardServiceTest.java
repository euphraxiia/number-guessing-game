package com.guessinggame.services;

import com.guessinggame.models.Difficulty;
import com.guessinggame.models.LeaderboardEntry;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardServiceTest {

    @Test
    void recordsAndSortsLeaderboardEntries() throws Exception {
        Path temp = Files.createTempFile("leaderboard", ".txt");
        LeaderboardService service = new LeaderboardService(temp);

        service.recordWin(Difficulty.EASY, "PlayerB", 5, 30);
        service.recordWin(Difficulty.EASY, "PlayerA", 3, 40);
        service.recordWin(Difficulty.EASY, "PlayerC", 3, 20);

        LeaderboardEntry[] board = service.getBoard(Difficulty.EASY);
        assertNotNull(board[0]);
        assertEquals("PlayerC", board[0].getPlayerName());
        assertEquals(3, board[0].getAttempts());

        service.save();
        assertTrue(Files.size(temp) > 0);
    }
}

