package com.example.gift_customization.controllers;

import com.example.gift_customization.entities.Orders;
import com.example.gift_customization.entities.MugDetails;
import com.example.gift_customization.entities.FrameDetails;
import com.example.gift_customization.entities.TshirtDetails;
import com.example.gift_customization.repositories.OrdersRepo;
import com.example.gift_customization.repositories.MugRepo;
import com.example.gift_customization.repositories.FrameRepo;
import com.example.gift_customization.repositories.TshirtRepo;
import com.example.gift_customization.services.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Optional;

@Controller
public class OrderController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private OrdersRepo ordersRepo;

    @Autowired
    private MugRepo mugRepo;

    @Autowired
    private FrameRepo frameRepo;

    @Autowired
    private TshirtRepo tshirtDetailsRepo;
    
    @GetMapping("/paymentConfirmation")
    public String showPaymentConfirmationPage(Model model) {
        model.addAttribute("message", "Payment sent successfully!");
        return "paymentConfirmation";
    }
    
    @GetMapping("/paymentPage/{id}")
    public String showPayment(@PathVariable("id") Long orderId, Model model) {
        // Try to find the order in each repository
        MugDetails mugOrder = mugRepo.findById(orderId).orElse(null);
        if (mugOrder != null) {
            Orders order = new Orders(orderId, "Custom Mug", "₹800.00", mugOrder.getImageUrl());
            order.setPaymentStatus("PENDING");
            ordersRepo.save(order);
            model.addAttribute("order", order);
            return "paymentPage";
        }
        
        FrameDetails frameOrder = frameRepo.findById(orderId).orElse(null);
        if (frameOrder != null) {
            Orders order = new Orders(orderId, "Custom Frame", "₹800.00", frameOrder.getImageUrl());
            order.setPaymentStatus("PENDING");
            ordersRepo.save(order);
            model.addAttribute("order", order);
            return "paymentPage";
        }
        
        TshirtDetails tshirtOrder = tshirtDetailsRepo.findById(orderId).orElse(null);
        if (tshirtOrder != null) {
            Orders order = new Orders(orderId, "Custom T-Shirt", "₹800.00", tshirtOrder.getImageUrl());
            order.setPaymentStatus("PENDING");
            ordersRepo.save(order);
            model.addAttribute("order", order);
            return "paymentPage";
        }

        // Try to find in orders repository as fallback
        Orders order = ordersRepo.findById(orderId).orElse(null);
        if (order != null) {
            model.addAttribute("order", order);
            return "paymentPage";
        }

        model.addAttribute("message", "Order not found!");
        return "errorPage";
    }
    
    @PostMapping("/paymentPage/{id}")
    public String showPaymentPage(@PathVariable("id") Long orderId, Model model) {
        return showPayment(orderId, model);
    }

    @PostMapping("/sendPaymentEmail")
    public String sendPaymentEmail(@RequestParam("email") String email, 
                                 @RequestParam("product") String productName, 
                                 @RequestParam("price") String productPrice, 
                                 @RequestParam("orderId") Long orderId, 
                                 RedirectAttributes redirectAttributes) {
        try {
            // Generate a random 6-digit delivery code
            String deliveryCode = String.format("%06d", (int)(Math.random() * 1000000));
            
            // Update the order with the delivery code
            Orders order = ordersRepo.findById(orderId).orElse(null);
            if (order != null) {
                order.setDeliveryCode(deliveryCode);
                ordersRepo.save(order);
            }

            // Send HTML email with delivery code
            emailService.sendPaymentEmail(email, productName, productPrice, orderId, deliveryCode);
            
            redirectAttributes.addFlashAttribute("message", "Payment confirmation sent successfully! 📧");
            return "redirect:/paymentConfirmation";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "❌ Failed to send payment details. Please try again.");
            return "redirect:/paymentPage/" + orderId;
        }
    }

    @PostMapping("/markAsDelivered/{id}")
    public String markAsDelivered(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            // Try to find and update the order in each repository
            MugDetails mugOrder = mugRepo.findById(orderId).orElse(null);
            if (mugOrder != null) {
                mugOrder.setOrderStatus("DELIVERED");
                mugRepo.save(mugOrder);
                redirectAttributes.addFlashAttribute("successMessage", "Order marked as delivered successfully!");
                return "redirect:/customizedOrders";
            }
            
            FrameDetails frameOrder = frameRepo.findById(orderId).orElse(null);
            if (frameOrder != null) {
                frameOrder.setOrderStatus("DELIVERED");
                frameRepo.save(frameOrder);
                redirectAttributes.addFlashAttribute("successMessage", "Order marked as delivered successfully!");
                return "redirect:/customizedOrders";
            }
            
            TshirtDetails tshirtOrder = tshirtDetailsRepo.findById(orderId).orElse(null);
            if (tshirtOrder != null) {
                tshirtOrder.setOrderStatus("DELIVERED");
                tshirtDetailsRepo.save(tshirtOrder);
                redirectAttributes.addFlashAttribute("successMessage", "Order marked as delivered successfully!");
                return "redirect:/customizedOrders";
            }

            redirectAttributes.addFlashAttribute("errorMessage", "Order not found!");
            return "redirect:/customizedOrders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to mark order as delivered. Please try again.");
            return "redirect:/customizedOrders";
        }
    }

    @PostMapping("/deliverOrder/{id}")
    public String deliverOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            Optional<Orders> orderOpt = ordersRepo.findById(orderId);
            if (orderOpt.isPresent()) {
                Orders order = orderOpt.get();
                if ("ACCEPTED".equals(order.getStatus())) {
                    order.setStatus("DELIVERED");
                    order.setPaymentStatus("CLOSED");
                    ordersRepo.save(order);
                    redirectAttributes.addFlashAttribute("success", "Order marked as delivered successfully!");
                    return "redirect:/customerCustomizedOrders";
                } else {
                    redirectAttributes.addFlashAttribute("error", "Order must be in ACCEPTED status to mark as delivered!");
                    return "redirect:/customerCustomizedOrders";
                }
            }
            redirectAttributes.addFlashAttribute("error", "Order not found!");
            return "redirect:/customerCustomizedOrders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error marking order as delivered: " + e.getMessage());
            return "redirect:/customerCustomizedOrders";
        }
    }

    // Mug Order Accept/Reject endpoints
    @PostMapping("/acceptCustomOrder/{id}")
    public String acceptCustomOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            Optional<Orders> orderOpt = ordersRepo.findById(orderId);
            if (orderOpt.isPresent()) {
                Orders order = orderOpt.get();
                order.setStatus("ACCEPTED");
                ordersRepo.save(order);
                redirectAttributes.addFlashAttribute("success", "Order accepted successfully!");
                return "redirect:/ownerorders";
            }
            redirectAttributes.addFlashAttribute("error", "Order not found!");
            return "redirect:/ownerorders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error accepting order: " + e.getMessage());
            return "redirect:/ownerorders";
        }
    }

    @PostMapping("/rejectCustomOrder/{id}")
    public String rejectCustomOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            Optional<Orders> orderOpt = ordersRepo.findById(orderId);
            if (orderOpt.isPresent()) {
                Orders order = orderOpt.get();
                order.setStatus("REJECTED");
                ordersRepo.save(order);
                redirectAttributes.addFlashAttribute("success", "Order rejected successfully!");
                return "redirect:/ownerorders";
            }
            redirectAttributes.addFlashAttribute("error", "Order not found!");
            return "redirect:/ownerorders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error rejecting order: " + e.getMessage());
            return "redirect:/ownerorders";
        }
    }

    // Frame Order Accept/Reject endpoints
    @PostMapping("/acceptCustomizedFrameOrder/{id}")
    public String acceptCustomFrameOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            FrameDetails order = frameRepo.findById(orderId).orElse(null);
            if (order != null) {
                order.setOrderStatus("ACCEPTED");
                frameRepo.save(order);
                redirectAttributes.addFlashAttribute("successMessage", "Frame order accepted successfully!");
                return "redirect:/customizedOrders";
            }
            redirectAttributes.addFlashAttribute("errorMessage", "Frame order not found!");
            return "redirect:/customizedOrders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to accept frame order. Please try again.");
            return "redirect:/customizedOrders";
        }
    }

    @PostMapping("/rejectCustomizedFrameOrder/{id}")
    public String rejectCustomFrameOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            FrameDetails order = frameRepo.findById(orderId).orElse(null);
            if (order != null) {
                order.setOrderStatus("REJECTED");
                frameRepo.save(order);
                redirectAttributes.addFlashAttribute("successMessage", "Frame order rejected successfully!");
                return "redirect:/customizedOrders";
            }
            redirectAttributes.addFlashAttribute("errorMessage", "Frame order not found!");
            return "redirect:/customizedOrders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to reject frame order. Please try again.");
            return "redirect:/customizedOrders";
        }
    }

    // T-shirt Order Accept/Reject endpoints
    @PostMapping("/acceptCustomizedTshirtOrder/{id}")
    public String acceptCustomTshirtOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            TshirtDetails order = tshirtDetailsRepo.findById(orderId).orElse(null);
            if (order != null) {
                order.setOrderStatus("ACCEPTED");
                tshirtDetailsRepo.save(order);
                redirectAttributes.addFlashAttribute("successMessage", "T-shirt order accepted successfully!");
                return "redirect:/customizedOrders";
            }
            redirectAttributes.addFlashAttribute("errorMessage", "T-shirt order not found!");
            return "redirect:/customizedOrders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to accept t-shirt order. Please try again.");
            return "redirect:/customizedOrders";
        }
    }

    @PostMapping("/rejectCustomizedTshirtOrder/{id}")
    public String rejectCustomTshirtOrder(@PathVariable("id") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            TshirtDetails order = tshirtDetailsRepo.findById(orderId).orElse(null);
            if (order != null) {
                order.setOrderStatus("REJECTED");
                tshirtDetailsRepo.save(order);
                redirectAttributes.addFlashAttribute("successMessage", "T-shirt order rejected successfully!");
                return "redirect:/customizedOrders";
            }
            redirectAttributes.addFlashAttribute("errorMessage", "T-shirt order not found!");
            return "redirect:/customizedOrders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to reject t-shirt order. Please try again.");
            return "redirect:/customizedOrders";
        }
    }
} 