package com.library.dto.request;

import lombok.Data;

@Data
public class TicketRequest {
    private String ticketType;
    private String title;
    private String content;
}
