package LapTrinhWeb.Thymeleaf.service;

import LapTrinhWeb.Thymeleaf.dto.ChatMessageDto;
import LapTrinhWeb.Thymeleaf.model.ChatMessage;
import LapTrinhWeb.Thymeleaf.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Save message to database
     */
    public ChatMessage saveMessage(ChatMessageDto messageDto) {
        ChatMessage chatMessage = new ChatMessage(
                messageDto.getContent(),
                messageDto.getSender(),
                messageDto.getType(),
                messageDto.getRoomId()
        );
        return chatMessageRepository.save(chatMessage);
    }

    /**
     * Send message to specific room
     */
    public void sendMessageToRoom(String roomId, ChatMessageDto message) {
        // Save to database if it's a chat message
        if (message.getType() == ChatMessage.MessageType.CHAT) {
            saveMessage(message);
        }
        
        // Send to all subscribers of the room
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    /**
     * Send private message to specific user
     */
    public void sendPrivateMessage(String username, ChatMessageDto message) {
        messagingTemplate.convertAndSendToUser(username, "/queue/messages", message);
    }

    /**
     * Get chat history for a room
     */
    public List<ChatMessageDto> getChatHistory(String roomId) {
        List<ChatMessage> messages = chatMessageRepository.findByRoomIdOrderByTimestampAsc(roomId);
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get recent messages for a room
     */
    public List<ChatMessageDto> getRecentMessages(String roomId, int limit) {
        List<ChatMessage> messages = chatMessageRepository.findRecentMessagesByRoomId(roomId, limit);
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get all active chat rooms
     */
    public List<String> getActiveChatRooms() {
        return chatMessageRepository.findAllDistinctRoomIds();
    }

    /**
     * Notify user joined room
     */
    public void notifyUserJoined(String roomId, String username) {
        ChatMessageDto joinMessage = new ChatMessageDto(
                username + " đã tham gia cuộc trò chuyện",
                "System",
                ChatMessage.MessageType.JOIN,
                roomId
        );
        sendMessageToRoom(roomId, joinMessage);
    }

    /**
     * Notify user left room
     */
    public void notifyUserLeft(String roomId, String username) {
        ChatMessageDto leaveMessage = new ChatMessageDto(
                username + " đã rời khỏi cuộc trò chuyện",
                "System",
                ChatMessage.MessageType.LEAVE,
                roomId
        );
        sendMessageToRoom(roomId, leaveMessage);
    }

    /**
     * Convert ChatMessage entity to DTO
     */
    private ChatMessageDto convertToDto(ChatMessage message) {
        return new ChatMessageDto(
                message.getContent(),
                message.getSender(),
                message.getType(),
                message.getRoomId(),
                message.getTimestamp()
        );
    }
}