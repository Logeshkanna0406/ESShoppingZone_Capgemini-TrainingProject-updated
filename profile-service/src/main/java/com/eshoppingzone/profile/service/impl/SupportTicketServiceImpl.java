package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.dto.CreateTicketRequest;
import com.eshoppingzone.profile.dto.ReplyTicketRequest;
import com.eshoppingzone.profile.dto.SupportTicketDto;
import com.eshoppingzone.profile.entity.SupportTicket;
import com.eshoppingzone.profile.repository.SupportTicketRepository;
import com.eshoppingzone.profile.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupportTicketServiceImpl implements SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;

    @Override
    @Transactional
    public SupportTicketDto createTicket(CreateTicketRequest request) {
        SupportTicket ticket = SupportTicket.builder()
                .customerId(request.getCustomerId())
                .customerEmail(request.getCustomerEmail() != null ? request.getCustomerEmail() : "")
                .subject(request.getSubject())
                .message(request.getMessage())
                .status("OPEN")
                .build();

        SupportTicket saved = supportTicketRepository.save(ticket);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportTicketDto> getCustomerTickets(Long customerId) {
        return supportTicketRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportTicketDto> getAllTickets() {
        return supportTicketRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SupportTicketDto replyToTicket(Long ticketId, ReplyTicketRequest request) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        ticket.setAdminResponse(request.getAdminResponse());
        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            ticket.setStatus(request.getStatus().toUpperCase());
        } else {
            ticket.setStatus("RESOLVED");
        }

        SupportTicket saved = supportTicketRepository.save(ticket);
        return mapToDto(saved);
    }

    private SupportTicketDto mapToDto(SupportTicket ticket) {
        return SupportTicketDto.builder()
                .id(ticket.getId())
                .customerId(ticket.getCustomerId())
                .customerEmail(ticket.getCustomerEmail())
                .subject(ticket.getSubject())
                .message(ticket.getMessage())
                .status(ticket.getStatus())
                .adminResponse(ticket.getAdminResponse())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }
}
