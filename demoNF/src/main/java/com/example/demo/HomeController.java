package com.example.demo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/calculator")
    public String calculator() {
        return "calculator";
    }

    @PostMapping("/calculator")
    public String calculate(
            @RequestParam("a") BigDecimal first,
            @RequestParam("b") BigDecimal second,
            @RequestParam("op") String operation,
            Model model) {

        BigDecimal result;
        switch (operation) {
            case "add":
                result = first.add(second);
                break;
            case "sub":
                result = first.subtract(second);
                break;
            case "mul":
                result = first.multiply(second);
                break;
            case "div":
                if (second.compareTo(BigDecimal.ZERO) == 0) {
                    model.addAttribute("result", "Деление на ноль невозможно");
                    return "result";
                }
                result = first.divide(second, 10, RoundingMode.HALF_UP);
                break;
            default:
                model.addAttribute("result", "Unknown operation");
                return "result";
        }

        model.addAttribute("result", result.stripTrailingZeros().toPlainString());
        return "result";
    }

    @GetMapping("/converter")
    public String converter(Model model) {
        model.addAttribute("currencies", Map.of(
                "USD", "Доллары США",
                "EUR", "Евро",
                "RUB", "Рубль РФ"
        ));
        return "converter";
    }

    @PostMapping("/converter")
    public String convert(
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            Model model) {

        Map<String, BigDecimal> rateToUsd = Map.of(
                "USD", BigDecimal.ONE,
                "EUR", new BigDecimal("1.1"),
                "RUB", new BigDecimal("0.011")
        );

        if (!rateToUsd.containsKey(from) || !rateToUsd.containsKey(to)) {
            model.addAttribute("result", "Unknown currency");
            return "result";
        }

        BigDecimal amountInUsd = amount.multiply(rateToUsd.get(from));
        BigDecimal targetRateFromUsd = BigDecimal.ONE.divide(rateToUsd.get(to), 10, RoundingMode.HALF_UP);
        BigDecimal converted = amountInUsd.multiply(targetRateFromUsd);

        model.addAttribute("result", amount.stripTrailingZeros().toPlainString() + " " + from +
                " = " + converted.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + to);
        return "result";
    }

    @GetMapping("/result")
    public String result() {
        return "result";
    }
}


