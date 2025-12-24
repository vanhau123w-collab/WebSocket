package LapTrinhWeb.Thymeleaf.controller;

import LapTrinhWeb.Thymeleaf.dto.ChatMessageDto;
import LapTrinhWeb.Thymeleaf.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatRestController {

    @Autowired
    private ChatService chatService;

    /**
     * Get chat history for a specific room
     */
    @GetMapping("/history/{roomId}")
    public ResponseEntity<List<ChatMessageDto>> getChatHistory(@PathVariable String roomId) {
        List<ChatMessageDto> history = chatService.getChatHistory(roomId);
        return ResponseEntity.ok(history);
    }

    /**
     * Get recent messages for a room
     */
    @GetMapping("/recent/{roomId}")
    public ResponseEntity<List<ChatMessageDto>> getRecentMessages(
            @PathVariable String roomId,
            @RequestParam(defaultValue = "50") int limit) {
        List<ChatMessageDto> messages = chatService.getRecentMessages(roomId, limit);
        return ResponseEntity.ok(messages);
    }

    /**
     * Get all active chat rooms
     */
    @GetMapping("/rooms")
    public ResponseEntity<List<String>> getActiveChatRooms() {
        List<String> rooms = chatService.getActiveChatRooms();
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get current user info for chat
     */
    @GetMapping("/user-info")
    public ResponseEntity<Map<String, Object>> getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("username", authentication.getName());
        userInfo.put("authorities", authentication.getAuthorities());
        userInfo.put("isAuthenticated", authentication.isAuthenticated());
        
        return ResponseEntity.ok(userInfo);
    }

    /**
     * Create or join a support chat room
     */
    @PostMapping("/support/join")
    public ResponseEntity<Map<String, String>> joinSupportChat() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // Generate support room ID based on user
        String supportRoomId = "support_" + username.replaceAll("@", "_").replaceAll("\\.", "_");
        
        Map<String, String> response = new HashMap<>();
        response.put("roomId", supportRoomId);
        response.put("message", "Joined support chat successfully");
        
        return ResponseEntity.ok(response);
    }
}