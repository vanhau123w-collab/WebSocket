package LapTrinhWeb.Thymeleaf.repository;

import LapTrinhWeb.Thymeleaf.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    // Find messages by room ID, ordered by timestamp
    List<ChatMessage> findByRoomIdOrderByTimestampAsc(String roomId);
    
    // Find recent messages in a room (last N messages)
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.roomId = :roomId ORDER BY cm.timestamp DESC LIMIT :limit")
    List<ChatMessage> findRecentMessagesByRoomId(@Param("roomId") String roomId, @Param("limit") int limit);
    
    // Find messages in a room within a time range
    List<ChatMessage> findByRoomIdAndTimestampBetweenOrderByTimestampAsc(
            String roomId, LocalDateTime startTime, LocalDateTime endTime);
    
    // Count messages in a room
    long countByRoomId(String roomId);
    
    // Find all distinct room IDs
    @Query("SELECT DISTINCT cm.roomId FROM ChatMessage cm")
    List<String> findAllDistinctRoomIds();
}