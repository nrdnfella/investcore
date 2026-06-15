package com.investcore.portfolio.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.investcore.portfolio.domain.Portfolio;
import com.investcore.portfolio.domain.Position;

@SpringBootTest
@Transactional
class PersistenceSmokeTest {

    @Autowired
    PortfolioRepository portfolioRepository;

    @Autowired
    PositionRepository positionRepository;

    @Test
    void createsPortfolioAndPosition() {
        Portfolio portfolio = new Portfolio();
        portfolio.setName("My Portfolio");
        portfolio.setCurrency("USD");
        Portfolio savedPortfolio = portfolioRepository.saveAndFlush(portfolio);

        assertNotNull(savedPortfolio.getId(), "portfolio id should be generated");
        assertNotNull(savedPortfolio.getCreatedAt(), "created_at should be auto-filled");
        assertNotNull(savedPortfolio.getUpdatedAt(), "updated_at should be auto-filled");

        Position position = new Position();
        position.setPortfolio(savedPortfolio);
        position.setInstrument("AAPL");
        position.setQuantity(new BigDecimal("10.0000"));
        position.setAvgPrice(new BigDecimal("190.5000"));
        Position savedPosition = positionRepository.saveAndFlush(position);

        assertNotNull(savedPosition.getId(), "position id should be generated");
        assertNotNull(savedPosition.getCreatedAt(), "created_at should be auto-filled");

        assertEquals(1, positionRepository.findByPortfolioId(savedPortfolio.getId()).size());
    }
}
