package com.investcore.portfolio.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.investcore.portfolio.domain.Portfolio;
import com.investcore.portfolio.domain.Position;
import com.investcore.portfolio.repository.PortfolioRepository;
import com.investcore.portfolio.repository.PositionRepository;

@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final PositionRepository positionRepository;

    public PortfolioService(PortfolioRepository portfolioRepository, PositionRepository positionRepository) {
        this.portfolioRepository = portfolioRepository;
        this.positionRepository = positionRepository;
    }

    @Transactional
    public Portfolio createPortfolio(String name, String currency) {
        Portfolio portfolio = new Portfolio();
        portfolio.setName(name);
        portfolio.setCurrency(currency);
        return portfolioRepository.save(portfolio);
    }

    @Transactional
    public Position addPosition(Long portfolioId, String instrument, BigDecimal quantity, BigDecimal avgPrice) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new PortfolioNotFoundException(portfolioId));

        Position position = new Position();
        position.setPortfolio(portfolio);
        position.setInstrument(instrument);
        position.setQuantity(quantity);
        position.setAvgPrice(avgPrice);
        return positionRepository.save(position);
    }
}
