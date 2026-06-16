package com.investcore.portfolio.web;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.investcore.portfolio.domain.Portfolio;
import com.investcore.portfolio.domain.Position;
import com.investcore.portfolio.dto.AddPositionRequest;
import com.investcore.portfolio.dto.CreatePortfolioRequest;
import com.investcore.portfolio.dto.PortfolioResponse;
import com.investcore.portfolio.dto.PositionResponse;
import com.investcore.portfolio.service.PortfolioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping
    public ResponseEntity<PortfolioResponse> createPortfolio(@Valid @RequestBody CreatePortfolioRequest request) {
        Portfolio portfolio = portfolioService.createPortfolio(request.name(), request.currency());
        return ResponseEntity
                .created(URI.create("/portfolios/" + portfolio.getId()))
                .body(PortfolioResponse.from(portfolio));
    }

    @PostMapping("/{id}/positions")
    public ResponseEntity<PositionResponse> addPosition(@PathVariable Long id,
                                                        @Valid @RequestBody AddPositionRequest request) {
        Position position = portfolioService.addPosition(id, request.instrument(),
                request.quantity(), request.avgPrice());
        return ResponseEntity
                .created(URI.create("/portfolios/" + id + "/positions/" + position.getId()))
                .body(PositionResponse.from(position));
    }
}
