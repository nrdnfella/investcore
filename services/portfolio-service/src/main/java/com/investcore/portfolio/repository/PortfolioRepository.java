package com.investcore.portfolio.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.investcore.portfolio.domain.Portfolio;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
}
