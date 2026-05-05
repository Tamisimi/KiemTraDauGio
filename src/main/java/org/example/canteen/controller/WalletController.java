package org.example.canteen.controller;

import org.example.canteen.model.Wallet;
import org.example.canteen.model.TransactionHistory;
import org.example.canteen.repository.WalletRepository;
import org.example.canteen.repository.TransactionHistoryRepository;
import org.example.canteen.service.WalletService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
public class WalletController {

    private final WalletRepository walletRepository;
    private final TransactionHistoryRepository transactionRepository;
    private final WalletService walletService;

    public WalletController(WalletRepository walletRepository,
                            TransactionHistoryRepository transactionRepository,
                            WalletService walletService) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.walletService = walletService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("wallets", walletRepository.findAll());
        return "index";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam Long walletId,
                          @RequestParam BigDecimal amount) {
        Wallet wallet = walletRepository.findById(walletId).orElseThrow();
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        return "redirect:/";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam Long fromWalletId,
                           @RequestParam Long toWalletId,
                           @RequestParam BigDecimal amount) {
        try {
            walletService.transferMoney(fromWalletId, toWalletId, amount);
        } catch (Exception e) {
            System.out.println("Chuyển tiền thất bại: " + e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/wallet/{id}/history")
    public String viewHistory(@PathVariable Long id, Model model) {
        Wallet wallet = walletRepository.findById(id).orElseThrow();
        model.addAttribute("wallet", wallet);
        model.addAttribute("transactions",
                transactionRepository.findByWalletId(id, org.springframework.data.domain.PageRequest.of(0, 20)));
        return "history";
    }
}