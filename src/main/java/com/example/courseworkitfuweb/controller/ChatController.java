package com.example.courseworkitfuweb.controller;

import com.example.courseworkitfuweb.dto.MessageForm;
import com.example.courseworkitfuweb.model.FoodOrder;
import com.example.courseworkitfuweb.model.Message;
import com.example.courseworkitfuweb.model.OrderStatus;
import com.example.courseworkitfuweb.model.User;
import com.example.courseworkitfuweb.repository.FoodOrderRepository;
import com.example.courseworkitfuweb.repository.MessageRepository;
import com.example.courseworkitfuweb.service.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chat")
public class ChatController {

    private final FoodOrderRepository foodOrderRepository;
    private final MessageRepository messageRepository;
    private final CurrentUserService currentUserService;

    public ChatController(FoodOrderRepository foodOrderRepository,
                          MessageRepository messageRepository,
                          CurrentUserService currentUserService) {
        this.foodOrderRepository = foodOrderRepository;
        this.messageRepository = messageRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/{orderId}")
    public String chat(@PathVariable int orderId,
                       @RequestParam(defaultValue = "customer") String back,
                       Model model) {
        FoodOrder order = foodOrderRepository.findById(orderId).orElseThrow();
        User currentUser = currentUserService.getCurrentUser();

        model.addAttribute("order", order);
        model.addAttribute("messages", messageRepository.findByOrderIdOrderBySentAtAsc(orderId));
        model.addAttribute("messageForm", new MessageForm());
        model.addAttribute("readOnly", isReadOnly(order));
        model.addAttribute("back", back);
        model.addAttribute("currentUser", currentUser);
        return "order-chat";
    }

    @PostMapping("/{orderId}")
    public String sendMessage(@PathVariable int orderId,
                              @RequestParam(defaultValue = "customer") String back,
                              @ModelAttribute MessageForm messageForm,
                              RedirectAttributes redirectAttributes) {
        FoodOrder order = foodOrderRepository.findById(orderId).orElseThrow();
        User currentUser = currentUserService.getCurrentUser();

        if (isReadOnly(order)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Chat is read-only for completed orders.");
            return "redirect:/chat/" + orderId + "?back=" + back;
        }

        String text = messageForm.getText() == null ? "" : messageForm.getText().trim();
        if (text.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Message cannot be empty.");
            return "redirect:/chat/" + orderId + "?back=" + back;
        }

        Message message = new Message();
        message.setOrder(order);
        message.setSender(currentUser);
        message.setText(text);
        message.setSentAt(java.time.LocalDateTime.now());
        message.setEdited(false);

        messageRepository.save(message);
        redirectAttributes.addFlashAttribute("successMessage", "Message sent.");
        return "redirect:/chat/" + orderId + "?back=" + back;
    }

    @GetMapping("/{orderId}/messages-fragment")
    public String messagesFragment(@PathVariable int orderId, Model model) {
        FoodOrder order = foodOrderRepository.findById(orderId).orElseThrow();
        model.addAttribute("order", order);
        model.addAttribute("messages", messageRepository.findByOrderIdOrderBySentAtAsc(orderId));
        return "fragments/chat-messages :: messagesList";
    }

    private boolean isReadOnly(FoodOrder order) {
        return order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED;
    }
}