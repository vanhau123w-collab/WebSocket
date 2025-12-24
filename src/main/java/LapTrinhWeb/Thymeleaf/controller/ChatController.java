package LapTrinhWeb.Thymeleaf.controller;

import LapTrinhWeb.Thymeleaf.dto.ChatMessageDto;
import LapTrinhWeb.Thymeleaf.model.ChatMessage;
import LapTrinhWeb.Thymeleaf.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * Handle chat messages sent to a specific room
     * Client sends to: /app/chat/{roomId}
     * Server broadcasts to: /topic/room/{roomId}
     */
    @MessageMapping("/chat/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public ChatMessageDto sendMessage(@DestinationVariable String roomId, 
                                    @Payload ChatMessageDto chatMessage) {
        // Set room ID and timestamp
        chatMessage.setRoomId(roomId);
        
        // Save message to database if it's a chat message
        if (chatMessage.getType() == ChatMessage.MessageType.CHAT) {
            chatService.saveMessage(chatMessage);
        }
        
        return chatMessage;
    }

    /**
     * Handle user joining a room
     * Client sends to: /app/chat/{roomId}/join
     */
    @MessageMapping("/chat/{roomId}/join")
    public void joinRoom(@DestinationVariable String roomId,
                        @Payload ChatMessageDto chatMessage,
                        SimpMessageHeaderAccessor headerAccessor) {
        
        // Add username to WebSocket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("roomId", roomId);
        
        // Notify other users
        chatService.notifyUserJoined(roomId, chatMessage.getSender());
    }

    /**
     * Handle user leaving a room
     * Client sends to: /app/chat/{roomId}/leave
     */
    @MessageMapping("/chat/{roomId}/leave")
    public void leaveRoom(@DestinationVariable String roomId,
                         @Payload ChatMessageDto chatMessage) {
        
        // Notify other users
        chatService.notifyUserLeft(roomId, chatMessage.getSender());
    }

    /**
     * Handle typing indicator
     * Client sends to: /app/chat/{roomId}/typing
     */
    @MessageMapping("/chat/{roomId}/typing")
    @SendTo("/topic/room/{roomId}/typing")
    public ChatMessageDto handleTyping(@DestinationVariable String roomId,
                                     @Payload ChatMessageDto typingMessage) {
        typingMessage.setRoomId(roomId);
        typingMessage.setType(ChatMessage.MessageType.TYPING);
        return typingMessage;
    }

    /**
     * Handle private messages
     * Client sends to: /app/private
     * Server sends to: /user/{username}/queue/messages
     */
    @MessageMapping("/private")
    public void sendPrivateMessage(@Payload ChatMessageDto chatMessage) {
        chatService.sendPrivateMessage(chatMessage.getRoomId(), chatMessage); // roomId as target username
    }
}