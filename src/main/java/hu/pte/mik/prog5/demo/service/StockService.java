package hu.pte.mik.prog5.demo.service;

import hu.pte.mik.prog5.demo.entity.Stock;
import hu.pte.mik.prog5.demo.repository.StockRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {
    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<Stock> findAll() {
        return stockRepository.findAll();
    }

    public Stock findById(Long id) {
        return stockRepository.findById(id).orElse(null);
    }

    public Stock save(Stock stock) {
        return stockRepository.save(stock);
    }

    public void delete(Long id) {
        stockRepository.deleteById(id);
    }

    public List<Stock> findByProduct(hu.pte.mik.prog5.demo.entity.Product product) {
        return stockRepository.findByProduct(product);
    }
}
