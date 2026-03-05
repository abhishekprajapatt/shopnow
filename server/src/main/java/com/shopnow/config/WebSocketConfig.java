package com.shopnow.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

        @Override
        public void configureMessageBroker(MessageBrokerRegistry registry) {
                // Enable a simple in-memory message broker
                registry.enableSimpleBroker(
                                "/topic", // For broadcasts
                                "/queue", // For user-specific messages
                                "/notifications", // For notifications
                                "/chat", // For live chat
                                "/updates" // For real-time updates
                );

                // Configure the prefix for messages sent from clients to the server
                registry.setApplicationDestinationPrefixes("/app");

                // Configure user-specific message destinations
                registry.setUserDestinationPrefix("/user");
        }

        @Override
        public void registerStompEndpoints(StompEndpointRegistry registry) {
                // Register WebSocket endpoint
                registry.addEndpoint("/ws/events")
                                .setAllowedOrigins("*")
                                .withSockJS()
                                .setHeartbeatTime(25000);

                // Register additional WebSocket endpoints for specific features
                registry.addEndpoint("/ws/notifications")
                                .setAllowedOrigins("*")
                                .withSockJS();

                registry.addEndpoint("/ws/chat")
                                .setAllowedOrigins("*")
                                .withSockJS();

                registry.addEndpoint("/ws/live-updates")
                                .setAllowedOrigins("*")
                                .withSockJS();

                registry.addEndpoint("/ws/tracking")
                                .setAllowedOrigins("*")
                                .withSockJS();
        }
}
