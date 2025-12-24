package LapTrinhWeb.Thymeleaf.dto;

import LapTrinhWeb.Thymeleaf.model.ChatMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    private String content;
    private String sender;
    private ChatMessage.MessageType type;
    private String roomId;
    private LocalDateTime timestamp;

    // Constructor for real-time messaging (without timestamp)
    public ChatMessageDto(String content, String sender, ChatMessage.MessageType type, String roomId) {
        this.content = content;
        this.sender = sender;
        this.type = type;
        this.roomId = roomId;
        this.timestamp = LocalDateTime.now();
    }
}