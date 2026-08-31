package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.CreateTicketRequest;
import com.eshoppingzone.profile.dto.ReplyTicketRequest;
import com.eshoppingzone.profile.dto.SupportTicketDto;

import java.util.List;

public interface SupportTicketService {
    SupportTicketDto createTicket(CreateTicketRequest request);
    List<SupportTicketDto> getCustomerTickets(Long customerId);
    List<SupportTicketDto> getAllTickets();
    SupportTicketDto replyToTicket(Long ticketId, ReplyTicketRequest request);
}
