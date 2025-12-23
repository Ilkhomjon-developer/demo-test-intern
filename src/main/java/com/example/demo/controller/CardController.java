package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.exceptions.BadRequestException;
import com.example.demo.exceptions.CardExsistException;
import com.example.demo.exceptions.CardNotFoundException;
import com.example.demo.exceptions.ForbiddenException;
import com.example.demo.service.CardDebitService;
import com.example.demo.service.CardService;
import com.example.demo.service.CreditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Objects;
import java.util.UUID;


@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class CardController {

    private final CardService service;
    private final CardDebitService debitService;
    private final CreditService creditService;



    @PostMapping("/cards")
    public ResponseEntity<GenericResponse<CardResponseDTO>> createCard(@RequestHeader("Idempotency-Key") String idempotencyKey, @RequestBody CardRequestDTO dto) {


            String eTag = Integer.toHexString(
                    Objects.hash(idempotencyKey)
            );
            CardResponseDTO card = service.createCard(idempotencyKey, dto, eTag);

            return GenericResponse.success(HttpStatus.CREATED, card);

    }

    @GetMapping("/cards/{cardId}")
    public ResponseEntity<GenericResponse<CardResponseDTO>> getCard(@PathVariable UUID cardId)  {


            CardResponseDTO card = service.getCard(cardId); // GenericResponse.success(HttpStatus.OK, card);

            GenericResponse<CardResponseDTO> responseBody = GenericResponse.<CardResponseDTO>builder()
                    .success(true)
                    .statusCode(HttpStatus.OK.value())
                    .message("SUCCESS!")
                    .data(card)
                    .build();

            return ResponseEntity.ok().eTag(card.getETag()).body(responseBody);
    }

    @PostMapping("/cards/{cardId}/block")
    public ResponseEntity<GenericResponse<CardResponseDTO>> blockCard( @PathVariable UUID cardId, @RequestHeader("If-Match") String ifMatch){


            CardResponseDTO card = service.getCard(cardId);

            String currentETag = card.getETag();

            if(!currentETag.equals(ifMatch)){
                throw new RuntimeException("ETag does not match");
            }

            CardResponseDTO cardBlock = service.blockCard(cardId);

            return GenericResponse.success(HttpStatus.NO_CONTENT, cardBlock);

    }


    @PostMapping("/cards/{cardId}/unblock")
    public ResponseEntity<GenericResponse<CardResponseDTO>> unblockCard( @PathVariable UUID cardId, @RequestHeader("If-Match") String ifMatch){

            CardResponseDTO card = service.getCard(cardId);

            String currentETag = card.getETag();

            if(!currentETag.equals(ifMatch)){
                throw new RuntimeException("ETag does not match");
            }

            CardResponseDTO cardBlock = service.unblockCard(cardId);

            return GenericResponse.success(HttpStatus.NO_CONTENT, cardBlock);
    }

    @PostMapping("/{cardId}/debit")
    public ResponseEntity<GenericResponse<WithdrawResponseDTO>> withdraw(@PathVariable UUID cardId, @RequestHeader("Idempotency-Key") String idempotencyKey, @Valid @RequestBody WithdrawRequestDTO dto)  {

            WithdrawResponseDTO response = debitService.withdraw(cardId, idempotencyKey, dto);
            return GenericResponse.success(HttpStatus.OK, response);

    }

    @PostMapping("/{cardId}/credit")
    public ResponseEntity<GenericResponse<TopUpResponseDTO>> topUp(@PathVariable UUID cardId, @RequestHeader("Idempotency-Key") String idempotencyKey, @Valid @RequestBody TopUpRequestDTO dto) {

        TopUpResponseDTO response = creditService.topUp(cardId, idempotencyKey, dto);
        return GenericResponse.success(HttpStatus.OK, response);

    }

    @PostMapping("/filter")
    public ResponseEntity<PageImpl<TransactionDTO>> filter(@RequestParam(value = "page", defaultValue = "1") int page,
                                                           @RequestParam(value = "size", defaultValue = "30") int size,
                                                           @RequestBody TransactionDTO filter) {
        PageImpl<TransactionDTO> result = debitService.filter(filter, page - 1, size);
        return ResponseEntity.ok(result);
    }

 }
